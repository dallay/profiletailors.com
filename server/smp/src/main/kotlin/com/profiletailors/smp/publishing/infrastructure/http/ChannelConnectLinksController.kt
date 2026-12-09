package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.CreateChannelConnectLinkCommand
import com.profiletailors.smp.publishing.application.CreatedConnectLinkResult
import com.profiletailors.smp.publishing.application.GetPublicConnectLinkQuery
import com.profiletailors.smp.publishing.application.InitiatePublicConnectLinkCommand
import com.profiletailors.smp.publishing.application.PublicConnectInitiationResult
import com.profiletailors.smp.publishing.application.PublicConnectLinkResult
import com.profiletailors.smp.publishing.domain.SocialProvider
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Validated
@RestController
@RequestMapping("/api/publishing/channels")
@Tag(name = "Publishing Channels", description = "Single-use shareable channel connect links")
class ChannelConnectLinksController(private val mediator: Mediator) {

    @Operation(summary = "Create a single-use OAuth connect link for a provider")
    @PostMapping("/connect-links", consumes = ["application/json"], version = "1")
    suspend fun createConnectLink(
        @Valid @RequestBody request: CreateChannelConnectLinkRequest,
    ): ResponseEntity<CreatedConnectLinkResult> = ResponseEntity.status(HttpStatus.CREATED).body(
        mediator.send(
            CreateChannelConnectLinkCommand(
                provider = request.provider,
                expiresInHours = request.expiresInHours,
            ),
        ),
    )
}

@Validated
@RestController
@RequestMapping("/api/public/connect-links")
@Tag(name = "Public Connect Links", description = "Unauthenticated single-use OAuth channel connect flow")
class PublicChannelConnectController(private val mediator: Mediator) {

    @Operation(summary = "Inspect an active single-use channel connect link")
    @GetMapping("/{token}", version = "1")
    suspend fun getConnectLink(@PathVariable token: String): PublicConnectLinkResult =
        mediator.send(GetPublicConnectLinkQuery(token))

    @Operation(summary = "Consume a single-use connect link and initiate provider OAuth")
    @PostMapping("/{token}/initiate", consumes = ["application/json"], version = "1")
    suspend fun initiateConnectLink(
        @PathVariable token: String,
        @Valid @RequestBody request: InitiatePublicConnectLinkRequest,
    ): PublicConnectInitiationResult = mediator.send(
        InitiatePublicConnectLinkCommand(
            token = token,
            redirectUri = request.redirectUri,
        ),
    )
}

data class CreateChannelConnectLinkRequest(val provider: SocialProvider, val expiresInHours: Long? = null)

data class InitiatePublicConnectLinkRequest(@field:NotBlank val redirectUri: String)
