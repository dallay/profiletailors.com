package com.profiletailors.smp.publishing.domain

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant
import java.util.Base64

data class PublicationReviewComment(
    val id: String,
    val workspaceId: String,
    val publicationId: String,
    val authorPrincipalId: String,
    val bodyText: String,
    val resolved: Boolean = false,
    val resolvedAt: Instant? = null,
    val createdAt: Instant,
)

data class PublicationPreviewLink(
    val id: String,
    val workspaceId: String,
    val publicationId: String,
    val tokenHash: String,
    val expiresAt: Instant,
    val revokedAt: Instant? = null,
    val createdBy: String,
    val createdAt: Instant,
) {
    fun isActiveAt(now: Instant): Boolean = revokedAt == null && expiresAt.isAfter(now)
}

data class PublicPublicationPreview(
    val provider: SocialProvider,
    val title: String?,
    val bodyText: String?,
    val status: PublicationStatus,
    val scheduledFor: Instant?,
    val expiresAt: Instant,
)

interface PublicationReviewCommentRepository {
    suspend fun listByPublication(workspaceId: String, publicationId: String): List<PublicationReviewComment>
    suspend fun create(comment: PublicationReviewComment): PublicationReviewComment
    suspend fun updateResolved(
        workspaceId: String,
        publicationId: String,
        commentId: String,
        resolved: Boolean,
        resolvedAt: Instant?,
    ): PublicationReviewComment?
}

interface PublicationPreviewLinkRepository {
    suspend fun create(link: PublicationPreviewLink): PublicationPreviewLink
    suspend fun findByTokenHash(tokenHash: String): PublicationPreviewLink?
    suspend fun revoke(workspaceId: String, publicationId: String, linkId: String, revokedAt: Instant): Boolean
}

object PublicationReviewPolicy {
    const val MAX_COMMENT_LENGTH = 2000
    const val DEFAULT_PREVIEW_TTL_HOURS = 168L
    const val MIN_PREVIEW_TTL_HOURS = 1L
    const val MAX_PREVIEW_TTL_HOURS = 720L
    private const val TOKEN_BYTE_LENGTH = 32
    private val secureRandom = SecureRandom()

    fun normalizeCommentBody(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_COMMENT_LENGTH) {
            throw PublicationValidationException(
                "Comment must be between 1 and $MAX_COMMENT_LENGTH characters.",
            )
        }
        return trimmed
    }

    fun resolveExpiry(now: Instant, expiresInHours: Long?): Instant {
        val hours = expiresInHours ?: DEFAULT_PREVIEW_TTL_HOURS
        if (hours !in MIN_PREVIEW_TTL_HOURS..MAX_PREVIEW_TTL_HOURS) {
            throw PublicationValidationException(
                "Preview link expiration must be between $MIN_PREVIEW_TTL_HOURS and $MAX_PREVIEW_TTL_HOURS hours.",
            )
        }
        return now.plus(Duration.ofHours(hours))
    }

    fun generateOpaqueToken(): String {
        val bytes = ByteArray(TOKEN_BYTE_LENGTH)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun hashToken(rawToken: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(rawToken.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }
}
