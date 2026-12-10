package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import com.profiletailors.smp.publishing.domain.SocialProvider
import java.time.Instant

data class CreatedConnectLinkResult(
    val id: String,
    val provider: SocialProvider,
    val token: String,
    val expiresAt: Instant,
)

data class PublicConnectLinkResult(val provider: SocialProvider, val expiresAt: Instant)

data class PublicConnectInitiationResult(
    val provider: SocialProvider,
    val authorizationUrl: String,
    val state: String,
    val expiresAt: Instant,
)

data class CreateChannelConnectLinkCommand(val provider: SocialProvider, val expiresInHours: Long? = null) :
    CommandWithResult<CreatedConnectLinkResult>

data class GetPublicConnectLinkQuery(val token: String) : Query<PublicConnectLinkResult>

data class InitiatePublicConnectLinkCommand(val token: String, val redirectUri: String) :
    CommandWithResult<PublicConnectInitiationResult>
