package com.profiletailors.smp.platformadmin.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.authentication.CredentialType
import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.governance.application.RecordBootstrapTermsConsentCommand
import com.profiletailors.smp.governance.application.RecordBootstrapTermsConsentHandler
import com.profiletailors.smp.identity.application.CurrentTermsVersionProvider
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.application.normalizeUsername
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.platformadmin.application.contracts.AdministrativeAuditPublisher
import com.profiletailors.smp.platformadmin.application.contracts.PlatformRoleAssignmentRepository
import com.profiletailors.smp.platformadmin.domain.AdminActorKind
import com.profiletailors.smp.platformadmin.domain.AdminAuditAction
import com.profiletailors.smp.platformadmin.domain.AdminAuditEvent
import com.profiletailors.smp.platformadmin.domain.AdminAuditResult
import com.profiletailors.smp.platformadmin.domain.BootstrapInvitationRepository
import com.profiletailors.smp.platformadmin.domain.BootstrapTokenDigest
import com.profiletailors.smp.platformadmin.domain.BootstrapUnavailableException
import com.profiletailors.smp.platformadmin.domain.PlatformRole
import com.profiletailors.smp.platformadmin.domain.PlatformRoleAssignment
import com.profiletailors.smp.platformadmin.domain.PlatformRoleAssignmentId
import com.profiletailors.smp.platformadmin.domain.StaleBootstrapTermsException
import java.time.Clock
import java.time.Instant
import java.util.UUID

data class CompleteOidcBootstrapCommand(
    val invitationToken: String,
    val acceptedTermsVersion: String,
    val identity: PendingOnboardingIdentity,
) : CommandWithResult<AuthenticatedPrincipal>

@Service
internal class CompleteOidcBootstrapHandler(
    private val invitationRepository: BootstrapInvitationRepository,
    private val roleAssignmentRepository: PlatformRoleAssignmentRepository,
    private val identityRegistrationGateway: IdentityRegistrationGateway,
    private val externalIdentityLinkGateway: ExternalIdentityLinkGateway,
    private val principalIdentityLookup: PrincipalIdentityLookup,
    private val recordBootstrapTermsConsentHandler: RecordBootstrapTermsConsentHandler,
    private val currentTermsVersionProvider: CurrentTermsVersionProvider,
    private val auditPublisher: AdministrativeAuditPublisher,
    private val transactionRunner: AtomicTransactionRunner,
    private val clock: Clock,
) : CommandWithResultHandler<CompleteOidcBootstrapCommand, AuthenticatedPrincipal> {
    override suspend fun handle(command: CompleteOidcBootstrapCommand): AuthenticatedPrincipal {
        if (command.invitationToken.isBlank()) throw BootstrapUnavailableException()
        val currentTermsVersion = currentTermsVersionProvider.currentTermsVersion()
        if (command.acceptedTermsVersion != currentTermsVersion) throw StaleBootstrapTermsException()
        if (!command.identity.emailVerified || command.identity.email.isBlank()) {
            throw BootstrapUnavailableException()
        }

        val tokenHash = BootstrapTokenDigest.hash(command.invitationToken)
        val normalizedEmail = command.identity.email.trim().lowercase()
        return completeBootstrapAtomically(tokenHash, normalizedEmail, currentTermsVersion, command.identity)
    }

    private suspend fun completeBootstrapAtomically(
        tokenHash: String,
        normalizedEmail: String,
        currentTermsVersion: String,
        identity: PendingOnboardingIdentity,
    ): AuthenticatedPrincipal = transactionRunner.runAtomically {
        invitationRepository.lock()
        if (invitationRepository.hasActiveOwner()) throw BootstrapUnavailableException()
        val invitation = invitationRepository.findByTokenHash(tokenHash) ?: throw BootstrapUnavailableException()
        val now = clock.instant()
        if (!invitation.canClaim(now) || invitation.email != normalizedEmail) {
            throw BootstrapUnavailableException()
        }
        if (principalIdentityLookup.findByEmail(invitation.email) != null) {
            throw BootstrapUnavailableException()
        }

        val principalId = UUID.randomUUID()
        val username = createPrincipalAndLink(invitation.email, identity, principalId)
        claimTermsAndGrantOwnerRole(
            tokenHash = tokenHash,
            principalId = principalId,
            currentTermsVersion = currentTermsVersion,
            now = now,
            normalizedEmail = normalizedEmail,
        )
        createAuthenticatedPrincipal(principalId, identity, username)
    }

    private suspend fun createPrincipalAndLink(
        email: String,
        identity: PendingOnboardingIdentity,
        principalId: UUID,
    ): String {
        val username = normalizeUsername(null, email)
        identityRegistrationGateway.createUserIdentity(
            principalId = principalId.toString(),
            subject = identity.subject,
            email = email,
            username = username,
            provider = identity.issuer,
            displayIdentity = username,
            emailStatus = EmailStatus.VERIFIED,
        )
        externalIdentityLinkGateway.create(identity.issuer, identity.subject, principalId.toString())
        return username
    }

    private suspend fun claimTermsAndGrantOwnerRole(
        tokenHash: String,
        principalId: UUID,
        currentTermsVersion: String,
        now: Instant,
        normalizedEmail: String,
    ) {
        if (!invitationRepository.claim(tokenHash, principalId, now)) throw BootstrapUnavailableException()
        recordBootstrapTermsConsentHandler.handle(
            RecordBootstrapTermsConsentCommand(
                principalId = principalId,
                termsVersion = currentTermsVersion,
                occurredAt = now,
            ),
        )
        roleAssignmentRepository.save(
            PlatformRoleAssignment(
                id = PlatformRoleAssignmentId.generate(),
                principalId = principalId,
                role = PlatformRole.PLATFORM_OWNER,
                assignedAt = now,
                assignedBy = null,
                actorKind = AdminActorKind.SYSTEM_BOOTSTRAP,
            ),
        )
        if (!invitationRepository.complete(principalId, now)) throw BootstrapUnavailableException()

        recordOwnerGrant(principalId, normalizedEmail, now)
    }

    private fun createAuthenticatedPrincipal(
        principalId: UUID,
        identity: PendingOnboardingIdentity,
        username: String,
    ): AuthenticatedPrincipal = AuthenticatedPrincipal(
        context = PrincipalContext(
            principalId = principalId.toString(),
            principalType = PrincipalType.USER,
            subject = identity.subject,
            provider = identity.issuer,
            displayIdentity = username,
            authenticationMethod = AUTHENTICATION_METHOD,
        ),
        credentialType = CredentialType.JWT,
        emailStatus = EmailStatus.VERIFIED,
    )

    private suspend fun recordOwnerGrant(principalId: UUID, normalizedEmail: String, occurredAt: Instant) {
        auditPublisher.publish(
            AdminAuditEvent(
                eventId = UUID.randomUUID(),
                occurredAt = occurredAt,
                operatorPrincipalId = null,
                operatorPlatformRoles = emptySet(),
                actorKind = AdminActorKind.SYSTEM_BOOTSTRAP,
                action = AdminAuditAction.BOOTSTRAP_OWNER_GRANTED,
                targetType = TARGET_TYPE,
                targetId = principalId.toString(),
                result = AdminAuditResult.SUCCEEDED,
                metadata = mapOf("email" to normalizedEmail),
            ),
        )
    }

    private companion object {
        const val AUTHENTICATION_METHOD = "OIDC_BFF"
        const val TARGET_TYPE = "PLATFORM_OWNER"
    }
}
