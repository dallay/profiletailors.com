package com.profiletailors.smp.identity.infrastructure.security

import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PendingOnboardingSessionPort
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.security.core.context.SecurityContextImpl
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository
import org.springframework.web.server.ServerWebExchange
import org.springframework.web.server.WebSession
import java.time.Clock
import java.time.Duration
import java.time.Instant

data class PendingOnboardingOidcRecord(
    val identity: PendingOnboardingIdentity,
    val oidcUser: OidcUser,
    val expiresAt: Instant,
)

class UnlinkedOidcIdentityException(
    val registrationId: String,
    val identity: PendingOnboardingIdentity,
    val oidcUser: OidcUser,
) : OAuth2AuthenticationException(OAuth2Error(LOCAL_PRINCIPAL_NOT_ELIGIBLE)) {
    private companion object {
        const val LOCAL_PRINCIPAL_NOT_ELIGIBLE = "local_principal_not_eligible"
    }
}

class PendingOnboardingSessionManager(
    private val clock: Clock = Clock.systemUTC(),
    private val ttl: Duration = Duration.ofMinutes(PENDING_ONBOARDING_TTL_MINUTES),
) : PendingOnboardingSessionPort {
    fun store(session: WebSession, identity: PendingOnboardingIdentity, oidcUser: OidcUser) {
        val attributes = session.attributes
        synchronized(attributes) {
            attributes.remove(WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME)
            attributes.remove(BffAbsoluteSessionExpiryWebFilter.AUTHENTICATED_AT_ATTRIBUTE)
            attributes[PENDING_ONBOARDING_ATTRIBUTE] = PendingOnboardingOidcRecord(
                identity = identity,
                oidcUser = oidcUser,
                expiresAt = clock.instant().plus(ttl),
            )
        }
    }

    fun clear(session: WebSession) {
        val attributes = session.attributes
        synchronized(attributes) { attributes.remove(PENDING_ONBOARDING_ATTRIBUTE) }
    }

    suspend fun read(exchange: ServerWebExchange, expectedRegistrationId: String? = null): PendingOnboardingIdentity? {
        val session = exchange.session.awaitSingle()
        return read(session.attributes, expectedRegistrationId)
    }

    override suspend fun read(
        sessionAttributes: MutableMap<String, Any>,
        expectedRegistrationId: String?,
    ): PendingOnboardingIdentity? {
        synchronized(sessionAttributes) {
            val record = sessionAttributes[PENDING_ONBOARDING_ATTRIBUTE] as? PendingOnboardingOidcRecord ?: return null
            if (!clock.instant().isBefore(record.expiresAt)) {
                sessionAttributes.remove(PENDING_ONBOARDING_ATTRIBUTE)
                return null
            }
            return record.identity.takeIf {
                expectedRegistrationId == null || it.registrationId == expectedRegistrationId
            }
        }
    }

    override suspend fun promote(
        rotateSession: suspend () -> MutableMap<String, Any>,
        expectedIdentity: PendingOnboardingIdentity,
        principal: AuthenticatedPrincipal,
    ): Boolean {
        val sessionAttributes = rotateSession()
        synchronized(sessionAttributes) {
            val record = sessionAttributes[PENDING_ONBOARDING_ATTRIBUTE] as? PendingOnboardingOidcRecord ?: return false
            if (record.identity != expectedIdentity || !clock.instant().isBefore(record.expiresAt)) {
                return false
            }
            val authentication = OAuth2AuthenticationToken(
                ResolvedOidcUser(record.oidcUser, principal),
                record.oidcUser.authorities,
                record.identity.registrationId,
            )
            sessionAttributes.remove(PENDING_ONBOARDING_ATTRIBUTE)
            sessionAttributes[WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME] =
                SecurityContextImpl(authentication)
            sessionAttributes[BffAbsoluteSessionExpiryWebFilter.AUTHENTICATED_AT_ATTRIBUTE] = clock.instant()
            return true
        }
    }

    companion object {
        internal const val PENDING_ONBOARDING_ATTRIBUTE = "bff.oidc.pending-onboarding"
        private const val PENDING_ONBOARDING_TTL_MINUTES = 10L
    }
}
