package com.profiletailors.smp.analytics.infrastructure.providers

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.profiletailors.smp.analytics.domain.PostMetricValues

object ProviderMetricsParsers {

    fun parseLinkedInMetrics(json: String, objectMapper: ObjectMapper): PostMetricValues {
        val root = objectMapper.readTree(json)
        val stats = root.path("elements").firstOrNull()?.path("totalShareStatistics") ?: root
        return PostMetricValues(
            impressions = stats.longOrZero("impressionCount"),
            clicks = stats.longOrZero("clickCount"),
            reactions = stats.longOrZero("likeCount"),
            comments = stats.longOrZero("commentCount"),
            shares = stats.longOrZero("shareCount"),
        )
    }

    fun parseThreadsInsights(json: String, objectMapper: ObjectMapper): PostMetricValues {
        val root = objectMapper.readTree(json)
        val byName = root.path("data").associate { entry ->
            val name = entry.path("name").asText("")
            val value = entry.path("values").firstOrNull()?.path("value")?.asLong(0L)
                ?: entry.path("total_value").path("value").asLong(0L)
            name to value
        }
        return PostMetricValues(
            impressions = byName["views"] ?: 0L,
            clicks = 0L,
            reactions = byName["likes"] ?: 0L,
            comments = byName["replies"] ?: 0L,
            shares = (byName["reposts"] ?: 0L) + (byName["quotes"] ?: 0L),
        )
    }

    private fun JsonNode.longOrZero(field: String): Long = path(field).asLong(0L).coerceAtLeast(0L)
}
