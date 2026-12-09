package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.context.ResourceContext
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.common.domain.context.ResourceContextType
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import com.profiletailors.smp.authorization.domain.AuthorizationDeniedException
import com.profiletailors.smp.publishing.domain.ContentTemplate
import com.profiletailors.smp.publishing.domain.ContentTemplateRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class ContentTemplateCommandHandlersTest {
    private val repository = FakeRepository()
    private val context = FixedResourceContextProvider("workspace-1")
    private val clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `create handler trims fields and persists them in the active workspace`() = runTest {
        val result = CreateContentTemplateHandler(
            resourceContextProvider = context,
            repository = repository,
            clock = clock,
            membershipGate = mockk(relaxed = true),
        ).handle(
            CreateContentTemplateCommand(
                name = "  Weekly post  ",
                bodyText = "  Main content  ",
                callToAction = "  Read more  ",
                signature = "  Profile Tailors  ",
            ),
        )

        assertEquals("Weekly post", result.name)
        assertEquals("Main content", result.bodyText)
        assertEquals("Read more", result.callToAction)
        assertEquals("Profile Tailors", result.signature)
        assertEquals("workspace-1", repository.created.single().workspaceId)
    }

    @Test
    fun `create handler rejects blank required fields before persistence`() = runTest {
        val handler = CreateContentTemplateHandler(
            resourceContextProvider = context,
            repository = repository,
            clock = clock,
            membershipGate = mockk(relaxed = true),
        )

        assertThrows(ContentTemplateNameBlankException::class.java) {
            kotlinx.coroutines.runBlocking {
                handler.handle(CreateContentTemplateCommand(" ", "Main content", null, null))
            }
        }
        assertThrows(ContentTemplateBodyBlankException::class.java) {
            kotlinx.coroutines.runBlocking {
                handler.handle(CreateContentTemplateCommand("Weekly post", "  ", null, null))
            }
        }
        assertEquals(emptyList<ContentTemplate>(), repository.created)
    }

    @Test
    fun `create handler denies users without active workspace membership`() = runTest {
        val freshRepository = FakeRepository()
        val membershipGate = mockk<WorkspaceMembershipGate>()
        coEvery { membershipGate.requireActiveMember(any()) } throws AuthorizationDeniedException()
        val handler = CreateContentTemplateHandler(
            resourceContextProvider = context,
            repository = freshRepository,
            clock = clock,
            membershipGate = membershipGate,
        )

        assertThrows(AuthorizationDeniedException::class.java) {
            kotlinx.coroutines.runBlocking {
                handler.handle(CreateContentTemplateCommand("Weekly post", "Main content", null, null))
            }
        }
        assertEquals(emptyList<ContentTemplate>(), freshRepository.created)
    }

    @Test
    fun `list handler returns only templates from the active workspace`() = runTest {
        repository.created += template("template-1", "workspace-1")
        repository.created += template("template-2", "workspace-2")

        val result = ListContentTemplatesHandler(
            resourceContextProvider = context,
            repository = repository,
            membershipGate = mockk(relaxed = true),
        ).handle(ListContentTemplatesQuery)

        assertEquals(listOf("template-1"), result.templates.map { it.id })
    }

    @Test
    fun `update handler changes template fields in the active workspace`() = runTest {
        repository.created += template("template-1", "workspace-1")

        val result = UpdateContentTemplateHandler(
            resourceContextProvider = context,
            repository = repository,
            clock = clock,
            membershipGate = mockk(relaxed = true),
        ).handle(
            UpdateContentTemplateCommand(
                templateId = "template-1",
                name = " Updated name ",
                bodyText = " Updated body ",
                callToAction = null,
                signature = " Updated signature ",
            ),
        )

        assertEquals("Updated name", result.name)
        assertEquals("Updated body", result.bodyText)
        assertEquals(null, result.callToAction)
        assertEquals("Updated signature", result.signature)
        assertEquals("workspace-1", repository.created.single().workspaceId)
    }

    @Test
    fun `update and delete handlers hide templates outside the active workspace`() = runTest {
        repository.created += template("template-1", "workspace-2")
        val updateHandler = UpdateContentTemplateHandler(
            resourceContextProvider = context,
            repository = repository,
            clock = clock,
            membershipGate = mockk(relaxed = true),
        )
        val deleteHandler = DeleteContentTemplateHandler(
            resourceContextProvider = context,
            repository = repository,
            membershipGate = mockk(relaxed = true),
        )

        assertThrows(ContentTemplateNotFoundException::class.java) {
            kotlinx.coroutines.runBlocking {
                updateHandler.handle(
                    UpdateContentTemplateCommand("template-1", "Name", "Body", null, null),
                )
            }
        }
        assertThrows(ContentTemplateNotFoundException::class.java) {
            kotlinx.coroutines.runBlocking { deleteHandler.handle(DeleteContentTemplateCommand("template-1")) }
        }
        assertEquals("workspace-2", repository.created.single().workspaceId)
    }

    private class FixedResourceContextProvider(private val workspaceId: String) : ResourceContextProvider {
        override suspend fun current(): ResourceContext = ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
    }

    private fun template(id: String, workspaceId: String) = ContentTemplate(
        id = id,
        workspaceId = workspaceId,
        name = "Weekly post",
        bodyText = "Main content",
        callToAction = null,
        signature = null,
        createdAt = Instant.parse("2026-07-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-07-01T00:00:00Z"),
    )

    private class FakeRepository : ContentTemplateRepository {
        val created = mutableListOf<ContentTemplate>()

        override suspend fun listByWorkspace(workspaceId: String): List<ContentTemplate> =
            created.filter { it.workspaceId == workspaceId }

        override suspend fun findByWorkspaceAndId(workspaceId: String, templateId: String): ContentTemplate? =
            created.firstOrNull { it.workspaceId == workspaceId && it.id == templateId }

        override suspend fun create(template: ContentTemplate): ContentTemplate {
            created += template
            return template
        }

        override suspend fun update(template: ContentTemplate): Boolean {
            val index = created.indexOfFirst { it.workspaceId == template.workspaceId && it.id == template.id }
            if (index < 0) return false
            created[index] = template
            return true
        }

        override suspend fun delete(workspaceId: String, templateId: String): Boolean =
            created.removeIf { it.workspaceId == workspaceId && it.id == templateId }
    }
}
