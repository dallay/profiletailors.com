package com.profiletailors.smp.publishing.domain

import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import java.time.Instant
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

enum class ChannelPlugType {
    AUTO_COMMENT_LINK,
    AUTO_REPOST_THRESHOLD,
}

data class RssAutoPostFeed(
    val id: String,
    val workspaceId: String,
    val socialAccountId: String,
    val name: String,
    val feedUrl: String,
    val autoQueue: Boolean = false,
    val active: Boolean = true,
    val lastPolledAt: Instant? = null,
    val createdAt: Instant,
)

data class ParsedRssEntry(val guid: String, val title: String, val link: String)

data class ChannelPostPlug(
    val id: String,
    val workspaceId: String,
    val socialAccountId: String,
    val plugType: ChannelPlugType,
    val configJson: String,
    val active: Boolean = true,
    val createdAt: Instant,
)

data class ProviderCatalogExpansionPolicy(
    val hiddenProviders: Set<String> = emptySet(),
    val migrations: Map<String, String> = emptyMap(),
) {
    fun resolveCanonicalProvider(providerKey: String): String =
        migrations[providerKey.uppercase()] ?: providerKey.uppercase()

    fun isVisible(providerKey: String): Boolean =
        resolveCanonicalProvider(providerKey) !in hiddenProviders.map { it.uppercase() }.toSet()
}

data class BlueskyPostRecord(val text: String, val createdAtIso: String, val langs: List<String> = listOf("en"))

interface RssAutoPostFeedRepository {
    suspend fun listByWorkspace(workspaceId: String): List<RssAutoPostFeed>
    suspend fun create(feed: RssAutoPostFeed): RssAutoPostFeed
    suspend fun delete(workspaceId: String, id: String): Boolean
    suspend fun recordEntryIfNew(
        feedId: String,
        entryGuid: String,
        publicationId: String?,
        importedAt: Instant,
    ): Boolean
}

interface ChannelPostPlugRepository {
    suspend fun listByWorkspace(workspaceId: String): List<ChannelPostPlug>
    suspend fun create(plug: ChannelPostPlug): ChannelPostPlug
    suspend fun delete(workspaceId: String, id: String): Boolean
}

object RssFeedXmlParser {
    private const val MAX_BLUESKY_GRAPHEMES = 300

    fun parse(xml: String): List<ParsedRssEntry> {
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            isExpandEntityReferences = false
        }
        val document = factory.newDocumentBuilder().parse(InputSource(StringReader(xml)))
        val rssItems = document.getElementsByTagName("item")
        if (rssItems.length > 0) {
            return (0 until rssItems.length)
                .mapNotNull { idx -> rssItems.item(idx) as? Element }
                .mapNotNull { element ->
                    val title = element.childText("title")
                    val link = element.childText("link")
                    val guid = element.childText("guid").ifBlank { link }
                    guid.takeIf(String::isNotBlank)?.let { ParsedRssEntry(it, title, link) }
                }
        }
        val atomEntries = document.getElementsByTagName("entry")
        return (0 until atomEntries.length)
            .mapNotNull { idx -> atomEntries.item(idx) as? Element }
            .mapNotNull { element ->
                val title = element.childText("title")
                val linkNode = element.getElementsByTagName("link").item(0) as? Element
                val link = linkNode?.getAttribute("href").orEmpty().ifBlank { element.childText("link") }
                val guid = element.childText("id").ifBlank { link }
                guid.takeIf(String::isNotBlank)?.let { ParsedRssEntry(it, title, link) }
            }
    }

    fun buildBlueskyRecord(text: String, now: Instant): BlueskyPostRecord {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_BLUESKY_GRAPHEMES) {
            throw PublicationValidationException(
                "Bluesky post text must be between 1 and $MAX_BLUESKY_GRAPHEMES characters.",
            )
        }
        return BlueskyPostRecord(text = trimmed, createdAtIso = now.toString())
    }

    private fun Element.childText(tag: String): String =
        getElementsByTagName(tag).item(0)?.textContent?.trim().orEmpty()
}
