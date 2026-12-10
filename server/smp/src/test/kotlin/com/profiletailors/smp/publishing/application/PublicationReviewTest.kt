package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.publishing.domain.PublicationDraft
import com.profiletailors.smp.publishing.domain.PublicationPreviewLink
import com.profiletailors.smp.publishing.domain.PublicationPreviewLinkRepository
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationReviewCommentRepository
import com.profiletailors.smp.publishing.domain.PublicationReviewPolicy
import com.profiletailors.smp.publishing.domain.PublicationStatus
import com.profiletailors.smp.publishing.domain.ScheduleMode
import com.profiletailors.smp.publishing.domain.SocialProvider
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class PublicationReviewTest {

    private val principalContextProvider = mockk<PrincipalContextProvider>()
    private val workspaceAccess = mockk<PublishingWorkspaceAccess>()
    private val publicationRepository = mockk<PublicationRepository>()
    private val commentRepository = mockk<PublicationReviewCommentRepository>()
    private val previewLinkRepository = mockk<PublicationPreviewLinkRepository>()
    private val clock = Clock.fixed(Instant.parse("2026-07-06T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `add and resolve review comment persists trimmed comment`() = runTest {
        coEvery { principalContextProvider.require() } returns PrincipalContext(
            principalId = PRINCIPAL_ID,
            principalType = PrincipalType.USER,
            subject = "reviewer@profiletailors.com",
        )
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { publicationRepository.findByWorkspaceAndId(WORKSPACE_ID, PUB_ID) } returns draft
        coEvery { commentRepository.create(any()) } answers { firstArg() }

        val created = AddReviewCommentHandler(
            principalContextProvider,
            workspaceAccess,
            publicationRepository,
            commentRepository,
            clock,
        ).handle(AddReviewCommentCommand(PUB_ID, "  Tighten the opening hook  "))

        assertEquals("Tighten the opening hook", created.bodyText)
        assertEquals(PRINCIPAL_ID, created.authorPrincipalId)
    }

    @Test
    fun `create preview link stores hash only and public query resolves active link`() = runTest {
        coEvery { principalContextProvider.require() } returns PrincipalContext(
            principalId = PRINCIPAL_ID,
            principalType = PrincipalType.USER,
            subject = "reviewer@profiletailors.com",
        )
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { publicationRepository.findByWorkspaceAndId(WORKSPACE_ID, PUB_ID) } returns draft
        var storedLink: PublicationPreviewLink? = null
        coEvery { previewLinkRepository.create(any()) } answers {
            storedLink = firstArg()
            firstArg()
        }
        coEvery { previewLinkRepository.findByTokenHash(any()) } answers {
            val hash = firstArg<String>()
            storedLink?.takeIf { it.tokenHash == hash }
        }

        val created = CreatePublicPreviewLinkHandler(
            principalContextProvider,
            workspaceAccess,
            publicationRepository,
            previewLinkRepository,
            clock,
        ).handle(CreatePublicPreviewLinkCommand(PUB_ID, expiresInHours = 24))

        assertNotEquals(created.token, storedLink?.tokenHash)
        assertEquals(PublicationReviewPolicy.hashToken(created.token), storedLink?.tokenHash)

        val preview = GetPublicPublicationPreviewHandler(
            previewLinkRepository,
            publicationRepository,
            clock,
        ).handle(GetPublicPublicationPreviewQuery(created.token))

        assertEquals(SocialProvider.LINKEDIN, preview.provider)
        assertEquals("Draft copy", preview.bodyText)
        assertTrue(preview.expiresAt.isAfter(clock.instant()))
    }

    @Test
    fun `public preview rejects expired or revoked tokens with not found`() {
        val expiredHash = PublicationReviewPolicy.hashToken("expired-token")
        val revokedHash = PublicationReviewPolicy.hashToken("revoked-token")
        coEvery { previewLinkRepository.findByTokenHash(expiredHash) } returns PublicationPreviewLink(
            id = "l1",
            workspaceId = WORKSPACE_ID,
            publicationId = PUB_ID,
            tokenHash = expiredHash,
            expiresAt = Instant.parse("2026-07-05T00:00:00Z"),
            revokedAt = null,
            createdBy = PRINCIPAL_ID,
            createdAt = Instant.parse("2026-07-04T00:00:00Z"),
        )
        coEvery { previewLinkRepository.findByTokenHash(revokedHash) } returns PublicationPreviewLink(
            id = "l2",
            workspaceId = WORKSPACE_ID,
            publicationId = PUB_ID,
            tokenHash = revokedHash,
            expiresAt = Instant.parse("2026-07-10T00:00:00Z"),
            revokedAt = Instant.parse("2026-07-06T10:00:00Z"),
            createdBy = PRINCIPAL_ID,
            createdAt = Instant.parse("2026-07-06T09:00:00Z"),
        )
        val handler = GetPublicPublicationPreviewHandler(previewLinkRepository, publicationRepository, clock)

        assertThrows(PublicationNotFoundException::class.java) {
            runTest { handler.handle(GetPublicPublicationPreviewQuery("expired-token")) }
        }
        assertThrows(PublicationNotFoundException::class.java) {
            runTest { handler.handle(GetPublicPublicationPreviewQuery("revoked-token")) }
        }
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val PRINCIPAL_ID = "22222222-2222-2222-2222-222222222222"
        const val PUB_ID = "33333333-3333-3333-3333-333333333333"
        val draft = PublicationDraft(
            id = PUB_ID,
            workspaceId = WORKSPACE_ID,
            authorPrincipalId = PRINCIPAL_ID,
            provider = SocialProvider.LINKEDIN,
            socialAccountId = "44444444-4444-4444-4444-444444444444",
            status = PublicationStatus.SCHEDULED,
            scheduleMode = ScheduleMode.SCHEDULED_AT,
            priority = false,
            title = "Preview title",
            bodyText = "Draft copy",
            scheduledFor = Instant.parse("2026-07-07T09:00:00Z"),
        )
    }
}
