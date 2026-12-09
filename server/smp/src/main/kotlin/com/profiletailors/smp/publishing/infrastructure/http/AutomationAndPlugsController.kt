package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.ChannelPostPlugResult
import com.profiletailors.smp.publishing.application.ChannelPostPlugsResult
import com.profiletailors.smp.publishing.application.CreateChannelPlugCommand
import com.profiletailors.smp.publishing.application.CreateRssFeedCommand
import com.profiletailors.smp.publishing.application.DeleteChannelPlugCommand
import com.profiletailors.smp.publishing.application.DeleteRssFeedCommand
import com.profiletailors.smp.publishing.application.ListChannelPlugsQuery
import com.profiletailors.smp.publishing.application.ListRssFeedsQuery
import com.profiletailors.smp.publishing.application.RssAutoPostFeedResult
import com.profiletailors.smp.publishing.application.RssAutoPostFeedsResult
import com.profiletailors.smp.publishing.domain.ChannelPlugType
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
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
@RequestMapping("/api/publishing")
@Tag(name = "Publishing Automations & Plugs", description = "RSS AutoPost feeds and post-publish channel plugs")
class AutomationAndPlugsController(private val mediator: Mediator) {

    @Operation(summary = "List workspace RSS AutoPost feeds")
    @GetMapping("/rss-feeds", version = "1")
    suspend fun listRssFeeds(): RssAutoPostFeedsResult = mediator.send(ListRssFeedsQuery)

    @Operation(summary = "Register an RSS/Atom AutoPost feed")
    @PostMapping("/rss-feeds", consumes = ["application/json"], version = "1")
    suspend fun createRssFeed(
        @Valid @RequestBody request: CreateRssFeedRequest,
    ): ResponseEntity<RssAutoPostFeedResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(
            CreateRssFeedCommand(
                socialAccountId = request.socialAccountId,
                name = request.name,
                feedUrl = request.feedUrl,
                autoQueue = request.autoQueue,
            ),
        ),
    )

    @Operation(summary = "Delete an RSS AutoPost feed")
    @DeleteMapping("/rss-feeds/{id}", version = "1")
    suspend fun deleteRssFeed(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(DeleteRssFeedCommand(id))
        return ResponseEntity.noContent().build()
    }

    @Operation(summary = "List workspace post-publish channel plugs")
    @GetMapping("/plugs", version = "1")
    suspend fun listPlugs(): ChannelPostPlugsResult = mediator.send(ListChannelPlugsQuery)

    @Operation(summary = "Create a post-publish channel plug")
    @PostMapping("/plugs", consumes = ["application/json"], version = "1")
    suspend fun createPlug(
        @Valid @RequestBody request: CreateChannelPlugRequest,
    ): ResponseEntity<ChannelPostPlugResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(
            CreateChannelPlugCommand(
                socialAccountId = request.socialAccountId,
                plugType = request.plugType,
                configJson = request.configJson,
            ),
        ),
    )

    @Operation(summary = "Delete a post-publish channel plug")
    @DeleteMapping("/plugs/{id}", version = "1")
    suspend fun deletePlug(@PathVariable id: String): ResponseEntity<Unit> {
        mediator.send(DeleteChannelPlugCommand(id))
        return ResponseEntity.noContent().build()
    }
}

data class CreateRssFeedRequest(
    @field:NotBlank val socialAccountId: String,
    @field:NotBlank val name: String,
    @field:NotBlank val feedUrl: String,
    val autoQueue: Boolean = false,
)

data class CreateChannelPlugRequest(
    @field:NotBlank val socialAccountId: String,
    val plugType: ChannelPlugType,
    @field:NotBlank val configJson: String,
)
