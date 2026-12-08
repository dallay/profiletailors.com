package com.profiletailors.smp.tenancy.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner

fun interface DefaultWorkspaceEnsurer {
    suspend fun ensureForPrincipal(principalId: String, displayName: String)
}

@Service
internal class EnsureDefaultWorkspaceService(
    private val workspaceReadRepository: WorkspaceReadRepository,
    private val workspaceProvisioningService: WorkspaceProvisioningService,
    private val transactionRunner: AtomicTransactionRunner,
) : DefaultWorkspaceEnsurer {

    override suspend fun ensureForPrincipal(principalId: String, displayName: String) {
        if (workspaceReadRepository.findWorkspacesByPrincipal(principalId).isNotEmpty()) {
            return
        }

        transactionRunner.runAtomically {
            if (workspaceReadRepository.findWorkspacesByPrincipal(principalId).isEmpty()) {
                workspaceProvisioningService.provisionDefaultWorkspace(
                    principalId = principalId,
                    displayName = displayName,
                )
            }
        }
    }
}
