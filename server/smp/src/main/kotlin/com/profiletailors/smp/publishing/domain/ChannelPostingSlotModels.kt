package com.profiletailors.smp.publishing.domain

import java.time.DateTimeException
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

data class ChannelPostingSlot(val dayOfWeek: DayOfWeek, val time: LocalTime) {
    val minuteOfDay: Int = time.hour * MINUTES_PER_HOUR + time.minute

    companion object {
        private const val MINUTES_PER_HOUR = 60
        private const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR

        fun fromMinuteOfDay(dayOfWeek: DayOfWeek, minuteOfDay: Int): ChannelPostingSlot {
            require(minuteOfDay in 0 until MINUTES_PER_DAY) {
                "minuteOfDay must be between 0 and ${MINUTES_PER_DAY - 1}, got $minuteOfDay"
            }
            return ChannelPostingSlot(
                dayOfWeek = dayOfWeek,
                time = LocalTime.of(minuteOfDay / MINUTES_PER_HOUR, minuteOfDay % MINUTES_PER_HOUR),
            )
        }
    }
}

data class ChannelPostingSchedule(
    val workspaceId: String,
    val socialAccountId: String,
    val timezone: String,
    val slots: List<ChannelPostingSlot>,
    val updatedAt: Instant? = null,
)

interface ChannelPostingSlotRepository {
    suspend fun findByWorkspaceAndAccount(workspaceId: String, socialAccountId: String): ChannelPostingSchedule?

    suspend fun replaceSchedule(schedule: ChannelPostingSchedule): ChannelPostingSchedule
}

object ChannelPostingSlotPolicy {
    const val DEFAULT_TIMEZONE = "UTC"
    const val MAX_SLOTS_PER_CHANNEL = 56
    private const val MAX_SEARCH_DAYS = 56L
    private val SLOT_COLLISION_WINDOW: Duration = Duration.ofMinutes(1)

    val QUEUE_OCCUPYING_STATUSES: Set<PublicationStatus> = setOf(
        PublicationStatus.QUEUED,
        PublicationStatus.SCHEDULED,
        PublicationStatus.PROCESSING,
    )

    val SEARCH_HORIZON: Duration = Duration.ofDays(MAX_SEARCH_DAYS)

    fun validateTimezone(timezone: String): ZoneId {
        if (timezone.isBlank()) {
            throw PublicationValidationException("Timezone is required.")
        }
        return try {
            ZoneId.of(timezone.trim())
        } catch (ex: DateTimeException) {
            throw PublicationValidationException("Invalid timezone: $timezone").apply { initCause(ex) }
        }
    }

    fun normalizeSlots(slots: List<ChannelPostingSlot>): List<ChannelPostingSlot> {
        val normalized = slots
            .map { slot -> ChannelPostingSlot(slot.dayOfWeek, slot.time.truncatedTo(ChronoUnit.MINUTES)) }
            .distinct()
            .sortedWith(compareBy<ChannelPostingSlot>({ it.dayOfWeek.value }, { it.time }))
        if (normalized.size > MAX_SLOTS_PER_CHANNEL) {
            throw PublicationValidationException(
                "A channel can have at most $MAX_SLOTS_PER_CHANNEL posting slots.",
            )
        }
        return normalized
    }

    fun resolveNextSlot(
        schedule: ChannelPostingSchedule,
        occupiedInstants: Collection<Instant>,
        after: Instant,
        collisionWindow: Duration = SLOT_COLLISION_WINDOW,
    ): Instant? {
        if (schedule.slots.isEmpty()) {
            return null
        }
        val zoneId = validateTimezone(schedule.timezone)
        val earliest = after.plus(MIN_SCHEDULE_OFFSET)
        val slotsByDay = normalizeSlots(schedule.slots).groupBy { it.dayOfWeek }
        val startDate = earliest.atZone(zoneId).toLocalDate()
        var resolved: Instant? = null

        for (dayOffset in 0L..MAX_SEARCH_DAYS) {
            val candidateDate = startDate.plusDays(dayOffset)
            val candidate = slotsByDay[candidateDate.dayOfWeek]
                .orEmpty()
                .map { slot -> ZonedDateTime.of(candidateDate, slot.time, zoneId).toInstant() }
                .firstOrNull { instant ->
                    !instant.isBefore(earliest) &&
                        occupiedInstants.none { occupied ->
                            Duration.between(instant, occupied).abs() < collisionWindow
                        }
                }
            if (candidate != null) {
                resolved = candidate
                break
            }
        }
        return resolved
    }
}
