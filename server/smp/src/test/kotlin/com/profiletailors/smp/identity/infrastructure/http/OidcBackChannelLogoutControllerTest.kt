package com.profiletailors.smp.identity.infrastructure.http

import com.profiletailors.smp.identity.infrastructure.security.BffOidcSessionRegistry
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder
import org.springframework.web.server.session.InMemoryWebSessionStore
import reactor.core.publisher.Mono
import java.time.Instant

class OidcBackChannelLogoutControllerTest {
    private val issuer = "https://keycloak.ahome.quest/realms/pt"

    @Test
    fun `invalidates registered BFF session when receiving a valid backchannel logout token`() = runTest {
        val store = InMemoryWebSessionStore()
        val session = store.createWebSession().block()!!
        session.save().block()
        val registry = BffOidcSessionRegistry(store)
        registry.register(session.id, issuer, "oidc:user-1", "sid-123")

        val decoder = ReactiveJwtDecoder {
            Mono.just(validLogoutJwt(audience = "pt-app", sid = "sid-123"))
        }
        val controller = OidcBackChannelLogoutController(registry, issuer, customDecoder = decoder)

        val response = controller.backChannelLogout("pt-app", formExchange("logout_token=signed-jwt"))

        assertEquals(HttpStatus.OK, response.statusCode)
        assertNull(store.retrieveSession(session.id).block())
    }

    @Test
    fun `rejects logout token containing nonce claim or unknown client`() = runTest {
        val store = InMemoryWebSessionStore()
        val registry = BffOidcSessionRegistry(store)
        val decoder = ReactiveJwtDecoder {
            Mono.just(validLogoutJwt(audience = "pt-app", sid = "sid-123", includeNonce = true))
        }
        val controller = OidcBackChannelLogoutController(registry, issuer, customDecoder = decoder)

        assertEquals(
            HttpStatus.BAD_REQUEST,
            controller.backChannelLogout("pt-app", formExchange("logout_token=with-nonce")).statusCode,
        )
        assertEquals(
            HttpStatus.BAD_REQUEST,
            controller.backChannelLogout("unknown-client", formExchange("logout_token=signed-jwt")).statusCode,
        )
    }

    private fun formExchange(body: String): MockServerWebExchange = MockServerWebExchange.from(
        MockServerHttpRequest.post("/logout/connect/back-channel/pt-app")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(body),
    )

    private fun validLogoutJwt(audience: String, sid: String, includeNonce: Boolean = false): Jwt {
        val now = Instant.parse("2026-12-02T17:00:00Z")
        val builder = Jwt.withTokenValue("signed-jwt")
            .header("alg", "RS256")
            .issuer(issuer)
            .subject("oidc:user-1")
            .audience(listOf(audience))
            .issuedAt(now)
            .expiresAt(now.plusSeconds(120))
            .claim("sid", sid)
            .claim("events", mapOf("http://schemas.openid.net/event/backchannel-logout" to emptyMap<String, Any>()))
        if (includeNonce) builder.claim("nonce", "forbidden-nonce")
        return builder.build()
    }
}
