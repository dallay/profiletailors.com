package com.profiletailors.smp.platformadmin.application

import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.platformadmin.domain.Invitation
import com.profiletailors.smp.platformadmin.domain.InvitationId
import com.profiletailors.smp.platformadmin.domain.InvitationNotAcceptableException
import com.profiletailors.smp.platformadmin.domain.InvitationSource
import com.profiletailors.smp.platformadmin.domain.InvitationStatus
import com.profiletailors.smp.platformadmin.domain.InvitationTarget
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant

class AcceptOidcInvitationHandlerTest {
    private val now = Instant.parse("2026-11-29T12:00:00Z")
    private val coordinator: InvitationActivationCoordinator = mockk()
    private val identityRegistrationGateway: IdentityRegistrationGateway = mockk(relaxed = true)
    private val externalIdentityLinkGateway: ExternalIdentityLinkGateway = mockk(relaxed = true)
    private val principalIdentityLookup: PrincipalIdentityLookup = mockk()
    private val transactionRunner = object : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }

    private val handler = AcceptOidcInvitationHandler(
        coordinator = coordinator,
        identityRegistrationGateway = identityRegistrationGateway,
        externalIdentityLinkGateway = externalIdentityLinkGateway,
        principalIdentityLookup = principalIdentityLookup,
        transactionRunner = transactionRunner,
    )

    private val inviteeIdentity = PendingOnboardingIdentity(
        registrationId = "pt-app",
        issuer = "https://keycloak.ahome.quest/realms/pt",
        subject = "kc-invitee-sub",
        email = "invitee@example.com",
        emailVerified = true,
    )

    @Test
    fun `creates local principal, external link, and activates invitation atomically`() = runTest {
        coEvery { principalIdentityLookup.findByEmail("invitee@example.com") } returns null
        coEvery {
            coordinator.activateForRegistration("raw-invite-token", "invitee@example.com", any())
        } answers {
            val principalId = thirdArg<String>()
            InvitationActivationCoordinator.InvitationActivationResult(
                invitation = Invitation(
                    id = InvitationId.generate(),
                    source = InvitationSource.DIRECT,
                    sourceReferenceId = null,
                    target = InvitationTarget.NEW_WORKSPACE,
                    workspaceId = "ws-123",
                    invitedEmailNormalized = "invitee@example.com",
                    tokenHash = "hash",
                    status = InvitationStatus.ACCEPTED,
                    issuedBy = "operator-1",
                    createdAt = now.minusSeconds(60),
                    expiresAt = now.plusSeconds(3600),
                    acceptedAt = now,
                    acceptedPrincipalId = principalId,
                ),
                membershipStatus = WorkspaceMembershipStatus.ACTIVE,
            )
        }

        val result = handler.handle(
            AcceptOidcInvitationCommand(
                rawToken = "raw-invite-token",
                identity = inviteeIdentity,
            ),
        )

        assertEquals("ws-123", result.acceptance.workspaceId)
        assertEquals("ACTIVE", result.acceptance.membershipStatus)
        assertEquals("kc-invitee-sub", result.principal.context.subject)
        coVerify(exactly = 1) {
            externalIdentityLinkGateway.create(
                "https://keycloak.ahome.quest/realms/pt",
                "kc-invitee-sub",
                result.principal.context.principalId,
            )
        }
    }

    @Test
    fun `rejects unverified oidc email without creating principal or link`() = runTest {
        assertThrows(InvitationNotAcceptableException::class.java) {
            kotlinx.coroutines.runBlocking {
                handler.handle(
                    AcceptOidcInvitationCommand(
                        rawToken = "raw-invite-token",
                        identity = inviteeIdentity.copy(emailVerified = false),
                    ),
                )
            }
        }
        coVerify(exactly = 0) {
            identityRegistrationGateway.createUserIdentity(any(), any(), any(), any(), any(), any(), any())
        }
        coVerify(exactly = 0) { externalIdentityLinkGateway.create(any(), any(), any()) }
    }
}
