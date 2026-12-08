package com.profiletailors.smp.identity.infrastructure.security

import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.identity.application.AdminOperatorJitProvisioningService
import com.profiletailors.smp.identity.application.EmailVerificationTokenData
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.ExternalIdentityResolutionService
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.application.VerifiedEmailSyncResult
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.identity.domain.ExternalIdentityLink
import com.profiletailors.smp.identity.domain.ExternalIdentityLinkStatus
import com.profiletailors.smp.identity.domain.PrincipalIdentityFacts
import com.profiletailors.smp.identity.infrastructure.OidcAuthenticatedPrincipalResolver
import com.profiletailors.smp.tenancy.application.DefaultWorkspaceEnsurer
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.core.OAuth2AuthenticationException
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser
import java.time.Instant
import kotlin.test.assertFailsWith

class OidcAuthenticatedPrincipalResolverTest {
    private val issuer = "https://keycloak.ahome.quest/realms/pt"

    @Test
    fun `resolves a validated linked eligible app identity into a session principal`() = runTest {
        val identityLookup = IdentityLookup()
        val resolver = resolver(identityLookup)

        val principal = resolver.resolve("pt-app", oidcUser())

        assertEquals("principal-1", principal?.context?.principalId)
        assertEquals(PrincipalType.USER, principal?.context?.principalType)
        assertEquals("oidc:user-1", principal?.context?.subject)
        assertEquals(issuer, principal?.context?.provider)
        assertEquals("OIDC_BFF", principal?.context?.authenticationMethod)
        assertEquals(1, identityLookup.findByPrincipalIdCalls)
        assertEquals(0, identityLookup.findByEmailCalls)
    }

    @Test
    fun `does not resolve a linked identity when local principal is disabled`() = runTest {
        val resolver = resolver(IdentityLookup(accountState = "DISABLED"))

        assertNull(resolver.resolve("pt-app", oidcUser()))
    }

    @Test
    fun `rejects admin identity without expected audience client and acr evidence`() {
        val resolver = resolver(IdentityLookup())

        assertThrows(OAuth2AuthenticationException::class.java) {
            resolver.validateAdminIdentity(oidcIdToken(audience = listOf("pt-app"), azp = "pt-app", acr = "1"))
        }
    }

    @Test
    fun `accepts admin identity only with expected issuer subject audience azp and acr`() {
        val resolver = resolver(IdentityLookup())

        resolver.validateAdminIdentity(
            oidcIdToken(
                audience = listOf("pt-admin"),
                azp = "pt-admin",
                acr = "2",
            ),
        )
    }

    @Test
    fun `throws onboarding exception for an unlinked verified email normalized to lowercase`() = runTest {
        val exception = assertFailsWith<UnlinkedOidcIdentityException> {
            resolver(IdentityLookup(), linked = false).resolveOrThrowUnlinked(
                "pt-app",
                oidcUser(email = "  Human@Example.Test  "),
            )
        }

        assertEquals("pt-app", exception.registrationId)
        assertEquals("human@example.test", exception.identity.email)
        assertEquals(true, exception.identity.emailVerified)
    }

    @Test
    fun `rejects unlinked identities without a verified nonblank email`() = runTest {
        listOf(
            oidcUser(emailVerified = false),
            oidcUser(email = "   "),
        ).forEach { oidcUser ->
            val exception = assertFailsWith<OAuth2AuthenticationException> {
                resolver(IdentityLookup(), linked = false).resolveOrThrowUnlinked("pt-app", oidcUser)
            }

            assertEquals("local_principal_not_eligible", exception.error.errorCode)
        }
    }

    @Test
    fun `resolves a linked principal through resolve or throw unlinked`() = runTest {
        val ensured = mutableListOf<Pair<String, String>>()
        val resolver = OidcAuthenticatedPrincipalResolver(
            externalIdentityResolutionService = ExternalIdentityResolutionService(LinkGateway(true), IdentityLookup()),
            expectedIssuer = issuer,
            defaultWorkspaceEnsurer = DefaultWorkspaceEnsurer { principalId, displayName ->
                ensured.add(principalId to displayName)
            },
        )
        val principal = resolver.resolveOrThrowUnlinked("pt-app", oidcUser())

        assertEquals("principal-1", principal.context.principalId)
        assertEquals("oidc:user-1", principal.context.subject)
        assertEquals(listOf("principal-1" to "Human"), ensured)
    }

    @Test
    fun `provisions an unlinked pt-admin operator JIT when Keycloak grants a platform role and acr 2`() = runTest {
        val linkGateway = LinkGateway(linked = false)
        val identityLookup = IdentityLookup()
        val jitService = AdminOperatorJitProvisioningService(
            externalIdentityLinkGateway = linkGateway,
            principalIdentityLookup = identityLookup,
            identityRegistrationGateway = NoOpRegistrationGateway(),
            transactionRunner = object : AtomicTransactionRunner {
                override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
            },
        )
        val resolver = OidcAuthenticatedPrincipalResolver(
            externalIdentityResolutionService = ExternalIdentityResolutionService(linkGateway, identityLookup),
            expectedIssuer = issuer,
            adminOperatorJitProvisioningService = jitService,
            defaultWorkspaceEnsurer = DefaultWorkspaceEnsurer { _, _ ->
                error("pt-admin login must not provision default workspaces")
            },
        )
        val adminToken = oidcIdToken(audience = listOf("pt-admin"), azp = "pt-admin", acr = "2")
        val accessClaims = mapOf("resource_access" to mapOf("pt-admin" to mapOf("roles" to listOf("PLATFORM_OWNER"))))

        val principal = resolver.resolveOrThrowUnlinked(
            "pt-admin",
            DefaultOidcUser(emptyList(), adminToken),
            accessClaims,
        )

        assertEquals("oidc:user-1", principal.context.subject)
        assertEquals(setOf("PLATFORM_OWNER"), principal.context.platformRoles)
        assertEquals(1, linkGateway.createdCount)
    }

    @Test
    fun `rejects an unlinked pt-admin user without a recognized platform role`() = runTest {
        val linkGateway = LinkGateway(linked = false)
        val identityLookup = IdentityLookup()
        val jitService = AdminOperatorJitProvisioningService(
            externalIdentityLinkGateway = linkGateway,
            principalIdentityLookup = identityLookup,
            identityRegistrationGateway = NoOpRegistrationGateway(),
            transactionRunner = object : AtomicTransactionRunner {
                override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
            },
        )
        val resolver = OidcAuthenticatedPrincipalResolver(
            externalIdentityResolutionService = ExternalIdentityResolutionService(linkGateway, identityLookup),
            expectedIssuer = issuer,
            adminOperatorJitProvisioningService = jitService,
            defaultWorkspaceEnsurer = DefaultWorkspaceEnsurer { _, _ ->
                error("pt-admin login must not provision default workspaces")
            },
        )
        val adminToken = oidcIdToken(audience = listOf("pt-admin"), azp = "pt-admin", acr = "2")

        val exception = assertFailsWith<OAuth2AuthenticationException> {
            resolver.resolveOrThrowUnlinked("pt-admin", DefaultOidcUser(emptyList(), adminToken))
        }

        assertEquals("local_principal_not_eligible", exception.error.errorCode)
        assertEquals(0, linkGateway.createdCount)
    }

    @Test
    fun `linked admin identity still requires verified email and a recognized access token role`() = runTest {
        val identityLookup = IdentityLookup()
        val resolver = resolver(identityLookup)
        val verified = DefaultOidcUser(
            emptyList(),
            oidcIdToken(audience = listOf("pt-admin"), azp = "pt-admin", acr = "2"),
        )
        val unverified = DefaultOidcUser(
            emptyList(),
            oidcIdToken(audience = listOf("pt-admin"), azp = "pt-admin", acr = "2", emailVerified = false),
        )
        val recognized = mapOf("resource_access" to mapOf("pt-admin" to mapOf("roles" to listOf("SUPPORT_AGENT"))))
        val unknown = mapOf("resource_access" to mapOf("pt-admin" to mapOf("roles" to listOf("UNKNOWN_ROLE"))))

        for ((user, claims) in listOf(verified to unknown, unverified to recognized)) {
            val directFailure = assertFailsWith<OAuth2AuthenticationException> {
                resolver.resolve("pt-admin", user, claims)
            }
            val callbackFailure = assertFailsWith<OAuth2AuthenticationException> {
                resolver.resolveOrThrowUnlinked("pt-admin", user, claims)
            }
            assertEquals("local_principal_not_eligible", directFailure.error.errorCode)
            assertEquals("local_principal_not_eligible", callbackFailure.error.errorCode)
        }
        assertEquals(0, identityLookup.findByPrincipalIdCalls)
        val principal = resolver.resolveOrThrowUnlinked("pt-admin", verified, recognized)
        assertEquals("principal-1", principal.context.principalId)
    }

    private fun resolver(identityLookup: IdentityLookup, linked: Boolean = true): OidcAuthenticatedPrincipalResolver =
        OidcAuthenticatedPrincipalResolver(
            ExternalIdentityResolutionService(LinkGateway(linked), identityLookup),
            issuer,
        )

    private fun oidcIdToken(
        audience: List<String> = listOf("pt-app"),
        azp: String? = "pt-app",
        acr: String? = null,
        email: String? = "human@example.test",
        emailVerified: Boolean = true,
    ): OidcIdToken {
        val claims = mutableMapOf<String, Any>(
            "iss" to issuer,
            "sub" to "oidc:user-1",
            "aud" to audience,
            "email_verified" to emailVerified,
        )
        if (email != null) claims["email"] = email
        if (azp != null) claims["azp"] = azp
        if (acr != null) claims["acr"] = acr
        val token = OidcIdToken(
            "validated-id-token",
            Instant.parse("2026-01-01T00:00:00Z"),
            Instant.parse("2026-01-01T01:00:00Z"),
            claims,
        )
        return token
    }

    private fun oidcUser(email: String? = "human@example.test", emailVerified: Boolean = true) =
        DefaultOidcUser(emptyList(), oidcIdToken(email = email, emailVerified = emailVerified))

    private class LinkGateway(private val linked: Boolean) : ExternalIdentityLinkGateway {
        var createdCount = 0

        override suspend fun findByIssuerAndSubject(issuer: String, subject: String) = if (linked) {
            listOf(ExternalIdentityLink(issuer, subject, "principal-1", ExternalIdentityLinkStatus.APPROVED))
        } else {
            emptyList()
        }

        override suspend fun create(issuer: String, subject: String, principalId: String) {
            createdCount += 1
        }

        override suspend fun synchronizeVerifiedEmail(principalId: String, email: String) =
            VerifiedEmailSyncResult.UNCHANGED
    }

    private class NoOpRegistrationGateway : IdentityRegistrationGateway {
        override suspend fun createUserIdentity(
            principalId: String,
            subject: String,
            email: String,
            username: String,
            provider: String?,
            displayIdentity: String,
            emailStatus: EmailStatus,
        ) = Unit

        override suspend fun createEmailVerificationToken(email: String, tokenHash: String, expiresAt: Instant) = Unit

        override suspend fun verifyEmailToken(tokenHash: String): EmailVerificationTokenData? = null

        override suspend fun markTokenUsed(tokenHash: String, now: Instant) = false

        override suspend fun updateEmailStatus(email: String, emailStatus: EmailStatus) = Unit

        override suspend fun invalidateEmailTokens(email: String) = Unit

        override suspend fun findActiveTokenByEmail(email: String): EmailVerificationTokenData? = null
    }

    private class IdentityLookup(private val accountState: String = "ACTIVE") : PrincipalIdentityLookup {
        var findByPrincipalIdCalls = 0
        var findByEmailCalls = 0

        override suspend fun findBySubject(principalType: PrincipalType, subject: String, provider: String?) = null

        override suspend fun findByEmail(email: String): PrincipalIdentityFacts? {
            findByEmailCalls += 1
            return null
        }

        override suspend fun findByPrincipalId(principalId: String): PrincipalIdentityFacts? {
            findByPrincipalIdCalls += 1
            return PrincipalIdentityFacts(
                principalId = principalId,
                principalType = PrincipalType.USER,
                subject = "local-subject",
                provider = "local-provider",
                displayIdentity = "Human",
                email = "human@example.test",
                username = "human",
                emailStatus = EmailStatus.VERIFIED,
                accountState = com.profiletailors.smp.identity.domain.UserAccountState.valueOf(accountState),
            )
        }
    }
}
