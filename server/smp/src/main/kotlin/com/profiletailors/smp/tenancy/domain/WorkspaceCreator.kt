package com.profiletailors.smp.tenancy.domain

import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus

data class CreatedWorkspace(val workspaceId: String, val name: String, val membershipStatus: WorkspaceMembershipStatus)

fun interface WorkspaceCreator {
    suspend fun create(principalId: String, principalType: PrincipalType, name: String): CreatedWorkspace
}
