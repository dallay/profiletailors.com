package com.profiletailors.smp.publishing.domain

import java.time.Instant

data class ChannelSet(
    val id: String,
    val workspaceId: String,
    val name: String,
    val socialAccountIds: List<String>,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null,
)

data class Signature(
    val id: String,
    val workspaceId: String,
    val name: String,
    val bodyText: String,
    val isDefault: Boolean = false,
    val createdAt: Instant? = null,
    val updatedAt: Instant? = null,
)

data class PublicationTag(
    val id: String,
    val workspaceId: String,
    val name: String,
    val color: String,
    val createdAt: Instant? = null,
)

interface ChannelSetRepository {
    suspend fun listByWorkspace(workspaceId: String): List<ChannelSet>
    suspend fun findByWorkspaceAndId(workspaceId: String, id: String): ChannelSet?
    suspend fun save(channelSet: ChannelSet): ChannelSet
    suspend fun delete(workspaceId: String, id: String): Boolean
}

interface SignatureRepository {
    suspend fun listByWorkspace(workspaceId: String): List<Signature>
    suspend fun findByWorkspaceAndId(workspaceId: String, id: String): Signature?
    suspend fun save(signature: Signature): Signature
    suspend fun delete(workspaceId: String, id: String): Boolean
}

interface PublicationTagRepository {
    suspend fun listByWorkspace(workspaceId: String): List<PublicationTag>
    suspend fun create(tag: PublicationTag): PublicationTag
    suspend fun delete(workspaceId: String, id: String): Boolean
    suspend fun replacePublicationTags(workspaceId: String, publicationId: String, tagIds: List<String>): List<String>
    suspend fun findTagIdsByPublication(workspaceId: String, publicationId: String): List<String>
}

object PublishingOrganizationPolicy {
    const val MAX_NAME_LENGTH = 120
    const val MAX_TAG_NAME_LENGTH = 64
    const val MAX_SIGNATURE_BODY_LENGTH = 1000
    const val DEFAULT_TAG_COLOR = "#6366f1"
    private val HEX_COLOR_REGEX = Regex("^#[0-9A-Fa-f]{6}$")

    fun normalizeName(raw: String, maxLength: Int = MAX_NAME_LENGTH): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.length > maxLength) {
            throw PublicationValidationException("Name must be between 1 and $maxLength characters.")
        }
        return trimmed
    }

    fun normalizeChannelIds(channelIds: List<String>): List<String> {
        val normalized = channelIds.map(String::trim).filter(String::isNotEmpty).distinct()
        if (normalized.isEmpty()) {
            throw PublicationValidationException("A channel set requires at least one social account.")
        }
        return normalized
    }

    fun normalizeSignatureBody(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_SIGNATURE_BODY_LENGTH) {
            throw PublicationValidationException(
                "Signature body must be between 1 and $MAX_SIGNATURE_BODY_LENGTH characters.",
            )
        }
        return trimmed
    }

    fun normalizeTagColor(raw: String?): String {
        val candidate = raw?.trim().orEmpty().ifEmpty { DEFAULT_TAG_COLOR }
        if (!HEX_COLOR_REGEX.matches(candidate)) {
            throw PublicationValidationException("Tag color must be a 6-digit hex color like #6366f1.")
        }
        return candidate.lowercase()
    }
}
