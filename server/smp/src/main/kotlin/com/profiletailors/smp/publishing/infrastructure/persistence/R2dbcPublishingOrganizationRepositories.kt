package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.ChannelSet
import com.profiletailors.smp.publishing.domain.ChannelSetRepository
import com.profiletailors.smp.publishing.domain.PublicationTag
import com.profiletailors.smp.publishing.domain.PublicationTagRepository
import com.profiletailors.smp.publishing.domain.Signature
import com.profiletailors.smp.publishing.domain.SignatureRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

private const val PARAM_ID = "id"
private const val PARAM_WORKSPACE_ID = "workspaceId"
private const val PARAM_NAME = "name"
private const val PARAM_BODY_TEXT = "bodyText"
private const val PARAM_IS_DEFAULT = "isDefault"
private const val PARAM_COLOR = "color"
private const val PARAM_CREATED_AT = "createdAt"
private const val PARAM_UPDATED_AT = "updatedAt"
private const val PARAM_SET_ID = "setId"
private const val PARAM_ACCOUNT_ID = "accountId"
private const val PARAM_PUBLICATION_ID = "publicationId"
private const val PARAM_TAG_ID = "tagId"
private const val COL_WORKSPACE_ID = "workspace_id"
private const val COL_CREATED_AT = "created_at"
private const val COL_UPDATED_AT = "updated_at"

@Repository
class R2dbcChannelSetRepository(
    private val databaseClient: DatabaseClient,
    private val transaction: TransactionalOperator,
) : ChannelSetRepository {
    override suspend fun listByWorkspace(workspaceId: String): List<ChannelSet> {
        val workspaceUuid = UUID.fromString(workspaceId)
        val sets = databaseClient.sql(
            "SELECT id, workspace_id, name, created_at, updated_at FROM publishing_channel_sets " +
                "WHERE workspace_id = :workspaceId ORDER BY name ASC",
        )
            .bind(PARAM_WORKSPACE_ID, workspaceUuid)
            .map { row, _ ->
                ChannelSet(
                    id = requireNotNull(row.get("id", UUID::class.java)).toString(),
                    workspaceId = requireNotNull(row.get(COL_WORKSPACE_ID, UUID::class.java)).toString(),
                    name = requireNotNull(row.get("name", String::class.java)),
                    socialAccountIds = emptyList(),
                    createdAt = row.get(COL_CREATED_AT, OffsetDateTime::class.java)?.toInstant(),
                    updatedAt = row.get(COL_UPDATED_AT, OffsetDateTime::class.java)?.toInstant(),
                )
            }
            .all()
            .collectList()
            .awaitSingle()

        return sets.map { set -> set.copy(socialAccountIds = loadMemberIds(set.id)) }
    }

    override suspend fun findByWorkspaceAndId(workspaceId: String, id: String): ChannelSet? {
        val set = databaseClient.sql(
            "SELECT id, workspace_id, name, created_at, updated_at FROM publishing_channel_sets " +
                "WHERE workspace_id = :workspaceId AND id = :id",
        )
            .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
            .bind(PARAM_ID, UUID.fromString(id))
            .map { row, _ ->
                ChannelSet(
                    id = requireNotNull(row.get("id", UUID::class.java)).toString(),
                    workspaceId = requireNotNull(row.get(COL_WORKSPACE_ID, UUID::class.java)).toString(),
                    name = requireNotNull(row.get("name", String::class.java)),
                    socialAccountIds = emptyList(),
                    createdAt = row.get(COL_CREATED_AT, OffsetDateTime::class.java)?.toInstant(),
                    updatedAt = row.get(COL_UPDATED_AT, OffsetDateTime::class.java)?.toInstant(),
                )
            }
            .one()
            .awaitSingleOrNull()
            ?: return null
        return set.copy(socialAccountIds = loadMemberIds(set.id))
    }

    override suspend fun save(channelSet: ChannelSet): ChannelSet = requireNotNull(
        transaction.executeAndAwait {
            val idUuid = UUID.fromString(channelSet.id)
            val workspaceUuid = UUID.fromString(channelSet.workspaceId)
            val now = channelSet.updatedAt ?: Instant.now()
            val updated = databaseClient.sql(
                "UPDATE publishing_channel_sets SET name = :name, updated_at = :updatedAt " +
                    "WHERE id = :id AND workspace_id = :workspaceId",
            )
                .bind(PARAM_NAME, channelSet.name)
                .bind(PARAM_UPDATED_AT, now)
                .bind(PARAM_ID, idUuid)
                .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
            if (updated == 0L) {
                databaseClient.sql(
                    "INSERT INTO publishing_channel_sets (id, workspace_id, name, created_at, updated_at) " +
                        "VALUES (:id, :workspaceId, :name, :createdAt, :updatedAt)",
                )
                    .bind(PARAM_ID, idUuid)
                    .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                    .bind(PARAM_NAME, channelSet.name)
                    .bind(PARAM_CREATED_AT, channelSet.createdAt ?: now)
                    .bind(PARAM_UPDATED_AT, now)
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }
            databaseClient.sql("DELETE FROM publishing_channel_set_members WHERE channel_set_id = :setId")
                .bind(PARAM_SET_ID, idUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
            for (accountId in channelSet.socialAccountIds) {
                databaseClient.sql(
                    "INSERT INTO publishing_channel_set_members (channel_set_id, social_account_id) " +
                        "VALUES (:setId, :accountId)",
                )
                    .bind(PARAM_SET_ID, idUuid)
                    .bind(PARAM_ACCOUNT_ID, UUID.fromString(accountId))
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }
            channelSet.copy(createdAt = channelSet.createdAt ?: now, updatedAt = now)
        },
    )

    override suspend fun delete(workspaceId: String, id: String): Boolean = databaseClient.sql(
        "DELETE FROM publishing_channel_sets WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0

    private suspend fun loadMemberIds(setId: String): List<String> = databaseClient.sql(
        "SELECT social_account_id FROM publishing_channel_set_members WHERE channel_set_id = :setId",
    )
        .bind(PARAM_SET_ID, UUID.fromString(setId))
        .map { row, _ -> requireNotNull(row.get("social_account_id", UUID::class.java)).toString() }
        .all()
        .collectList()
        .awaitSingle()
}

@Repository
class R2dbcSignatureRepository(
    private val databaseClient: DatabaseClient,
    private val transaction: TransactionalOperator,
) : SignatureRepository {
    override suspend fun listByWorkspace(workspaceId: String): List<Signature> = databaseClient.sql(
        "SELECT id, workspace_id, name, body_text, is_default, created_at, updated_at " +
            "FROM publishing_signatures WHERE workspace_id = :workspaceId " +
            "ORDER BY is_default DESC, name ASC",
    )
        .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .map { row, _ ->
            Signature(
                id = requireNotNull(row.get("id", UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(COL_WORKSPACE_ID, UUID::class.java)).toString(),
                name = requireNotNull(row.get("name", String::class.java)),
                bodyText = requireNotNull(row.get("body_text", String::class.java)),
                isDefault = requireNotNull(row.get("is_default", Boolean::class.javaObjectType)),
                createdAt = row.get(COL_CREATED_AT, OffsetDateTime::class.java)?.toInstant(),
                updatedAt = row.get(COL_UPDATED_AT, OffsetDateTime::class.java)?.toInstant(),
            )
        }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun findByWorkspaceAndId(workspaceId: String, id: String): Signature? = databaseClient.sql(
        "SELECT id, workspace_id, name, body_text, is_default, created_at, updated_at " +
            "FROM publishing_signatures WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(PARAM_ID, UUID.fromString(id))
        .map { row, _ ->
            Signature(
                id = requireNotNull(row.get("id", UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(COL_WORKSPACE_ID, UUID::class.java)).toString(),
                name = requireNotNull(row.get("name", String::class.java)),
                bodyText = requireNotNull(row.get("body_text", String::class.java)),
                isDefault = requireNotNull(row.get("is_default", Boolean::class.javaObjectType)),
                createdAt = row.get(COL_CREATED_AT, OffsetDateTime::class.java)?.toInstant(),
                updatedAt = row.get(COL_UPDATED_AT, OffsetDateTime::class.java)?.toInstant(),
            )
        }
        .one()
        .awaitSingleOrNull()

    override suspend fun save(signature: Signature): Signature = requireNotNull(
        transaction.executeAndAwait {
            val idUuid = UUID.fromString(signature.id)
            val workspaceUuid = UUID.fromString(signature.workspaceId)
            val now = signature.updatedAt ?: Instant.now()
            if (signature.isDefault) {
                databaseClient.sql(
                    "UPDATE publishing_signatures SET is_default = FALSE " +
                        "WHERE workspace_id = :workspaceId AND id <> :id",
                )
                    .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                    .bind(PARAM_ID, idUuid)
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }
            val updated = databaseClient.sql(
                "UPDATE publishing_signatures SET name = :name, body_text = :bodyText, " +
                    "is_default = :isDefault, updated_at = :updatedAt " +
                    "WHERE id = :id AND workspace_id = :workspaceId",
            )
                .bind(PARAM_NAME, signature.name)
                .bind(PARAM_BODY_TEXT, signature.bodyText)
                .bind(PARAM_IS_DEFAULT, signature.isDefault)
                .bind(PARAM_UPDATED_AT, now)
                .bind(PARAM_ID, idUuid)
                .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
            if (updated == 0L) {
                databaseClient.sql(
                    "INSERT INTO publishing_signatures " +
                        "(id, workspace_id, name, body_text, is_default, created_at, updated_at) " +
                        "VALUES (:id, :workspaceId, :name, :bodyText, :isDefault, :createdAt, :updatedAt)",
                )
                    .bind(PARAM_ID, idUuid)
                    .bind(PARAM_WORKSPACE_ID, workspaceUuid)
                    .bind(PARAM_NAME, signature.name)
                    .bind(PARAM_BODY_TEXT, signature.bodyText)
                    .bind(PARAM_IS_DEFAULT, signature.isDefault)
                    .bind(PARAM_CREATED_AT, signature.createdAt ?: now)
                    .bind(PARAM_UPDATED_AT, now)
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }
            signature.copy(createdAt = signature.createdAt ?: now, updatedAt = now)
        },
    )

    override suspend fun delete(workspaceId: String, id: String): Boolean = databaseClient.sql(
        "DELETE FROM publishing_signatures WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0
}

@Repository
class R2dbcPublicationTagRepository(
    private val databaseClient: DatabaseClient,
    private val transaction: TransactionalOperator,
) : PublicationTagRepository {
    override suspend fun listByWorkspace(workspaceId: String): List<PublicationTag> = databaseClient.sql(
        "SELECT id, workspace_id, name, color, created_at FROM publishing_tags " +
            "WHERE workspace_id = :workspaceId ORDER BY name ASC",
    )
        .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .map { row, _ ->
            PublicationTag(
                id = requireNotNull(row.get("id", UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(COL_WORKSPACE_ID, UUID::class.java)).toString(),
                name = requireNotNull(row.get("name", String::class.java)),
                color = requireNotNull(row.get("color", String::class.java)),
                createdAt = row.get(COL_CREATED_AT, OffsetDateTime::class.java)?.toInstant(),
            )
        }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun create(tag: PublicationTag): PublicationTag {
        val createdAt = tag.createdAt ?: Instant.now()
        databaseClient.sql(
            "INSERT INTO publishing_tags (id, workspace_id, name, color, created_at) " +
                "VALUES (:id, :workspaceId, :name, :color, :createdAt)",
        )
            .bind(PARAM_ID, UUID.fromString(tag.id))
            .bind(PARAM_WORKSPACE_ID, UUID.fromString(tag.workspaceId))
            .bind(PARAM_NAME, tag.name)
            .bind(PARAM_COLOR, tag.color)
            .bind(PARAM_CREATED_AT, createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return tag.copy(createdAt = createdAt)
    }

    override suspend fun delete(workspaceId: String, id: String): Boolean = databaseClient.sql(
        "DELETE FROM publishing_tags WHERE workspace_id = :workspaceId AND id = :id",
    )
        .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(PARAM_ID, UUID.fromString(id))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0

    override suspend fun replacePublicationTags(
        workspaceId: String,
        publicationId: String,
        tagIds: List<String>,
    ): List<String> = requireNotNull(
        transaction.executeAndAwait {
            val publicationUuid = UUID.fromString(publicationId)
            databaseClient.sql("DELETE FROM publication_tags WHERE publication_id = :publicationId")
                .bind(PARAM_PUBLICATION_ID, publicationUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
            val workspaceTags = listByWorkspace(workspaceId).map { it.id }.toSet()
            val validTagIds = tagIds.filter { it in workspaceTags }
            for (tagId in validTagIds) {
                databaseClient.sql(
                    "INSERT INTO publication_tags (publication_id, tag_id) VALUES (:publicationId, :tagId)",
                )
                    .bind(PARAM_PUBLICATION_ID, publicationUuid)
                    .bind(PARAM_TAG_ID, UUID.fromString(tagId))
                    .fetch()
                    .rowsUpdated()
                    .awaitSingle()
            }
            validTagIds
        },
    )

    override suspend fun findTagIdsByPublication(workspaceId: String, publicationId: String): List<String> =
        databaseClient.sql(
            "SELECT pt.tag_id FROM publication_tags pt " +
                "INNER JOIN publishing_tags t ON t.id = pt.tag_id " +
                "WHERE t.workspace_id = :workspaceId AND pt.publication_id = :publicationId",
        )
            .bind(PARAM_WORKSPACE_ID, UUID.fromString(workspaceId))
            .bind(PARAM_PUBLICATION_ID, UUID.fromString(publicationId))
            .map { row, _ -> requireNotNull(row.get("tag_id", UUID::class.java)).toString() }
            .all()
            .collectList()
            .awaitSingle()
}
