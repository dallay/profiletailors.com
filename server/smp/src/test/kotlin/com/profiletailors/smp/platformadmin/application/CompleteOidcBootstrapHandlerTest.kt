package com.profiletailors.smp.platformadmin.application

import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.governance.application.RecordBootstrapTermsConsentCommand
import com.profiletailors.smp.governance.application.RecordBootstrapTermsConsentHandler
import com.profiletailors.smp.identity.application.CurrentTermsVersionProvider
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.platformadmin.application.contracts.AdministrativeAuditPublisher
import com.profiletailors.smp.platformadmin.application.contracts.PlatformRoleAssignmentRepository
import com.profiletailors.smp.platformadmin.domain.AdminAuditAction
import com.profiletailors.smp.platformadmin.domain.BootstrapInvitation
import com.profiletailors.smp.platformadmin.domain.BootstrapInvitationRepository
import com.profiletailors.smp.platformadmin.domain.BootstrapInvitationStatus
import com.profiletailors.smp.platformadmin.domain.BootstrapTokenDigest
import com.profiletailors.smp.platformadmin.domain.BootstrapUnavailableException
import com.profiletailors.smp.platformadmin.domain.PlatformRole
import com.profiletailors.smp.platformadmin.domain.StaleBootstrapTermsException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertFailsWith

class CompleteOidcBootstrapHandlerTest {
    private val now = Instant.parse("2026-11-29T12:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val invitationRepository: BootstrapInvitationRepository = mockk(relaxed = true)
    private val roleAssignmentRepository: PlatformRoleAssignmentRepository = mockk(relaxed = true)
    private val identityRegistrationGateway: IdentityRegistrationGateway = mockk(relaxed = true)
    private val externalIdentityLinkGateway: ExternalIdentityLinkGateway = mockk(relaxed = true)
    private val principalIdentityLookup: PrincipalIdentityLookup = mockk()
    private val recordBootstrapTermsConsentHandler: RecordBootstrapTermsConsentHandler = mockk(relaxed = true)
    private val currentTermsVersionProvider: CurrentTermsVersionProvider = CurrentTermsVersionProvider { "terms-v1" }
    private val auditPublisher: AdministrativeAuditPublisher = mockk(relaxed = true)
    private val transactionRunner = object : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }

    private val handler = CompleteOidcBootstrapHandler(
        invitationRepository = invitationRepository,
        roleAssignmentRepository = roleAssignmentRepository,
        identityRegistrationGateway = identityRegistrationGateway,
        externalIdentityLinkGateway = externalIdentityLinkGateway,
        principalIdentityLookup = principalIdentityLookup,
        recordBootstrapTermsConsentHandler = recordBootstrapTermsConsentHandler,
        currentTermsVersionProvider = currentTermsVersionProvider,
        auditPublisher = auditPublisher,
        transactionRunner = transactionRunner,
        clock = clock,
    )

    private val ownerIdentity = PendingOnboardingIdentity(
        registrationId = "pt-admin",
        issuer = "https://keycloak.ahome.quest/realms/pt",
        subject = "kc-owner-sub",
        email = "owner@profiletailors.com",
        emailVerified = true,
    )

    @Test
    fun `creates verified local principal, approves external link, and grants platform owner role`() = runTest {
        val rawToken = "bootstrap-secret-token"
        val tokenHash = BootstrapTokenDigest.hash(rawToken)
        coEvery { invitationRepository.hasActiveOwner() } returns false
        coEvery { invitationRepository.findByTokenHash(tokenHash) } returns pendingInvitation(tokenHash)
        coEvery { principalIdentityLookup.findByEmail("owner@profiletailors.com") } returns null
        coEvery { invitationRepository.claim(tokenHash, any(), now) } returns true
        coEvery { invitationRepository.complete(any(), now) } returns true

        val principal = handler.handle(
            CompleteOidcBootstrapCommand(
                invitationToken = rawToken,
                acceptedTermsVersion = "terms-v1",
                identity = ownerIdentity,
            ),
        )

        assertEquals("kc-owner-sub", principal.context.subject)
        assertEquals(EmailStatus.VERIFIED, principal.emailStatus)
        coVerify(exactly = 1) {
            externalIdentityLinkGateway.create(
                "https://keycloak.ahome.quest/realms/pt",
                "kc-owner-sub",
                principal.context.principalId,
            )
        }
        coVerify(exactly = 1) {
            recordBootstrapTermsConsentHandler.handle(
                match<RecordBootstrapTermsConsentCommand> { it.termsVersion == "terms-v1" },
            )
        }
        coVerify(exactly = 1) {
            roleAssignmentRepository.save(match { it.role == PlatformRole.PLATFORM_OWNER })
        }
        coVerify(exactly = 1) {
            auditPublisher.publish(match { it.action == AdminAuditAction.BOOTSTRAP_OWNER_GRANTED })
        }
    }

    @Test
    fun `rejects a blank invitation token as unavailable`() = runTest {
        assertFailsWith<BootstrapUnavailableException> {
            handler.handle(
                CompleteOidcBootstrapCommand(
                    invitationToken = "  ",
                    acceptedTermsVersion = "terms-v1",
                    identity = ownerIdentity,
                ),
            )
        }

        coVerify(exactly = 0) { externalIdentityLinkGateway.create(any(), any(), any()) }
        coVerify(exactly = 0) { roleAssignmentRepository.save(any()) }
    }

    @Test
    fun `rejects an unverified identity email without linking or granting a role`() = runTest {
        assertFailsWith<BootstrapUnavailableException> {
            handler.handle(
                CompleteOidcBootstrapCommand(
                    invitationToken = "bootstrap-secret-token",
                    acceptedTermsVersion = "terms-v1",
                    identity = ownerIdentity.copy(emailVerified = false),
                ),
            )
        }

        coVerify(exactly = 0) { externalIdentityLinkGateway.create(any(), any(), any()) }
        coVerify(exactly = 0) { roleAssignmentRepository.save(any()) }
    }

    @Test
    fun `rejects bootstrap when a platform owner is already active`() = runTest {
        coEvery { invitationRepository.hasActiveOwner() } returns true

        assertFailsWith<BootstrapUnavailableException> {
            handler.handle(
                CompleteOidcBootstrapCommand(
                    invitationToken = "bootstrap-secret-token",
                    acceptedTermsVersion = "terms-v1",
                    identity = ownerIdentity,
                ),
            )
        }

        coVerify(exactly = 0) { externalIdentityLinkGateway.create(any(), any(), any()) }
        coVerify(exactly = 0) { roleAssignmentRepository.save(any()) }
    }

    @Test
    fun `rejects when verified oidc email does not match bootstrap invitation email`() = runTest {
        val rawToken = "bootstrap-secret-token"
        val tokenHash = BootstrapTokenDigest.hash(rawToken)
        coEvery { invitationRepository.hasActiveOwner() } returns false
        coEvery { invitationRepository.findByTokenHash(tokenHash) } returns pendingInvitation(tokenHash)

        assertThrows(BootstrapUnavailableException::class.java) {
            kotlinx.coroutines.runBlocking {
                handler.handle(
                    CompleteOidcBootstrapCommand(
                        invitationToken = rawToken,
                        acceptedTermsVersion = "terms-v1",
                        identity = ownerIdentity.copy(email = "someone-else@profiletailors.com"),
                    ),
                )
            }
        }
        coVerify(exactly = 0) { externalIdentityLinkGateway.create(any(), any(), any()) }
    }

    @Test
    fun `rejects stale terms version before touching database`() = runTest {
        assertThrows(StaleBootstrapTermsException::class.java) {
            kotlinx.coroutines.runBlocking {
                handler.handle(
                    CompleteOidcBootstrapCommand(
                        invitationToken = "bootstrap-secret-token",
                        acceptedTermsVersion = "terms-old",
                        identity = ownerIdentity,
                    ),
                )
            }
        }
    }

    private fun pendingInvitation(tokenHash: String) = BootstrapInvitation(
        email = "owner@profiletailors.com",
        tokenHash = tokenHash,
        expiresAt = now.plusSeconds(600),
        createdAt = now.minusSeconds(60),
        status = BootstrapInvitationStatus.PENDING,
        claimedPrincipalId = null,
        claimedAt = null,
        completedAt = null,
    )
}
