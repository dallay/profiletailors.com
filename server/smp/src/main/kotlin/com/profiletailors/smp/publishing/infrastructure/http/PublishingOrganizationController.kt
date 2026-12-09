package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.AssignPublicationTagsCommand
import com.profiletailors.smp.publishing.application.AssignedPublicationTagsResult
import com.profiletailors.smp.publishing.application.ChannelSetResult
import com.profiletailors.smp.publishing.application.ChannelSetsResult
import com.profiletailors.smp.publishing.application.CreateChannelSetCommand
import com.profiletailors.smp.publishing.application.CreatePublicationTagCommand
import com.profiletailors.smp.publishing.application.CreateSignatureCommand
import com.profiletailors.smp.publishing.application.DeleteChannelSetCommand
import com.profiletailors.smp.publishing.application.DeletePublicationTagCommand
import com.profiletailors.smp.publishing.application.DeleteSignatureCommand
import com.profiletailors.smp.publishing.application.ListChannelSetsQuery
import com.profiletailors.smp.publishing.application.ListPublicationTagsQuery
import com.profiletailors.smp.publishing.application.ListSignaturesQuery
import com.profiletailors.smp.publishing.application.PublicationTagResult
import com.profiletailors.smp.publishing.application.PublicationTagsResult
import com.profiletailors.smp.publishing.application.SignatureResult
import com.profiletailors.smp.publishing.application.SignaturesResult
import com.profiletailors.smp.publishing.application.UpdateChannelSetCommand
import com.profiletailors.smp.publishing.application.UpdateSignatureCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Validated
@RestController
@RequestMapping("/api/publishing")
@Tag(name = "Publishing Organization", description = "Channel sets, signatures, and publication tags")
class PublishingOrganizationController(private val mediator: Mediator) {

    @Operation(summary = "List workspace channel sets")
    @GetMapping("/channel-sets", version = "1")
    suspend fun listChannelSets(): ChannelSetsResult = mediator.send(ListChannelSetsQuery)

    @Operation(summary = "Create a workspace channel set")
    @PostMapping("/channel-sets", consumes = ["application/json"], version = "1")
    suspend fun createChannelSet(@Valid @RequestBody request: ChannelSetRequest): ResponseEntity<ChannelSetResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            mediator.send(CreateChannelSetCommand(name = request.name, socialAccountIds = request.socialAccountIds)),
        )

    @Operation(summary = "Update a workspace channel set")
    @PutMapping("/channel-sets/{id}", consumes = ["application/json"], version = "1")
    suspend fun updateChannelSet(
        @PathVariable id: String,
        @Valid @RequestBody request: ChannelSetRequest,
    ): ChannelSetResult = mediator.send(
        UpdateChannelSetCommand(id = id, name = request.name, socialAccountIds = request.socialAccountIds),
    )

    @Operation(summary = "Delete a workspace channel set")
    @DeleteMapping("/channel-sets/{id}", version = "1")
    suspend fun deleteChannelSet(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(DeleteChannelSetCommand(id))
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "List workspace signatures")
    @GetMapping("/signatures", version = "1")
    suspend fun listSignatures(): SignaturesResult = mediator.send(ListSignaturesQuery)

    @Operation(summary = "Create a workspace signature")
    @PostMapping("/signatures", consumes = ["application/json"], version = "1")
    suspend fun createSignature(@Valid @RequestBody request: SignatureRequest): ResponseEntity<SignatureResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            mediator.send(
                CreateSignatureCommand(
                    name = request.name,
                    bodyText = request.bodyText,
                    isDefault = request.isDefault,
                ),
            ),
        )

    @Operation(summary = "Update a workspace signature")
    @PutMapping("/signatures/{id}", consumes = ["application/json"], version = "1")
    suspend fun updateSignature(
        @PathVariable id: String,
        @Valid @RequestBody request: SignatureRequest,
    ): SignatureResult = mediator.send(
        UpdateSignatureCommand(
            id = id,
            name = request.name,
            bodyText = request.bodyText,
            isDefault = request.isDefault,
        ),
    )

    @Operation(summary = "Delete a workspace signature")
    @DeleteMapping("/signatures/{id}", version = "1")
    suspend fun deleteSignature(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(DeleteSignatureCommand(id))
        return ResponseEntity.noContent().build()
    }
}

@Validated
@RestController
@RequestMapping("/api/publishing")
@Tag(name = "Publishing Tags", description = "Workspace publication tags and assignments")
class PublicationTagsController(private val mediator: Mediator) {

    @Operation(summary = "List workspace publication tags")
    @GetMapping("/tags", version = "1")
    suspend fun listTags(): PublicationTagsResult = mediator.send(ListPublicationTagsQuery)

    @Operation(summary = "Create a workspace publication tag")
    @PostMapping("/tags", consumes = ["application/json"], version = "1")
    suspend fun createTag(@Valid @RequestBody request: PublicationTagRequest): ResponseEntity<PublicationTagResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            mediator.send(CreatePublicationTagCommand(name = request.name, color = request.color)),
        )

    @Operation(summary = "Delete a workspace publication tag")
    @DeleteMapping("/tags/{id}", version = "1")
    suspend fun deleteTag(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(DeletePublicationTagCommand(id))
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Assign tags to a publication")
    @PutMapping("/publications/{publicationId}/tags", consumes = ["application/json"], version = "1")
    suspend fun assignPublicationTags(
        @PathVariable publicationId: String,
        @Valid @RequestBody request: AssignPublicationTagsRequest,
    ): AssignedPublicationTagsResult = mediator.send(
        AssignPublicationTagsCommand(publicationId = publicationId, tagIds = request.tagIds),
    )
}

data class ChannelSetRequest(@field:NotBlank val name: String, @field:NotEmpty val socialAccountIds: List<String>)

data class SignatureRequest(
    @field:NotBlank val name: String,
    @field:NotBlank val bodyText: String,
    val isDefault: Boolean = false,
)

data class PublicationTagRequest(@field:NotBlank val name: String, val color: String? = null)

data class AssignPublicationTagsRequest(val tagIds: List<String> = emptyList())
