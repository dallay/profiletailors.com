package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.integration.support.PostgresDatabaseTestBase
import com.profiletailors.smp.integration.support.PostgresTestContainerSupport
import com.profiletailors.smp.publishing.domain.ContentTemplate
import com.profiletailors.smp.publishing.domain.ContentTemplateQuotaExceededException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import reactor.core.publisher.Mono
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.TimeoutException

@Tag("postgres")
@Testcontainers(disabledWithoutDocker = true)
class R2dbcContentTemplateRepositoryPostgresTest : PostgresDatabaseTestBase() {
    override val postgres = postgresContainer

    private val repository by lazy {
        R2dbcContentTemplateRepository(databaseClient, transactionalOperator, Duration.ofSeconds(10))
    }

    @Test
    fun `persists and isolates templates by workspace`() = runTest {
        seedWorkspace(WORKSPACE_1)
        seedWorkspace(WORKSPACE_2)
        val original = template(WORKSPACE_1, TEMPLATE_1)
        repository.create(original)

        assertEquals(original, repository.findByWorkspaceAndId(WORKSPACE_1, TEMPLATE_1))
        assertEquals(listOf(original), repository.listByWorkspace(WORKSPACE_1))
        assertEquals(null, repository.findByWorkspaceAndId(WORKSPACE_2, TEMPLATE_1))
        assertEquals(emptyList<ContentTemplate>(), repository.listByWorkspace(WORKSPACE_2))

        val updated = original.copy(name = "Updated", updatedAt = Instant.parse("2026-08-02T00:00:00Z"))
        assertTrue(repository.update(updated))
        assertEquals(updated, repository.findByWorkspaceAndId(WORKSPACE_1, TEMPLATE_1))
        assertFalse(repository.update(updated.copy(workspaceId = WORKSPACE_2)))
        assertTrue(repository.delete(WORKSPACE_1, TEMPLATE_1))
        assertFalse(repository.delete(WORKSPACE_1, TEMPLATE_1))
    }

    @Test
    fun `allows one hundred templates and rejects the next create`() = runTest {
        seedWorkspace(WORKSPACE_1)
        val firstTemplate = template(WORKSPACE_1, UUID.randomUUID().toString())
        repository.create(firstTemplate)
        repeat(MAX_TEMPLATES_PER_WORKSPACE - 1) {
            repository.create(template(WORKSPACE_1, UUID.randomUUID().toString()))
        }

        assertEquals(MAX_TEMPLATES_PER_WORKSPACE, repository.listByWorkspace(WORKSPACE_1).size)
        assertTrue(repository.update(firstTemplate.copy(name = "Updated at quota")))
        var rejected = false
        try {
            repository.create(template(WORKSPACE_1, UUID.randomUUID().toString()))
        } catch (_: ContentTemplateQuotaExceededException) {
            rejected = true
        }
        assertTrue(rejected)
    }

    @Test
    fun `concurrent creates cannot exceed the workspace template quota`() = runTest {
        seedWorkspace(WORKSPACE_1)
        repeat(MAX_TEMPLATES_PER_WORKSPACE - 1) {
            repository.create(template(WORKSPACE_1, UUID.randomUUID().toString()))
        }

        val results = coroutineScope {
            (1..2).map {
                async(Dispatchers.IO) {
                    try {
                        repository.create(template(WORKSPACE_1, UUID.randomUUID().toString()))
                        true
                    } catch (_: ContentTemplateQuotaExceededException) {
                        false
                    }
                }
            }.awaitAll()
        }

        assertEquals(1, results.count { it })
        assertEquals(MAX_TEMPLATES_PER_WORKSPACE, repository.listByWorkspace(WORKSPACE_1).size)
    }

    @Test
    fun `workspace list is bounded without deleting rows beyond the result limit`() = runTest {
        seedWorkspace(WORKSPACE_1)
        databaseClient.sql(
            """
                INSERT INTO publishing_content_templates (
                    id, workspace_id, name, body_text, call_to_action, signature, created_at, updated_at
                )
                SELECT md5('content-template-' || series)::uuid, :workspaceId, 'Template', 'Main content', '', '',
                    NOW(), NOW()
                FROM generate_series(1, 101) AS series
            """.trimIndent(),
        )
            .bind("workspaceId", UUID.fromString(WORKSPACE_1))
            .fetch()
            .rowsUpdated()
            .awaitSingle()

        assertEquals(100, repository.listByWorkspace(WORKSPACE_1).size)
        assertEquals(101L, countTemplates(WORKSPACE_1))
    }

    @Test
    fun `workspace list query has a bounded timeout`() = runTest {
        val connection = connectionFactory.create().awaitSingle()
        connection.beginTransaction().awaitSingleOrNull()
        try {
            Mono.from(
                connection.createStatement("LOCK TABLE publishing_content_templates IN ACCESS EXCLUSIVE MODE")
                    .execute(),
            ).awaitSingle()
            val shortTimeoutRepository = R2dbcContentTemplateRepository(
                databaseClient,
                transactionalOperator,
                Duration.ofMillis(250),
            )

            var timedOut = false
            try {
                shortTimeoutRepository.listByWorkspace(WORKSPACE_1)
            } catch (_: TimeoutException) {
                timedOut = true
            }
            assertTrue(timedOut)
        } finally {
            connection.rollbackTransaction().awaitSingleOrNull()
            connection.close().awaitSingleOrNull()
        }
    }

    private fun template(workspaceId: String, id: String) = ContentTemplate(
        id = id,
        workspaceId = workspaceId,
        name = "Weekly post",
        bodyText = "Main content",
        callToAction = "Read more",
        signature = null,
        createdAt = Instant.parse("2026-08-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-08-01T00:00:00Z"),
    )

    private suspend fun seedWorkspace(id: String) {
        databaseClient.sql(
            "INSERT INTO workspaces (id, name, status, icon) VALUES (:id, :name, 'ACTIVE', NULL)",
        )
            .bind("id", UUID.fromString(id))
            .bind("name", id)
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    private suspend fun countTemplates(workspaceId: String): Long = databaseClient.sql(
        "SELECT COUNT(*) AS count FROM publishing_content_templates WHERE workspace_id = :workspaceId",
    )
        .bind("workspaceId", UUID.fromString(workspaceId))
        .map { row, _ -> requireNotNull(row.get("count", Long::class.javaObjectType)) }
        .one()
        .awaitSingle()

    companion object {
        private const val MAX_TEMPLATES_PER_WORKSPACE = 100
        private const val WORKSPACE_1 = "d3d9800f-120a-501e-ad01-401e54e8f766"
        private const val WORKSPACE_2 = "57af0326-afba-57ec-83e4-15ec87ecc8bc"
        private const val TEMPLATE_1 = "298962b2-35c5-508a-ac20-ba8a9e1c4409"

        @Container
        val postgresContainer = PostgresTestContainerSupport.newContainer("content_templates")
    }
}
