package com.profiletailors.smp.tenancy.domain

import com.profiletailors.common.domain.context.PrincipalType

data class CreatedWorkspace(val workspaceId: String, val name: String)

fun interface WorkspaceCreator {
    suspend fun create(principalId: String, principalType: PrincipalType, name: String): CreatedWorkspace
}
