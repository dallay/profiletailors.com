package com.profiletailors.smp.publishing.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

class ChannelPostingSlotPolicyTest {

    @Test
    fun `normalizeSlots deduplicates, truncates seconds, and sorts by day and time`() {
        val slots = listOf(
            ChannelPostingSlot(DayOfWeek.WEDNESDAY, LocalTime.of(14, 30, 45)),
            ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0, 12)),
            ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0, 0)),
            ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(8, 15, 0)),
        )

        val normalized = ChannelPostingSlotPolicy.normalizeSlots(slots)

        assertEquals(
            listOf(
                ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(8, 15)),
                ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0)),
                ChannelPostingSlot(DayOfWeek.WEDNESDAY, LocalTime.of(14, 30)),
            ),
            normalized,
        )
    }

    @Test
    fun `validateTimezone rejects blank and unknown timezones`() {
        assertThrows(PublicationValidationException::class.java) {
            ChannelPostingSlotPolicy.validateTimezone(" ")
        }
        assertThrows(PublicationValidationException::class.java) {
            ChannelPostingSlotPolicy.validateTimezone("Mars/Olympus")
        }
    }

    @Test
    fun `resolveNextSlot returns null when schedule has no slots`() {
        val schedule = ChannelPostingSchedule(
            workspaceId = WORKSPACE_ID,
            socialAccountId = ACCOUNT_ID,
            timezone = "UTC",
            slots = emptyList(),
        )

        val result = ChannelPostingSlotPolicy.resolveNextSlot(
            schedule = schedule,
            occupiedInstants = emptyList(),
            after = Instant.parse("2026-07-06T08:00:00Z"),
        )

        assertNull(result)
    }

    @Test
    fun `resolveNextSlot skips past and occupied slots and respects channel timezone`() {
        val schedule = ChannelPostingSchedule(
            workspaceId = WORKSPACE_ID,
            socialAccountId = ACCOUNT_ID,
            timezone = "Europe/Madrid",
            slots = listOf(
                ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0)),
                ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(12, 0)),
                ChannelPostingSlot(DayOfWeek.TUESDAY, LocalTime.of(10, 0)),
            ),
        )
        val after = Instant.parse("2026-07-06T07:30:00Z")
        val occupiedMondayNoonMadrid = Instant.parse("2026-07-06T10:00:00Z")

        val nextSlot = ChannelPostingSlotPolicy.resolveNextSlot(
            schedule = schedule,
            occupiedInstants = listOf(occupiedMondayNoonMadrid),
            after = after,
        )

        assertEquals(Instant.parse("2026-07-07T08:00:00Z"), nextSlot)
    }

    @Test
    fun `resolveNextSlot wraps to next week when all slots this week are occupied`() {
        val schedule = ChannelPostingSchedule(
            workspaceId = WORKSPACE_ID,
            socialAccountId = ACCOUNT_ID,
            timezone = "UTC",
            slots = listOf(ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0))),
        )
        val after = Instant.parse("2026-07-06T08:00:00Z")
        val firstMondaySlot = Instant.parse("2026-07-06T09:00:00Z")

        val nextSlot = ChannelPostingSlotPolicy.resolveNextSlot(
            schedule = schedule,
            occupiedInstants = listOf(firstMondaySlot),
            after = after,
        )

        assertEquals(Instant.parse("2026-07-13T09:00:00Z"), nextSlot)
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val ACCOUNT_ID = "22222222-2222-2222-2222-222222222222"
    }
}
