package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.ChannelConnectLink
import com.profiletailors.smp.publishing.domain.ChannelConnectLinkRepository
import com.profiletailors.smp.publishing.domain.SocialProvider
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

private const val PARAM_LINK_TOKEN_HASH = "tokenHash"

@Repository
class R2dbcChannelConnectLinkRepository(private val databaseClient: DatabaseClient) : ChannelConnectLinkRepository {

    override suspend fun create(link: ChannelConnectLink): ChannelConnectLink {
        databaseClient.sql(
            "INSERT INTO channel_connect_links " +
                "(id, workspace_id, provider, token_hash, expires_at, consumed_at, created_by, created_at) " +
                "VALUES (:id, :workspaceId, :provider, :tokenHash, :expiresAt, " +
                ":consumedAt, :createdBy, :createdAt)",
        )
            .bind("id", UUID.fromString(link.id))
            .bind("workspaceId", UUID.fromString(link.workspaceId))
            .bind("provider", link.provider.name)
            .bind(PARAM_LINK_TOKEN_HASH, link.tokenHash)
            .bind("expiresAt", link.expiresAt)
            .bindNullable("consumedAt", link.consumedAt, Instant::class.java)
            .bind("createdBy", UUID.fromString(link.createdBy))
            .bind("createdAt", link.createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return link
    }

    override suspend fun findByTokenHash(tokenHash: String): ChannelConnectLink? = databaseClient.sql(
        "SELECT id, workspace_id, provider, token_hash, expires_at, consumed_at, created_by, created_at " +
            "FROM channel_connect_links WHERE token_hash = :tokenHash",
    )
        .bind(PARAM_LINK_TOKEN_HASH, tokenHash)
        .map { row, _ ->
            ChannelConnectLink(
                id = requireNotNull(row.get("id", UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get("workspace_id", UUID::class.java)).toString(),
                provider = SocialProvider.valueOf(requireNotNull(row.get("provider", String::class.java))),
                tokenHash = requireNotNull(row.get("token_hash", String::class.java)),
                expiresAt = requireNotNull(row.get("expires_at", OffsetDateTime::class.java)).toInstant(),
                consumedAt = row.get("consumed_at", OffsetDateTime::class.java)?.toInstant(),
                createdBy = requireNotNull(row.get("created_by", UUID::class.java)).toString(),
                createdAt = requireNotNull(row.get("created_at", OffsetDateTime::class.java)).toInstant(),
            )
        }
        .one()
        .awaitSingleOrNull()

    override suspend fun consumeByTokenHash(tokenHash: String, consumedAt: Instant): ChannelConnectLink? {
        val updated = databaseClient.sql(
            "UPDATE channel_connect_links SET consumed_at = :consumedAt " +
                "WHERE token_hash = :tokenHash AND consumed_at IS NULL AND expires_at > :consumedAt",
        )
            .bind("consumedAt", consumedAt)
            .bind(PARAM_LINK_TOKEN_HASH, tokenHash)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        if (updated == 0L) {
            return null
        }
        return findByTokenHash(tokenHash)
    }
}
