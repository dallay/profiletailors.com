package com.profiletailors.smp.publishing.application

import com.profiletailors.smp.publishing.domain.ChannelPlugType
import com.profiletailors.smp.publishing.domain.ChannelPostPlugRepository
import com.profiletailors.smp.publishing.domain.ProviderCatalogExpansionPolicy
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.RssAutoPostFeedRepository
import com.profiletailors.smp.publishing.domain.RssFeedXmlParser
import com.profiletailors.smp.publishing.domain.SocialAccount
import com.profiletailors.smp.publishing.domain.SocialAccountKind
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import com.profiletailors.smp.publishing.domain.SocialConnectionStatus
import com.profiletailors.smp.publishing.domain.SocialProvider
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class AutomationAndPlugsTest {

    private val clock = Clock.fixed(Instant.parse("2026-07-06T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `parses RSS 2_0 and Atom feeds safely`() {
        val rss = """
            <rss version="2.0"><channel>
              <item><guid>guid-1</guid><title>Changelog v1</title><link>https://profiletailors.com/1</link></item>
            </channel></rss>
        """.trimIndent()
        val atom = """
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry><id>atom-1</id><title>Release Notes</title><link href="https://profiletailors.com/2"/></entry>
            </feed>
        """.trimIndent()

        val rssEntries = RssFeedXmlParser.parse(rss)
        val atomEntries = RssFeedXmlParser.parse(atom)

        assertEquals(1, rssEntries.size)
        assertEquals("guid-1", rssEntries[0].guid)
        assertEquals(1, atomEntries.size)
        assertEquals("atom-1", atomEntries[0].guid)
        assertEquals("https://profiletailors.com/2", atomEntries[0].link)
    }

    @Test
    fun `provider expansion policy resolves visibility and migrations and builds Bluesky records`() {
        val policy = ProviderCatalogExpansionPolicy(
            hiddenProviders = setOf("TWITTER"),
            migrations = mapOf("BSKY" to "BLUESKY"),
        )

        assertEquals("BLUESKY", policy.resolveCanonicalProvider("bsky"))
        assertTrue(policy.isVisible("bsky"))
        assertFalse(policy.isVisible("twitter"))

        val record = RssFeedXmlParser.buildBlueskyRecord("  Hello Bluesky!  ", clock.instant())
        assertEquals("Hello Bluesky!", record.text)
        assertThrows(PublicationValidationException::class.java) {
            RssFeedXmlParser.buildBlueskyRecord("a".repeat(301), clock.instant())
        }
    }

    @Test
    fun `create RSS feed and post-publish plug validate workspace account ownership`() = runTest {
        val workspaceAccess = mockk<PublishingWorkspaceAccess>()
        val accountRepo = mockk<SocialAccountRepository>()
        val feedRepo = mockk<RssAutoPostFeedRepository>()
        val plugRepo = mockk<ChannelPostPlugRepository>()

        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID
        coEvery { accountRepo.findByWorkspaceAndId(WORKSPACE_ID, ACCOUNT_ID) } returns account
        coEvery { feedRepo.create(any()) } answers { firstArg() }
        coEvery { plugRepo.create(any()) } answers { firstArg() }

        val feed = CreateRssFeedHandler(workspaceAccess, accountRepo, feedRepo, clock).handle(
            CreateRssFeedCommand(ACCOUNT_ID, "Engineering Blog", "https://profiletailors.com/rss.xml", true),
        )
        val plug = CreateChannelPlugHandler(workspaceAccess, accountRepo, plugRepo, clock).handle(
            CreateChannelPlugCommand(
                ACCOUNT_ID,
                ChannelPlugType.AUTO_COMMENT_LINK,
                """{"delayMinutes":5,"template":"Read more: {url}"}""",
            ),
        )

        assertEquals("Engineering Blog", feed.name)
        assertTrue(feed.autoQueue)
        assertEquals(ChannelPlugType.AUTO_COMMENT_LINK, plug.plugType)
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val ACCOUNT_ID = "22222222-2222-2222-2222-222222222222"
        val account = SocialAccount(
            id = ACCOUNT_ID,
            socialConnectionId = "33333333-3333-3333-3333-333333333333",
            workspaceId = WORKSPACE_ID,
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "urn:li:person:1",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            displayName = "Profile Tailors",
            status = SocialConnectionStatus.ACTIVE,
        )
    }
}
