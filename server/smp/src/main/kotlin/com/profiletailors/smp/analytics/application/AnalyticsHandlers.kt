package com.profiletailors.smp.analytics.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.smp.analytics.domain.AnalyticsMetricsSnapshotRepository
import com.profiletailors.smp.analytics.domain.AnalyticsOverview
import com.profiletailors.smp.analytics.domain.AnalyticsRepository
import com.profiletailors.smp.analytics.domain.AnalyticsSyncSummary
import com.profiletailors.smp.analytics.domain.BestTimesRecommendation
import com.profiletailors.smp.analytics.domain.DateRange
import com.profiletailors.smp.analytics.domain.PostAnalyticsList
import com.profiletailors.smp.analytics.domain.ProviderMetricsAdapter
import com.profiletailors.smp.analytics.domain.PublicationMetricSnapshot
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import com.profiletailors.smp.tenancy.application.requireWorkspaceContext
import java.time.Clock

@Service
internal class GetAnalyticsOverviewHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val analyticsRepository: AnalyticsRepository,
    private val membershipGate: WorkspaceMembershipGate,
) : QueryHandler<GetAnalyticsOverviewQuery, AnalyticsOverview> {
    override suspend fun handle(query: GetAnalyticsOverviewQuery): AnalyticsOverview {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        return analyticsRepository.getOverview(workspaceId, DateRange(query.startDate, query.endDate))
    }
}

@Service
internal class GetPostAnalyticsHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val analyticsRepository: AnalyticsRepository,
    private val membershipGate: WorkspaceMembershipGate,
) : QueryHandler<GetPostAnalyticsQuery, PostAnalyticsList> {
    override suspend fun handle(query: GetPostAnalyticsQuery): PostAnalyticsList {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        return analyticsRepository.getPostAnalytics(
            workspaceId = workspaceId,
            range = DateRange(query.startDate, query.endDate),
            page = query.page,
            size = query.size,
        )
    }
}

@Service
internal class GetBestTimesHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val analyticsRepository: AnalyticsRepository,
    private val membershipGate: WorkspaceMembershipGate,
) : QueryHandler<GetBestTimesQuery, BestTimesRecommendation> {
    override suspend fun handle(query: GetBestTimesQuery): BestTimesRecommendation {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        return analyticsRepository.getBestTimes(workspaceId)
    }
}

@Service
internal class ExportAnalyticsHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val analyticsRepository: AnalyticsRepository,
    private val membershipGate: WorkspaceMembershipGate,
) : CommandWithResultHandler<ExportAnalyticsCommand, ExportAnalyticsResult> {
    override suspend fun handle(command: ExportAnalyticsCommand): ExportAnalyticsResult {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        val posts = analyticsRepository.exportPostAnalytics(
            workspaceId = workspaceId,
            range = DateRange(command.startDate, command.endDate),
        )
        val csv = buildString {
            appendLine("date,platform,title,impressions,clicks,engagements,engagement_rate")
            posts.forEach { post ->
                appendLine(
                    """${post.publishedAt},${post.provider},"${post.title?.replace("\"", "\"\"") ?: ""}",""" +
                        "${post.impressions},${post.clicks},${post.engagements},${post.engagementRate}",
                )
            }
        }
        return ExportAnalyticsResult(csvContent = csv)
    }
}

@Service
internal class SyncAnalyticsHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val membershipGate: WorkspaceMembershipGate,
    private val snapshotRepository: AnalyticsMetricsSnapshotRepository,
    private val providerAdapters: List<ProviderMetricsAdapter>,
    private val clock: Clock,
) : CommandWithResultHandler<SyncAnalyticsCommand, AnalyticsSyncSummary> {
    override suspend fun handle(command: SyncAnalyticsCommand): AnalyticsSyncSummary {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        val targets = snapshotRepository.findPublishedTargets(workspaceId)
        val now = clock.instant()
        var syncedPosts = 0
        var skippedPosts = 0

        for (target in targets) {
            val adapter = providerAdapters.firstOrNull { it.supports(target.provider) }
            val metrics = adapter?.fetchPostMetrics(target)
            if (metrics == null) {
                skippedPosts += 1
            } else {
                snapshotRepository.upsertPublicationSnapshot(
                    PublicationMetricSnapshot(
                        publicationId = target.publicationId,
                        workspaceId = target.workspaceId,
                        provider = target.provider,
                        metrics = metrics,
                        syncedAt = now,
                    ),
                )
                syncedPosts += 1
            }
        }

        return AnalyticsSyncSummary(
            syncedPosts = syncedPosts,
            skippedPosts = skippedPosts,
            syncedAt = now,
        )
    }
}
