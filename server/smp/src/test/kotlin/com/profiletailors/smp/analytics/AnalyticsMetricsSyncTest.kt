package com.profiletailors.smp.analytics

import com.fasterxml.jackson.databind.ObjectMapper
import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.common.domain.context.ResourceContext
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.common.domain.context.ResourceContextType
import com.profiletailors.smp.analytics.application.SyncAnalyticsCommand
import com.profiletailors.smp.analytics.application.SyncAnalyticsHandler
import com.profiletailors.smp.analytics.domain.AnalyticsMetricsSnapshotRepository
import com.profiletailors.smp.analytics.domain.AnalyticsSyncSummary
import com.profiletailors.smp.analytics.domain.PostMetricValues
import com.profiletailors.smp.analytics.domain.ProviderMetricsAdapter
import com.profiletailors.smp.analytics.domain.PublicationMetricSnapshot
import com.profiletailors.smp.analytics.domain.PublishedPostTarget
import com.profiletailors.smp.analytics.infrastructure.http.AnalyticsController
import com.profiletailors.smp.analytics.infrastructure.providers.ProviderMetricsParsers
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class AnalyticsMetricsSyncTest {

    private val objectMapper = ObjectMapper()
    private val fixedClock = Clock.fixed(Instant.parse("2026-07-06T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `parses LinkedIn totalShareStatistics payload into PostMetricValues`() {
        val json = """
            {
              "elements": [
                {
                  "totalShareStatistics": {
                    "impressionCount": 1420,
                    "clickCount": 87,
                    "likeCount": 54,
                    "commentCount": 12,
                    "shareCount": 9
                  }
                }
              ]
            }
        """.trimIndent()

        val metrics = ProviderMetricsParsers.parseLinkedInMetrics(json, objectMapper)

        assertEquals(1420L, metrics.impressions)
        assertEquals(87L, metrics.clicks)
        assertEquals(54L, metrics.reactions)
        assertEquals(12L, metrics.comments)
        assertEquals(9L, metrics.shares)
        assertEquals(75L, metrics.engagements)
    }

    @Test
    fun `parses Threads insights payload into PostMetricValues`() {
        val json = """
            {
              "data": [
                { "name": "views", "values": [{ "value": 980 }] },
                { "name": "likes", "values": [{ "value": 42 }] },
                { "name": "replies", "values": [{ "value": 6 }] },
                { "name": "reposts", "values": [{ "value": 3 }] },
                { "name": "quotes", "values": [{ "value": 2 }] }
              ]
            }
        """.trimIndent()

        val metrics = ProviderMetricsParsers.parseThreadsInsights(json, objectMapper)

        assertEquals(980L, metrics.impressions)
        assertEquals(42L, metrics.reactions)
        assertEquals(6L, metrics.comments)
        assertEquals(5L, metrics.shares)
        assertEquals(53L, metrics.engagements)
    }

    @Test
    fun `sync handler persists snapshots for supported providers and skips unsupported ones`() = runTest {
        val resourceContextProvider = mockk<ResourceContextProvider>()
        val membershipGate = mockk<WorkspaceMembershipGate>(relaxed = true)
        val snapshotRepository = mockk<AnalyticsMetricsSnapshotRepository>()
        val linkedInAdapter = object : ProviderMetricsAdapter {
            override fun supports(provider: String): Boolean = provider == "LINKEDIN"
            override suspend fun fetchPostMetrics(target: PublishedPostTarget): PostMetricValues =
                PostMetricValues(impressions = 500, clicks = 20, reactions = 15, comments = 5, shares = 2)
        }
        val persistedSlot = slot<PublicationMetricSnapshot>()

        coEvery { resourceContextProvider.require() } returns ResourceContext(
            type = ResourceContextType.WORKSPACE,
            workspaceId = WORKSPACE_ID,
        )
        coEvery { snapshotRepository.findPublishedTargets(WORKSPACE_ID) } returns listOf(
            PublishedPostTarget("p1", WORKSPACE_ID, "a1", "LINKEDIN", "urn:li:share:1"),
            PublishedPostTarget("p2", WORKSPACE_ID, "a2", "THREADS", "thr-1"),
        )
        coEvery { snapshotRepository.upsertPublicationSnapshot(capture(persistedSlot)) } returns Unit

        val summary = SyncAnalyticsHandler(
            resourceContextProvider = resourceContextProvider,
            membershipGate = membershipGate,
            snapshotRepository = snapshotRepository,
            providerAdapters = listOf(linkedInAdapter),
            clock = fixedClock,
        ).handle(SyncAnalyticsCommand)

        assertEquals(1, summary.syncedPosts)
        assertEquals(1, summary.skippedPosts)
        assertEquals(500L, persistedSlot.captured.metrics.impressions)
        assertEquals(22L, persistedSlot.captured.metrics.engagements)
        coVerify(exactly = 1) { snapshotRepository.upsertPublicationSnapshot(any()) }
    }

    @Test
    fun `controller syncMetrics delegates to mediator`() = runTest {
        val mediator = mockk<Mediator>()
        val expected = AnalyticsSyncSummary(syncedPosts = 3, skippedPosts = 0, syncedAt = fixedClock.instant())
        coEvery { mediator.send<SyncAnalyticsCommand, AnalyticsSyncSummary>(SyncAnalyticsCommand) } returns expected

        val result = AnalyticsController(mediator).syncMetrics()

        assertEquals(expected, result)
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
    }
}
