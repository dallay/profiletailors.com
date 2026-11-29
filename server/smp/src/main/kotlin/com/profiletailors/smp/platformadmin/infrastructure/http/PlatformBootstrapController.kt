package com.profiletailors.smp.platformadmin.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.identity.application.GetCurrentTermsVersionQuery
import com.profiletailors.smp.identity.application.PendingOnboardingSessionPort
import com.profiletailors.smp.platformadmin.application.CompleteBootstrapCommand
import com.profiletailors.smp.platformadmin.application.CompleteOidcBootstrapCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

data class BootstrapRequirementsResponse(val currentTermsVersion: String)

data class CompleteBootstrapRequest(
    @field:NotBlank val invitationToken: String,
    val password: String? = null,
    @field:NotBlank val acceptedTermsVersion: String,
)

@RestController
@RequestMapping("/api/bootstrap")
class PlatformBootstrapController(
    private val mediator: Mediator,
    private val pendingOnboardingSessionPort: PendingOnboardingSessionPort = PendingOnboardingSessionPort.NOOP,
) {
    @GetMapping("/requirements")
    @Operation(summary = "Read public bootstrap completion requirements")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "Current Terms version"),
        ],
    )
    suspend fun requirements(): BootstrapRequirementsResponse =
        BootstrapRequirementsResponse(mediator.send(GetCurrentTermsVersionQuery()).version)

    @PostMapping("/complete")
    @Operation(summary = "Claim a platform bootstrap invitation")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "202", description = "Bootstrap completed"),
            ApiResponse(responseCode = "400", description = "Bootstrap invitation unavailable"),
            ApiResponse(responseCode = "401", description = "Keycloak admin onboarding session required"),
        ],
    )
    suspend fun complete(
        @Valid @RequestBody request: CompleteBootstrapRequest,
        exchange: ServerWebExchange,
    ): ResponseEntity<Unit> {
        val sessionAttributes = exchange.session.awaitSingle().attributes
        val pendingIdentity = pendingOnboardingSessionPort.read(sessionAttributes, ADMIN_OIDC_CLIENT_ID)
        if (pendingIdentity != null) {
            val principal = mediator.send(
                CompleteOidcBootstrapCommand(
                    invitationToken = request.invitationToken,
                    acceptedTermsVersion = request.acceptedTermsVersion,
                    identity = pendingIdentity,
                ),
            )
            pendingOnboardingSessionPort.promote(sessionAttributes, principal)
            return ResponseEntity.status(HttpStatus.ACCEPTED).build()
        }

        val password = request.password?.takeIf { it.isNotBlank() }
            ?: return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        mediator.send(
            CompleteBootstrapCommand(
                invitationToken = request.invitationToken,
                password = password,
                acceptedTermsVersion = request.acceptedTermsVersion,
            ),
        )
        return ResponseEntity.status(HttpStatus.ACCEPTED).build()
    }

    private companion object {
        const val ADMIN_OIDC_CLIENT_ID = "pt-admin"
    }
}
