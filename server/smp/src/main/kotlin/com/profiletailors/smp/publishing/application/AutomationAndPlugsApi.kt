package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import com.profiletailors.smp.publishing.domain.ChannelPlugType
import java.time.Instant

data class RssAutoPostFeedResult(
    val id: String,
    val socialAccountId: String,
    val name: String,
    val feedUrl: String,
    val autoQueue: Boolean,
    val active: Boolean,
    val lastPolledAt: Instant?,
    val createdAt: Instant,
)

data class RssAutoPostFeedsResult(val feeds: List<RssAutoPostFeedResult>)

data class ChannelPostPlugResult(
    val id: String,
    val socialAccountId: String,
    val plugType: ChannelPlugType,
    val configJson: String,
    val active: Boolean,
    val createdAt: Instant,
)

data class ChannelPostPlugsResult(val plugs: List<ChannelPostPlugResult>)

data object ListRssFeedsQuery : Query<RssAutoPostFeedsResult>

data class CreateRssFeedCommand(
    val socialAccountId: String,
    val name: String,
    val feedUrl: String,
    val autoQueue: Boolean = false,
) : CommandWithResult<RssAutoPostFeedResult>

data class DeleteRssFeedCommand(val id: String) : CommandWithResult<Unit>

data object ListChannelPlugsQuery : Query<ChannelPostPlugsResult>

data class CreateChannelPlugCommand(
    val socialAccountId: String,
    val plugType: ChannelPlugType,
    val configJson: String,
) : CommandWithResult<ChannelPostPlugResult>

data class DeleteChannelPlugCommand(val id: String) : CommandWithResult<Unit>
