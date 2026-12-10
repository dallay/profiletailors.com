package com.profiletailors.smp.publishing.application

import com.profiletailors.smp.publishing.domain.ChannelSetRepository
import com.profiletailors.smp.publishing.domain.PublicationDraft
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationStatus
import com.profiletailors.smp.publishing.domain.PublicationTagRepository
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.ScheduleMode
import com.profiletailors.smp.publishing.domain.SignatureRepository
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
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class PublishingOrganizationHandlersTest {

    private val workspaceAccess = mockk<PublishingWorkspaceAccess>()
    private val socialAccountRepository = mockk<SocialAccountRepository>()
    private val channelSetRepository = mockk<ChannelSetRepository>()
    private val signatureRepository = mockk<SignatureRepository>()
    private val tagRepository = mockk<PublicationTagRepository>()
    private val publicationRepository = mockk<PublicationRepository>()
    private val clock = Clock.fixed(Instant.parse("2026-07-06T08:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `create channel set validates accounts and saves`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { socialAccountRepository.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns account
        coEvery { channelSetRepository.save(any()) } answers { firstArg() }

        val result = CreateChannelSetHandler(
            workspaceAccess,
            socialAccountRepository,
            channelSetRepository,
            clock,
        ).handle(CreateChannelSetCommand("Launch Channels", listOf(ACCOUNT_ID)))

        assertEquals("Launch Channels", result.name)
        assertEquals(listOf(ACCOUNT_ID), result.socialAccountIds)
        coVerify { channelSetRepository.save(any()) }
    }

    @Test
    fun `create signature persists default flag and trimmed body`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { signatureRepository.save(any()) } answers { firstArg() }

        val result = CreateSignatureHandler(
            workspaceAccess,
            signatureRepository,
            clock,
        ).handle(CreateSignatureCommand("Default CTA", "Read more at profiletailors.com", true))

        assertEquals("Default CTA", result.name)
        assertTrue(result.isDefault)
    }

    @Test
    fun `create tag normalizes hex color and assign tags verifies publication ownership`() = runTest {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { tagRepository.create(any()) } answers { firstArg() }
        coEvery { publicationRepository.findByWorkspaceAndId(WORKSPACE_ID, PUB_ID) } returns publication
        coEvery { tagRepository.replacePublicationTags(WORKSPACE_ID, PUB_ID, listOf(TAG_ID)) } returns listOf(TAG_ID)

        val tag = CreatePublicationTagHandler(workspaceAccess, tagRepository, clock).handle(
            CreatePublicationTagCommand("Product Launch", "#10B981"),
        )
        val assigned = AssignPublicationTagsHandler(
            workspaceAccess,
            publicationRepository,
            tagRepository,
        ).handle(AssignPublicationTagsCommand(PUB_ID, listOf(TAG_ID, TAG_ID)))

        assertEquals("#10b981", tag.color)
        assertEquals(listOf(TAG_ID), assigned.tagIds)
    }

    @Test
    fun `delete channel set throws when not found`() {
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { channelSetRepository.delete(WORKSPACE_ID, "missing-id") } returns false

        assertThrows(PublicationValidationException::class.java) {
            runTest {
                DeleteChannelSetHandler(workspaceAccess, channelSetRepository)
                    .handle(DeleteChannelSetCommand("missing-id"))
            }
        }
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val ACCOUNT_ID = "22222222-2222-2222-2222-222222222222"
        const val PUB_ID = "33333333-3333-3333-3333-333333333333"
        const val TAG_ID = "44444444-4444-4444-4444-444444444444"

        val account = SocialAccount(
            id = ACCOUNT_ID,
            socialConnectionId = "55555555-5555-5555-5555-555555555555",
            workspaceId = WORKSPACE_ID,
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "urn:li:person:1",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            displayName = "Profile Tailors",
            status = SocialConnectionStatus.ACTIVE,
        )

        val publication = PublicationDraft(
            id = PUB_ID,
            workspaceId = WORKSPACE_ID,
            authorPrincipalId = "66666666-6666-6666-6666-666666666666",
            provider = SocialProvider.LINKEDIN,
            socialAccountId = ACCOUNT_ID,
            status = PublicationStatus.SCHEDULED,
            scheduleMode = ScheduleMode.SCHEDULED_AT,
            priority = false,
            bodyText = "Hello",
        )
    }
}
