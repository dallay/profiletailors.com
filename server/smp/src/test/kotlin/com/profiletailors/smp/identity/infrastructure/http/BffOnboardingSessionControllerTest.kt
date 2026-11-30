package com.profiletailors.smp.identity.infrastructure.http

import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PendingOnboardingSessionPort
import com.profiletailors.smp.platform.infrastructure.http.WebFluxConfiguration
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.net.URI

class BffOnboardingSessionControllerTest {
    private val pendingOnboardingSessionPort = mockk<PendingOnboardingSessionPort>()
    private val client = WebTestClient
        .bindToController(BffOnboardingSessionController(pendingOnboardingSessionPort))
        .apiVersioning {
            it.useVersionResolver(WebFluxConfiguration.MediaTypeVersionResolver())
            WebFluxConfiguration().configureApiVersioning(it)
        }
        .build()
    private val identity = PendingOnboardingIdentity(
        registrationId = "pt-app",
        issuer = "https://identity.example.test/realm/profile-tailors",
        subject = "oidc-subject",
        email = "member@example.test",
        emailVerified = true,
    )

    @Test
    fun `onboarding session resolves with the version header or the default`() = runTest {
        coEvery { pendingOnboardingSessionPort.read(any(), null) } returns null
        coEvery { pendingOnboardingSessionPort.read(any(), "pt-admin") } returns null

        client.get().uri("/api/auth/onboarding-session")
            .exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.active").isEqualTo(false)

        client.get().uri("/api/auth/onboarding-session?client=pt-admin")
            .accept(MediaType.parseMediaType("application/vnd.api.v1+json"))
            .exchange()
            .expectStatus().isOk
            .expectBody().jsonPath("$.active").isEqualTo(false)
    }

    @Test
    fun `returns active session for a trimmed matching client`() = runTest {
        coEvery { pendingOnboardingSessionPort.read(any(), "pt-app") } returns identity

        client.get()
            .uri(URI.create("/api/auth/onboarding-session?client=%20pt-app%20"))
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.active").isEqualTo(true)
            .jsonPath("$.registrationId").isEqualTo("pt-app")
            .jsonPath("$.email").isEqualTo("member@example.test")

        coVerify(exactly = 1) { pendingOnboardingSessionPort.read(any(), "pt-app") }
    }

    @Test
    fun `normalizes a blank client to no client filter`() = runTest {
        coEvery { pendingOnboardingSessionPort.read(any(), null) } returns identity

        client.get()
            .uri(URI.create("/api/auth/onboarding-session?client=%20%20"))
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.active").isEqualTo(true)

        coVerify(exactly = 1) { pendingOnboardingSessionPort.read(any(), null) }
    }

    @Test
    fun `returns inactive when no pending onboarding session exists`() = runTest {
        coEvery { pendingOnboardingSessionPort.read(any(), null) } returns null

        client.get()
            .uri("/api/auth/onboarding-session")
            .exchange()
            .expectStatus().isOk
            .expectBody()
            .jsonPath("$.active").isEqualTo(false)

        coVerify(exactly = 1) { pendingOnboardingSessionPort.read(any(), null) }
    }
}
