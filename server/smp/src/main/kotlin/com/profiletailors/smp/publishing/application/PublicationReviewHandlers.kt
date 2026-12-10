package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.smp.publishing.domain.PublicationPreviewLink
import com.profiletailors.smp.publishing.domain.PublicationPreviewLinkRepository
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationReviewComment
import com.profiletailors.smp.publishing.domain.PublicationReviewCommentRepository
import com.profiletailors.smp.publishing.domain.PublicationReviewPolicy
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import java.time.Clock
import java.util.UUID

@Service
internal class ListReviewCommentsHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationRepository: PublicationRepository,
    private val commentRepository: PublicationReviewCommentRepository,
) : QueryHandler<ListReviewCommentsQuery, ReviewCommentsResult> {
    override suspend fun handle(query: ListReviewCommentsQuery): ReviewCommentsResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspacePublication(publicationRepository, workspaceId, query.publicationId)
        val comments = commentRepository.listByPublication(workspaceId, query.publicationId)
            .map(PublicationReviewComment::toResult)
        return ReviewCommentsResult(comments)
    }
}

@Service
internal class AddReviewCommentHandler(
    private val principalContextProvider: PrincipalContextProvider,
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationRepository: PublicationRepository,
    private val commentRepository: PublicationReviewCommentRepository,
    private val clock: Clock,
) : CommandWithResultHandler<AddReviewCommentCommand, ReviewCommentResult> {
    override suspend fun handle(command: AddReviewCommentCommand): ReviewCommentResult {
        val principal = principalContextProvider.require()
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspacePublication(publicationRepository, workspaceId, command.publicationId)
        val normalizedBody = PublicationReviewPolicy.normalizeCommentBody(command.bodyText)
        val created = commentRepository.create(
            PublicationReviewComment(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                publicationId = command.publicationId,
                authorPrincipalId = principal.principalId,
                bodyText = normalizedBody,
                resolved = false,
                resolvedAt = null,
                createdAt = clock.instant(),
            ),
        )
        return created.toResult()
    }
}

@Service
internal class ResolveReviewCommentHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationRepository: PublicationRepository,
    private val commentRepository: PublicationReviewCommentRepository,
    private val clock: Clock,
) : CommandWithResultHandler<ResolveReviewCommentCommand, ReviewCommentResult> {
    override suspend fun handle(command: ResolveReviewCommentCommand): ReviewCommentResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspacePublication(publicationRepository, workspaceId, command.publicationId)
        val resolvedAt = if (command.resolved) clock.instant() else null
        val updated = commentRepository.updateResolved(
            workspaceId = workspaceId,
            publicationId = command.publicationId,
            commentId = command.commentId,
            resolved = command.resolved,
            resolvedAt = resolvedAt,
        ) ?: throw PublicationValidationException("Review comment '${command.commentId}' not found.")
        return updated.toResult()
    }
}

@Service
internal class CreatePublicPreviewLinkHandler(
    private val principalContextProvider: PrincipalContextProvider,
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationRepository: PublicationRepository,
    private val previewLinkRepository: PublicationPreviewLinkRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreatePublicPreviewLinkCommand, CreatedPreviewLinkResult> {
    override suspend fun handle(command: CreatePublicPreviewLinkCommand): CreatedPreviewLinkResult {
        val principal = principalContextProvider.require()
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspacePublication(publicationRepository, workspaceId, command.publicationId)
        val now = clock.instant()
        val expiresAt = PublicationReviewPolicy.resolveExpiry(now, command.expiresInHours)
        val rawToken = PublicationReviewPolicy.generateOpaqueToken()
        val link = previewLinkRepository.create(
            PublicationPreviewLink(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                publicationId = command.publicationId,
                tokenHash = PublicationReviewPolicy.hashToken(rawToken),
                expiresAt = expiresAt,
                revokedAt = null,
                createdBy = principal.principalId,
                createdAt = now,
            ),
        )
        return CreatedPreviewLinkResult(
            id = link.id,
            publicationId = link.publicationId,
            token = rawToken,
            expiresAt = link.expiresAt,
        )
    }
}

@Service
internal class RevokePublicPreviewLinkHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val publicationRepository: PublicationRepository,
    private val previewLinkRepository: PublicationPreviewLinkRepository,
    private val clock: Clock,
) : CommandWithResultHandler<RevokePublicPreviewLinkCommand, Unit> {
    override suspend fun handle(command: RevokePublicPreviewLinkCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspacePublication(publicationRepository, workspaceId, command.publicationId)
        val revoked = previewLinkRepository.revoke(
            workspaceId = workspaceId,
            publicationId = command.publicationId,
            linkId = command.linkId,
            revokedAt = clock.instant(),
        )
        if (!revoked) {
            throw PublicationNotFoundException(command.linkId)
        }
    }
}

@Service
internal class GetPublicPublicationPreviewHandler(
    private val previewLinkRepository: PublicationPreviewLinkRepository,
    private val publicationRepository: PublicationRepository,
    private val clock: Clock,
) : QueryHandler<GetPublicPublicationPreviewQuery, PublicPreviewResult> {
    override suspend fun handle(query: GetPublicPublicationPreviewQuery): PublicPreviewResult {
        val rawToken = query.token.trim()
        val link = rawToken
            .takeIf(String::isNotEmpty)
            ?.let(PublicationReviewPolicy::hashToken)
            ?.let { hash -> previewLinkRepository.findByTokenHash(hash) }
            ?.takeIf { candidate -> candidate.isActiveAt(clock.instant()) }
            ?: throw PublicationNotFoundException(PREVIEW_RESOURCE)
        val publication = publicationRepository.findByWorkspaceAndId(link.workspaceId, link.publicationId)
            ?: throw PublicationNotFoundException(PREVIEW_RESOURCE)
        return PublicPreviewResult(
            provider = publication.provider,
            title = publication.title,
            bodyText = publication.bodyText,
            status = publication.status,
            scheduledFor = publication.scheduledFor,
            expiresAt = link.expiresAt,
        )
    }

    private companion object {
        const val PREVIEW_RESOURCE = "preview"
    }
}

private suspend fun requireWorkspacePublication(
    publicationRepository: PublicationRepository,
    workspaceId: String,
    publicationId: String,
) {
    publicationRepository.findByWorkspaceAndId(workspaceId, publicationId)
        ?: throw PublicationNotFoundException(publicationId)
}

private fun PublicationReviewComment.toResult(): ReviewCommentResult = ReviewCommentResult(
    id = id,
    publicationId = publicationId,
    authorPrincipalId = authorPrincipalId,
    bodyText = bodyText,
    resolved = resolved,
    resolvedAt = resolvedAt,
    createdAt = createdAt,
)
