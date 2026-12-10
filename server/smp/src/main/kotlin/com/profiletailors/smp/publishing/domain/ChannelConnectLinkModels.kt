package com.profiletailors.smp.publishing.domain

import java.time.Duration
import java.time.Instant

data class ChannelConnectLink(
    val id: String,
    val workspaceId: String,
    val provider: SocialProvider,
    val tokenHash: String,
    val expiresAt: Instant,
    val consumedAt: Instant? = null,
    val createdBy: String,
    val createdAt: Instant,
) {
    fun isActiveAt(now: Instant): Boolean = consumedAt == null && expiresAt.isAfter(now)
}

interface ChannelConnectLinkRepository {
    suspend fun create(link: ChannelConnectLink): ChannelConnectLink
    suspend fun findByTokenHash(tokenHash: String): ChannelConnectLink?
    suspend fun consumeByTokenHash(tokenHash: String, consumedAt: Instant): ChannelConnectLink?
}

object ChannelConnectLinkPolicy {
    const val DEFAULT_TTL_HOURS = 24L
    const val MIN_TTL_HOURS = 1L
    const val MAX_TTL_HOURS = 168L

    fun resolveExpiry(now: Instant, expiresInHours: Long?): Instant {
        val hours = expiresInHours ?: DEFAULT_TTL_HOURS
        if (hours !in MIN_TTL_HOURS..MAX_TTL_HOURS) {
            throw PublicationValidationException(
                "Connect link expiration must be between $MIN_TTL_HOURS and $MAX_TTL_HOURS hours.",
            )
        }
        return now.plus(Duration.ofHours(hours))
    }
}
