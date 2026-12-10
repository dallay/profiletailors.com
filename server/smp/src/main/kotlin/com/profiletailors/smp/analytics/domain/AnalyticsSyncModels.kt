package com.profiletailors.smp.analytics.domain

import java.time.Instant
import java.time.LocalDate

data class PublishedPostTarget(
    val publicationId: String,
    val workspaceId: String,
    val socialAccountId: String,
    val provider: String,
    val externalPublicationId: String,
)

data class PostMetricValues(
    val impressions: Long = 0L,
    val clicks: Long = 0L,
    val reactions: Long = 0L,
    val comments: Long = 0L,
    val shares: Long = 0L,
) {
    val engagements: Long = reactions + comments + shares
}

data class PublicationMetricSnapshot(
    val publicationId: String,
    val workspaceId: String,
    val provider: String,
    val metrics: PostMetricValues,
    val syncedAt: Instant,
)

data class ChannelMetricSnapshot(
    val workspaceId: String,
    val socialAccountId: String,
    val provider: String,
    val snapshotDate: LocalDate,
    val followersCount: Long,
    val followersDelta: Long,
    val syncedAt: Instant,
)

data class AnalyticsSyncSummary(val syncedPosts: Int, val skippedPosts: Int, val syncedAt: Instant)

interface AnalyticsMetricsSnapshotRepository {
    suspend fun findPublishedTargets(workspaceId: String, limit: Int = DEFAULT_SYNC_LIMIT): List<PublishedPostTarget>
    suspend fun upsertPublicationSnapshot(snapshot: PublicationMetricSnapshot)
    suspend fun upsertChannelSnapshot(snapshot: ChannelMetricSnapshot)

    companion object {
        const val DEFAULT_SYNC_LIMIT = 100
    }
}

interface ProviderMetricsAdapter {
    fun supports(provider: String): Boolean
    suspend fun fetchPostMetrics(target: PublishedPostTarget): PostMetricValues?
}
