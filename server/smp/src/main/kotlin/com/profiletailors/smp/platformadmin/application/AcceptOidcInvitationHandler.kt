package com.profiletailors.smp.platformadmin.application

import com.profiletailors.common.domain.authentication.CredentialType
import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.event.DomainEvent
import com.profiletailors.common.domain.bus.event.EventPublisher
import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.application.normalizeUsername
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.identity.domain.PrincipalStatus
import com.profiletailors.smp.identity.domain.UserAccountState
import com.profiletailors.smp.platformadmin.domain.InvitationAcceptanceFailureCode
import com.profiletailors.smp.platformadmin.domain.InvitationAccepted
import com.profiletailors.smp.platformadmin.domain.InvitationNotAcceptableException
import java.util.UUID

data class AcceptOidcInvitationCommand(val rawToken: String, val identity: PendingOnboardingIdentity) :
    CommandWithResult<OidcInvitationAcceptanceResult>

data class OidcInvitationAcceptanceResult(
    val acceptance: InvitationAcceptanceResult,
    val principal: AuthenticatedPrincipal,
)

private data class OidcInvitationTransactionResult(
    val result: OidcInvitationAcceptanceResult,
    val event: InvitationAccepted,
)

class AcceptOidcInvitationHandler(
    private val coordinator: InvitationActivationCoordinator,
    private val identityRegistrationGateway: IdentityRegistrationGateway,
    private val externalIdentityLinkGateway: ExternalIdentityLinkGateway,
    private val principalIdentityLookup: PrincipalIdentityLookup,
    private val transactionRunner: AtomicTransactionRunner,
    private val eventPublisher: EventPublisher<DomainEvent> = EventPublisher.noop(),
) : CommandWithResultHandler<AcceptOidcInvitationCommand, OidcInvitationAcceptanceResult> {
    override suspend fun handle(command: AcceptOidcInvitationCommand): OidcInvitationAcceptanceResult {
        if (!command.identity.emailVerified || command.identity.email.isBlank()) {
            throw InvitationNotAcceptableException(InvitationAcceptanceFailureCode.EMAIL_MISMATCH)
        }
        val normalizedEmail = command.identity.email.trim().lowercase()
        val transactionResult = transactionRunner.runAtomically {
            val resolvedPrincipal = resolveOrCreateLocalPrincipal(normalizedEmail, command.identity)
            externalIdentityLinkGateway.create(
                command.identity.issuer,
                command.identity.subject,
                resolvedPrincipal.context.principalId,
            )
            val activated = coordinator.activateForRegistration(
                rawToken = command.rawToken,
                email = normalizedEmail,
                principalId = resolvedPrincipal.context.principalId,
            )
            val workspaceId = activated.invitation.workspaceId
                ?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Invitation workspace could not be resolved.")
            OidcInvitationTransactionResult(
                result = OidcInvitationAcceptanceResult(
                    acceptance = InvitationAcceptanceResult(
                        workspaceId = workspaceId,
                        membershipStatus = activated.membershipStatus.name,
                    ),
                    principal = resolvedPrincipal,
                ),
                event = InvitationAccepted(
                    invitationId = activated.invitation.id.value,
                    principalId = requireNotNull(activated.invitation.acceptedPrincipalId),
                    workspaceId = workspaceId,
                    target = activated.invitation.target,
                    occurredAt = requireNotNull(activated.invitation.acceptedAt),
                ),
            )
        }
        eventPublisher.publish(transactionResult.event)
        return transactionResult.result
    }

    private suspend fun resolveOrCreateLocalPrincipal(
        normalizedEmail: String,
        identity: PendingOnboardingIdentity,
    ): AuthenticatedPrincipal {
        val existing = principalIdentityLookup.findByEmail(normalizedEmail)
        if (existing != null) {
            if (
                existing.principalType != PrincipalType.USER ||
                existing.status != PrincipalStatus.ACTIVE ||
                existing.accountState != UserAccountState.ACTIVE
            ) {
                throw InvitationNotAcceptableException(InvitationAcceptanceFailureCode.EMAIL_MISMATCH)
            }
            return AuthenticatedPrincipal(
                context = PrincipalContext(
                    principalId = existing.principalId,
                    principalType = PrincipalType.USER,
                    subject = identity.subject,
                    provider = identity.issuer,
                    displayIdentity = existing.displayIdentity ?: existing.username ?: normalizedEmail,
                    authenticationMethod = AUTHENTICATION_METHOD,
                ),
                credentialType = CredentialType.JWT,
                emailStatus = existing.emailStatus,
            )
        }

        val principalId = UUID.randomUUID().toString()
        val username = normalizeUsername(null, normalizedEmail)
        identityRegistrationGateway.createUserIdentity(
            principalId = principalId,
            subject = identity.subject,
            email = normalizedEmail,
            username = username,
            provider = identity.issuer,
            displayIdentity = username,
            emailStatus = EmailStatus.VERIFIED,
        )
        return AuthenticatedPrincipal(
            context = PrincipalContext(
                principalId = principalId,
                principalType = PrincipalType.USER,
                subject = identity.subject,
                provider = identity.issuer,
                displayIdentity = username,
                authenticationMethod = AUTHENTICATION_METHOD,
            ),
            credentialType = CredentialType.JWT,
            emailStatus = EmailStatus.VERIFIED,
        )
    }

    private companion object {
        const val AUTHENTICATION_METHOD = "OIDC_BFF"
    }
}
