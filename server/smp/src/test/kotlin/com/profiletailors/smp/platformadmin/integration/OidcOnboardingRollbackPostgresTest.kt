package com.profiletailors.smp.platformadmin.integration

import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.infrastructure.R2dbcExternalIdentityLinkGateway
import com.profiletailors.smp.identity.infrastructure.R2dbcIdentityRegistrationGateway
import com.profiletailors.smp.identity.infrastructure.R2dbcPrincipalIdentityLookup
import com.profiletailors.smp.integration.support.PostgresDatabaseTestBase
import com.profiletailors.smp.integration.support.PostgresTestContainerSupport
import com.profiletailors.smp.media.infrastructure.persistence.R2dbcAtomicTransactionRunner
import com.profiletailors.smp.platformadmin.application.AcceptOidcInvitationCommand
import com.profiletailors.smp.platformadmin.application.AcceptOidcInvitationHandler
import com.profiletailors.smp.platformadmin.application.InvitationActivationCoordinator
import com.profiletailors.smp.platformadmin.application.contracts.InvitationRepository
import com.profiletailors.smp.platformadmin.domain.InvitationAcceptanceFailureCode
import com.profiletailors.smp.platformadmin.domain.InvitationNotAcceptableException
import com.profiletailors.smp.platformadmin.infrastructure.BCryptTokenHasher
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Clock
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Tag("postgres")
@Testcontainers(disabledWithoutDocker = true)
class OidcOnboardingRollbackPostgresTest : PostgresDatabaseTestBase() {
    override val postgres = postgresContainer

    @Test
    fun `failed invitation activation rolls back the principal and external link`() = runTest {
        val lookup = R2dbcPrincipalIdentityLookup(databaseClient)
        val links = R2dbcExternalIdentityLinkGateway(databaseClient)
        val invitations = mockk<InvitationRepository>()
        val identity = PendingOnboardingIdentity(
            "pt-app",
            "https://keycloak.example.test/realms/pt",
            "rollback-subject",
            "invitee@example.test",
            true,
        )
        coEvery { invitations.findByCandidateKeyForUpdate(any()) } coAnswers {
            val principal = assertNotNull(lookup.findByEmail(identity.email))
            assertEquals(
                principal.principalId,
                links.findByIssuerAndSubject(identity.issuer, identity.subject).single().principalId,
            )
            null
        }
        val handler = AcceptOidcInvitationHandler(
            coordinator = InvitationActivationCoordinator(
                invitationRepository = invitations,
                tokenHasher = BCryptTokenHasher(),
                principalIdentityLookup = lookup,
                workspaceProvisioningService = mockk(),
                waitlistEntryAdmin = mockk(),
                membershipProvisioner = mockk(),
                clock = Clock.systemUTC(),
            ),
            identityRegistrationGateway = R2dbcIdentityRegistrationGateway(databaseClient),
            externalIdentityLinkGateway = links,
            principalIdentityLookup = lookup,
            transactionRunner = R2dbcAtomicTransactionRunner(transactionalOperator),
        )

        val error = assertFailsWith<InvitationNotAcceptableException> {
            handler.handle(AcceptOidcInvitationCommand("unissued-invitation", identity))
        }

        assertEquals(InvitationAcceptanceFailureCode.INVALID, error.failureCode)
        assertNull(lookup.findBySubject(PrincipalType.USER, identity.subject, identity.issuer))
        assertNull(lookup.findByEmail(identity.email))
        assertTrue(links.findByIssuerAndSubject(identity.issuer, identity.subject).isEmpty())
    }

    companion object {
        @Container
        @JvmStatic
        val postgresContainer = PostgresTestContainerSupport.newContainer("oidc_onboarding_rollback_test")
    }
}
