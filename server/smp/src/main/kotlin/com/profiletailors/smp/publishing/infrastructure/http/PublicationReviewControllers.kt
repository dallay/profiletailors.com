package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.AddReviewCommentCommand
import com.profiletailors.smp.publishing.application.CreatePublicPreviewLinkCommand
import com.profiletailors.smp.publishing.application.CreatedPreviewLinkResult
import com.profiletailors.smp.publishing.application.GetPublicPublicationPreviewQuery
import com.profiletailors.smp.publishing.application.ListReviewCommentsQuery
import com.profiletailors.smp.publishing.application.PublicPreviewResult
import com.profiletailors.smp.publishing.application.ResolveReviewCommentCommand
import com.profiletailors.smp.publishing.application.ReviewCommentResult
import com.profiletailors.smp.publishing.application.ReviewCommentsResult
import com.profiletailors.smp.publishing.application.RevokePublicPreviewLinkCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Validated
@RestController
@RequestMapping("/api/publishing/publications/{publicationId}")
@Tag(name = "Publication Review", description = "Internal review comments and public preview link management")
class PublicationReviewController(private val mediator: Mediator) {

    @Operation(summary = "List review comments for a publication")
    @GetMapping("/comments", version = "1")
    suspend fun listComments(@PathVariable publicationId: String): ReviewCommentsResult =
        mediator.send(ListReviewCommentsQuery(publicationId))

    @Operation(summary = "Add an internal review comment to a publication")
    @PostMapping("/comments", consumes = ["application/json"], version = "1")
    suspend fun addComment(
        @PathVariable publicationId: String,
        @Valid @RequestBody request: AddReviewCommentRequest,
    ): ResponseEntity<ReviewCommentResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(AddReviewCommentCommand(publicationId = publicationId, bodyText = request.bodyText)),
    )

    @Operation(summary = "Resolve or reopen a review comment")
    @PatchMapping("/comments/{commentId}", consumes = ["application/json"], version = "1")
    suspend fun resolveComment(
        @PathVariable publicationId: String,
        @PathVariable commentId: String,
        @Valid @RequestBody request: ResolveReviewCommentRequest,
    ): ReviewCommentResult = mediator.send(
        ResolveReviewCommentCommand(
            publicationId = publicationId,
            commentId = commentId,
            resolved = request.resolved,
        ),
    )

    @Operation(summary = "Create an expirable public preview link for a publication")
    @PostMapping("/preview-links", consumes = ["application/json"], version = "1")
    suspend fun createPreviewLink(
        @PathVariable publicationId: String,
        @RequestBody(required = false) request: CreatePreviewLinkRequest? = null,
    ): ResponseEntity<CreatedPreviewLinkResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(
            CreatePublicPreviewLinkCommand(
                publicationId = publicationId,
                expiresInHours = request?.expiresInHours,
            ),
        ),
    )

    @Operation(summary = "Revoke an active public preview link")
    @DeleteMapping("/preview-links/{linkId}", version = "1")
    suspend fun revokePreviewLink(
        @PathVariable publicationId: String,
        @PathVariable linkId: String,
    ): ResponseEntity<Unit> {
        mediator.send(RevokePublicPreviewLinkCommand(publicationId = publicationId, linkId = linkId))
        return ResponseEntity.noContent().build()
    }
}

@RestController
@RequestMapping("/api/public/previews")
@Tag(name = "Public Previews", description = "Unauthenticated read-only publication previews")
class PublicPreviewController(private val mediator: Mediator) {

    @Operation(summary = "Fetch a read-only public publication preview by opaque token")
    @GetMapping("/{token}", version = "1")
    suspend fun getPublicPreview(@PathVariable token: String): PublicPreviewResult =
        mediator.send(GetPublicPublicationPreviewQuery(token))
}

data class AddReviewCommentRequest(@field:NotBlank val bodyText: String)

data class ResolveReviewCommentRequest(val resolved: Boolean)

data class CreatePreviewLinkRequest(val expiresInHours: Long? = null)
