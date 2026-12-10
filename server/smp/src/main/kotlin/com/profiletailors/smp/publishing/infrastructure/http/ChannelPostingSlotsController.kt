package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.ChannelPostingScheduleResult
import com.profiletailors.smp.publishing.application.ChannelPostingSlotInput
import com.profiletailors.smp.publishing.application.ChannelPostingSlotView
import com.profiletailors.smp.publishing.application.GetChannelPostingScheduleQuery
import com.profiletailors.smp.publishing.application.NextSlotResult
import com.profiletailors.smp.publishing.application.ResolveNextSlotQuery
import com.profiletailors.smp.publishing.application.UpdateChannelPostingScheduleCommand
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val HTTP_SLOT_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Validated
@RestController
@RequestMapping(value = ["/api/publishing/channels"])
@Tag(name = "Publishing Channels", description = "Channel posting time slots and queue resolution")
class ChannelPostingSlotsController(private val mediator: Mediator) {

    @Operation(summary = "Get configured weekly posting time slots for a channel")
    @GetMapping("/{channelId}/posting-slots", version = "1")
    suspend fun getPostingSlots(@PathVariable channelId: String): ChannelPostingScheduleHttpResponse =
        mediator.send(GetChannelPostingScheduleQuery(socialAccountId = channelId)).toHttpResponse()

    @Operation(summary = "Replace weekly posting time slots for a channel")
    @PutMapping("/{channelId}/posting-slots", consumes = ["application/json"], version = "1")
    suspend fun updatePostingSlots(
        @PathVariable channelId: String,
        @Valid @RequestBody request: UpdateChannelPostingSlotsRequest,
    ): ChannelPostingScheduleHttpResponse = mediator.send(
        UpdateChannelPostingScheduleCommand(
            socialAccountId = channelId,
            timezone = request.timezone,
            slots = request.slots.map { it.toInput() },
        ),
    ).toHttpResponse()

    @Operation(summary = "Resolve the next available queue slot for a channel")
    @GetMapping("/{channelId}/next-slot", version = "1")
    suspend fun resolveNextSlot(
        @PathVariable channelId: String,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) after: Instant? = null,
    ): NextSlotHttpResponse = mediator.send(
        ResolveNextSlotQuery(
            socialAccountId = channelId,
            after = after,
        ),
    ).toHttpResponse()
}

data class UpdateChannelPostingSlotsRequest(
    @field:NotBlank val timezone: String,
    @field:Valid val slots: List<ChannelPostingSlotRequest> = emptyList(),
)

data class ChannelPostingSlotRequest(val dayOfWeek: DayOfWeek, @field:NotBlank val time: String) {
    fun toInput(): ChannelPostingSlotInput = ChannelPostingSlotInput(
        dayOfWeek = dayOfWeek,
        time = parseSlotTime(time),
    )
}

data class ChannelPostingScheduleHttpResponse(
    val socialAccountId: String,
    val timezone: String,
    val slots: List<ChannelPostingSlotView>,
    val updatedAt: Instant?,
)

data class NextSlotHttpResponse(
    val socialAccountId: String,
    val timezone: String,
    val nextSlotAt: Instant?,
    val hasConfiguredSlots: Boolean,
)

private fun parseSlotTime(raw: String): LocalTime = try {
    LocalTime.parse(raw.trim(), HTTP_SLOT_TIME_FORMATTER)
} catch (ex: DateTimeParseException) {
    throw PublicationValidationException("Invalid slot time '$raw'. Expected HH:mm.").apply { initCause(ex) }
}

private fun ChannelPostingScheduleResult.toHttpResponse(): ChannelPostingScheduleHttpResponse =
    ChannelPostingScheduleHttpResponse(
        socialAccountId = socialAccountId,
        timezone = timezone,
        slots = slots,
        updatedAt = updatedAt,
    )

private fun NextSlotResult.toHttpResponse(): NextSlotHttpResponse = NextSlotHttpResponse(
    socialAccountId = socialAccountId,
    timezone = timezone,
    nextSlotAt = nextSlotAt,
    hasConfiguredSlots = hasConfiguredSlots,
)
