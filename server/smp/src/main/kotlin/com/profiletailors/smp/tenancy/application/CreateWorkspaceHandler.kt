package com.profiletailors.smp.tenancy.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.tenancy.domain.WorkspaceCreator

@Service
internal class CreateWorkspaceHandler(
    private val principalContextProvider: PrincipalContextProvider,
    private val workspaceCreator: WorkspaceCreator,
    private val transactionRunner: AtomicTransactionRunner,
) : CommandWithResultHandler<CreateWorkspaceCommand, WorkspaceSummary> {

    override suspend fun handle(command: CreateWorkspaceCommand): WorkspaceSummary {
        val principalContext = principalContextProvider.require()
        if (principalContext.principalType != PrincipalType.USER) {
            throw WorkspaceOwnerAccessDeniedException()
        }

        val trimmedName = command.name.trim()
        require(trimmedName.isNotEmpty()) { "Workspace name cannot be blank." }
        require(trimmedName.length <= MAX_NAME_LENGTH) { "Workspace name cannot exceed $MAX_NAME_LENGTH characters." }

        val created = transactionRunner.runAtomically {
            workspaceCreator.create(principalContext.principalId, principalContext.principalType, trimmedName)
        }

        return WorkspaceSummary(
            workspaceId = created.workspaceId,
            name = created.name,
            role = OWNER_ROLE,
            icon = null,
        )
    }

    companion object {
        private const val MAX_NAME_LENGTH = 255
        private const val OWNER_ROLE = "OWNER"
    }
}
