package com.profiletailors.smp.analytics.infrastructure.persistence

import com.profiletailors.smp.analytics.domain.AnalyticsOverview
import com.profiletailors.smp.analytics.domain.AnalyticsRepository
import com.profiletailors.smp.analytics.domain.BestTimeSlot
import com.profiletailors.smp.analytics.domain.BestTimesRecommendation
import com.profiletailors.smp.analytics.domain.DailyMetric
import com.profiletailors.smp.analytics.domain.DateRange
import com.profiletailors.smp.analytics.domain.PostAnalyticsList
import com.profiletailors.smp.analytics.domain.PostAnalyticsSummary
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.util.UUID
import kotlin.math.roundToInt

private const val PERCENTAGE_SCALE = 100
private const val ROUNDING_FACTOR = 100
private const val DATE_PREFIX_LENGTH = 10

@Repository
internal class R2dbcAnalyticsRepository(private val databaseClient: DatabaseClient) : AnalyticsRepository {

    override suspend fun getOverview(workspaceId: String, range: DateRange): AnalyticsOverview {
        val posts = fetchPublishedPosts(workspaceId, range)
        val totalImpressions = posts.sumOf { it.impressions }
        val totalEngagements = posts.sumOf { it.engagements }
        val totalClicks = posts.sumOf { it.clicks }
        val engagementRate = if (totalImpressions > 0) {
            totalEngagements.toDouble() / totalImpressions * PERCENTAGE_SCALE
        } else {
            0.0
        }
        val ctr = if (totalImpressions > 0) {
            totalClicks.toDouble() / totalImpressions * PERCENTAGE_SCALE
        } else {
            0.0
        }
        val dailyMetrics = aggregateDailyMetrics(posts, range)
        val newFollowers = fetchNewFollowers(workspaceId, range)
        return AnalyticsOverview(
            period = range,
            totalImpressions = totalImpressions,
            totalEngagements = totalEngagements,
            engagementRate = engagementRate.roundTo2(),
            totalClicks = totalClicks,
            newFollowers = newFollowers,
            clickThroughRate = ctr.roundTo2(),
            dailyMetrics = dailyMetrics,
        )
    }

    override suspend fun getPostAnalytics(
        workspaceId: String,
        range: DateRange,
        page: Int,
        size: Int,
    ): PostAnalyticsList {
        val all = fetchPublishedPosts(workspaceId, range)
        val total = all.size
        val paged = all.drop(page * size).take(size)
        return PostAnalyticsList(posts = paged, total = total, page = page, size = size)
    }

    override suspend fun getBestTimes(workspaceId: String): BestTimesRecommendation {
        val slots = databaseClient.sql(
            """
            SELECT EXTRACT(DOW FROM p.published_at AT TIME ZONE 'UTC') AS day_of_week,
                   EXTRACT(HOUR FROM p.published_at AT TIME ZONE 'UTC') AS hour,
                   COUNT(*) + COALESCE(SUM(s.engagements), 0) AS post_count
            FROM publications p
            LEFT JOIN publication_metric_snapshots s ON s.publication_id = p.id
            WHERE p.workspace_id = :workspaceId
              AND p.status = 'PUBLISHED'
              AND p.published_at IS NOT NULL
            GROUP BY day_of_week, hour
            ORDER BY post_count DESC
            LIMIT 10
            """.trimIndent(),
        )
            .bind("workspaceId", UUID.fromString(workspaceId))
            .fetch()
            .all()
            .map { row ->
                BestTimeSlot(
                    dayOfWeek = (row["day_of_week"] as? Number)?.toInt() ?: 0,
                    hour = (row["hour"] as? Number)?.toInt() ?: 0,
                    score = (row["post_count"] as? Number)?.toDouble() ?: 0.0,
                )
            }
            .collectList()
            .awaitSingle()
        return BestTimesRecommendation(slots = slots)
    }

    override suspend fun exportPostAnalytics(workspaceId: String, range: DateRange): List<PostAnalyticsSummary> =
        fetchPublishedPosts(workspaceId, range)

    private suspend fun fetchNewFollowers(workspaceId: String, range: DateRange): Long = databaseClient.sql(
        """
        SELECT COALESCE(SUM(followers_delta), 0) AS total_delta
        FROM channel_metric_snapshots
        WHERE workspace_id = :workspaceId
          AND snapshot_date >= :startDate
          AND snapshot_date <= :endDate
        """.trimIndent(),
    )
        .bind("workspaceId", UUID.fromString(workspaceId))
        .bind("startDate", range.startDate)
        .bind("endDate", range.endDate)
        .fetch()
        .one()
        .map { row -> (row["total_delta"] as? Number)?.toLong() ?: 0L }
        .defaultIfEmpty(0L)
        .awaitSingle()

    private suspend fun fetchPublishedPosts(workspaceId: String, range: DateRange): List<PostAnalyticsSummary> =
        databaseClient.sql(
            """
            SELECT p.id, p.title, p.body_text, p.provider, p.published_at,
                   COALESCE(s.impressions, 0) AS impressions,
                   COALESCE(s.clicks, 0) AS clicks,
                   COALESCE(s.engagements, 0) AS engagements,
                   COALESCE(s.reactions, 0) AS reactions,
                   COALESCE(s.comments, 0) AS comments,
                   COALESCE(s.shares, 0) AS shares
            FROM publications p
            LEFT JOIN publication_metric_snapshots s ON s.publication_id = p.id
            WHERE p.workspace_id = :workspaceId
              AND p.status = 'PUBLISHED'
              AND p.published_at >= :startDate
              AND p.published_at < :endDate
            ORDER BY p.published_at DESC
            """.trimIndent(),
        )
            .bind("workspaceId", UUID.fromString(workspaceId))
            .bind("startDate", range.startDate.atStartOfDay())
            .bind("endDate", range.endDate.plusDays(1).atStartOfDay())
            .fetch()
            .all()
            .map { row -> row.toPostAnalyticsSummary() }
            .collectList()
            .awaitSingle()

    private fun Map<String, Any>.toPostAnalyticsSummary(): PostAnalyticsSummary {
        val publishedAt = this["published_at"]
        val publishedAtStr = when (publishedAt) {
            is OffsetDateTime -> publishedAt.toInstant().toString()
            else -> publishedAt?.toString() ?: ""
        }
        val impressions = (this["impressions"] as? Number)?.toLong() ?: 0L
        val clicks = (this["clicks"] as? Number)?.toLong() ?: 0L
        val engagements = (this["engagements"] as? Number)?.toLong() ?: 0L
        val reactions = (this["reactions"] as? Number)?.toLong() ?: 0L
        val comments = (this["comments"] as? Number)?.toLong() ?: 0L
        val shares = (this["shares"] as? Number)?.toLong() ?: 0L
        val engagementRate = if (impressions > 0L) {
            (engagements.toDouble() / impressions * PERCENTAGE_SCALE).roundTo2()
        } else {
            0.0
        }
        return PostAnalyticsSummary(
            postId = this["id"]?.toString() ?: "",
            title = this["title"]?.toString(),
            bodyText = this["body_text"]?.toString(),
            provider = this["provider"]?.toString() ?: "",
            publishedAt = publishedAtStr,
            impressions = impressions,
            clicks = clicks,
            engagements = engagements,
            reactions = reactions,
            comments = comments,
            shares = shares,
            engagementRate = engagementRate,
        )
    }

    private fun aggregateDailyMetrics(posts: List<PostAnalyticsSummary>, range: DateRange): List<DailyMetric> {
        val byDate = posts.groupBy { it.publishedAt.take(DATE_PREFIX_LENGTH) }
        return generateSequence(range.startDate) { d ->
            if (d < range.endDate) d.plusDays(1) else null
        }.map { date ->
            val dateStr = date.toString()
            val dayPosts = byDate[dateStr] ?: emptyList()
            DailyMetric(
                date = date,
                impressions = dayPosts.sumOf { it.impressions },
                engagements = dayPosts.sumOf { it.engagements },
                clicks = dayPosts.sumOf { it.clicks },
            )
        }.toList()
    }
}

private fun Double.roundTo2(): Double = (this * ROUNDING_FACTOR).roundToInt() / ROUNDING_FACTOR.toDouble()
