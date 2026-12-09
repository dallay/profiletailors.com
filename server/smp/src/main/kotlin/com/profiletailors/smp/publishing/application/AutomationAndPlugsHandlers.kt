package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.smp.publishing.domain.ChannelPostPlug
import com.profiletailors.smp.publishing.domain.ChannelPostPlugRepository
import com.profiletailors.smp.publishing.domain.DeveloperPlatformPolicy
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.PublishingOrganizationPolicy
import com.profiletailors.smp.publishing.domain.RssAutoPostFeed
import com.profiletailors.smp.publishing.domain.RssAutoPostFeedRepository
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import java.time.Clock
import java.util.UUID

@Service
internal class ListRssFeedsHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val feedRepository: RssAutoPostFeedRepository,
) : QueryHandler<ListRssFeedsQuery, RssAutoPostFeedsResult> {
    override suspend fun handle(query: ListRssFeedsQuery): RssAutoPostFeedsResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val feeds = feedRepository.listByWorkspace(workspaceId).map(RssAutoPostFeed::toResult)
        return RssAutoPostFeedsResult(feeds)
    }
}

@Service
internal class CreateRssFeedHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val feedRepository: RssAutoPostFeedRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateRssFeedCommand, RssAutoPostFeedResult> {
    override suspend fun handle(command: CreateRssFeedCommand): RssAutoPostFeedResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        socialAccountRepository.findByWorkspaceAndId(workspaceId, command.socialAccountId)
            ?: throw PublicationValidationException("Social account '${command.socialAccountId}' not found.")
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val url = DeveloperPlatformPolicy.validateWebhookUrl(command.feedUrl)
        return feedRepository.create(
            RssAutoPostFeed(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                socialAccountId = command.socialAccountId,
                name = name,
                feedUrl = url,
                autoQueue = command.autoQueue,
                active = true,
                lastPolledAt = null,
                createdAt = clock.instant(),
            ),
        ).toResult()
    }
}

@Service
internal class DeleteRssFeedHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val feedRepository: RssAutoPostFeedRepository,
) : CommandWithResultHandler<DeleteRssFeedCommand, Unit> {
    override suspend fun handle(command: DeleteRssFeedCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        if (!feedRepository.delete(workspaceId, command.id)) {
            throw PublicationValidationException("RSS feed '${command.id}' not found.")
        }
    }
}

@Service
internal class ListChannelPlugsHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val plugRepository: ChannelPostPlugRepository,
) : QueryHandler<ListChannelPlugsQuery, ChannelPostPlugsResult> {
    override suspend fun handle(query: ListChannelPlugsQuery): ChannelPostPlugsResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val plugs = plugRepository.listByWorkspace(workspaceId).map(ChannelPostPlug::toResult)
        return ChannelPostPlugsResult(plugs)
    }
}

@Service
internal class CreateChannelPlugHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val plugRepository: ChannelPostPlugRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateChannelPlugCommand, ChannelPostPlugResult> {
    override suspend fun handle(command: CreateChannelPlugCommand): ChannelPostPlugResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        socialAccountRepository.findByWorkspaceAndId(workspaceId, command.socialAccountId)
            ?: throw PublicationValidationException("Social account '${command.socialAccountId}' not found.")
        val config = command.configJson.trim()
        if (config.isEmpty()) {
            throw PublicationValidationException("Plug configuration JSON is required.")
        }
        return plugRepository.create(
            ChannelPostPlug(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                socialAccountId = command.socialAccountId,
                plugType = command.plugType,
                configJson = config,
                active = true,
                createdAt = clock.instant(),
            ),
        ).toResult()
    }
}

@Service
internal class DeleteChannelPlugHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val plugRepository: ChannelPostPlugRepository,
) : CommandWithResultHandler<DeleteChannelPlugCommand, Unit> {
    override suspend fun handle(command: DeleteChannelPlugCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        if (!plugRepository.delete(workspaceId, command.id)) {
            throw PublicationValidationException("Channel plug '${command.id}' not found.")
        }
    }
}

private fun RssAutoPostFeed.toResult(): RssAutoPostFeedResult = RssAutoPostFeedResult(
    id = id,
    socialAccountId = socialAccountId,
    name = name,
    feedUrl = feedUrl,
    autoQueue = autoQueue,
    active = active,
    lastPolledAt = lastPolledAt,
    createdAt = createdAt,
)

private fun ChannelPostPlug.toResult(): ChannelPostPlugResult = ChannelPostPlugResult(
    id = id,
    socialAccountId = socialAccountId,
    plugType = plugType,
    configJson = configJson,
    active = active,
    createdAt = createdAt,
)
