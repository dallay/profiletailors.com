package com.profiletailors.smp.publishing.application

import com.profiletailors.smp.publishing.domain.ChannelPostingSchedule
import com.profiletailors.smp.publishing.domain.ChannelPostingSlot
import com.profiletailors.smp.publishing.domain.ChannelPostingSlotRepository
import com.profiletailors.smp.publishing.domain.PublicationDraft
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationStatus
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.ScheduleMode
import com.profiletailors.smp.publishing.domain.SocialAccount
import com.profiletailors.smp.publishing.domain.SocialAccountKind
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import com.profiletailors.smp.publishing.domain.SocialConnectionStatus
import com.profiletailors.smp.publishing.domain.SocialProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

class ChannelPostingSlotHandlersTest {

    private val workspaceAccess = mockk<PublishingWorkspaceAccess>()
    private val socialAccountRepository = mockk<SocialAccountRepository>()
    private val slotRepository = mockk<ChannelPostingSlotRepository>()
    private val publicationRepository = mockk<PublicationRepository>()
    private val fixedClock = Clock.fixed(Instant.parse("2026-07-06T08:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `get schedule returns default UTC empty schedule when none saved`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { socialAccountRepository.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns activeAccount
        coEvery { slotRepository.findByWorkspaceAndAccount(WORKSPACE_ID, ACCOUNT_ID) } returns null

        val result = GetChannelPostingScheduleHandler(
            workspaceAccess,
            socialAccountRepository,
            slotRepository,
        ).handle(GetChannelPostingScheduleQuery(ACCOUNT_ID))

        assertEquals(ACCOUNT_ID, result.socialAccountId)
        assertEquals("UTC", result.timezone)
        assertTrue(result.slots.isEmpty())
        assertNull(result.updatedAt)
    }

    @Test
    fun `update schedule normalizes and persists slots`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { socialAccountRepository.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns activeAccount
        coEvery { slotRepository.replaceSchedule(any()) } answers { firstArg() }

        val result = UpdateChannelPostingScheduleHandler(
            workspaceAccess,
            socialAccountRepository,
            slotRepository,
            fixedClock,
        ).handle(
            UpdateChannelPostingScheduleCommand(
                socialAccountId = ACCOUNT_ID,
                timezone = "Europe/Madrid",
                slots = listOf(
                    ChannelPostingSlotInput(DayOfWeek.TUESDAY, LocalTime.of(15, 30)),
                    ChannelPostingSlotInput(DayOfWeek.MONDAY, LocalTime.of(9, 0)),
                ),
            ),
        )

        assertEquals("Europe/Madrid", result.timezone)
        assertEquals(
            listOf(
                ChannelPostingSlotView(DayOfWeek.MONDAY, "09:00"),
                ChannelPostingSlotView(DayOfWeek.TUESDAY, "15:30"),
            ),
            result.slots,
        )
        coVerify { slotRepository.replaceSchedule(any()) }
    }

    @Test
    fun `resolve next slot skips occupied publication times and ignores past after parameter`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { socialAccountRepository.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns activeAccount
        coEvery { slotRepository.findByWorkspaceAndAccount(WORKSPACE_ID, ACCOUNT_ID) } returns ChannelPostingSchedule(
            workspaceId = WORKSPACE_ID,
            socialAccountId = ACCOUNT_ID,
            timezone = "UTC",
            slots = listOf(
                ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(9, 0)),
                ChannelPostingSlot(DayOfWeek.MONDAY, LocalTime.of(14, 0)),
            ),
        )
        coEvery {
            publicationRepository.findInDateRange(
                workspaceId = WORKSPACE_ID,
                from = any(),
                to = any(),
                statuses = any(),
                socialAccountIds = setOf(ACCOUNT_ID),
                hydrateAssets = false,
            )
        } returns listOf(
            PublicationDraft(
                id = "33333333-3333-3333-3333-333333333333",
                workspaceId = WORKSPACE_ID,
                authorPrincipalId = "44444444-4444-4444-4444-444444444444",
                provider = SocialProvider.LINKEDIN,
                socialAccountId = ACCOUNT_ID,
                status = PublicationStatus.SCHEDULED,
                scheduleMode = ScheduleMode.SCHEDULED_AT,
                priority = false,
                bodyText = "Occupied slot",
                scheduledFor = Instant.parse("2026-07-06T09:00:00Z"),
            ),
        )

        val resolver = ChannelNextSlotResolver(slotRepository, publicationRepository)
        val result = ResolveNextSlotHandler(
            workspaceAccess,
            socialAccountRepository,
            resolver,
            fixedClock,
        ).handle(
            ResolveNextSlotQuery(
                socialAccountId = ACCOUNT_ID,
                after = Instant.parse("2026-07-01T00:00:00Z"),
            ),
        )

        assertTrue(result.hasConfiguredSlots)
        assertEquals(Instant.parse("2026-07-06T14:00:00Z"), result.nextSlotAt)
    }

    @Test
    fun `resolve next slot returns hasConfiguredSlots false when channel has no schedule`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { socialAccountRepository.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns activeAccount
        coEvery { slotRepository.findByWorkspaceAndAccount(WORKSPACE_ID, ACCOUNT_ID) } returns null

        val resolver = ChannelNextSlotResolver(slotRepository, publicationRepository)
        val result = ResolveNextSlotHandler(
            workspaceAccess,
            socialAccountRepository,
            resolver,
            fixedClock,
        ).handle(ResolveNextSlotQuery(socialAccountId = ACCOUNT_ID))

        assertFalse(result.hasConfiguredSlots)
        assertNull(result.nextSlotAt)
    }

    @Test
    fun `handlers reject social accounts outside active workspace`() {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { socialAccountRepository.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns null

        assertThrows(PublicationValidationException::class.java) {
            runTest {
                GetChannelPostingScheduleHandler(
                    workspaceAccess,
                    socialAccountRepository,
                    slotRepository,
                ).handle(GetChannelPostingScheduleQuery(ACCOUNT_ID))
            }
        }
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val ACCOUNT_ID = "22222222-2222-2222-2222-222222222222"
        val activeAccount = SocialAccount(
            id = ACCOUNT_ID,
            workspaceId = WORKSPACE_ID,
            socialConnectionId = "55555555-5555-5555-5555-555555555555",
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "urn:li:person:abc",
            displayName = "Profile Tailors",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            status = SocialConnectionStatus.ACTIVE,
        )
    }
}
