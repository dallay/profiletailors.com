package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime

data class ChannelPostingSlotInput(val dayOfWeek: DayOfWeek, val time: LocalTime)

data class ChannelPostingSlotView(val dayOfWeek: DayOfWeek, val time: String)

data class ChannelPostingScheduleResult(
    val socialAccountId: String,
    val timezone: String,
    val slots: List<ChannelPostingSlotView>,
    val updatedAt: Instant?,
)

data class NextSlotResult(
    val socialAccountId: String,
    val timezone: String,
    val nextSlotAt: Instant?,
    val hasConfiguredSlots: Boolean,
)

data class GetChannelPostingScheduleQuery(val socialAccountId: String) : Query<ChannelPostingScheduleResult>

data class UpdateChannelPostingScheduleCommand(
    val socialAccountId: String,
    val timezone: String,
    val slots: List<ChannelPostingSlotInput>,
) : CommandWithResult<ChannelPostingScheduleResult>

data class ResolveNextSlotQuery(val socialAccountId: String, val after: Instant? = null) : Query<NextSlotResult>
