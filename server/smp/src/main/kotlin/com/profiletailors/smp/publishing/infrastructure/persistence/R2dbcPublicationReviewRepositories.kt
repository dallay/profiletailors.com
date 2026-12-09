package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.publishing.domain.PublicationPreviewLink
import com.profiletailors.smp.publishing.domain.PublicationPreviewLinkRepository
import com.profiletailors.smp.publishing.domain.PublicationReviewComment
import com.profiletailors.smp.publishing.domain.PublicationReviewCommentRepository
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.OffsetDateTime
import java.util.UUID

private const val COL_REVIEW_ID = "id"
private const val COL_REVIEW_WORKSPACE_ID = "workspace_id"
private const val COL_REVIEW_PUBLICATION_ID = "publication_id"
private const val COL_REVIEW_CREATED_AT = "created_at"
private const val PARAM_REVIEW_ID = "id"
private const val PARAM_REVIEW_WORKSPACE_ID = "workspaceId"
private const val PARAM_REVIEW_PUBLICATION_ID = "publicationId"

@Repository
class R2dbcPublicationReviewCommentRepository(private val databaseClient: DatabaseClient) :
    PublicationReviewCommentRepository {

    override suspend fun listByPublication(
        workspaceId: String,
        publicationId: String,
    ): List<PublicationReviewComment> = databaseClient.sql(
        "SELECT id, workspace_id, publication_id, author_principal_id, body_text, " +
            "resolved, resolved_at, created_at FROM publication_review_comments " +
            "WHERE workspace_id = :workspaceId AND publication_id = :publicationId " +
            "ORDER BY created_at ASC",
    )
        .bind(PARAM_REVIEW_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(PARAM_REVIEW_PUBLICATION_ID, UUID.fromString(publicationId))
        .map { row, _ ->
            PublicationReviewComment(
                id = requireNotNull(row.get(COL_REVIEW_ID, UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(COL_REVIEW_WORKSPACE_ID, UUID::class.java)).toString(),
                publicationId = requireNotNull(row.get(COL_REVIEW_PUBLICATION_ID, UUID::class.java)).toString(),
                authorPrincipalId = requireNotNull(row.get("author_principal_id", UUID::class.java)).toString(),
                bodyText = requireNotNull(row.get("body_text", String::class.java)),
                resolved = requireNotNull(row.get("resolved", Boolean::class.javaObjectType)),
                resolvedAt = row.get("resolved_at", OffsetDateTime::class.java)?.toInstant(),
                createdAt = requireNotNull(row.get(COL_REVIEW_CREATED_AT, OffsetDateTime::class.java)).toInstant(),
            )
        }
        .all()
        .collectList()
        .awaitSingle()

    override suspend fun create(comment: PublicationReviewComment): PublicationReviewComment {
        databaseClient.sql(
            "INSERT INTO publication_review_comments " +
                "(id, workspace_id, publication_id, author_principal_id, body_text, " +
                "resolved, resolved_at, created_at) " +
                "VALUES (:id, :workspaceId, :publicationId, :authorPrincipalId, :bodyText, " +
                ":resolved, :resolvedAt, :createdAt)",
        )
            .bind(PARAM_REVIEW_ID, UUID.fromString(comment.id))
            .bind(PARAM_REVIEW_WORKSPACE_ID, UUID.fromString(comment.workspaceId))
            .bind(PARAM_REVIEW_PUBLICATION_ID, UUID.fromString(comment.publicationId))
            .bind("authorPrincipalId", UUID.fromString(comment.authorPrincipalId))
            .bind("bodyText", comment.bodyText)
            .bind("resolved", comment.resolved)
            .bindNullable("resolvedAt", comment.resolvedAt, Instant::class.java)
            .bind("createdAt", comment.createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return comment
    }

    override suspend fun updateResolved(
        workspaceId: String,
        publicationId: String,
        commentId: String,
        resolved: Boolean,
        resolvedAt: Instant?,
    ): PublicationReviewComment? {
        val updated = databaseClient.sql(
            "UPDATE publication_review_comments SET resolved = :resolved, resolved_at = :resolvedAt " +
                "WHERE id = :id AND workspace_id = :workspaceId AND publication_id = :publicationId",
        )
            .bind("resolved", resolved)
            .bindNullable("resolvedAt", resolvedAt, Instant::class.java)
            .bind(PARAM_REVIEW_ID, UUID.fromString(commentId))
            .bind(PARAM_REVIEW_WORKSPACE_ID, UUID.fromString(workspaceId))
            .bind(PARAM_REVIEW_PUBLICATION_ID, UUID.fromString(publicationId))
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        if (updated == 0L) {
            return null
        }
        return listByPublication(workspaceId, publicationId).firstOrNull { it.id == commentId }
    }
}

@Repository
class R2dbcPublicationPreviewLinkRepository(private val databaseClient: DatabaseClient) :
    PublicationPreviewLinkRepository {

    override suspend fun create(link: PublicationPreviewLink): PublicationPreviewLink {
        databaseClient.sql(
            "INSERT INTO publication_preview_links " +
                "(id, workspace_id, publication_id, token_hash, expires_at, revoked_at, created_by, created_at) " +
                "VALUES (:id, :workspaceId, :publicationId, :tokenHash, :expiresAt, " +
                ":revokedAt, :createdBy, :createdAt)",
        )
            .bind(PARAM_REVIEW_ID, UUID.fromString(link.id))
            .bind(PARAM_REVIEW_WORKSPACE_ID, UUID.fromString(link.workspaceId))
            .bind(PARAM_REVIEW_PUBLICATION_ID, UUID.fromString(link.publicationId))
            .bind("tokenHash", link.tokenHash)
            .bind("expiresAt", link.expiresAt)
            .bindNullable("revokedAt", link.revokedAt, Instant::class.java)
            .bind("createdBy", UUID.fromString(link.createdBy))
            .bind("createdAt", link.createdAt)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
        return link
    }

    override suspend fun findByTokenHash(tokenHash: String): PublicationPreviewLink? = databaseClient.sql(
        "SELECT id, workspace_id, publication_id, token_hash, expires_at, revoked_at, created_by, created_at " +
            "FROM publication_preview_links WHERE token_hash = :tokenHash",
    )
        .bind("tokenHash", tokenHash)
        .map { row, _ ->
            PublicationPreviewLink(
                id = requireNotNull(row.get(COL_REVIEW_ID, UUID::class.java)).toString(),
                workspaceId = requireNotNull(row.get(COL_REVIEW_WORKSPACE_ID, UUID::class.java)).toString(),
                publicationId = requireNotNull(row.get(COL_REVIEW_PUBLICATION_ID, UUID::class.java)).toString(),
                tokenHash = requireNotNull(row.get("token_hash", String::class.java)),
                expiresAt = requireNotNull(row.get("expires_at", OffsetDateTime::class.java)).toInstant(),
                revokedAt = row.get("revoked_at", OffsetDateTime::class.java)?.toInstant(),
                createdBy = requireNotNull(row.get("created_by", UUID::class.java)).toString(),
                createdAt = requireNotNull(row.get(COL_REVIEW_CREATED_AT, OffsetDateTime::class.java)).toInstant(),
            )
        }
        .one()
        .awaitSingleOrNull()

    override suspend fun revoke(
        workspaceId: String,
        publicationId: String,
        linkId: String,
        revokedAt: Instant,
    ): Boolean = databaseClient.sql(
        "UPDATE publication_preview_links SET revoked_at = :revokedAt " +
            "WHERE id = :id AND workspace_id = :workspaceId AND publication_id = :publicationId " +
            "AND revoked_at IS NULL",
    )
        .bind("revokedAt", revokedAt)
        .bind(PARAM_REVIEW_ID, UUID.fromString(linkId))
        .bind(PARAM_REVIEW_WORKSPACE_ID, UUID.fromString(workspaceId))
        .bind(PARAM_REVIEW_PUBLICATION_ID, UUID.fromString(publicationId))
        .fetch()
        .rowsUpdated()
        .awaitSingle() > 0
}
