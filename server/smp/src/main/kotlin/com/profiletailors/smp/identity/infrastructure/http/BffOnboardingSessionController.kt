package com.profiletailors.smp.identity.infrastructure.http

import com.profiletailors.smp.identity.application.PendingOnboardingSessionPort
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

data class PendingOnboardingSessionResponse(
    val active: Boolean,
    val registrationId: String? = null,
    val email: String? = null,
)

@RestController
@RequestMapping("/api/auth")
class BffOnboardingSessionController(private val pendingOnboardingSessionPort: PendingOnboardingSessionPort) {
    @GetMapping("/onboarding-session", version = "1")
    suspend fun current(
        @RequestParam(required = false) client: String?,
        exchange: ServerWebExchange,
    ): PendingOnboardingSessionResponse {
        val expectedClient = client?.trim()?.takeIf { it.isNotEmpty() }
        val session = exchange.session.awaitSingle()
        val identity = pendingOnboardingSessionPort.read(session.attributes, expectedClient)
            ?: return PendingOnboardingSessionResponse(active = false)
        return PendingOnboardingSessionResponse(
            active = true,
            registrationId = identity.registrationId,
            email = identity.email,
        )
    }
}
