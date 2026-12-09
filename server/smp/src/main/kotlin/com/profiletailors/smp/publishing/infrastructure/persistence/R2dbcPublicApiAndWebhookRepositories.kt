package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.PublishingWebhook
import com.profiletailors.smp.publishing.domain.PublishingWebhookRepository
import com.profiletailors.smp.publishing.domain.WebhookEventType
import com.profiletailors.smp.publishing.domain.WorkspaceApiKey
import com.profiletailors.smp.publishing.domain.WorkspaceApiKeyRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

private const val DEV_PARAM_ID = "id"
private const val DEV_PARAM_WORKSPACE_ID = "workspaceId"
private const val DEV_COL_ID = "id"
private const val DEV_COL_WORKSPACE_ID = "workspace_id"
private const val DEV_COL_NAME = "name"
private const val DEV_COL_CREATED_AT = "created_at"

@Repository
class R2dbcPublishingWebhookRepository(private val databaseClient: DatabaseClient) : PublishingWebhookRepository {

    override suspend fun listByWorkspace(workspaceId: String): List<PublishingWebhook> = databaseClient.sql(
        "SELECT id, workspace_id, name, target_url, signing_secret, events, active, created_at, updated_at " +
            "FROM publishing_webhooks WHERE workspace_id = :workspaceId ORDER BY created_at DESC",
    )
        .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .map { row, _ -> mapWebhook(row) }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun findByWorkspaceAndId(workspaceId: String, id: String): PublishingWebhook? = databaseClient.sql(
        "SELECT id, workspace_id, name, target_url, signing_secret, events, active, created_at, updated_at " +
            "FROM publishing_webhooks WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(DEV_PARAM_ID, UUID.fromString(id))
        .map { row, _ -> mapWebhook(row) }
        .one()
        .awaitSingleOrNull()

    override suspend fun create(webhook: PublishingWebhook): PublishingWebhook {
        databaseClient.sql(
            "INSERT INTO publishing_webhooks " +
                "(id, workspace_id, name, target_url, signing_secret, events, active, created_at, updated_at) " +
                "VALUES (:id, :workspaceId, :name, :targetUrl, :signingSecret, " +
                ":events, :active, :createdAt, :updatedAt)",
        )
            .bind(DEV_PARAM_ID, UUID.fromString(webhook.id))
            .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(webhook.workspaceId))
            .bind("name", webhook.name)
            .bind("targetUrl", webhook.targetUrl)
            .bind("signingSecret", webhook.signingSecret)
            .bind("events", webhook.events.joinToString(",") { it.name })
            .bind("active", webhook.active)
            .bind("createdAt", webhook.createdAt)
            .bind("updatedAt", webhook.updatedAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return webhook
    }

    override suspend fun delete(workspaceId: String, id: String): Boolean = databaseClient.sql(
        "DELETE FROM publishing_webhooks WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(DEV_PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0

    private fun mapWebhook(row: io.r2dbc.spi.Readable): PublishingWebhook = PublishingWebhook(
        id = requireNotNull(row.get(DEV_COL_ID, UUID::class.java)).toString(),
        workspaceId = requireNotNull(row.get(DEV_COL_WORKSPACE_ID, UUID::class.java)).toString(),
        name = requireNotNull(row.get(DEV_COL_NAME, String::class.java)),
        targetUrl = requireNotNull(row.get("target_url", String::class.java)),
        signingSecret = requireNotNull(row.get("signing_secret", String::class.java)),
        events = requireNotNull(row.get("events", String::class.java))
            .split(",")
            .filter(String::isNotBlank)
            .map(WebhookEventType::valueOf)
            .toSet(),
        active = requireNotNull(row.get("active", Boolean::class.javaObjectType)),
        createdAt = requireNotNull(row.get(DEV_COL_CREATED_AT, OffsetDateTime::class.java)).toInstant(),
        updatedAt = requireNotNull(row.get("updated_at", OffsetDateTime::class.java)).toInstant(),
    )
}

@Repository
class R2dbcWorkspaceApiKeyRepository(private val databaseClient: DatabaseClient) : WorkspaceApiKeyRepository {

    override suspend fun listByWorkspace(workspaceId: String): List<WorkspaceApiKey> = databaseClient.sql(
        "SELECT id, workspace_id, principal_id, name, key_prefix, key_hash, revoked_at, created_at " +
            "FROM workspace_api_keys WHERE workspace_id = :workspaceId ORDER BY created_at DESC",
    )
        .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .map { row, _ -> mapApiKey(row) }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun create(apiKey: WorkspaceApiKey): WorkspaceApiKey {
        databaseClient.sql(
            "INSERT INTO workspace_api_keys " +
                "(id, workspace_id, principal_id, name, key_prefix, key_hash, revoked_at, created_at) " +
                "VALUES (:id, :workspaceId, :principalId, :name, :keyPrefix, :keyHash, :revokedAt, :createdAt)",
        )
            .bind(DEV_PARAM_ID, UUID.fromString(apiKey.id))
            .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(apiKey.workspaceId))
            .bind("principalId", UUID.fromString(apiKey.principalId))
            .bind("name", apiKey.name)
            .bind("keyPrefix", apiKey.keyPrefix)
            .bind("keyHash", apiKey.keyHash)
            .bindNullable("revokedAt", apiKey.revokedAt, Instant::class.java)
            .bind("createdAt", apiKey.createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return apiKey
    }

    override suspend fun revoke(workspaceId: String, id: String, revokedAt: Instant): Boolean = databaseClient.sql(
        "UPDATE workspace_api_keys SET revoked_at = :revokedAt " +
            "WHERE workspace_id = :workspaceId AND id = :id AND revoked_at IS NULL",
    )
        .bind("revokedAt", revokedAt)
        .bind(DEV_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(DEV_PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0

    override suspend fun findActiveByHash(keyHash: String): WorkspaceApiKey? = databaseClient.sql(
        "SELECT id, workspace_id, principal_id, name, key_prefix, key_hash, revoked_at, created_at " +
            "FROM workspace_api_keys WHERE key_hash = :keyHash AND revoked_at IS NULL",
    )
        .bind("keyHash", keyHash)
        .map { row, _ -> mapApiKey(row) }
        .one()
        .awaitSingleOrNull()

    private fun mapApiKey(row: io.r2dbc.spi.Readable): WorkspaceApiKey = WorkspaceApiKey(
        id = requireNotNull(row.get(DEV_COL_ID, UUID::class.java)).toString(),
        workspaceId = requireNotNull(row.get(DEV_COL_WORKSPACE_ID, UUID::class.java)).toString(),
        principalId = requireNotNull(row.get("principal_id", UUID::class.java)).toString(),
        name = requireNotNull(row.get(DEV_COL_NAME, String::class.java)),
        keyPrefix = requireNotNull(row.get("key_prefix", String::class.java)),
        keyHash = requireNotNull(row.get("key_hash", String::class.java)),
        revokedAt = row.get("revoked_at", OffsetDateTime::class.java)?.toInstant(),
        createdAt = requireNotNull(row.get(DEV_COL_CREATED_AT, OffsetDateTime::class.java)).toInstant(),
    )
}
