package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.smp.publishing.domain.ChannelConnectLink
import com.profiletailors.smp.publishing.domain.ChannelConnectLinkPolicy
import com.profiletailors.smp.publishing.domain.ChannelConnectLinkRepository
import com.profiletailors.smp.publishing.domain.InvalidOAuthStateException
import com.profiletailors.smp.publishing.domain.OAuthStatePayload
import com.profiletailors.smp.publishing.domain.OAuthStateSigner
import com.profiletailors.smp.publishing.domain.ProviderAuthorizationRegistry
import com.profiletailors.smp.publishing.domain.ProviderNotConfiguredException
import com.profiletailors.smp.publishing.domain.PublicationReviewPolicy
import java.time.Clock
import java.time.Duration
import java.util.UUID

private const val CONNECT_LINK_RESOURCE = "connect-link"
private val OAUTH_STATE_TTL: Duration = Duration.ofMinutes(15)

@Service
internal class CreateChannelConnectLinkHandler(
    private val principalContextProvider: PrincipalContextProvider,
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val connectLinkRepository: ChannelConnectLinkRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateChannelConnectLinkCommand, CreatedConnectLinkResult> {
    override suspend fun handle(command: CreateChannelConnectLinkCommand): CreatedConnectLinkResult {
        val principal = principalContextProvider.require()
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val now = clock.instant()
        val expiresAt = ChannelConnectLinkPolicy.resolveExpiry(now, command.expiresInHours)
        val rawToken = PublicationReviewPolicy.generateOpaqueToken()
        val saved = connectLinkRepository.create(
            ChannelConnectLink(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                provider = command.provider,
                tokenHash = PublicationReviewPolicy.hashToken(rawToken),
                expiresAt = expiresAt,
                consumedAt = null,
                createdBy = principal.principalId,
                createdAt = now,
            ),
        )
        return CreatedConnectLinkResult(
            id = saved.id,
            provider = saved.provider,
            token = rawToken,
            expiresAt = saved.expiresAt,
        )
    }
}

@Service
internal class GetPublicConnectLinkHandler(
    private val connectLinkRepository: ChannelConnectLinkRepository,
    private val clock: Clock,
) : QueryHandler<GetPublicConnectLinkQuery, PublicConnectLinkResult> {
    override suspend fun handle(query: GetPublicConnectLinkQuery): PublicConnectLinkResult {
        val link = query.token.trim()
            .takeIf(String::isNotEmpty)
            ?.let(PublicationReviewPolicy::hashToken)
            ?.let { hash -> connectLinkRepository.findByTokenHash(hash) }
            ?.takeIf { candidate -> candidate.isActiveAt(clock.instant()) }
            ?: throw PublicationNotFoundException(CONNECT_LINK_RESOURCE)
        return PublicConnectLinkResult(provider = link.provider, expiresAt = link.expiresAt)
    }
}

@Service
internal class InitiatePublicConnectLinkHandler(
    private val connectLinkRepository: ChannelConnectLinkRepository,
    private val authorizationRegistry: ProviderAuthorizationRegistry,
    private val oauthStateSigner: OAuthStateSigner,
    private val clock: Clock,
) : CommandWithResultHandler<InitiatePublicConnectLinkCommand, PublicConnectInitiationResult> {
    override suspend fun handle(command: InitiatePublicConnectLinkCommand): PublicConnectInitiationResult {
        val now = clock.instant()
        val link = command.token.trim()
            .takeIf(String::isNotEmpty)
            ?.let(PublicationReviewPolicy::hashToken)
            ?.let { hash -> connectLinkRepository.consumeByTokenHash(hash, now) }
            ?: throw PublicationNotFoundException(CONNECT_LINK_RESOURCE)
        val builder = authorizationRegistry.builder(link.provider)
            ?.takeIf { it.isConfigured() }
            ?: throw ProviderNotConfiguredException(link.provider)
        if (!builder.isAllowedRedirectUri(command.redirectUri)) {
            throw InvalidOAuthStateException("OAuth redirect URI is not allowed.")
        }
        val stateExpiresAt = now.plus(OAUTH_STATE_TTL)
        val state = oauthStateSigner.sign(
            OAuthStatePayload(
                provider = link.provider,
                workspaceId = link.workspaceId,
                principalId = link.createdBy,
                redirectUri = command.redirectUri,
                nonce = UUID.randomUUID().toString(),
                issuedAt = now,
                expiresAt = stateExpiresAt,
            ),
        )
        return PublicConnectInitiationResult(
            provider = link.provider,
            authorizationUrl = builder.buildAuthorizationUrl(state, command.redirectUri),
            state = state,
            expiresAt = stateExpiresAt,
        )
    }
}
