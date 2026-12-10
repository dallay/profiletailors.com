package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.ConnectedChannelsResponse
import com.profiletailors.smp.publishing.application.CreatePublicationCommand
import com.profiletailors.smp.publishing.application.CreateWebhookCommand
import com.profiletailors.smp.publishing.application.CreateWorkspaceApiKeyCommand
import com.profiletailors.smp.publishing.application.CreatedWebhookResult
import com.profiletailors.smp.publishing.application.CreatedWorkspaceApiKeyResult
import com.profiletailors.smp.publishing.application.DeletePublicationCommand
import com.profiletailors.smp.publishing.application.DeleteWebhookCommand
import com.profiletailors.smp.publishing.application.ListConnectedChannelsQuery
import com.profiletailors.smp.publishing.application.ListPublicationsQuery
import com.profiletailors.smp.publishing.application.ListPublicationsResponse
import com.profiletailors.smp.publishing.application.ListWebhooksQuery
import com.profiletailors.smp.publishing.application.ListWorkspaceApiKeysQuery
import com.profiletailors.smp.publishing.application.NextSlotResult
import com.profiletailors.smp.publishing.application.PublicationResult
import com.profiletailors.smp.publishing.application.ResolveNextSlotQuery
import com.profiletailors.smp.publishing.application.RevokeWorkspaceApiKeyCommand
import com.profiletailors.smp.publishing.application.TestWebhookCommand
import com.profiletailors.smp.publishing.application.WebhookTestResult
import com.profiletailors.smp.publishing.application.WebhooksResult
import com.profiletailors.smp.publishing.application.WorkspaceApiKeysResult
import com.profiletailors.smp.publishing.domain.WebhookEventType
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
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Validated
@RestController
@RequestMapping("/api/publishing/developer")
@Tag(name = "Workspace Developer Settings", description = "Workspace API keys and outgoing webhooks")
class WorkspaceDeveloperController(private val mediator: Mediator) {

    @Operation(summary = "List workspace API keys")
    @GetMapping("/api-keys", version = "1")
    suspend fun listApiKeys(): WorkspaceApiKeysResult = mediator.send(ListWorkspaceApiKeysQuery)

    @Operation(summary = "Create a workspace API key")
    @PostMapping("/api-keys", consumes = ["application/json"], version = "1")
    suspend fun createApiKey(
        @Valid @RequestBody request: CreateApiKeyRequest,
    ): ResponseEntity<CreatedWorkspaceApiKeyResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(CreateWorkspaceApiKeyCommand(request.name)),
    )

    @Operation(summary = "Revoke a workspace API key")
    @DeleteMapping("/api-keys/{id}", version = "1")
    suspend fun revokeApiKey(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(RevokeWorkspaceApiKeyCommand(id))
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "List workspace outgoing webhooks")
    @GetMapping("/webhooks", version = "1")
    suspend fun listWebhooks(): WebhooksResult = mediator.send(ListWebhooksQuery)

    @Operation(summary = "Create an outgoing webhook")
    @PostMapping("/webhooks", consumes = ["application/json"], version = "1")
    suspend fun createWebhook(
        @Valid @RequestBody request: CreateWebhookRequest,
    ): ResponseEntity<CreatedWebhookResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(
            CreateWebhookCommand(
                name = request.name,
                targetUrl = request.targetUrl,
                events = request.events,
            ),
        ),
    )

    @Operation(summary = "Delete an outgoing webhook")
    @DeleteMapping("/webhooks/{id}", version = "1")
    suspend fun deleteWebhook(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(DeleteWebhookCommand(id))
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "Sign a test delivery payload for a webhook")
    @PostMapping("/webhooks/{id}/test", version = "1")
    suspend fun testWebhook(@PathVariable id: String): WebhookTestResult = mediator.send(TestWebhookCommand(id))
}

@Validated
@RestController
@RequestMapping("/api/public/v1")
@Tag(name = "Public Publishing API v1", description = "Versioned automation API for channels and publications")
class PublicPublishingApiV1Controller(private val mediator: Mediator) {

    @Operation(summary = "List connected channels via Public API v1")
    @GetMapping("/channels")
    suspend fun listChannels(): ConnectedChannelsResponse = mediator.send(ListConnectedChannelsQuery.active())

    @Operation(summary = "Resolve next queue slot via Public API v1")
    @GetMapping("/channels/{channelId}/next-slot")
    suspend fun resolveNextSlot(@PathVariable channelId: String): NextSlotResult =
        mediator.send(ResolveNextSlotQuery(socialAccountId = channelId))

    @Operation(summary = "List publications via Public API v1")
    @GetMapping("/publications")
    suspend fun listPublications(): ListPublicationsResponse = mediator.send(ListPublicationsQuery())

    @Operation(summary = "Create a publication via Public API v1")
    @PostMapping("/publications", consumes = ["application/json"])
    suspend fun createPublication(
        @Valid @RequestBody request: PublicationUpsertRequest,
    ): ResponseEntity<PublicationResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(
            CreatePublicationCommand(
                socialAccountId = request.socialAccountId,
                title = request.title,
                bodyText = request.bodyText,
                assetIds = request.assetIds ?: emptyList(),
                scheduleMode = request.toScheduleMode(),
                scheduledFor = request.scheduledFor,
                nextSlotAfter = request.nextSlotAfter,
                priority = request.priority,
                followUps = request.followUps.map { it.toItem() },
            ),
        ),
    )

    @Operation(summary = "Delete an unpublished publication via Public API v1")
    @DeleteMapping("/publications/{publicationId}")
    suspend fun deletePublication(@PathVariable publicationId: String): ResponseEntity<Unit> {
        mediator.send(DeletePublicationCommand(publicationId))
        return ResponseEntity.noContent().build()
    }
}

data class CreateApiKeyRequest(@field:NotBlank val name: String)

data class CreateWebhookRequest(
    @field:NotBlank val name: String,
    @field:NotBlank val targetUrl: String,
    @field:NotEmpty val events: Set<WebhookEventType>,
)
