package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.ChannelPostingSchedule
import com.profiletailors.smp.publishing.domain.ChannelPostingSlot
import com.profiletailors.smp.publishing.domain.ChannelPostingSlotRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import java.time.DayOfWeek
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

@Repository
class R2dbcChannelPostingSlotRepository(
    private val databaseClient: DatabaseClient,
    private val transaction: TransactionalOperator,
) : ChannelPostingSlotRepository {

    override suspend fun findByWorkspaceAndAccount(
        workspaceId: String,
        socialAccountId: String,
    ): ChannelPostingSchedule? {
        val workspaceUuid = UUID.fromString(workspaceId)
        val accountUuid = UUID.fromString(socialAccountId)
        val header = databaseClient.sql(SELECT_SCHEDULE_SQL)
            .bind(PARAM_WORKSPACE_ID, workspaceUuid)
            .bind(PARAM_ACCOUNT_ID, accountUuid)
            .map { row, _ ->
                ScheduleHeader(
                    timezone = requireNotNull(row.get(COL_TIMEZONE, String::class.java)),
                    updatedAt = row.get(COL_UPDATED_AT, OffsetDateTime::class.java)?.toInstant(),
                )
            }
            .one()
            .awaitSingleOrNull()
            ?: return null

        val slots = databaseClient.sql(SELECT_SLOTS_SQL)
            .bind(PARAM_WORKSPACE_ID, workspaceUuid)
            .bind(PARAM_ACCOUNT_ID, accountUuid)
            .map { row, _ ->
                val dayValue = requireNotNull(row.get(COL_DAY_OF_WEEK, Number::class.java)).toInt()
                val minuteOfDay = requireNotNull(row.get(COL_MINUTE_OF_DAY, Number::class.java)).toInt()
                ChannelPostingSlot.fromMinuteOfDay(DayOfWeek.of(dayValue), minuteOfDay)
            }
            .all()
            .collectList()
            .awaitSingle()

        return ChannelPostingSchedule(
            workspaceId = workspaceId,
            socialAccountId = socialAccountId,
            timezone = header.timezone,
            slots = slots,
            updatedAt = header.updatedAt,
        )
    }

    override suspend fun replaceSchedule(schedule: ChannelPostingSchedule): ChannelPostingSchedule = requireNotNull(
        transaction.executeAndAwait {
            val workspaceUuid = UUID.fromString(schedule.workspaceId)
            val accountUuid = UUID.fromString(schedule.socialAccountId)
            val updatedAt = schedule.updatedAt ?: Instant.now()

            val updatedRows = databaseClient.sql(UPDATE_SCHEDULE_SQL)
                .bind(PARAM_TIMEZONE, schedule.timezone)
                .bind(PARAM_UPDATED_AT, updatedAt)
                .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                .bind(PARAM_ACCOUNT_ID, accountUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()

            if (updatedRows == 0L) {
                databaseClient.sql(INSERT_SCHEDULE_SQL)
                    .bind(PARAM_ACCOUNT_ID, accountUuid)
                    .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                    .bind(PARAM_TIMEZONE, schedule.timezone)
                    .bind(PARAM_UPDATED_AT, updatedAt)
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }

            databaseClient.sql(DELETE_SLOTS_SQL)
                .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                .bind(PARAM_ACCOUNT_ID, accountUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()

            for (slot in schedule.slots) {
                databaseClient.sql(INSERT_SLOT_SQL)
                    .bind(PARAM_ID, UUID.randomUUID())
                    .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                    .bind(PARAM_ACCOUNT_ID, accountUuid)
                    .bind(PARAM_DAY_OF_WEEK, slot.dayOfWeek.value)
                    .bind(PARAM_MINUTE_OF_DAY, slot.minuteOfDay)
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }

            schedule.copy(updatedAt = updatedAt)
        },
    )

    private data class ScheduleHeader(val timezone: String, val updatedAt: Instant?)

    private companion object {
        const val PARAM_ID = "id"
        const val PARAM_WORKSPACE_ID = "workspaceId"
        const val PARAM_ACCOUNT_ID = "socialAccountId"
        const val PARAM_TIMEZONE = "timezone"
        const val PARAM_UPDATED_AT = "updatedAt"
        const val PARAM_DAY_OF_WEEK = "dayOfWeek"
        const val PARAM_MINUTE_OF_DAY = "minuteOfDay"

        const val COL_TIMEZONE = "timezone"
        const val COL_UPDATED_AT = "updated_at"
        const val COL_DAY_OF_WEEK = "day_of_week"
        const val COL_MINUTE_OF_DAY = "minute_of_day"

        const val SELECT_SCHEDULE_SQL =
            "SELECT timezone, updated_at FROM channel_posting_schedules " +
                "WHERE workspace_id = :workspaceId AND social_account_id = :socialAccountId"

        const val SELECT_SLOTS_SQL =
            "SELECT day_of_week, minute_of_day FROM channel_posting_slots " +
                "WHERE workspace_id = :workspaceId AND social_account_id = :socialAccountId " +
                "ORDER BY day_of_week ASC, minute_of_day ASC"

        const val UPDATE_SCHEDULE_SQL =
            "UPDATE channel_posting_schedules SET timezone = :timezone, updated_at = :updatedAt " +
                "WHERE workspace_id = :workspaceId AND social_account_id = :socialAccountId"

        const val INSERT_SCHEDULE_SQL =
            "INSERT INTO channel_posting_schedules (social_account_id, workspace_id, timezone, updated_at) " +
                "VALUES (:socialAccountId, :workspaceId, :timezone, :updatedAt)"

        const val DELETE_SLOTS_SQL =
            "DELETE FROM channel_posting_slots " +
                "WHERE workspace_id = :workspaceId AND social_account_id = :socialAccountId"

        const val INSERT_SLOT_SQL =
            "INSERT INTO channel_posting_slots (id, workspace_id, social_account_id, day_of_week, minute_of_day) " +
                "VALUES (:id, :workspaceId, :socialAccountId, :dayOfWeek, :minuteOfDay)"
    }
}
