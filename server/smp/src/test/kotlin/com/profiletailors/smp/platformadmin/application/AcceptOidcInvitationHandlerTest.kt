package com.profiletailors.smp.platformadmin.application

import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.identity.domain.PrincipalIdentityFacts
import com.profiletailors.smp.identity.domain.PrincipalStatus
import com.profiletailors.smp.identity.domain.UserAccountState
import com.profiletailors.smp.platformadmin.domain.Invitation
import com.profiletailors.smp.platformadmin.domain.InvitationId
import com.profiletailors.smp.platformadmin.domain.InvitationNotAcceptableException
import com.profiletailors.smp.platformadmin.domain.InvitationSource
import com.profiletailors.smp.platformadmin.domain.InvitationStatus
import com.profiletailors.smp.platformadmin.domain.InvitationTarget
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertFailsWith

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
            activatedInvitation("ws-123", thirdArg())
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
    fun `maps an existing active local principal to the oidc identity`() = runTest {
        val existing = localIdentity(
            principalId = "existing-principal",
            displayIdentity = null,
            username = "local-member",
            emailStatus = EmailStatus.PENDING,
        )
        val identity = inviteeIdentity.copy(email = " Invitee@Example.com ")
        coEvery { principalIdentityLookup.findByEmail("invitee@example.com") } returns existing
        coEvery {
            coordinator.activateForRegistration("raw-invite-token", "invitee@example.com", existing.principalId)
        } returns activatedInvitation("ws-existing", existing.principalId)

        val result = handler.handle(AcceptOidcInvitationCommand("raw-invite-token", identity))

        assertEquals(existing.principalId, result.principal.context.principalId)
        assertEquals(identity.subject, result.principal.context.subject)
        assertEquals(identity.issuer, result.principal.context.provider)
        assertEquals("local-member", result.principal.context.displayIdentity)
        assertEquals("OIDC_BFF", result.principal.context.authenticationMethod)
        assertEquals(EmailStatus.PENDING, result.principal.emailStatus)
        assertEquals("ws-existing", result.acceptance.workspaceId)
        coVerify(exactly = 1) { principalIdentityLookup.findByEmail("invitee@example.com") }
        coVerify(exactly = 1) {
            externalIdentityLinkGateway.create(identity.issuer, identity.subject, existing.principalId)
        }
    }

    @Test
    fun `prefers existing local display identity over username`() = runTest {
        val existing = localIdentity(displayIdentity = "Profile Name", username = "local-member")
        coEvery { principalIdentityLookup.findByEmail("invitee@example.com") } returns existing
        coEvery {
            coordinator.activateForRegistration("raw-invite-token", "invitee@example.com", existing.principalId)
        } returns activatedInvitation("ws-existing", existing.principalId)

        val result = handler.handle(AcceptOidcInvitationCommand("raw-invite-token", inviteeIdentity))

        assertEquals("Profile Name", result.principal.context.displayIdentity)
    }

    @Test
    fun `falls back to normalized email when existing local names are absent`() = runTest {
        val existing = localIdentity(displayIdentity = null, username = null)
        coEvery { principalIdentityLookup.findByEmail("invitee@example.com") } returns existing
        coEvery {
            coordinator.activateForRegistration("raw-invite-token", "invitee@example.com", existing.principalId)
        } returns activatedInvitation("ws-existing", existing.principalId)

        val result = handler.handle(AcceptOidcInvitationCommand("raw-invite-token", inviteeIdentity))

        assertEquals("invitee@example.com", result.principal.context.displayIdentity)
    }

    @Test
    fun `rejects invalid existing local principals before linking the oidc identity`() = runTest {
        val activeIdentity = localIdentity()
        var existingIdentity: PrincipalIdentityFacts? = activeIdentity
        coEvery { principalIdentityLookup.findByEmail(any()) } answers { existingIdentity }
        val invalidIdentities = listOf(
            activeIdentity.copy(principalType = PrincipalType.SERVICE_ACCOUNT),
            activeIdentity.copy(status = PrincipalStatus.SUSPENDED),
            activeIdentity.copy(accountState = UserAccountState.DISABLED),
        )

        invalidIdentities.forEach { identity ->
            existingIdentity = identity
            assertFailsWith<InvitationNotAcceptableException> {
                handler.handle(AcceptOidcInvitationCommand("raw-invite-token", inviteeIdentity))
            }
        }

        coVerify(exactly = 0) { externalIdentityLinkGateway.create(any(), any(), any()) }
        coVerify(exactly = 0) { coordinator.activateForRegistration(any(), any(), any()) }
    }

    @Test
    fun `rejects blank verified oidc email before looking up a local principal`() = runTest {
        assertFailsWith<InvitationNotAcceptableException> {
            handler.handle(
                AcceptOidcInvitationCommand(
                    rawToken = "raw-invite-token",
                    identity = inviteeIdentity.copy(email = "  "),
                ),
            )
        }

        coVerify(exactly = 0) { principalIdentityLookup.findByEmail(any()) }
    }

    @Test
    fun `rejects an invitation when activation does not resolve a workspace`() = runTest {
        coEvery { principalIdentityLookup.findByEmail("invitee@example.com") } returns null
        val invitation = mockk<Invitation>()
        every { invitation.workspaceId } returns null
        coEvery {
            coordinator.activateForRegistration("raw-invite-token", "invitee@example.com", any())
        } returns InvitationActivationCoordinator.InvitationActivationResult(
            invitation = invitation,
            membershipStatus = WorkspaceMembershipStatus.ACTIVE,
        )

        assertFailsWith<IllegalStateException> {
            handler.handle(AcceptOidcInvitationCommand("raw-invite-token", inviteeIdentity))
        }

        coVerify(exactly = 1) { coordinator.activateForRegistration("raw-invite-token", "invitee@example.com", any()) }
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

    private fun localIdentity(
        principalId: String = "local-principal",
        principalType: PrincipalType = PrincipalType.USER,
        displayIdentity: String? = "Local Member",
        username: String? = "local-user",
        emailStatus: EmailStatus? = EmailStatus.VERIFIED,
        status: PrincipalStatus = PrincipalStatus.ACTIVE,
        accountState: UserAccountState = UserAccountState.ACTIVE,
    ) = PrincipalIdentityFacts(
        principalId = principalId,
        principalType = principalType,
        subject = "local-subject",
        provider = "local",
        displayIdentity = displayIdentity,
        email = "invitee@example.com",
        username = username,
        emailStatus = emailStatus,
        status = status,
        accountState = accountState,
    )

    private fun activatedInvitation(workspaceId: String, acceptedPrincipalId: String) =
        InvitationActivationCoordinator.InvitationActivationResult(
            invitation = Invitation(
                id = InvitationId.generate(),
                source = InvitationSource.DIRECT,
                sourceReferenceId = null,
                target = InvitationTarget.NEW_WORKSPACE,
                workspaceId = workspaceId,
                invitedEmailNormalized = "invitee@example.com",
                tokenHash = "hash",
                status = InvitationStatus.ACCEPTED,
                issuedBy = "operator-1",
                createdAt = now.minusSeconds(60),
                expiresAt = now.plusSeconds(3600),
                acceptedAt = now,
                acceptedPrincipalId = acceptedPrincipalId,
            ),
            membershipStatus = WorkspaceMembershipStatus.ACTIVE,
        )
}
