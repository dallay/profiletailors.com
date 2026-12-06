package com.profiletailors.smp.identity.infrastructure

import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.VerifiedEmailSyncResult
import com.profiletailors.smp.identity.domain.EmailStatus
import com.profiletailors.smp.identity.domain.ExternalIdentityLink
import com.profiletailors.smp.identity.domain.ExternalIdentityLinkStatus
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.DuplicateKeyException
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class R2dbcExternalIdentityLinkGateway(private val databaseClient: DatabaseClient) : ExternalIdentityLinkGateway {
    override suspend fun create(issuer: String, subject: String, principalId: String) {
        try {
            databaseClient.sql(
                "INSERT INTO external_identity_links (issuer, subject, principal_id, link_status) " +
                    "VALUES (:$ISSUER, :$SUBJECT, :principalId, 'APPROVED')",
            )
                .bind(ISSUER, issuer)
                .bind(SUBJECT, subject)
                .bind(PRINCIPAL_ID, UUID.fromString(principalId))
                .fetch()
                .rowsUpdated()
                .awaitSingle()
        } catch (exception: DuplicateKeyException) {
            throw com.profiletailors.smp.identity.application.ExternalIdentityLinkConflictException(exception)
        }
    }

    override suspend fun findByIssuerAndSubject(issuer: String, subject: String): List<ExternalIdentityLink> =
        databaseClient.sql(
            """
            SELECT issuer, subject, principal_id, link_status
            FROM external_identity_links
            WHERE issuer = :issuer AND subject = :subject
            LIMIT 2
            """.trimIndent(),
        )
            .bind("issuer", issuer)
            .bind("subject", subject)
            .map { row, _ ->
                ExternalIdentityLink(
                    issuer = requireNotNull(row.get("issuer", String::class.java)),
                    subject = requireNotNull(row.get("subject", String::class.java)),
                    principalId = requireNotNull(row.get("principal_id", UUID::class.java)).toString(),
                    status = ExternalIdentityLinkStatus.valueOf(
                        requireNotNull(row.get("link_status", String::class.java)),
                    ),
                )
            }
            .all()
            .collectList()
            .awaitSingle()

    override suspend fun synchronizeVerifiedEmail(principalId: String, email: String): VerifiedEmailSyncResult {
        val normalizedEmail = email.trim().lowercase()
        val principalUuid = UUID.fromString(principalId)
        val existingEmail = databaseClient.sql(
            "SELECT email FROM user_identities WHERE principal_id = :principalId",
        )
            .bind(PRINCIPAL_ID, principalUuid)
            .map { row, _ -> UserIdentityEmail(row.get("email", String::class.java)) }
            .one()
            .awaitSingleOrNull()
            ?.email

        if (existingEmail != normalizedEmail && isEmailTakenByOtherPrincipal(principalUuid, normalizedEmail)) {
            return VerifiedEmailSyncResult.CONFLICT
        }

        return try {
            val updatedRows = databaseClient.sql(
                """
                UPDATE user_identities
                SET email = :email, email_status = :emailStatus
                WHERE principal_id = :principalId
                """.trimIndent(),
            )
                .bind("email", normalizedEmail)
                .bind("emailStatus", EmailStatus.VERIFIED.name)
                .bind(PRINCIPAL_ID, principalUuid)
                .fetch()
                .rowsUpdated()
                .awaitSingle()
            when {
                updatedRows != 1L -> VerifiedEmailSyncResult.CONFLICT
                existingEmail == normalizedEmail -> VerifiedEmailSyncResult.UNCHANGED
                else -> VerifiedEmailSyncResult.UPDATED
            }
        } catch (exception: DataIntegrityViolationException) {
            if (exception.message.orEmpty().contains("uq_user_identities_email")) {
                VerifiedEmailSyncResult.CONFLICT
            } else {
                throw exception
            }
        }
    }

    private suspend fun isEmailTakenByOtherPrincipal(principalUuid: UUID, normalizedEmail: String): Boolean =
        databaseClient.sql(
            """
            SELECT EXISTS (
                SELECT 1 FROM user_identities
                WHERE principal_id <> :principalId
                  AND lower(regexp_replace(email, '^[[:space:]]+|[[:space:]]+$', '', 'g')) = :email
            ) AS occupied
            """.trimIndent(),
        )
            .bind(PRINCIPAL_ID, principalUuid)
            .bind("email", normalizedEmail)
            .map { row, _ -> row.get("occupied", Boolean::class.javaObjectType) == true }
            .one()
            .awaitSingleOrNull() == true

    private data class UserIdentityEmail(val email: String?)

    private companion object {
        const val PRINCIPAL_ID = "principalId"
        const val ISSUER = "issuer"
        const val SUBJECT = "subject"
    }
}
