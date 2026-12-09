package com.profiletailors.smp.publishing.domain

import java.net.URI
import java.time.Instant
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

enum class WebhookEventType {
    PUBLICATION_PUBLISHED,
    PUBLICATION_FAILED,
    CHANNEL_DISCONNECTED,
}

data class PublishingWebhook(
    val id: String,
    val workspaceId: String,
    val name: String,
    val targetUrl: String,
    val signingSecret: String,
    val events: Set<WebhookEventType>,
    val active: Boolean = true,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class WorkspaceApiKey(
    val id: String,
    val workspaceId: String,
    val principalId: String,
    val name: String,
    val keyPrefix: String,
    val keyHash: String,
    val revokedAt: Instant? = null,
    val createdAt: Instant,
)

interface PublishingWebhookRepository {
    suspend fun listByWorkspace(workspaceId: String): List<PublishingWebhook>
    suspend fun findByWorkspaceAndId(workspaceId: String, id: String): PublishingWebhook?
    suspend fun create(webhook: PublishingWebhook): PublishingWebhook
    suspend fun delete(workspaceId: String, id: String): Boolean
}

interface WorkspaceApiKeyRepository {
    suspend fun listByWorkspace(workspaceId: String): List<WorkspaceApiKey>
    suspend fun create(apiKey: WorkspaceApiKey): WorkspaceApiKey
    suspend fun revoke(workspaceId: String, id: String, revokedAt: Instant): Boolean
    suspend fun findActiveByHash(keyHash: String): WorkspaceApiKey?
}

object DeveloperPlatformPolicy {
    private const val HMAC_ALGORITHM = "HmacSHA256"
    private const val API_KEY_PREFIX_LENGTH = 8
    private val BLOCKED_HOSTS = setOf("localhost", "127.0.0.1", "0.0.0.0", "::1", "[::1]")

    fun validateWebhookUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        val uri = try {
            URI(trimmed)
        } catch (ex: IllegalArgumentException) {
            throw PublicationValidationException("Invalid webhook URL.").apply { initCause(ex) }
        }
        val host = uri.host?.lowercase().orEmpty()
        val isBlockedHost = host.isEmpty() ||
            host in BLOCKED_HOSTS ||
            host.endsWith(".local") ||
            host.startsWith("10.") ||
            host.startsWith("192.168.") ||
            host.startsWith("169.254.")
        if (!uri.scheme.equals("https", ignoreCase = true) || isBlockedHost) {
            throw PublicationValidationException("Webhook URL must be a public HTTPS URL.")
        }
        return trimmed
    }

    fun validateEvents(events: Set<WebhookEventType>): Set<WebhookEventType> {
        if (events.isEmpty()) {
            throw PublicationValidationException("At least one webhook event is required.")
        }
        return events
    }

    fun generateApiKey(): Pair<String, String> {
        val secret = PublicationReviewPolicy.generateOpaqueToken()
        val prefix = "pt_live_${secret.take(API_KEY_PREFIX_LENGTH)}"
        val rawKey = "${prefix}_$secret"
        return prefix to rawKey
    }

    fun generateWebhookSecret(): String = "whsec_${PublicationReviewPolicy.generateOpaqueToken()}"

    fun signWebhookPayload(secret: String, timestampEpochSeconds: Long, payload: String): String {
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(SecretKeySpec(secret.toByteArray(Charsets.UTF_8), HMAC_ALGORITHM))
        val signedContent = "$timestampEpochSeconds.$payload"
        val digest = mac.doFinal(signedContent.toByteArray(Charsets.UTF_8))
        return "sha256=${digest.joinToString("") { byte -> "%02x".format(byte) }}"
    }
}
