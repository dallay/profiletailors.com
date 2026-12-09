package com.profiletailors.smp.publishing.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant

class PublicationThreadPolicyTest {

    @Test
    fun `validateFollowUps accepts valid LinkedIn and Threads follow-up chains`() {
        PublicationThreadPolicy.validateFollowUps(
            SocialProvider.LINKEDIN,
            listOf(FollowUpSpec(bodyText = "Link in first comment", delayMinutes = 5)),
        )
        PublicationThreadPolicy.validateFollowUps(
            SocialProvider.THREADS,
            listOf(
                FollowUpSpec(bodyText = "Part 2", delayMinutes = 0),
                FollowUpSpec(bodyText = "Part 3", delayMinutes = 15),
            ),
        )
    }

    @Test
    fun `validateFollowUps rejects empty items, invalid delays, and exceeding provider limit`() {
        assertThrows(PublicationValidationException::class.java) {
            PublicationThreadPolicy.validateFollowUps(
                SocialProvider.LINKEDIN,
                listOf(FollowUpSpec(bodyText = "   ", delayMinutes = 0)),
            )
        }
        assertThrows(PublicationValidationException::class.java) {
            PublicationThreadPolicy.validateFollowUps(
                SocialProvider.THREADS,
                listOf(FollowUpSpec(bodyText = "Invalid delay", delayMinutes = -1)),
            )
        }
        assertThrows(PublicationValidationException::class.java) {
            PublicationThreadPolicy.validateFollowUps(
                SocialProvider.THREADS,
                listOf(FollowUpSpec(bodyText = "Too long delay", delayMinutes = 2000)),
            )
        }
        val tooManyForLinkedIn = (1..4).map { FollowUpSpec(bodyText = "Comment $it", delayMinutes = 1) }
        assertThrows(PublicationValidationException::class.java) {
            PublicationThreadPolicy.validateFollowUps(SocialProvider.LINKEDIN, tooManyForLinkedIn)
        }
    }

    @Test
    fun `computeChildScheduledAt adds delay minutes to parent timestamp`() {
        val parentAt = Instant.parse("2026-07-06T09:00:00Z")

        val childAt = PublicationThreadPolicy.computeChildScheduledAt(parentAt, 15)

        assertEquals(Instant.parse("2026-07-06T09:15:00Z"), childAt)
    }
}
