package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.smp.publishing.domain.ChannelPostingSchedule
import com.profiletailors.smp.publishing.domain.ChannelPostingSlot
import com.profiletailors.smp.publishing.domain.ChannelPostingSlotPolicy
import com.profiletailors.smp.publishing.domain.ChannelPostingSlotRepository
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import java.time.Clock
import java.time.Instant
import java.time.format.DateTimeFormatter

private val SLOT_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Service
class ChannelNextSlotResolver(
    private val channelPostingSlotRepository: ChannelPostingSlotRepository,
    private val publicationRepository: PublicationRepository,
) {
    suspend fun resolve(workspaceId: String, socialAccountId: String, after: Instant): NextSlotResult {
        val schedule = channelPostingSlotRepository.findByWorkspaceAndAccount(workspaceId, socialAccountId)
            ?: return NextSlotResult(
                socialAccountId = socialAccountId,
                timezone = ChannelPostingSlotPolicy.DEFAULT_TIMEZONE,
                nextSlotAt = null,
                hasConfiguredSlots = false,
            )
        if (schedule.slots.isEmpty()) {
            return NextSlotResult(
                socialAccountId = socialAccountId,
                timezone = schedule.timezone,
                nextSlotAt = null,
                hasConfiguredSlots = false,
            )
        }
        val horizonEnd = after.plus(ChannelPostingSlotPolicy.SEARCH_HORIZON)
        val existingPublications = publicationRepository.findInDateRange(
            workspaceId = workspaceId,
            from = after,
            to = horizonEnd,
            statuses = ChannelPostingSlotPolicy.QUEUE_OCCUPYING_STATUSES,
            socialAccountIds = setOf(socialAccountId),
            hydrateAssets = false,
        )
        val occupiedInstants = existingPublications.mapNotNull { it.scheduledFor }
        val nextSlot = ChannelPostingSlotPolicy.resolveNextSlot(
            schedule = schedule,
            occupiedInstants = occupiedInstants,
            after = after,
        )
        return NextSlotResult(
            socialAccountId = socialAccountId,
            timezone = schedule.timezone,
            nextSlotAt = nextSlot,
            hasConfiguredSlots = true,
        )
    }
}

@Service
internal class GetChannelPostingScheduleHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val channelPostingSlotRepository: ChannelPostingSlotRepository,
) : QueryHandler<GetChannelPostingScheduleQuery, ChannelPostingScheduleResult> {
    override suspend fun handle(query: GetChannelPostingScheduleQuery): ChannelPostingScheduleResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspaceAccount(socialAccountRepository, workspaceId, query.socialAccountId)
        val schedule = channelPostingSlotRepository.findByWorkspaceAndAccount(workspaceId, query.socialAccountId)
            ?: ChannelPostingSchedule(
                workspaceId = workspaceId,
                socialAccountId = query.socialAccountId,
                timezone = ChannelPostingSlotPolicy.DEFAULT_TIMEZONE,
                slots = emptyList(),
            )
        return schedule.toResult()
    }
}

@Service
internal class UpdateChannelPostingScheduleHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val channelPostingSlotRepository: ChannelPostingSlotRepository,
    private val clock: Clock,
) : CommandWithResultHandler<UpdateChannelPostingScheduleCommand, ChannelPostingScheduleResult> {
    override suspend fun handle(command: UpdateChannelPostingScheduleCommand): ChannelPostingScheduleResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspaceAccount(socialAccountRepository, workspaceId, command.socialAccountId)
        val zoneId = ChannelPostingSlotPolicy.validateTimezone(command.timezone)
        val normalizedSlots = ChannelPostingSlotPolicy.normalizeSlots(
            command.slots.map { ChannelPostingSlot(it.dayOfWeek, it.time) },
        )
        val saved = channelPostingSlotRepository.replaceSchedule(
            ChannelPostingSchedule(
                workspaceId = workspaceId,
                socialAccountId = command.socialAccountId,
                timezone = zoneId.id,
                slots = normalizedSlots,
                updatedAt = clock.instant(),
            ),
        )
        return saved.toResult()
    }
}

@Service
internal class ResolveNextSlotHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val channelNextSlotResolver: ChannelNextSlotResolver,
    private val clock: Clock,
) : QueryHandler<ResolveNextSlotQuery, NextSlotResult> {
    override suspend fun handle(query: ResolveNextSlotQuery): NextSlotResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        requireWorkspaceAccount(socialAccountRepository, workspaceId, query.socialAccountId)
        val now = clock.instant()
        val effectiveAfter = query.after?.takeIf { it.isAfter(now) } ?: now
        return channelNextSlotResolver.resolve(
            workspaceId = workspaceId,
            socialAccountId = query.socialAccountId,
            after = effectiveAfter,
        )
    }
}

private suspend fun requireWorkspaceAccount(
    socialAccountRepository: SocialAccountRepository,
    workspaceId: String,
    socialAccountId: String,
) {
    socialAccountRepository.findByWorkspaceAndId(workspaceId, socialAccountId)
        ?: throw PublicationValidationException("Social account '$socialAccountId' not found in workspace.")
}

private fun ChannelPostingSchedule.toResult(): ChannelPostingScheduleResult = ChannelPostingScheduleResult(
    socialAccountId = socialAccountId,
    timezone = timezone,
    slots = slots.map { slot ->
        ChannelPostingSlotView(
            dayOfWeek = slot.dayOfWeek,
            time = slot.time.format(SLOT_TIME_FORMATTER),
        )
    },
    updatedAt = updatedAt,
)
