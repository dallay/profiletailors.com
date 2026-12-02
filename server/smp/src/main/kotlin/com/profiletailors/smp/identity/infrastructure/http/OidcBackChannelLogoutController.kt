package com.profiletailors.smp.identity.infrastructure.http

import com.profiletailors.smp.identity.infrastructure.security.BffOidcSessionRegistry
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

@RestController
@RequestMapping("/logout/connect/back-channel")
class OidcBackChannelLogoutController(
    private val sessionRegistry: BffOidcSessionRegistry,
    @Value("\${spring.security.oauth2.client.provider.keycloak.issuer-uri}")
    private val expectedIssuer: String,
    jwtDecoderProvider: ObjectProvider<ReactiveJwtDecoder>? = null,
    private val customDecoder: ReactiveJwtDecoder? = null,
) {
    private val lazyDecoder: ReactiveJwtDecoder by lazy {
        customDecoder
            ?: jwtDecoderProvider?.ifAvailable
            ?: NimbusReactiveJwtDecoder.withIssuerLocation(expectedIssuer).build()
    }

    @PostMapping("/{registrationId}", consumes = [MediaType.APPLICATION_FORM_URLENCODED_VALUE])
    suspend fun backChannelLogout(
        @PathVariable registrationId: String,
        exchange: ServerWebExchange,
    ): ResponseEntity<Void> {
        val jwt = decodeValidLogoutToken(registrationId, exchange)
            ?: return ResponseEntity.badRequest().build()

        sessionRegistry.invalidateByLogoutToken(
            issuer = expectedIssuer,
            subject = jwt.subject,
            sid = jwt.getClaimAsString(SID_CLAIM),
        ).awaitSingle()
        return ResponseEntity.ok().build()
    }

    private suspend fun decodeValidLogoutToken(registrationId: String, exchange: ServerWebExchange): Jwt? {
        if (registrationId !in ALLOWED_CLIENTS) return null
        val logoutToken = exchange.formData.awaitSingle().getFirst(LOGOUT_TOKEN_PARAM)?.trim()
        if (logoutToken.isNullOrBlank()) return null
        val jwt = try {
            lazyDecoder.decode(logoutToken).awaitSingle()
        } catch (_: JwtException) {
            return null
        }
        return jwt.takeIf { isValidLogoutToken(it, registrationId) }
    }

    private fun isValidLogoutToken(jwt: Jwt, registrationId: String): Boolean {
        val validIssuer = jwt.issuer?.toString() == expectedIssuer
        val validAudience = registrationId in jwt.audience
        val hasBackChannelEvent = (jwt.claims[EVENTS_CLAIM] as? Map<*, *>)?.containsKey(BACKCHANNEL_EVENT) == true
        val noNonce = !jwt.claims.containsKey(NONCE_CLAIM)
        val hasTarget = !jwt.subject.isNullOrBlank() || !jwt.getClaimAsString(SID_CLAIM).isNullOrBlank()
        return validIssuer && validAudience && hasBackChannelEvent && noNonce && hasTarget
    }

    private companion object {
        val ALLOWED_CLIENTS = setOf("pt-app", "pt-admin")
        const val LOGOUT_TOKEN_PARAM = "logout_token"
        const val EVENTS_CLAIM = "events"
        const val BACKCHANNEL_EVENT = "http://schemas.openid.net/event/backchannel-logout"
        const val NONCE_CLAIM = "nonce"
        const val SID_CLAIM = "sid"
    }
}
