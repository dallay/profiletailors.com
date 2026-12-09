package com.profiletailors.smp.publishing.domain

import java.time.Duration
import java.time.Instant

data class FollowUpSpec(val bodyText: String, val delayMinutes: Int = 0, val assetIds: List<String> = emptyList())

object PublicationThreadPolicy {
    const val MAX_FOLLOW_UPS = 10
    const val MAX_DELAY_MINUTES = 1440
    private const val MAX_LINKEDIN_FOLLOW_UPS = 3
    val PARENT_PENDING_RECHECK_DELAY: Duration = Duration.ofMinutes(1)

    fun validateFollowUps(provider: SocialProvider, followUps: List<FollowUpSpec>) {
        if (followUps.isEmpty()) {
            return
        }
        val maxAllowed = maxFollowUpsFor(provider)
        if (followUps.size > maxAllowed) {
            throw PublicationValidationException(
                "Provider $provider supports at most $maxAllowed follow-up items.",
            )
        }
        followUps.forEachIndexed { index, item ->
            if (item.bodyText.isBlank() && item.assetIds.isEmpty()) {
                throw PublicationValidationException(
                    "Follow-up item ${index + 1} requires body text or at least one asset.",
                )
            }
            if (item.delayMinutes !in 0..MAX_DELAY_MINUTES) {
                throw PublicationValidationException(
                    "Follow-up item ${index + 1} delayMinutes must be between 0 and $MAX_DELAY_MINUTES.",
                )
            }
        }
    }

    fun maxFollowUpsFor(provider: SocialProvider): Int = when (provider) {
        SocialProvider.LINKEDIN -> MAX_LINKEDIN_FOLLOW_UPS
        SocialProvider.THREADS -> MAX_FOLLOW_UPS
    }

    fun computeChildScheduledAt(previousDueAt: Instant, delayMinutes: Int): Instant =
        previousDueAt.plus(Duration.ofMinutes(delayMinutes.toLong()))
}
