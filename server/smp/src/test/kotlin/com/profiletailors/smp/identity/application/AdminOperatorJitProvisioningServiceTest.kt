package com.profiletailors.smp.identity.application

import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.identity.domain.ExternalIdentityLink
import com.profiletailors.smp.identity.domain.ExternalIdentityLinkStatus
import com.profiletailors.smp.identity.domain.PrincipalIdentityFacts
import com.profiletailors.smp.tenancy.application.WorkspaceProvisioningService
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant

class AdminOperatorJitProvisioningServiceTest {
    private val issuer = "https://auth.profiletailors.com/realms/profiletailors"
    private val identity = ValidatedExternalIdentity(
        issuer = issuer,
        subject = "kc-owner-1",
        email = "Owner@ProfileTailors.com",
        emailVerified = true,
    )

    @Test
    fun `provisions local principal and external link for verified operator with recognized platform role`() = runTest {
        val links = FakeLinkGateway()
        val lookup = FakePrincipalLookup()
        val registration = FakeRegistrationGateway()
        val provisionedWorkspaces = mutableListOf<Pair<String, String>>()
        val workspaceProvisioning = WorkspaceProvisioningService { principalId, displayName ->
            provisionedWorkspaces.add(principalId to displayName)
            WorkspaceProvisioningService.ProvisionedWorkspace(
                workspaceId = "ws-default",
                name = "$displayName's Workspace",
                membershipStatus = WorkspaceMembershipStatus.ACTIVE,
            )
        }
        val service = AdminOperatorJitProvisioningService(
            links,
            lookup,
            registration,
            DirectTxRunner,
            workspaceProvisioning,
        )

        val provisioned = service.provisionIfEligible(identity, setOf("PLATFORM_OWNER"))

        assertNotNull(provisioned)
        assertEquals("owner@profiletailors.com", provisioned?.email)
        assertEquals(EmailStatus.VERIFIED, provisioned?.emailStatus)
        assertEquals(1, registration.createdPrincipalIds.size)
        assertEquals(1, links.createdLinks.size)
        assertEquals(provisioned?.principalId, links.createdLinks.single().principalId)
        assertEquals(listOf(provisioned?.principalId to provisioned?.username), provisionedWorkspaces)
    }

    @Test
    fun `rejects provisioning when no recognized platform role is present`() = runTest {
        val links = FakeLinkGateway()
        val registration = FakeRegistrationGateway()
        val service = AdminOperatorJitProvisioningService(links, FakePrincipalLookup(), registration, DirectTxRunner)

        assertNull(service.provisionIfEligible(identity, emptySet()))
        assertNull(service.provisionIfEligible(identity, setOf("UNKNOWN_ROLE")))
        assertEquals(0, registration.createdPrincipalIds.size)
        assertEquals(0, links.createdLinks.size)
    }

    @Test
    fun `rejects provisioning when email is unverified or blank`() = runTest {
        val registration = FakeRegistrationGateway()
        val service = AdminOperatorJitProvisioningService(
            FakeLinkGateway(),
            FakePrincipalLookup(),
            registration,
            DirectTxRunner,
        )

        assertNull(service.provisionIfEligible(identity.copy(emailVerified = false), setOf("PLATFORM_OWNER")))
        assertNull(service.provisionIfEligible(identity.copy(email = "   "), setOf("PLATFORM_OWNER")))
        assertEquals(0, registration.createdPrincipalIds.size)
    }

    @Test
    fun `fails closed when external link already exists for subject`() = runTest {
        val links = FakeLinkGateway(
            existing = listOf(
                ExternalIdentityLink(issuer, "kc-owner-1", "existing-id", ExternalIdentityLinkStatus.APPROVED),
            ),
        )
        val registration = FakeRegistrationGateway()
        val service = AdminOperatorJitProvisioningService(links, FakePrincipalLookup(), registration, DirectTxRunner)

        assertNull(service.provisionIfEligible(identity, setOf("PLATFORM_OWNER")))
        assertEquals(0, registration.createdPrincipalIds.size)
    }

    @Test
    fun `fails closed when an unlinked local account already owns the normalized email`() = runTest {
        val lookup = FakePrincipalLookup(
            existingByEmail = PrincipalIdentityFacts(
                principalId = "existing-principal",
                principalType = PrincipalType.USER,
                subject = "other-subject",
                provider = null,
                displayIdentity = "owner",
                email = "owner@profiletailors.com",
                username = "owner",
                emailStatus = EmailStatus.VERIFIED,
            ),
        )
        val registration = FakeRegistrationGateway()
        val service = AdminOperatorJitProvisioningService(FakeLinkGateway(), lookup, registration, DirectTxRunner)

        assertNull(service.provisionIfEligible(identity, setOf("PLATFORM_OWNER")))
        assertEquals(0, registration.createdPrincipalIds.size)
    }

    @Test
    fun `returns null cleanly on concurrent external identity link conflict`() = runTest {
        val links = FakeLinkGateway(throwConflictOnCreate = true)
        val service = AdminOperatorJitProvisioningService(
            links,
            FakePrincipalLookup(),
            FakeRegistrationGateway(),
            DirectTxRunner,
        )

        assertNull(service.provisionIfEligible(identity, setOf("PLATFORM_OPERATOR")))
    }

    @Test
    fun `returns null on a concurrent principal subject conflict without creating a link`() = runTest {
        val links = FakeLinkGateway()
        val registration = FakeRegistrationGateway(throwSubjectConflict = true)
        val service = AdminOperatorJitProvisioningService(links, FakePrincipalLookup(), registration, DirectTxRunner)

        assertNull(service.provisionIfEligible(identity, setOf("PLATFORM_OPERATOR")))
        assertEquals(emptyList<ExternalIdentityLink>(), links.createdLinks)
    }

    private object DirectTxRunner : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }

    private class FakeLinkGateway(
        private val existing: List<ExternalIdentityLink> = emptyList(),
        private val throwConflictOnCreate: Boolean = false,
    ) : ExternalIdentityLinkGateway {
        val createdLinks = mutableListOf<ExternalIdentityLink>()

        override suspend fun findByIssuerAndSubject(issuer: String, subject: String): List<ExternalIdentityLink> =
            existing + createdLinks.filter { it.issuer == issuer && it.subject == subject }

        override suspend fun create(issuer: String, subject: String, principalId: String) {
            if (throwConflictOnCreate) throw ExternalIdentityLinkConflictException()
            createdLinks += ExternalIdentityLink(issuer, subject, principalId, ExternalIdentityLinkStatus.APPROVED)
        }

        override suspend fun synchronizeVerifiedEmail(principalId: String, email: String) =
            VerifiedEmailSyncResult.UNCHANGED
    }

    private class FakePrincipalLookup(private val existingByEmail: PrincipalIdentityFacts? = null) :
        PrincipalIdentityLookup {
        override suspend fun findBySubject(principalType: PrincipalType, subject: String, provider: String?) = null

        override suspend fun findByEmail(email: String): PrincipalIdentityFacts? = existingByEmail

        override suspend fun findByPrincipalId(principalId: String): PrincipalIdentityFacts? = null
    }

    private class FakeRegistrationGateway(private val throwSubjectConflict: Boolean = false) :
        IdentityRegistrationGateway {
        val createdPrincipalIds = mutableListOf<String>()

        override suspend fun createUserIdentity(
            principalId: String,
            subject: String,
            email: String,
            username: String,
            provider: String?,
            displayIdentity: String,
            emailStatus: EmailStatus,
        ) {
            if (throwSubjectConflict) throw PrincipalSubjectConflictException()
            createdPrincipalIds += principalId
        }

        override suspend fun createEmailVerificationToken(email: String, tokenHash: String, expiresAt: Instant) = Unit

        override suspend fun verifyEmailToken(tokenHash: String): EmailVerificationTokenData? = null

        override suspend fun markTokenUsed(tokenHash: String, now: Instant) = false

        override suspend fun updateEmailStatus(email: String, emailStatus: EmailStatus) = Unit

        override suspend fun invalidateEmailTokens(email: String) = Unit

        override suspend fun findActiveTokenByEmail(email: String): EmailVerificationTokenData? = null
    }
}
