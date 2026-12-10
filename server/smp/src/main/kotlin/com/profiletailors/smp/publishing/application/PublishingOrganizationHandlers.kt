package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.smp.publishing.domain.ChannelSet
import com.profiletailors.smp.publishing.domain.ChannelSetRepository
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationTag
import com.profiletailors.smp.publishing.domain.PublicationTagRepository
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.PublishingOrganizationPolicy
import com.profiletailors.smp.publishing.domain.Signature
import com.profiletailors.smp.publishing.domain.SignatureRepository
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import java.time.Clock
import java.util.UUID

@Service
internal class ListChannelSetsHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val channelSetRepository: ChannelSetRepository,
) : QueryHandler<ListChannelSetsQuery, ChannelSetsResult> {
    override suspend fun handle(query: ListChannelSetsQuery): ChannelSetsResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        return ChannelSetsResult(channelSetRepository.listByWorkspace(workspaceId).map(ChannelSet::toResult))
    }
}

@Service
internal class CreateChannelSetHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val channelSetRepository: ChannelSetRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateChannelSetCommand, ChannelSetResult> {
    override suspend fun handle(command: CreateChannelSetCommand): ChannelSetResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val channelIds = PublishingOrganizationPolicy.normalizeChannelIds(command.socialAccountIds)
        validateWorkspaceAccounts(socialAccountRepository, workspaceId, channelIds)
        val now = clock.instant()
        return channelSetRepository.save(
            ChannelSet(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                name = name,
                socialAccountIds = channelIds,
                createdAt = now,
                updatedAt = now,
            ),
        ).toResult()
    }
}

@Service
internal class UpdateChannelSetHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val channelSetRepository: ChannelSetRepository,
    private val clock: Clock,
) : CommandWithResultHandler<UpdateChannelSetCommand, ChannelSetResult> {
    override suspend fun handle(command: UpdateChannelSetCommand): ChannelSetResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val existing = channelSetRepository.findByWorkspaceAndId(workspaceId, command.id)
            ?: throw PublicationValidationException("Channel set '${command.id}' not found.")
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val channelIds = PublishingOrganizationPolicy.normalizeChannelIds(command.socialAccountIds)
        validateWorkspaceAccounts(socialAccountRepository, workspaceId, channelIds)
        return channelSetRepository.save(
            existing.copy(
                name = name,
                socialAccountIds = channelIds,
                updatedAt = clock.instant(),
            ),
        ).toResult()
    }
}

@Service
internal class DeleteChannelSetHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val channelSetRepository: ChannelSetRepository,
) : CommandWithResultHandler<DeleteChannelSetCommand, Unit> {
    override suspend fun handle(command: DeleteChannelSetCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        if (!channelSetRepository.delete(workspaceId, command.id)) {
            throw PublicationValidationException("Channel set '${command.id}' not found.")
        }
    }
}

@Service
internal class ListSignaturesHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val signatureRepository: SignatureRepository,
) : QueryHandler<ListSignaturesQuery, SignaturesResult> {
    override suspend fun handle(query: ListSignaturesQuery): SignaturesResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        return SignaturesResult(signatureRepository.listByWorkspace(workspaceId).map(Signature::toResult))
    }
}

@Service
internal class CreateSignatureHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val signatureRepository: SignatureRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateSignatureCommand, SignatureResult> {
    override suspend fun handle(command: CreateSignatureCommand): SignatureResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val body = PublishingOrganizationPolicy.normalizeSignatureBody(command.bodyText)
        val now = clock.instant()
        return signatureRepository.save(
            Signature(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                name = name,
                bodyText = body,
                isDefault = command.isDefault,
                createdAt = now,
                updatedAt = now,
            ),
        ).toResult()
    }
}

@Service
internal class UpdateSignatureHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val signatureRepository: SignatureRepository,
    private val clock: Clock,
) : CommandWithResultHandler<UpdateSignatureCommand, SignatureResult> {
    override suspend fun handle(command: UpdateSignatureCommand): SignatureResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val existing = signatureRepository.findByWorkspaceAndId(workspaceId, command.id)
            ?: throw PublicationValidationException("Signature '${command.id}' not found.")
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val body = PublishingOrganizationPolicy.normalizeSignatureBody(command.bodyText)
        return signatureRepository.save(
            existing.copy(
                name = name,
                bodyText = body,
                isDefault = command.isDefault,
                updatedAt = clock.instant(),
            ),
        ).toResult()
    }
}

@Service
internal class DeleteSignatureHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val signatureRepository: SignatureRepository,
) : CommandWithResultHandler<DeleteSignatureCommand, Unit> {
    override suspend fun handle(command: DeleteSignatureCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        if (!signatureRepository.delete(workspaceId, command.id)) {
            throw PublicationValidationException("Signature '${command.id}' not found.")
        }
    }
}

@Service
internal class ListPublicationTagsHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationTagRepository: PublicationTagRepository,
) : QueryHandler<ListPublicationTagsQuery, PublicationTagsResult> {
    override suspend fun handle(query: ListPublicationTagsQuery): PublicationTagsResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val tags = publicationTagRepository.listByWorkspace(workspaceId).map(PublicationTag::toResult)
        return PublicationTagsResult(tags)
    }
}

@Service
internal class CreatePublicationTagHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationTagRepository: PublicationTagRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreatePublicationTagCommand, PublicationTagResult> {
    override suspend fun handle(command: CreatePublicationTagCommand): PublicationTagResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val name = PublishingOrganizationPolicy.normalizeName(
            command.name,
            PublishingOrganizationPolicy.MAX_TAG_NAME_LENGTH,
        )
        val color = PublishingOrganizationPolicy.normalizeTagColor(command.color)
        return publicationTagRepository.create(
            PublicationTag(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                name = name,
                color = color,
                createdAt = clock.instant(),
            ),
        ).toResult()
    }
}

@Service
internal class DeletePublicationTagHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationTagRepository: PublicationTagRepository,
) : CommandWithResultHandler<DeletePublicationTagCommand, Unit> {
    override suspend fun handle(command: DeletePublicationTagCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        if (!publicationTagRepository.delete(workspaceId, command.id)) {
            throw PublicationValidationException("Tag '${command.id}' not found.")
        }
    }
}

@Service
internal class AssignPublicationTagsHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationRepository: PublicationRepository,
    private val publicationTagRepository: PublicationTagRepository,
) : CommandWithResultHandler<AssignPublicationTagsCommand, AssignedPublicationTagsResult> {
    override suspend fun handle(command: AssignPublicationTagsCommand): AssignedPublicationTagsResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        publicationRepository.findByWorkspaceAndId(workspaceId, command.publicationId)
            ?: throw PublicationNotFoundException(command.publicationId)
        val assigned = publicationTagRepository.replacePublicationTags(
            workspaceId = workspaceId,
            publicationId = command.publicationId,
            tagIds = command.tagIds.distinct(),
        )
        return AssignedPublicationTagsResult(publicationId = command.publicationId, tagIds = assigned)
    }
}

private suspend fun validateWorkspaceAccounts(
    socialAccountRepository: SocialAccountRepository,
    workspaceId: String,
    socialAccountIds: List<String>,
) {
    for (accountId in socialAccountIds) {
        socialAccountRepository.findByWorkspaceAndId(workspaceId, accountId)
            ?: throw PublicationValidationException("Social account '$accountId' not found in workspace.")
    }
}

private fun ChannelSet.toResult(): ChannelSetResult = ChannelSetResult(
    id = id,
    workspaceId = workspaceId,
    name = name,
    socialAccountIds = socialAccountIds,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

private fun Signature.toResult(): SignatureResult = SignatureResult(
    id = id,
    workspaceId = workspaceId,
    name = name,
    bodyText = bodyText,
    isDefault = isDefault,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

private fun PublicationTag.toResult(): PublicationTagResult = PublicationTagResult(
    id = id,
    workspaceId = workspaceId,
    name = name,
    color = color,
    createdAt = createdAt,
)
