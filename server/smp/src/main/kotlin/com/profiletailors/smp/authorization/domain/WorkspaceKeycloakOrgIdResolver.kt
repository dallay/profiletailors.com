package com.profiletailors.smp.authorization.domain

fun interface WorkspaceKeycloakOrgIdResolver {
    suspend fun resolve(workspaceId: String): String?
}
