package com.profiletailors.smp.identity.infrastructure.security

import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import io.mockk.mockk
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
import org.springframework.security.oauth2.client.registration.ClientRegistration
import org.springframework.security.oauth2.client.registration.InMemoryReactiveClientRegistrationRepository
import org.springframework.security.oauth2.core.AuthorizationGrantType
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.security.web.server.WebFilterChainProxy
import org.springframework.security.web.server.WebFilterExchange
import org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository
import org.springframework.web.server.WebFilterChain
import org.springframework.web.util.UriUtils
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets
import java.time.Instant

class BffLoginSuccessHandlerTest {
    @Test
    fun `returns to the sanitized path captured at client-specific oidc initiation`() {
        val initiationExchange = MockServerWebExchange.builder(
            MockServerHttpRequest.get("/oauth2/authorization/pt-admin")
                .queryParam("returnTo", "/users/42?tab=roles")
                .build(),
        ).build()
        val captureFilter = BffLoginReturnPathCaptureWebFilter()

        captureFilter.filter(initiationExchange, WebFilterChain { Mono.empty() }).block()
        val session = initiationExchange.session.block()
        assertEquals("/users/42?tab=roles", session?.attributes?.get("bff.oidc.return-path.pt-admin"))

        val callbackExchange = MockServerWebExchange.builder(
            MockServerHttpRequest.get("/login/oauth2/code/pt-admin?code=code&state=state&returnTo=%2Fattacker").build(),
        ).session(requireNotNull(session)).build()
        val authentication = OAuth2AuthenticationToken(
            DefaultOAuth2User(emptyList(), mapOf("sub" to "subject"), "sub"),
            emptyList(),
            "pt-admin",
        )

        BffLoginSuccessHandler(
            "https://app.profiletailors.com/",
            "https://admin.profiletailors.com/",
        ).onAuthenticationSuccess(
            WebFilterExchange(callbackExchange, WebFilterChain { Mono.empty() }),
            authentication,
        ).block()

        assertEquals(
            "https://admin.profiletailors.com/users/42?tab=roles",
            callbackExchange.response.headers.location.toString(),
        )
    }

    @Test
    fun `pt-app login redirects only to the app origin`() {
        assertRedirect(
            clientId = "pt-app",
            returnTo = null,
            expected = "https://app.profiletailors.com/",
        )
    }

    @Test
    fun `pt-admin login redirects only to the admin origin`() {
        assertRedirect(
            clientId = "pt-admin",
            returnTo = null,
            expected = "https://admin.profiletailors.com/",
        )
    }

    @Test
    fun `does not read a return path from the callback query`() {
        assertRedirect(
            clientId = "pt-app",
            returnTo = "/settings/profile",
            expected = "https://app.profiletailors.com/",
        )
    }

    @Test
    fun `rejects an external return destination`() {
        assertRedirect(
            clientId = "pt-app",
            returnTo = "https://evil.example/steal",
            expected = "https://app.profiletailors.com/",
        )
    }

    @Test
    fun `rejects a protocol relative return destination`() {
        assertRedirect(
            clientId = "pt-admin",
            returnTo = "//evil.example/steal",
            expected = "https://admin.profiletailors.com/",
        )
    }

    @Test
    fun `rejects an encoded protocol relative return destination`() {
        assertRedirect(
            clientId = "pt-admin",
            returnTo = "/%2f%2fevil.example/steal",
            expected = "https://admin.profiletailors.com/",
        )
    }

    @Test
    fun `rejects a backslash return path`() {
        assertRedirect(
            clientId = "pt-app",
            returnTo = "/\\evil.example/steal",
            expected = "https://app.profiletailors.com/",
        )
    }

    @Test
    fun `rejects an encoded backslash return path`() {
        assertRedirect(
            clientId = "pt-app",
            returnTo = "/%5c%5cevil.example/steal",
            expected = "https://app.profiletailors.com/",
        )
    }

    private fun assertRedirect(clientId: String, returnTo: String?, expected: String) {
        val callbackPath = "/login/oauth2/code/$clientId"
        val query = returnTo?.let { "?returnTo=${UriUtils.encodeQueryParam(it, StandardCharsets.UTF_8)}" }.orEmpty()
        val request = MockServerHttpRequest.get("$callbackPath$query").build()
        val exchange = MockServerWebExchange.from(request)
        val authentication = OAuth2AuthenticationToken(
            DefaultOAuth2User(emptyList(), mapOf("sub" to "subject"), "sub"),
            emptyList(),
            clientId,
        )

        BffLoginSuccessHandler(
            "https://app.profiletailors.com/",
            "https://admin.profiletailors.com/",
        ).onAuthenticationSuccess(
            WebFilterExchange(exchange, WebFilterChain { Mono.empty() }),
            authentication,
        ).block()

        assertEquals(expected, exchange.response.headers.location.toString())
    }

    @Test
    fun `pt-app failure redirects to app login with safe error code`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/login/oauth2/code/pt-app?code=code&state=state").build(),
        )

        BffLoginFailureHandler(
            "https://app.profiletailors.com/",
            "https://admin.profiletailors.com/",
        ).onAuthenticationFailure(
            WebFilterExchange(exchange, WebFilterChain { Mono.empty() }),
            OAuth2AuthenticationException(OAuth2Error("local_principal_not_eligible")),
        ).block()

        assertEquals(HttpStatus.SEE_OTHER, exchange.response.statusCode)
        assertEquals(
            "https://app.profiletailors.com/login?error=local_principal_not_eligible",
            exchange.response.headers.location.toString(),
        )
    }

    @Test
    fun `pt-admin failure redirects to admin login with safe error code`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/login/oauth2/code/pt-admin?code=code&state=state").build(),
        )

        BffLoginFailureHandler(
            "https://app.profiletailors.com/",
            "https://admin.profiletailors.com/",
        ).onAuthenticationFailure(
            WebFilterExchange(exchange, WebFilterChain { Mono.empty() }),
            OAuth2AuthenticationException(OAuth2Error("invalid_oidc_identity")),
        ).block()

        assertEquals(HttpStatus.SEE_OTHER, exchange.response.statusCode)
        assertEquals(
            "https://admin.profiletailors.com/login?error=invalid_oidc_identity",
            exchange.response.headers.location.toString(),
        )
    }

    @Test
    fun `unknown authentication failure collapses to generic authentication_failed code`() {
        val exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/login/oauth2/code/pt-app?code=code&state=state").build(),
        )

        BffLoginFailureHandler(
            "https://app.profiletailors.com/",
            "https://admin.profiletailors.com/",
        ).onAuthenticationFailure(
            WebFilterExchange(exchange, WebFilterChain { Mono.empty() }),
            BadCredentialsException("internal secret mismatch"),
        ).block()

        assertEquals(HttpStatus.SEE_OTHER, exchange.response.statusCode)
        assertEquals(
            "https://app.profiletailors.com/login?error=authentication_failed",
            exchange.response.headers.location.toString(),
        )
    }

    @Test
    fun `unlinked pt-admin identity with bootstrap return path stores pending onboarding session`() {
        val manager = PendingOnboardingSessionManager()
        val initiationExchange = MockServerWebExchange.builder(
            MockServerHttpRequest.get("https://api.example.test/oauth2/authorization/pt-admin")
                .queryParam("returnTo", "/bootstrap")
                .build(),
        ).build()
        startAdminAuthorization(initiationExchange)
        val session = requireNotNull(initiationExchange.session.block())

        val contextKey = WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME
        session.attributes[contextKey] = SecurityContextImpl()

        val callbackExchange = MockServerWebExchange.builder(
            MockServerHttpRequest.get("/login/oauth2/code/pt-admin?code=code&state=state").build(),
        ).session(session).build()
        val idToken = OidcIdToken(
            "token-value",
            Instant.now(),
            Instant.now().plusSeconds(300),
            mapOf("sub" to "kc-owner", "email" to "owner@profiletailors.com", "email_verified" to true),
        )
        val exception = UnlinkedOidcIdentityException(
            registrationId = "pt-admin",
            identity = PendingOnboardingIdentity(
                registrationId = "pt-admin",
                issuer = "https://keycloak.ahome.quest/realms/pt",
                subject = "kc-owner",
                email = "owner@profiletailors.com",
                emailVerified = true,
            ),
            oidcUser = DefaultOidcUser(emptyList(), idToken),
        )

        BffLoginFailureHandler(
            "https://app.profiletailors.com/",
            "https://admin.profiletailors.com/",
            manager,
        ).onAuthenticationFailure(
            WebFilterExchange(callbackExchange, WebFilterChain { Mono.empty() }),
            exception,
        ).block()

        assertEquals(HttpStatus.SEE_OTHER, callbackExchange.response.statusCode)
        assertEquals(
            "https://admin.profiletailors.com/bootstrap",
            callbackExchange.response.headers.location.toString(),
        )
        assertNull(session.attributes[contextKey])
        val stored = runBlocking { manager.read(callbackExchange, "pt-admin") }
        assertNotNull(stored)
        assertEquals("owner@profiletailors.com", stored?.email)
        assertNull(runBlocking { manager.read(callbackExchange, "pt-app") })
    }

    private fun startAdminAuthorization(exchange: MockServerWebExchange) {
        val registration = ClientRegistration.withRegistrationId("pt-admin")
            .clientId("pt-admin")
            .clientSecret("test-secret")
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
            .scope("openid")
            .authorizationUri("https://idp.example.test/authorize")
            .tokenUri("https://idp.example.test/token")
            .build()
        val http = ServerHttpSecurity.http().oauth2Login {
            it.clientRegistrationRepository(InMemoryReactiveClientRegistrationRepository(registration))
        }
        val chains = IdentitySecurityChains(
            jwtPrincipalAuthenticationConverter = mockk(),
            apiKeyPrincipalAuthenticationConverter = mockk(),
            filters = IdentitySecurityConfiguration.IdentityWebFilters(mockk(), mockk(), mockk()),
            authenticationEntryPoint = mockk(),
            bffLoginHandlers = BffLoginHandlers(mockk(), mockk()),
            adminMfaFilter = mockk(),
        )

        WebFilterChainProxy(chains.targetHumanChain(http)).filter(exchange, WebFilterChain { Mono.empty() }).block()

        assertEquals(HttpStatus.FOUND, exchange.response.statusCode)
        assertEquals("idp.example.test", exchange.response.headers.location?.host)
    }

    @Test
    fun `promotion does not consume a replacement session for a different client`() = runBlocking {
        val manager = PendingOnboardingSessionManager()
        val exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build())
        val session = requireNotNull(exchange.session.block())
        val identity = PendingOnboardingIdentity(
            registrationId = "pt-admin",
            issuer = "https://issuer.test",
            subject = "subject",
            email = "owner@example.test",
            emailVerified = true,
        )
        val replacement = identity.copy(registrationId = "pt-app")
        val now = Instant.now()
        val token = OidcIdToken("test-token", now, now.plusSeconds(300), mapOf("sub" to identity.subject))
        val oidcUser = DefaultOidcUser(emptyList(), token)
        val principal = mockk<AuthenticatedPrincipal>()

        manager.store(session, identity, oidcUser)
        manager.store(session, replacement, oidcUser)

        val rotateSession: suspend () -> MutableMap<String, Any> = {
            session.changeSessionId().awaitSingleOrNull()
            session.attributes
        }
        assertFalse(manager.promote(rotateSession, identity, principal))
        assertEquals(replacement, manager.read(session.attributes))
        val contextKey = WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME
        assertNull(session.attributes[contextKey])

        assertTrue(manager.promote(rotateSession, replacement, principal))
        assertNull(manager.read(session.attributes))
        assertNotNull(session.attributes[contextKey])
    }
}
