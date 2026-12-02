package com.profiletailors.smp.tenancy.infrastructure

import com.profiletailors.smp.authorization.domain.WorkspaceKeycloakOrgIdResolver
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class R2dbcWorkspaceKeycloakOrgIdResolver(private val databaseClient: DatabaseClient) :
    WorkspaceKeycloakOrgIdResolver {
    override suspend fun resolve(workspaceId: String): String? {
        val parsedWorkspaceId = runCatching { UUID.fromString(workspaceId) }.getOrNull() ?: return null
        return databaseClient.sql(
            """
            SELECT keycloak_org_id
            FROM workspaces
            WHERE id = :workspaceId AND status = 'ACTIVE' AND keycloak_org_id IS NOT NULL
            """.trimIndent(),
        )
            .bind("workspaceId", parsedWorkspaceId)
            .map { row, _ -> requireNotNull(row.get("keycloak_org_id", String::class.java)) }
            .one()
            .awaitSingleOrNull()
    }
}
