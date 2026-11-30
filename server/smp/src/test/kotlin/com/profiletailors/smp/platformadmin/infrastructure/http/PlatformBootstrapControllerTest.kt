package com.profiletailors.smp.platformadmin.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.identity.application.CurrentTermsVersion
import com.profiletailors.smp.identity.application.GetCurrentTermsVersionQuery
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PendingOnboardingSessionPort
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.platformadmin.application.CompleteOidcBootstrapCommand
import com.profiletailors.smp.platformadmin.domain.BootstrapUnavailableException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

class PlatformBootstrapControllerTest {
    private val mediator: Mediator = mockk()
    private val pendingSession: PendingOnboardingSessionPort = mockk()
    private val owner = PendingOnboardingIdentity(
        "pt-admin",
        "https://issuer.example",
        "owner",
        "owner@example.test",
        true,
    )
    private val principal: AuthenticatedPrincipal = mockk()
    private val controller = PlatformBootstrapController(
        mediator = mediator,
        pendingOnboardingSessionPort = pendingSession,
    )
    private val client = WebTestClient.bindToController(controller)
        .controllerAdvice(AdminProblemDetailsHandler())
        .build()

    @Test
    fun `requirements exposes only current terms version`() {
        coEvery { mediator.send(any<GetCurrentTermsVersionQuery>()) } returns CurrentTermsVersion("terms-v1.0.0")

        client.get().uri("/api/bootstrap/requirements")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.currentTermsVersion").isEqualTo("terms-v1.0.0")
            .jsonPath("$.invitation").doesNotExist()
            .jsonPath("$.email").doesNotExist()
    }

    @Test
    fun `complete claims and promotes the authorized admin identity`() {
        coEvery { pendingSession.read(any(), "pt-admin") } returns owner
        coEvery { mediator.send(any<CompleteOidcBootstrapCommand>()) } returns principal
        coEvery { pendingSession.promote(any(), owner, principal) } returns true

        complete().expectStatus().isAccepted.expectBody().isEmpty

        coVerify(exactly = 1) {
            mediator.send(CompleteOidcBootstrapCommand("single-use-token", "terms-v1.0.0", owner))
        }
    }

    @Test
    fun `complete requires a pending admin session regardless of password fields`() {
        coEvery { pendingSession.read(any(), "pt-admin") } returns null

        listOf(
            emptyMap(),
            mapOf("password" to "   "),
            mapOf("password" to "legacy-password"),
        ).forEach { fields ->
            complete(fields).expectStatus().isUnauthorized
        }

        coVerify(exactly = 0) { mediator.send(any<CompleteOidcBootstrapCommand>()) }
    }

    @Test
    fun `complete uses a pending admin oidc identity without requiring a password`() {
        val pendingIdentity = PendingOnboardingIdentity(
            registrationId = "pt-admin",
            issuer = "https://identity.example.test/realm/profile-tailors",
            subject = "admin-subject",
            email = "admin@example.test",
            emailVerified = true,
        )
        val principal = mockk<AuthenticatedPrincipal>()
        coEvery { pendingSession.read(any(), "pt-admin") } returns pendingIdentity
        coEvery { mediator.send(any<CompleteOidcBootstrapCommand>()) } returns principal
        coEvery { pendingSession.promote(any(), pendingIdentity, principal) } returns true

        complete().expectStatus().isAccepted.expectBody().isEmpty

        coVerify(exactly = 1) {
            mediator.send(
                match<CompleteOidcBootstrapCommand> {
                    it.invitationToken == "single-use-token" &&
                        it.acceptedTermsVersion == "terms-v1.0.0" &&
                        it.identity == pendingIdentity
                },
            )
        }
        coVerify(exactly = 1) { pendingSession.promote(any(), pendingIdentity, principal) }
    }

    @Test
    fun `committed claim without a promoted session asks the recipient to sign in again`() {
        coEvery { pendingSession.read(any(), "pt-admin") } returns owner
        coEvery { mediator.send(any<CompleteOidcBootstrapCommand>()) } returns principal
        coEvery { pendingSession.promote(any(), owner, principal) } returns false

        complete().expectStatus().isUnauthorized.expectBody()
            .jsonPath("$.code").isEqualTo("ONBOARDING_SIGN_IN_AGAIN")
            .jsonPath("$.detail").isEqualTo("Your invitation was claimed. Sign in again with Keycloak to continue.")
    }

    @Test
    fun `unusable credentials return one generic problem code`() {
        coEvery { pendingSession.read(any(), "pt-admin") } returns owner
        coEvery { mediator.send(any<CompleteOidcBootstrapCommand>()) } throws BootstrapUnavailableException()

        complete().expectStatus().isBadRequest.expectBody()
            .jsonPath("$.code").isEqualTo("BOOTSTRAP_UNAVAILABLE")
    }

    private fun complete(additionalFields: Map<String, String> = emptyMap()) =
        client.post().uri("/api/bootstrap/complete")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                mapOf("invitationToken" to "single-use-token", "acceptedTermsVersion" to "terms-v1.0.0") +
                    additionalFields,
            )
            .exchange()
}
