package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.ContentTemplate
import com.profiletailors.smp.publishing.domain.ContentTemplateRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.util.UUID

@Repository
class R2dbcContentTemplateRepository(private val databaseClient: DatabaseClient) : ContentTemplateRepository {
    override suspend fun listByWorkspace(workspaceId: String): List<ContentTemplate> = databaseClient.sql(
        """
            SELECT $CONTENT_TEMPLATE_FIELDS
            FROM $CONTENT_TEMPLATE_TABLE
            WHERE workspace_id = :$WORKSPACE_ID_PARAMETER
            ORDER BY created_at ASC
        """.trimIndent(),
    )
        .bind(WORKSPACE_ID_PARAMETER, UUID.fromString(workspaceId))
        .map { row, _ -> mapRow(row) }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun findByWorkspaceAndId(workspaceId: String, templateId: String): ContentTemplate? =
        databaseClient.sql(
            """
            SELECT $CONTENT_TEMPLATE_FIELDS
            FROM $CONTENT_TEMPLATE_TABLE
            WHERE workspace_id = :$WORKSPACE_ID_PARAMETER AND id = :$TEMPLATE_ID_PARAMETER
            """.trimIndent(),
        )
            .bind(WORKSPACE_ID_PARAMETER, UUID.fromString(workspaceId))
            .bind(TEMPLATE_ID_PARAMETER, UUID.fromString(templateId))
            .map { row, _ -> mapRow(row) }
            .one()
            .awaitSingleOrNull()

    override suspend fun create(template: ContentTemplate): ContentTemplate {
        databaseClient.sql(
            """
            INSERT INTO $CONTENT_TEMPLATE_TABLE (
                id, workspace_id, name, body_text, call_to_action, signature, created_at, updated_at
            ) VALUES (
                :id, :workspaceId, :name, :bodyText, :callToAction, :signature, :createdAt, :updatedAt
            )
            """.trimIndent(),
        )
            .bind(ID_PARAMETER, UUID.fromString(template.id))
            .bind(WORKSPACE_ID_PARAMETER, UUID.fromString(template.workspaceId))
            .bind("name", template.name)
            .bind("bodyText", template.bodyText)
            .bind("callToAction", template.callToAction.orEmpty())
            .bind("signature", template.signature.orEmpty())
            .bind("createdAt", template.createdAt)
            .bind("updatedAt", template.updatedAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return template
    }

    override suspend fun update(template: ContentTemplate): Boolean {
        val rows = databaseClient.sql(
            """
            UPDATE $CONTENT_TEMPLATE_TABLE
            SET name = :name,
                body_text = :bodyText,
                call_to_action = :callToAction,
                signature = :signature,
                updated_at = :updatedAt
            WHERE workspace_id = :$WORKSPACE_ID_PARAMETER AND id = :$ID_PARAMETER
            """.trimIndent(),
        )
            .bind("name", template.name)
            .bind("bodyText", template.bodyText)
            .bind("callToAction", template.callToAction.orEmpty())
            .bind("signature", template.signature.orEmpty())
            .bind("updatedAt", template.updatedAt)
            .bind(WORKSPACE_ID_PARAMETER, UUID.fromString(template.workspaceId))
            .bind(ID_PARAMETER, UUID.fromString(template.id))
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return rows > 0
    }

    override suspend fun delete(workspaceId: String, templateId: String): Boolean {
        val rows = databaseClient.sql(
            """
            DELETE FROM $CONTENT_TEMPLATE_TABLE
            WHERE workspace_id = :$WORKSPACE_ID_PARAMETER AND id = :$TEMPLATE_ID_PARAMETER
            """.trimIndent(),
        )
            .bind(WORKSPACE_ID_PARAMETER, UUID.fromString(workspaceId))
            .bind(TEMPLATE_ID_PARAMETER, UUID.fromString(templateId))
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return rows > 0
    }

    private fun mapRow(row: io.r2dbc.spi.Row): ContentTemplate = ContentTemplate(
        id = requireNotNull(row.get("id")).toString(),
        workspaceId = requireNotNull(row.get("workspace_id")).toString(),
        name = requireNotNull(row.get("name", String::class.java)),
        bodyText = requireNotNull(row.get("body_text", String::class.java)),
        callToAction = row.get("call_to_action", String::class.java)?.takeIf(String::isNotBlank),
        signature = row.get("signature", String::class.java)?.takeIf(String::isNotBlank),
        createdAt = requireNotNull(row.get("created_at", OffsetDateTime::class.java)).toInstant(),
        updatedAt = requireNotNull(row.get("updated_at", OffsetDateTime::class.java)).toInstant(),
    )

    private companion object {
        const val CONTENT_TEMPLATE_TABLE = "publishing_content_templates"
        const val CONTENT_TEMPLATE_FIELDS =
            "id, workspace_id, name, body_text, call_to_action, signature, created_at, updated_at"
        const val WORKSPACE_ID_PARAMETER = "workspaceId"
        const val TEMPLATE_ID_PARAMETER = "templateId"
        const val ID_PARAMETER = "id"
    }
}
