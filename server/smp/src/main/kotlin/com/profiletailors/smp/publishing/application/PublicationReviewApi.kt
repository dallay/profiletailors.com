package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import com.profiletailors.smp.publishing.domain.PublicationStatus
import com.profiletailors.smp.publishing.domain.SocialProvider
import java.time.Instant

data class ReviewCommentResult(
    val id: String,
    val publicationId: String,
    val authorPrincipalId: String,
    val bodyText: String,
    val resolved: Boolean,
    val resolvedAt: Instant?,
    val createdAt: Instant,
)

data class ReviewCommentsResult(val comments: List<ReviewCommentResult>)

data class CreatedPreviewLinkResult(
    val id: String,
    val publicationId: String,
    val token: String,
    val expiresAt: Instant,
)

data class PublicPreviewResult(
    val provider: SocialProvider,
    val title: String?,
    val bodyText: String?,
    val status: PublicationStatus,
    val scheduledFor: Instant?,
    val expiresAt: Instant,
)

data class ListReviewCommentsQuery(val publicationId: String) : Query<ReviewCommentsResult>

data class AddReviewCommentCommand(val publicationId: String, val bodyText: String) :
    CommandWithResult<ReviewCommentResult>

data class ResolveReviewCommentCommand(val publicationId: String, val commentId: String, val resolved: Boolean) :
    CommandWithResult<ReviewCommentResult>

data class CreatePublicPreviewLinkCommand(val publicationId: String, val expiresInHours: Long? = null) :
    CommandWithResult<CreatedPreviewLinkResult>

data class RevokePublicPreviewLinkCommand(val publicationId: String, val linkId: String) : CommandWithResult<Unit>

data class GetPublicPublicationPreviewQuery(val token: String) : Query<PublicPreviewResult>
