package com.profiletailors.smp.identity.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.identity.domain.PrincipalIdentityFacts
import com.profiletailors.smp.tenancy.application.WorkspaceProvisioningService
import java.util.UUID

@Service
class AdminOperatorJitProvisioningService(
    private val externalIdentityLinkGateway: ExternalIdentityLinkGateway,
    private val principalIdentityLookup: PrincipalIdentityLookup,
    private val identityRegistrationGateway: IdentityRegistrationGateway,
    private val transactionRunner: AtomicTransactionRunner,
    private val workspaceProvisioningService: WorkspaceProvisioningService? = null,
) {
    suspend fun provisionIfEligible(
        identity: ValidatedExternalIdentity,
        platformRoles: Set<String>,
    ): PrincipalIdentityFacts? {
        val normalizedEmail = eligibleEmail(identity, platformRoles) ?: return null
        return try {
            createPrincipalAndLink(identity, normalizedEmail)
        } catch (_: ExternalIdentityLinkConflictException) {
            null
        } catch (_: PrincipalSubjectConflictException) {
            null
        }
    }

    private fun eligibleEmail(identity: ValidatedExternalIdentity, platformRoles: Set<String>): String? {
        if (!identity.emailVerified || identity.issuer.isBlank() || identity.subject.isBlank()) return null
        if (platformRoles.none { it in RECOGNIZED_PLATFORM_ROLES }) return null
        return identity.email?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
    }

    private suspend fun createPrincipalAndLink(
        identity: ValidatedExternalIdentity,
        normalizedEmail: String,
    ): PrincipalIdentityFacts? = when (val result = runProvisioningTransaction(identity, normalizedEmail)) {
        is ProvisionResult.Provisioned -> result.facts
        ProvisionResult.Skipped -> null
    }

    private suspend fun runProvisioningTransaction(
        identity: ValidatedExternalIdentity,
        normalizedEmail: String,
    ): ProvisionResult = transactionRunner.runAtomically {
        val alreadyLinked =
            externalIdentityLinkGateway.findByIssuerAndSubject(identity.issuer, identity.subject).isNotEmpty()
        val emailOccupied = principalIdentityLookup.isNormalizedEmailOccupied(normalizedEmail)
        if (alreadyLinked || emailOccupied) {
            ProvisionResult.Skipped
        } else {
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
            externalIdentityLinkGateway.create(identity.issuer, identity.subject, principalId)
            workspaceProvisioningService?.provisionDefaultWorkspace(principalId, username)

            ProvisionResult.Provisioned(
                PrincipalIdentityFacts(
                    principalId = principalId,
                    principalType = PrincipalType.USER,
                    subject = identity.subject,
                    provider = identity.issuer,
                    displayIdentity = username,
                    email = normalizedEmail,
                    username = username,
                    emailStatus = EmailStatus.VERIFIED,
                ),
            )
        }
    }

    private sealed interface ProvisionResult {
        data object Skipped : ProvisionResult

        data class Provisioned(val facts: PrincipalIdentityFacts) : ProvisionResult
    }

    companion object {
        val RECOGNIZED_PLATFORM_ROLES: Set<String> = setOf(
            "PLATFORM_OWNER",
            "PLATFORM_OPERATOR",
            "SUPPORT_AGENT",
            "AUDITOR",
        )
    }
}
