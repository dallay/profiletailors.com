package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import com.profiletailors.smp.tenancy.application.requireWorkspaceContext

@Service
class PublishingWorkspaceAccess(
    private val resourceContextProvider: ResourceContextProvider,
    private val workspaceMembershipGate: WorkspaceMembershipGate,
) {
    suspend fun requireActiveWorkspace(): String {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        workspaceMembershipGate.requireActiveMember(workspaceId)
        return workspaceId
    }
}
