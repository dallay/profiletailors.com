package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import java.time.Instant

data class ChannelSetResult(
    val id: String,
    val workspaceId: String,
    val name: String,
    val socialAccountIds: List<String>,
    val createdAt: Instant?,
    val updatedAt: Instant?,
)

data class ChannelSetsResult(val channelSets: List<ChannelSetResult>)

data class SignatureResult(
    val id: String,
    val workspaceId: String,
    val name: String,
    val bodyText: String,
    val isDefault: Boolean,
    val createdAt: Instant?,
    val updatedAt: Instant?,
)

data class SignaturesResult(val signatures: List<SignatureResult>)

data class PublicationTagResult(
    val id: String,
    val workspaceId: String,
    val name: String,
    val color: String,
    val createdAt: Instant?,
)

data class PublicationTagsResult(val tags: List<PublicationTagResult>)

data class AssignedPublicationTagsResult(val publicationId: String, val tagIds: List<String>)

data object ListChannelSetsQuery : Query<ChannelSetsResult>

data class CreateChannelSetCommand(val name: String, val socialAccountIds: List<String>) :
    CommandWithResult<ChannelSetResult>

data class UpdateChannelSetCommand(val id: String, val name: String, val socialAccountIds: List<String>) :
    CommandWithResult<ChannelSetResult>

data class DeleteChannelSetCommand(val id: String) : CommandWithResult<Unit>

data object ListSignaturesQuery : Query<SignaturesResult>

data class CreateSignatureCommand(val name: String, val bodyText: String, val isDefault: Boolean = false) :
    CommandWithResult<SignatureResult>

data class UpdateSignatureCommand(
    val id: String,
    val name: String,
    val bodyText: String,
    val isDefault: Boolean = false,
) : CommandWithResult<SignatureResult>

data class DeleteSignatureCommand(val id: String) : CommandWithResult<Unit>

data object ListPublicationTagsQuery : Query<PublicationTagsResult>

data class CreatePublicationTagCommand(val name: String, val color: String? = null) :
    CommandWithResult<PublicationTagResult>

data class DeletePublicationTagCommand(val id: String) : CommandWithResult<Unit>

data class AssignPublicationTagsCommand(val publicationId: String, val tagIds: List<String>) :
    CommandWithResult<AssignedPublicationTagsResult>
