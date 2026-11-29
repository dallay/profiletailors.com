package com.profiletailors.smp.platformadmin.infrastructure.http

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PendingOnboardingSessionPort
import com.profiletailors.smp.identity.application.RateLimit
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.platformadmin.application.AcceptInvitationHandler
import com.profiletailors.smp.platformadmin.application.AcceptOidcInvitationCommand
import com.profiletailors.smp.platformadmin.application.AcceptOidcInvitationHandler
import com.profiletailors.smp.platformadmin.application.InvitationAcceptanceResult
import com.profiletailors.smp.platformadmin.application.OidcInvitationAcceptanceResult
import com.profiletailors.smp.platformadmin.infrastructure.BCryptTokenHasher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class InvitationAcceptanceControllerTest {
    private val acceptInvitationHandler = mockk<AcceptInvitationHandler>()
    private val principalContextProvider = mockk<PrincipalContextProvider>()

    @Test
    fun `accept returns safe invitation result for authenticated principal`() {
        coEvery { principalContextProvider.current() } returns principalWithEmailAttribute()
        coEvery { acceptInvitationHandler.handle(any()) } returns
            InvitationAcceptanceResult(
                workspaceId = "workspace-123",
                membershipStatus = "ACTIVE",
            )

        webClient()
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.workspaceId").isEqualTo("workspace-123")
            .jsonPath("$.membershipStatus").isEqualTo("ACTIVE")
            .jsonPath("$.token").doesNotExist()
            .jsonPath("$.email").doesNotExist()

        coVerify {
            acceptInvitationHandler.handle(
                match {
                    it.rawToken == "raw-invitation-token" &&
                        it.authenticatedPrincipalId == "user-123" &&
                        it.authenticatedEmail == "invitee@example.com"
                },
            )
        }
    }

    @Test
    fun `accept uses subject when authenticated email claim is absent`() {
        coEvery { principalContextProvider.current() } returns principal()
        coEvery { acceptInvitationHandler.handle(any()) } returns
            InvitationAcceptanceResult("workspace-123", "ACTIVE")

        webClient()
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isOk

        coVerify {
            acceptInvitationHandler.handle(match { it.authenticatedEmail == "invitee@example.com" })
        }
    }

    @Test
    fun `accept returns 401 without an authenticated principal`() {
        coEvery { principalContextProvider.current() } returns null

        webClient()
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isUnauthorized
    }

    @Test
    fun `accept rejects an authenticated non-user principal without calling the handler`() {
        coEvery { principalContextProvider.current() } returns principal().copy(
            principalType = PrincipalType.SERVICE_ACCOUNT,
        )

        webClient()
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isForbidden

        coVerify(exactly = 0) { acceptInvitationHandler.handle(any()) }
    }

    @Test
    fun `accept returns 400 for a blank token without calling the handler`() {
        coEvery { principalContextProvider.current() } returns principal()

        webClient()
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"   "}""")
            .exchange()
            .expectStatus().isBadRequest

        coVerify(exactly = 0) { acceptInvitationHandler.handle(any()) }
    }

    @Test
    fun `accept returns 429 with safe code when per-key throttle denies without calling the handler`() {
        coEvery { principalContextProvider.current() } returns principal()
        val denied = RateLimit { _, _, _ -> false }

        webClient(rateLimit = denied)
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isEqualTo(HttpStatus.TOO_MANY_REQUESTS)
            .expectBody()
            .jsonPath("$.code").isEqualTo("INVITATION_RATE_LIMIT_EXCEEDED")
            .jsonPath("$.status").isEqualTo(429)
            .jsonPath("$.detail").isEqualTo("Invitation accept rate limit exceeded. Try again later.")

        coVerify(exactly = 0) { acceptInvitationHandler.handle(any()) }
    }

    @Test
    fun `accept throttle key binds principal without token material`() {
        coEvery { principalContextProvider.current() } returns principal()
        coEvery { acceptInvitationHandler.handle(any()) } returns
            InvitationAcceptanceResult("workspace-123", "ACTIVE")
        val throttleKey = slot<String>()
        val admitted = RateLimit { key, _, _ ->
            throttleKey.captured = key
            true
        }

        webClient(rateLimit = admitted)
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isOk

        val candidateKey = BCryptTokenHasher().candidateKey("raw-invitation-token")
        assertTrue(throttleKey.captured.contains("user-123"))
        assertFalse(throttleKey.captured.contains("raw-invitation-token"))
        assertFalse(throttleKey.captured.contains(candidateKey))
    }

    @Test
    fun `accept throttles distinct guesses sharing principal bucket`() {
        coEvery { principalContextProvider.current() } returns principal()
        coEvery { acceptInvitationHandler.handle(any()) } returns
            InvitationAcceptanceResult("workspace-123", "ACTIVE")
        val sharedBucket = object : RateLimit {
            private val attemptsByKey = mutableMapOf<String, Int>()

            override fun tryAcquire(key: String, window: Duration, now: Instant): Boolean = true

            override fun tryAcquire(key: String, window: Duration, now: Instant, maxRequests: Int): Boolean {
                val attempts = (attemptsByKey[key] ?: 0) + 1
                attemptsByKey[key] = attempts
                return attempts <= maxRequests
            }
        }
        val client = webClient(rateLimit = sharedBucket)

        repeat(10) { index ->
            client
                .post()
                .uri("/api/invitations/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""{"token":"guess-token-$index"}""")
                .exchange()
                .expectStatus().isOk
        }

        client
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"guess-token-10"}""")
            .exchange()
            .expectStatus().isEqualTo(HttpStatus.TOO_MANY_REQUESTS)
    }

    @Test
    fun `accept throttle locks attempt bounds to ten per ten minutes`() {
        coEvery { principalContextProvider.current() } returns principal()
        coEvery { acceptInvitationHandler.handle(any()) } returns
            InvitationAcceptanceResult("workspace-123", "ACTIVE")
        val throttleWindow = slot<Duration>()
        val throttleMax = slot<Int>()
        val bounding = object : RateLimit {
            override fun tryAcquire(key: String, window: Duration, now: Instant): Boolean = true

            override fun tryAcquire(key: String, window: Duration, now: Instant, maxRequests: Int): Boolean {
                throttleWindow.captured = window
                throttleMax.captured = maxRequests
                return true
            }
        }

        webClient(rateLimit = bounding)
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isOk

        assertEquals(Duration.ofMinutes(10), throttleWindow.captured)
        assertEquals(10, throttleMax.captured)
    }

    @Test
    fun `committed invitation with failed promotion asks the invitee to sign in again`() {
        val oidcHandler = mockk<AcceptOidcInvitationHandler>()
        val pendingSession = mockk<PendingOnboardingSessionPort>()
        val invitee = PendingOnboardingIdentity(
            "pt-app",
            "https://issuer.example",
            "invitee",
            "invitee@example.test",
            true,
        )
        val principal = mockk<AuthenticatedPrincipal>()
        coEvery { principalContextProvider.current() } returns null
        coEvery { pendingSession.read(any(), "pt-app") } returns invitee
        coEvery { oidcHandler.handle(AcceptOidcInvitationCommand("raw-invitation-token", invitee)) } returns
            OidcInvitationAcceptanceResult(InvitationAcceptanceResult("workspace-123", "ACTIVE"), principal)
        coEvery { pendingSession.promote(any(), invitee, principal) } returns false

        webClient(oidcHandler = oidcHandler, pendingSession = pendingSession)
            .post()
            .uri("/api/invitations/accept")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"token":"raw-invitation-token"}""")
            .exchange()
            .expectStatus().isUnauthorized
            .expectBody()
            .jsonPath("$.code").isEqualTo("ONBOARDING_SIGN_IN_AGAIN")
            .jsonPath("$.workspaceId").doesNotExist()
    }

    private fun webClient(
        rateLimit: RateLimit = RateLimit { _, _, _ -> true },
        oidcHandler: AcceptOidcInvitationHandler? = null,
        pendingSession: PendingOnboardingSessionPort = PendingOnboardingSessionPort.NOOP,
    ): WebTestClient = WebTestClient
        .bindToController(
            InvitationAcceptanceController(
                acceptInvitationHandler = acceptInvitationHandler,
                principalContextProvider = principalContextProvider,
                acceptAttemptRateLimit = rateLimit,
                acceptOidcInvitationHandler = oidcHandler,
                pendingOnboardingSessionPort = pendingSession,
                clock = Clock.fixed(Instant.parse("2026-09-17T10:00:00Z"), ZoneOffset.UTC),
            ),
        )
        .controllerAdvice(AdminProblemDetailsHandler())
        .build()

    private fun principal() = PrincipalContext(
        principalId = "user-123",
        principalType = PrincipalType.USER,
        subject = "invitee@example.com",
        provider = "jwt",
    )

    private fun principalWithEmailAttribute() = principal().copy(
        subject = "subject-123",
        attributes = mapOf("email" to "invitee@example.com"),
    )
}
