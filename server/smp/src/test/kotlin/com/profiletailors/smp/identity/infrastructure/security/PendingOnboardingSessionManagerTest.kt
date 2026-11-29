package com.profiletailors.smp.identity.infrastructure.security

import com.profiletailors.common.domain.authentication.CredentialType
import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.identity.domain.EmailStatus
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser
import org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository
import org.springframework.web.server.WebSession
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class PendingOnboardingSessionManagerTest {
    private val now = Instant.parse("2026-11-29T12:00:00Z")
    private val identity = PendingOnboardingIdentity(
        registrationId = "pt-app",
        issuer = "https://identity.example.test/realm/profile-tailors",
        subject = "oidc-subject",
        email = "member@example.test",
        emailVerified = true,
    )
    private val oidcUser = DefaultOidcUser(
        emptyList(),
        OidcIdToken(
            "id-token",
            now,
            now.plusSeconds(60),
            mapOf("sub" to identity.subject),
        ),
    )
    private val manager = PendingOnboardingSessionManager(
        clock = Clock.fixed(now, ZoneOffset.UTC),
        ttl = Duration.ofMinutes(10),
    )

    @Test
    fun `read returns null when no pending record exists`() = runTest {
        assertNull(manager.read(mutableMapOf(), "pt-app"))
    }

    @Test
    fun `read rejects a mismatched client and retains the pending record`() = runTest {
        val attributes = storedAttributes()
        val record = attributes[PendingOnboardingSessionManager.PENDING_ONBOARDING_ATTRIBUTE]

        assertNull(manager.read(attributes, "pt-admin"))
        assertEquals(record, attributes[PendingOnboardingSessionManager.PENDING_ONBOARDING_ATTRIBUTE])
    }

    @Test
    fun `read removes an expired pending record`() = runTest {
        val attributes = attributes(expiredAt = now)

        assertNull(manager.read(attributes, "pt-app"))
        assertFalse(attributes.containsKey(PendingOnboardingSessionManager.PENDING_ONBOARDING_ATTRIBUTE))
    }

    @Test
    fun `read returns a valid record for its registered client`() = runTest {
        assertEquals(identity, manager.read(storedAttributes(), "pt-app"))
    }

    @Test
    fun `read resolves a pending identity from the server web exchange session`() = runTest {
        val exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build())
        manager.store(exchange.session.awaitSingle(), identity, oidcUser)

        assertEquals(identity, manager.read(exchange))
    }

    @Test
    fun `promote writes the authenticated context only to the attributes returned by rotation`() = runTest {
        val originalAttributes = storedAttributes()
        val attributes = originalAttributes.toMutableMap()
        val principal = principal()

        assertTrue(manager.promote({ attributes }, identity, principal))
        val contextKey = WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME
        assertNull(originalAttributes[contextKey])
        assertFalse(attributes.containsKey(PendingOnboardingSessionManager.PENDING_ONBOARDING_ATTRIBUTE))

        val securityContext = attributes[contextKey] as? SecurityContextImpl
        assertNotNull(securityContext)
        val authentication = securityContext?.authentication as? OAuth2AuthenticationToken
        assertNotNull(authentication)
        assertEquals("pt-app", authentication?.authorizedClientRegistrationId)
        assertEquals(
            principal,
            (authentication?.principal as? ResolvedOidcUser)?.authenticatedPrincipal,
        )
        assertEquals(now, attributes[BffAbsoluteSessionExpiryWebFilter.AUTHENTICATED_AT_ATTRIBUTE])
    }

    @Test
    fun `promote returns false when no pending record exists`() = runTest {
        assertFalse(manager.promote({ mutableMapOf() }, identity, principal()))
    }

    @ParameterizedTest
    @ValueSource(strings = ["pt-app", "pt-admin"])
    fun `promote rotates the session for either onboarding client`(registrationId: String) = runTest {
        val exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/").build())
        val session = exchange.session.awaitSingle()
        val originalId = session.id
        val pendingIdentity = identity.copy(registrationId = registrationId)
        manager.store(session, pendingIdentity, oidcUser)

        val promoted = manager.promote(
            rotateSession = {
                session.changeSessionId().awaitSingleOrNull()
                session.attributes
            },
            expectedIdentity = pendingIdentity,
            principal = principal(),
        )

        assertTrue(promoted)
        assertNotEquals(originalId, session.id)
        assertNull(manager.read(exchange))
        val context = session.attributes[
            WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME,
        ] as? SecurityContextImpl
        val authentication = context?.authentication as? OAuth2AuthenticationToken
        assertEquals(registrationId, authentication?.authorizedClientRegistrationId)
    }

    private fun storedAttributes(): MutableMap<String, Any> {
        val attributes = mutableMapOf<String, Any>()
        val session = mockk<WebSession>()
        every { session.attributes } returns attributes
        manager.store(session, identity, oidcUser)
        return attributes
    }

    private fun attributes(expiredAt: Instant): MutableMap<String, Any> = mutableMapOf(
        PendingOnboardingSessionManager.PENDING_ONBOARDING_ATTRIBUTE to PendingOnboardingOidcRecord(
            identity = identity,
            oidcUser = oidcUser,
            expiresAt = expiredAt,
        ),
    )

    private fun principal() = AuthenticatedPrincipal(
        context = PrincipalContext(
            principalId = "principal-123",
            principalType = PrincipalType.USER,
            subject = identity.subject,
            provider = identity.issuer,
        ),
        credentialType = CredentialType.JWT,
        emailStatus = EmailStatus.VERIFIED,
    )
}
