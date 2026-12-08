package com.profiletailors.smp.tenancy.infrastructure

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus
import com.profiletailors.smp.tenancy.application.WorkspaceProvisioningService
import com.profiletailors.smp.tenancy.domain.CreatedWorkspace
import com.profiletailors.smp.tenancy.domain.WorkspaceCreator
import com.profiletailors.smp.tenancy.domain.WorkspaceStatus
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.r2dbc.core.DatabaseClient
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
class R2dbcWorkspaceProvisioningService(private val databaseClient: DatabaseClient, private val clock: Clock) :
    WorkspaceProvisioningService,
    WorkspaceCreator {

    override suspend fun provisionDefaultWorkspace(
        principalId: String,
        displayName: String,
    ): WorkspaceProvisioningService.ProvisionedWorkspace {
        val workspaceName = "${displayName.trim().takeIf { it.isNotEmpty() } ?: "My"}'s Workspace"
        val created = insertWorkspace(principalId, PrincipalType.USER, workspaceName)
        return WorkspaceProvisioningService.ProvisionedWorkspace(
            workspaceId = created.workspaceId,
            name = created.name,
            membershipStatus = created.membershipStatus,
        )
    }

    override suspend fun create(principalId: String, principalType: PrincipalType, name: String): CreatedWorkspace =
        insertWorkspace(principalId, principalType, name.trim())

    private suspend fun insertWorkspace(
        principalId: String,
        principalType: PrincipalType,
        workspaceName: String,
    ): CreatedWorkspace {
        val workspaceId = UUID.randomUUID()
        val ownerPrincipalId = UUID.fromString(principalId)
        val now = clock.instant()

        insertWorkspaceRow(workspaceId, workspaceName, now)
        insertOwnershipRow(workspaceId, ownerPrincipalId, principalType, now)
        insertOwnerMembership(workspaceId, ownerPrincipalId, principalType, now)

        return CreatedWorkspace(
            workspaceId = workspaceId.toString(),
            name = workspaceName,
            membershipStatus = WorkspaceMembershipStatus.ACTIVE,
        )
    }

    private suspend fun insertWorkspaceRow(workspaceId: UUID, workspaceName: String, now: Instant) {
        databaseClient.sql(
            """
            INSERT INTO workspaces (id, name, status, created_at)
            VALUES (:id, :name, :status, :createdAt)
            """.trimIndent(),
        )
            .bind("id", workspaceId)
            .bind("name", workspaceName)
            .bind("status", WorkspaceStatus.ACTIVE.name)
            .bind("createdAt", now)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    private suspend fun insertOwnershipRow(
        workspaceId: UUID,
        ownerPrincipalId: UUID,
        principalType: PrincipalType,
        now: Instant,
    ) {
        databaseClient.sql(
            """
            INSERT INTO workspace_ownerships (workspace_id, owner_principal_id, owner_principal_type, created_by, created_at)
            VALUES (:workspaceId, :ownerPrincipalId, :ownerPrincipalType, :createdBy, :createdAt)
            """.trimIndent(),
        )
            .bind("workspaceId", workspaceId)
            .bind("ownerPrincipalId", ownerPrincipalId)
            .bind("ownerPrincipalType", principalType.name)
            .bind("createdBy", ownerPrincipalId)
            .bind("createdAt", now)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    private suspend fun insertOwnerMembership(
        workspaceId: UUID,
        ownerPrincipalId: UUID,
        principalType: PrincipalType,
        now: Instant,
    ) {
        val membershipId = UUID.randomUUID()
        databaseClient.sql(
            """
            INSERT INTO workspace_memberships (id, workspace_id, principal_id, principal_type, status, created_at)
            VALUES (:id, :workspaceId, :principalId, :principalType, :status, :createdAt)
            """.trimIndent(),
        )
            .bind("id", membershipId)
            .bind("workspaceId", workspaceId)
            .bind("principalId", ownerPrincipalId)
            .bind("principalType", principalType.name)
            .bind("status", WorkspaceMembershipStatus.ACTIVE.name)
            .bind("createdAt", now)
            .fetch()
            .rowsUpdated()
            .awaitSingle()

        databaseClient.sql(
            """
            INSERT INTO membership_roles (membership_id, role_id, created_at)
            VALUES (:membershipId, :roleId, :createdAt)
            ON CONFLICT (membership_id, role_id) DO NOTHING
            """.trimIndent(),
        )
            .bind("membershipId", membershipId)
            .bind("roleId", WORKSPACE_OWNER_ROLE_ID)
            .bind("createdAt", now)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    companion object {
        private val WORKSPACE_OWNER_ROLE_ID = UUID.fromString("6ce35f6c-2f1e-5702-9b59-d7a0e9402006")
    }
}
