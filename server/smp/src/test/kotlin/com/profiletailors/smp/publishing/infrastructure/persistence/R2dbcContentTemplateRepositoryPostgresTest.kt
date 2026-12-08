package com.profiletailors.smp.publishing.infrastructure.persistence

import com.profiletailors.smp.integration.support.PostgresDatabaseTestBase
import com.profiletailors.smp.integration.support.PostgresTestContainerSupport
import com.profiletailors.smp.publishing.domain.ContentTemplate
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Instant
import java.util.UUID

@Tag("postgres")
@Testcontainers(disabledWithoutDocker = true)
class R2dbcContentTemplateRepositoryPostgresTest : PostgresDatabaseTestBase() {
    override val postgres = postgresContainer

    private val repository by lazy { R2dbcContentTemplateRepository(databaseClient) }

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

    companion object {
        private const val WORKSPACE_1 = "d3d9800f-120a-501e-ad01-401e54e8f766"
        private const val WORKSPACE_2 = "57af0326-afba-57ec-83e4-15ec87ecc8bc"
        private const val TEMPLATE_1 = "298962b2-35c5-508a-ac20-ba8a9e1c4409"

        @Container
        val postgresContainer = PostgresTestContainerSupport.newContainer("content_templates")
    }
}
