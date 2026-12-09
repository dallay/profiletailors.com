package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.ChannelPostingScheduleResult
import com.profiletailors.smp.publishing.application.ChannelPostingSlotInput
import com.profiletailors.smp.publishing.application.ChannelPostingSlotView
import com.profiletailors.smp.publishing.application.GetChannelPostingScheduleQuery
import com.profiletailors.smp.publishing.application.NextSlotResult
import com.profiletailors.smp.publishing.application.ResolveNextSlotQuery
import com.profiletailors.smp.publishing.application.UpdateChannelPostingScheduleCommand
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

class ChannelPostingSlotsControllerTest {

    @Test
    fun `getPostingSlots delegates to mediator`() = runTest {
        val mediator = mockk<Mediator>()
        val expected = ChannelPostingScheduleResult(
            socialAccountId = CHANNEL_ID,
            timezone = "UTC",
            slots = listOf(ChannelPostingSlotView(DayOfWeek.MONDAY, "09:00")),
            updatedAt = Instant.parse("2026-07-06T08:00:00Z"),
        )
        coEvery {
            mediator.send<GetChannelPostingScheduleQuery, ChannelPostingScheduleResult>(any())
        } returns expected

        val response = ChannelPostingSlotsController(mediator).getPostingSlots(CHANNEL_ID)

        assertEquals(CHANNEL_ID, response.socialAccountId)
        assertEquals("UTC", response.timezone)
        assertEquals(expected.slots, response.slots)
    }

    @Test
    fun `updatePostingSlots parses HHmm times and sends command`() = runTest {
        val mediator = mockk<Mediator>()
        val expected = ChannelPostingScheduleResult(
            socialAccountId = CHANNEL_ID,
            timezone = "Europe/Madrid",
            slots = listOf(ChannelPostingSlotView(DayOfWeek.WEDNESDAY, "14:30")),
            updatedAt = Instant.parse("2026-07-06T08:00:00Z"),
        )
        coEvery {
            mediator.send<UpdateChannelPostingScheduleCommand, ChannelPostingScheduleResult>(any())
        } returns expected

        val response = ChannelPostingSlotsController(mediator).updatePostingSlots(
            CHANNEL_ID,
            UpdateChannelPostingSlotsRequest(
                timezone = "Europe/Madrid",
                slots = listOf(ChannelPostingSlotRequest(DayOfWeek.WEDNESDAY, "14:30")),
            ),
        )

        assertEquals("Europe/Madrid", response.timezone)
        coVerify {
            mediator.send<UpdateChannelPostingScheduleCommand, ChannelPostingScheduleResult>(
                UpdateChannelPostingScheduleCommand(
                    socialAccountId = CHANNEL_ID,
                    timezone = "Europe/Madrid",
                    slots = listOf(ChannelPostingSlotInput(DayOfWeek.WEDNESDAY, LocalTime.of(14, 30))),
                ),
            )
        }
    }

    @Test
    fun `updatePostingSlots rejects malformed slot times`() {
        val mediator = mockk<Mediator>()
        assertThrows(PublicationValidationException::class.java) {
            runTest {
                ChannelPostingSlotsController(mediator).updatePostingSlots(
                    CHANNEL_ID,
                    UpdateChannelPostingSlotsRequest(
                        timezone = "UTC",
                        slots = listOf(ChannelPostingSlotRequest(DayOfWeek.MONDAY, "25:99")),
                    ),
                )
            }
        }
    }

    @Test
    fun `resolveNextSlot delegates to mediator`() = runTest {
        val mediator = mockk<Mediator>()
        val after = Instant.parse("2026-07-06T08:00:00Z")
        val nextSlot = Instant.parse("2026-07-06T09:00:00Z")
        coEvery {
            mediator.send<ResolveNextSlotQuery, NextSlotResult>(any())
        } returns NextSlotResult(
            socialAccountId = CHANNEL_ID,
            timezone = "UTC",
            nextSlotAt = nextSlot,
            hasConfiguredSlots = true,
        )

        val response = ChannelPostingSlotsController(mediator).resolveNextSlot(CHANNEL_ID, after)

        assertEquals(nextSlot, response.nextSlotAt)
        assertEquals(true, response.hasConfiguredSlots)
        coVerify {
            mediator.send<ResolveNextSlotQuery, NextSlotResult>(
                ResolveNextSlotQuery(socialAccountId = CHANNEL_ID, after = after),
            )
        }
    }

    private companion object {
        const val CHANNEL_ID = "22222222-2222-2222-2222-222222222222"
    }
}
