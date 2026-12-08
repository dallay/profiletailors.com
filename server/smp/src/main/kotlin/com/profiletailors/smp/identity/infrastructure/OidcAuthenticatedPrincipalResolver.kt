package com.profiletailors.smp.identity.infrastructure

import com.profiletailors.common.domain.authentication.CredentialType
import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.identity.application.AdminOperatorJitProvisioningService
import com.profiletailors.smp.identity.application.AdminOperatorJitProvisioningService.Companion.RECOGNIZED_PLATFORM_ROLES
import com.profiletailors.smp.identity.application.ExternalIdentityResolutionService
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.ValidatedExternalIdentity
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.identity.domain.PrincipalIdentityFacts
import com.profiletailors.smp.identity.infrastructure.security.UnlinkedOidcIdentityException
import com.profiletailors.smp.tenancy.application.DefaultWorkspaceEnsurer
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.OidcUser

class OidcAuthenticatedPrincipalResolver(
    private val externalIdentityResolutionService: ExternalIdentityResolutionService,
    private val expectedIssuer: String,
    private val claimsExtractor: OidcAuthorizationClaimsExtractor = OidcAuthorizationClaimsExtractor(),
    private val adminOperatorJitProvisioningService: AdminOperatorJitProvisioningService? = null,
    private val defaultWorkspaceEnsurer: DefaultWorkspaceEnsurer? = null,
) {
    suspend fun resolve(
        registrationId: String,
        oidcUser: OidcUser,
        accessTokenClaims: Map<String, Any> = emptyMap(),
    ): AuthenticatedPrincipal? {
        val identity = validatedIdentity(registrationId, oidcUser.idToken)
        val platformRoles = claimsExtractor.extractPlatformRoles(registrationId, oidcUser, accessTokenClaims)
        requireAdminEligibility(registrationId, identity, platformRoles)
        val resolved = externalIdentityResolutionService.resolve(identity) ?: return null
        return toAuthenticatedPrincipal(
            facts = resolved.principal,
            identity = identity,
            platformRoles = platformRoles,
            organizationRoles = claimsExtractor.extractOrganizationRoles(registrationId, oidcUser, accessTokenClaims),
        )
    }

    suspend fun resolveOrThrowUnlinked(
        registrationId: String,
        oidcUser: OidcUser,
        accessTokenClaims: Map<String, Any> = emptyMap(),
    ): AuthenticatedPrincipal {
        val identity = validatedIdentity(registrationId, oidcUser.idToken)
        val platformRoles = claimsExtractor.extractPlatformRoles(registrationId, oidcUser, accessTokenClaims)
        requireAdminEligibility(registrationId, identity, platformRoles)
        val organizationRoles = claimsExtractor.extractOrganizationRoles(registrationId, oidcUser, accessTokenClaims)
        val facts = externalIdentityResolutionService.resolve(identity)?.principal
            ?: resolveUnlinkedPrincipal(registrationId, oidcUser, identity, platformRoles)
        if (registrationId != ADMIN_CLIENT_ID) {
            val displayName = facts.displayIdentity ?: facts.username ?: facts.email ?: identity.subject
            defaultWorkspaceEnsurer?.ensureForPrincipal(facts.principalId, displayName)
        }
        return toAuthenticatedPrincipal(facts, identity, platformRoles, organizationRoles)
    }

    private fun requireAdminEligibility(
        registrationId: String,
        identity: ValidatedExternalIdentity,
        platformRoles: Set<String>,
    ) {
        if (registrationId != ADMIN_CLIENT_ID) return
        val hasRecognizedRole = platformRoles.any { it in RECOGNIZED_PLATFORM_ROLES }
        if (!hasRecognizedRole || !identity.emailVerified || identity.email.isNullOrBlank()) {
            throw OAuth2AuthenticationException(OAuth2Error(LOCAL_PRINCIPAL_NOT_ELIGIBLE))
        }
    }

    private suspend fun resolveUnlinkedPrincipal(
        registrationId: String,
        oidcUser: OidcUser,
        identity: ValidatedExternalIdentity,
        platformRoles: Set<String>,
    ): PrincipalIdentityFacts {
        if (registrationId == ADMIN_CLIENT_ID) {
            return adminOperatorJitProvisioningService?.provisionIfEligible(identity, platformRoles)
                ?: externalIdentityResolutionService.resolve(identity)?.principal
                ?: throw OAuth2AuthenticationException(OAuth2Error(LOCAL_PRINCIPAL_NOT_ELIGIBLE))
        }
        val email = identity.email?.trim()?.lowercase()
        if (identity.emailVerified && !email.isNullOrBlank()) {
            throw UnlinkedOidcIdentityException(
                registrationId = registrationId,
                identity = PendingOnboardingIdentity(
                    registrationId = registrationId,
                    issuer = identity.issuer,
                    subject = identity.subject,
                    email = email,
                    emailVerified = true,
                ),
                oidcUser = oidcUser,
            )
        }
        throw OAuth2AuthenticationException(OAuth2Error(LOCAL_PRINCIPAL_NOT_ELIGIBLE))
    }

    private fun toAuthenticatedPrincipal(
        facts: PrincipalIdentityFacts,
        identity: ValidatedExternalIdentity,
        platformRoles: Set<String>,
        organizationRoles: Map<String, Set<String>>,
    ): AuthenticatedPrincipal = AuthenticatedPrincipal(
        context = PrincipalContext(
            principalId = facts.principalId,
            principalType = PrincipalType.USER,
            subject = identity.subject,
            provider = identity.issuer,
            displayIdentity = facts.displayIdentity ?: facts.username ?: facts.email ?: identity.subject,
            authenticationMethod = AUTHENTICATION_METHOD,
            platformRoles = platformRoles,
            organizationRoles = organizationRoles,
        ),
        credentialType = CredentialType.JWT,
        emailStatus = facts.emailStatus,
    )

    fun validateAdminIdentity(idToken: OidcIdToken) {
        if (!hasRequiredAdminClaims(idToken)) throw invalidOidcIdentity()
    }

    private fun hasRequiredAdminClaims(idToken: OidcIdToken): Boolean {
        val validIssuerAndSubject = idToken.issuer?.toString() == expectedIssuer &&
            !idToken.subject.isNullOrBlank()
        val validClientIdentity = ADMIN_CLIENT_ID in idToken.audience &&
            idToken.getClaimAsString(AUTHORIZED_PARTY) == ADMIN_CLIENT_ID
        return validIssuerAndSubject && validClientIdentity && idToken.getClaimAsString(ACR) == ADMIN_ACR
    }

    private fun validatedIdentity(registrationId: String, idToken: OidcIdToken): ValidatedExternalIdentity {
        if (registrationId == ADMIN_CLIENT_ID) validateAdminIdentity(idToken)
        if (idToken.issuer?.toString() != expectedIssuer || idToken.subject.isNullOrBlank()) {
            throw invalidOidcIdentity()
        }
        if (idToken.audience.none { it == registrationId }) throw invalidOidcIdentity()

        return ValidatedExternalIdentity(
            issuer = expectedIssuer,
            subject = idToken.subject,
            email = idToken.getClaimAsString(EMAIL),
            emailVerified = idToken.getClaim<Boolean>(EMAIL_VERIFIED) == true,
        )
    }

    private fun invalidOidcIdentity() = OAuth2AuthenticationException(
        OAuth2Error(INVALID_OIDC_IDENTITY),
    )

    private companion object {
        const val AUTHENTICATION_METHOD = "OIDC_BFF"
        const val ADMIN_CLIENT_ID = "pt-admin"
        const val ADMIN_ACR = "2"
        const val AUTHORIZED_PARTY = "azp"
        const val ACR = "acr"
        const val EMAIL = "email"
        const val EMAIL_VERIFIED = "email_verified"
        const val INVALID_OIDC_IDENTITY = "invalid_oidc_identity"
        const val LOCAL_PRINCIPAL_NOT_ELIGIBLE = "local_principal_not_eligible"
    }
}
