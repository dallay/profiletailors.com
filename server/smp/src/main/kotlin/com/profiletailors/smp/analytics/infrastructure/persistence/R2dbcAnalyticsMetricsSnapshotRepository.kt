package com.profiletailors.smp.analytics.infrastructure.persistence

import com.profiletailors.smp.analytics.domain.AnalyticsMetricsSnapshotRepository
import com.profiletailors.smp.analytics.domain.ChannelMetricSnapshot
import com.profiletailors.smp.analytics.domain.PublicationMetricSnapshot
import com.profiletailors.smp.analytics.domain.PublishedPostTarget
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.util.UUID

private const val PARAM_WORKSPACE_ID = "workspaceId"
private const val PARAM_PUBLICATION_ID = "publicationId"
private const val PARAM_ACCOUNT_ID = "socialAccountId"
private const val PARAM_PROVIDER = "provider"
private const val PARAM_SYNCED_AT = "syncedAt"

@Repository
internal class R2dbcAnalyticsMetricsSnapshotRepository(private val databaseClient: DatabaseClient) :
    AnalyticsMetricsSnapshotRepository {

    override suspend fun findPublishedTargets(workspaceId: String, limit: Int): List<PublishedPostTarget> =
        databaseClient.sql(
            """
            SELECT id, workspace_id, social_account_id, provider, external_publication_id
            FROM publications
            WHERE workspace_id = :workspaceId
              AND status = 'PUBLISHED'
              AND external_publication_id IS NOT NULL
            ORDER BY published_at DESC
            LIMIT :limit
            """.trimIndent(),
        )
            .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
            .bind("limit", limit)
            .map { row, _ ->
                PublishedPostTarget(
                    publicationId = requireNotNull(row.get("id", UUID::class.java)).toString(),
                    workspaceId = requireNotNull(row.get("workspace_id", UUID::class.java)).toString(),
                    socialAccountId = requireNotNull(row.get("social_account_id", UUID::class.java)).toString(),
                    provider = requireNotNull(row.get("provider", String::class.java)),
                    externalPublicationId = requireNotNull(row.get("external_publication_id", String::class.java)),
                )
            }
            .all()
            .collectList()
            .awaitSingle()

    override suspend fun upsertPublicationSnapshot(snapshot: PublicationMetricSnapshot) {
        val publicationUuid = UUID.fromString(snapshot.publicationId)
        val workspaceUuid = UUID.fromString(snapshot.workspaceId)
        val updated = databaseClient.sql(
            """
            UPDATE publication_metric_snapshots
            SET impressions = :impressions,
                clicks = :clicks,
                reactions = :reactions,
                comments = :comments,
                shares = :shares,
                engagements = :engagements,
                synced_at = :syncedAt
            WHERE publication_id = :publicationId AND workspace_id = :workspaceId
            """.trimIndent(),
        )
            .bind("impressions", snapshot.metrics.impressions)
            .bind("clicks", snapshot.metrics.clicks)
            .bind("reactions", snapshot.metrics.reactions)
            .bind("comments", snapshot.metrics.comments)
            .bind("shares", snapshot.metrics.shares)
            .bind("engagements", snapshot.metrics.engagements)
            .bind(PARAM_SYNCED_AT, snapshot.syncedAt)
            .bind(PARAM_PUBLICATION_ID, publicationUuid)
            .bind(PARAM_WORKSPACE_ID, workspaceUuid)
            .fetch()
            .rowsUpdated()
            .awaitSingle()

        if (updated == 0L) {
            databaseClient.sql(
                """
                INSERT INTO publication_metric_snapshots
                    (publication_id, workspace_id, provider, impressions, clicks, reactions,
                     comments, shares, engagements, synced_at)
                VALUES
                    (:publicationId, :workspaceId, :provider, :impressions, :clicks, :reactions,
                     :comments, :shares, :engagements, :syncedAt)
                """.trimIndent(),
            )
                .bind(PARAM_PUBLICATION_ID, publicationUuid)
                .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                .bind(PARAM_PROVIDER, snapshot.provider)
                .bind("impressions", snapshot.metrics.impressions)
                .bind("clicks", snapshot.metrics.clicks)
                .bind("reactions", snapshot.metrics.reactions)
                .bind("comments", snapshot.metrics.comments)
                .bind("shares", snapshot.metrics.shares)
                .bind("engagements", snapshot.metrics.engagements)
                .bind(PARAM_SYNCED_AT, snapshot.syncedAt)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
        }
    }

    override suspend fun upsertChannelSnapshot(snapshot: ChannelMetricSnapshot) {
        val workspaceUuid = UUID.fromString(snapshot.workspaceId)
        val accountUuid = UUID.fromString(snapshot.socialAccountId)
        val updated = databaseClient.sql(
            """
            UPDATE channel_metric_snapshots
            SET followers_count = :followersCount,
                followers_delta = :followersDelta,
                synced_at = :syncedAt
            WHERE social_account_id = :socialAccountId AND snapshot_date = :snapshotDate
            """.trimIndent(),
        )
            .bind("followersCount", snapshot.followersCount)
            .bind("followersDelta", snapshot.followersDelta)
            .bind(PARAM_SYNCED_AT, snapshot.syncedAt)
            .bind(PARAM_ACCOUNT_ID, accountUuid)
            .bind("snapshotDate", snapshot.snapshotDate)
            .fetch()
            .rowsUpdated()
            .awaitSingle()

        if (updated == 0L) {
            databaseClient.sql(
                """
                INSERT INTO channel_metric_snapshots
                    (id, workspace_id, social_account_id, provider, snapshot_date,
                     followers_count, followers_delta, synced_at)
                VALUES
                    (:id, :workspaceId, :socialAccountId, :provider, :snapshotDate,
                     :followersCount, :followersDelta, :syncedAt)
                """.trimIndent(),
            )
                .bind("id", UUID.randomUUID())
                .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                .bind(PARAM_ACCOUNT_ID, accountUuid)
                .bind(PARAM_PROVIDER, snapshot.provider)
                .bind("snapshotDate", snapshot.snapshotDate)
                .bind("followersCount", snapshot.followersCount)
                .bind("followersDelta", snapshot.followersDelta)
                .bind(PARAM_SYNCED_AT, snapshot.syncedAt)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
        }
    }
}
