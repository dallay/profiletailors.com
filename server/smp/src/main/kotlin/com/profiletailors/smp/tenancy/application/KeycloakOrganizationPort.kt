package com.profiletailors.smp.tenancy.application

interface KeycloakOrganizationPort {
    suspend fun createOrganization(
        workspaceId: String,
        workspaceName: String,
        ownerKeycloakUserId: String? = null,
    ): String

    suspend fun assignMemberToGroup(keycloakOrgId: String, keycloakUserId: String, groupName: String)

    suspend fun removeMemberFromGroup(keycloakOrgId: String, keycloakUserId: String, groupName: String)
}
