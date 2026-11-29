package com.profiletailors.smp.identity.infrastructure.http

import com.profiletailors.smp.identity.infrastructure.security.PendingOnboardingSessionManager
import com.profiletailors.smp.platform.infrastructure.http.WebFluxConfiguration
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

class BffOnboardingSessionControllerTest {
    private val controller = BffOnboardingSessionController(PendingOnboardingSessionManager())
    private val client = WebTestClient.bindToController(controller)
        .apiVersioning {
            it.useVersionResolver(WebFluxConfiguration.MediaTypeVersionResolver())
            WebFluxConfiguration().configureApiVersioning(it)
        }
        .build()

    @Test
    fun `onboarding session resolves with the version header or the default`() {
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
}
