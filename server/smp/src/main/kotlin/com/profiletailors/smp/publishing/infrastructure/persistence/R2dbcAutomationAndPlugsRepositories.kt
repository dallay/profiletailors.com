package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.ChannelPlugType
import com.profiletailors.smp.publishing.domain.ChannelPostPlug
import com.profiletailors.smp.publishing.domain.ChannelPostPlugRepository
import com.profiletailors.smp.publishing.domain.RssAutoPostFeed
import com.profiletailors.smp.publishing.domain.RssAutoPostFeedRepository
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

private const val AUTO_PARAM_ID = "id"
private const val AUTO_PARAM_WORKSPACE_ID = "workspaceId"
private const val AUTO_PARAM_ACCOUNT_ID = "socialAccountId"
private const val AUTO_COL_ID = "id"
private const val AUTO_COL_WORKSPACE_ID = "workspace_id"
private const val AUTO_COL_ACCOUNT_ID = "social_account_id"
private const val AUTO_COL_ACTIVE = "active"
private const val AUTO_COL_CREATED_AT = "created_at"

@Repository
class R2dbcRssAutoPostFeedRepository(private val databaseClient: DatabaseClient) : RssAutoPostFeedRepository {

    override suspend fun listByWorkspace(workspaceId: String): List<RssAutoPostFeed> = databaseClient.sql(
        "SELECT id, workspace_id, social_account_id, name, feed_url, auto_queue, active, last_polled_at, created_at " +
            "FROM publishing_rss_feeds WHERE workspace_id = :workspaceId ORDER BY created_at DESC",
    )
        .bind(AUTO_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .map { row, _ ->
            RssAutoPostFeed(
                id = requireNotNull(row.get(AUTO_COL_ID, UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(AUTO_COL_WORKSPACE_ID, UUID::class.java)).toString(),
                socialAccountId = requireNotNull(row.get(AUTO_COL_ACCOUNT_ID, UUID::class.java)).toString(),
                name = requireNotNull(row.get("name", String::class.java)),
                feedUrl = requireNotNull(row.get("feed_url", String::class.java)),
                autoQueue = requireNotNull(row.get("auto_queue", Boolean::class.javaObjectType)),
                active = requireNotNull(row.get(AUTO_COL_ACTIVE, Boolean::class.javaObjectType)),
                lastPolledAt = row.get("last_polled_at", OffsetDateTime::class.java)?.toInstant(),
                createdAt = requireNotNull(row.get(AUTO_COL_CREATED_AT, OffsetDateTime::class.java)).toInstant(),
            )
        }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun create(feed: RssAutoPostFeed): RssAutoPostFeed {
        databaseClient.sql(
            "INSERT INTO publishing_rss_feeds " +
                "(id, workspace_id, social_account_id, name, feed_url, " +
                "auto_queue, active, last_polled_at, created_at) " +
                "VALUES (:id, :workspaceId, :socialAccountId, :name, :feedUrl, " +
                ":autoQueue, :active, :lastPolledAt, :createdAt)",
        )
            .bind(AUTO_PARAM_ID, UUID.fromString(feed.id))
            .bind(AUTO_PARAM_WORKSPACE_ID, UUID.fromString(feed.workspaceId))
            .bind(AUTO_PARAM_ACCOUNT_ID, UUID.fromString(feed.socialAccountId))
            .bind("name", feed.name)
            .bind("feedUrl", feed.feedUrl)
            .bind("autoQueue", feed.autoQueue)
            .bind("active", feed.active)
            .bindNullable("lastPolledAt", feed.lastPolledAt, Instant::class.java)
            .bind("createdAt", feed.createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return feed
    }

    override suspend fun delete(workspaceId: String, id: String): Boolean = databaseClient.sql(
        "DELETE FROM publishing_rss_feeds WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(AUTO_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(AUTO_PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0

    override suspend fun recordEntryIfNew(
        feedId: String,
        entryGuid: String,
        publicationId: String?,
        importedAt: Instant,
    ): Boolean {
        val existingCount = databaseClient.sql(
            "SELECT COUNT(*) AS cnt FROM publishing_rss_entries WHERE feed_id = :feedId AND entry_guid = :entryGuid",
        )
            .bind("feedId", UUID.fromString(feedId))
            .bind("entryGuid", entryGuid)
            .map { row, _ -> requireNotNull(row.get("cnt", Number::class.java)).toLong() }
            .one()
            .awaitSingle()
        if (existingCount > 0L) {
            return false
        }
        databaseClient.sql(
            "INSERT INTO publishing_rss_entries (feed_id, entry_guid, publication_id, imported_at) " +
                "VALUES (:feedId, :entryGuid, :publicationId, :importedAt)",
        )
            .bind("feedId", UUID.fromString(feedId))
            .bind("entryGuid", entryGuid)
            .bindNullable("publicationId", publicationId?.let(UUID::fromString), UUID::class.java)
            .bind("importedAt", importedAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return true
    }
}

@Repository
class R2dbcChannelPostPlugRepository(private val databaseClient: DatabaseClient) : ChannelPostPlugRepository {

    override suspend fun listByWorkspace(workspaceId: String): List<ChannelPostPlug> = databaseClient.sql(
        "SELECT id, workspace_id, social_account_id, plug_type, config_json, active, created_at " +
            "FROM channel_post_plugs WHERE workspace_id = :workspaceId ORDER BY created_at DESC",
    )
        .bind(AUTO_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .map { row, _ ->
            ChannelPostPlug(
                id = requireNotNull(row.get(AUTO_COL_ID, UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(AUTO_COL_WORKSPACE_ID, UUID::class.java)).toString(),
                socialAccountId = requireNotNull(row.get(AUTO_COL_ACCOUNT_ID, UUID::class.java)).toString(),
                plugType = ChannelPlugType.valueOf(requireNotNull(row.get("plug_type", String::class.java))),
                configJson = requireNotNull(row.get("config_json", String::class.java)),
                active = requireNotNull(row.get(AUTO_COL_ACTIVE, Boolean::class.javaObjectType)),
                createdAt = requireNotNull(row.get(AUTO_COL_CREATED_AT, OffsetDateTime::class.java)).toInstant(),
            )
        }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun create(plug: ChannelPostPlug): ChannelPostPlug {
        databaseClient.sql(
            "INSERT INTO channel_post_plugs " +
                "(id, workspace_id, social_account_id, plug_type, config_json, active, created_at) " +
                "VALUES (:id, :workspaceId, :socialAccountId, :plugType, :configJson, :active, :createdAt)",
        )
            .bind(AUTO_PARAM_ID, UUID.fromString(plug.id))
            .bind(AUTO_PARAM_WORKSPACE_ID, UUID.fromString(plug.workspaceId))
            .bind(AUTO_PARAM_ACCOUNT_ID, UUID.fromString(plug.socialAccountId))
            .bind("plugType", plug.plugType.name)
            .bind("configJson", plug.configJson)
            .bind("active", plug.active)
            .bind("createdAt", plug.createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return plug
    }

    override suspend fun delete(workspaceId: String, id: String): Boolean = databaseClient.sql(
        "DELETE FROM channel_post_plugs WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(AUTO_PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(AUTO_PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0
}
