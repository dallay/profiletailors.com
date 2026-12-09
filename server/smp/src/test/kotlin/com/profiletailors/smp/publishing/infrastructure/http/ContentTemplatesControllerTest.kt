package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.ContentTemplateResult
import com.profiletailors.smp.publishing.application.ContentTemplatesResult
import com.profiletailors.smp.publishing.application.CreateContentTemplateCommand
import com.profiletailors.smp.publishing.application.DeleteContentTemplateCommand
import com.profiletailors.smp.publishing.application.ListContentTemplatesQuery
import com.profiletailors.smp.publishing.application.UpdateContentTemplateCommand
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import java.time.Instant

class ContentTemplatesControllerTest {
    @Test
    fun `list returns workspace templates from the mediator`() = runTest {
        val result = ContentTemplatesResult(listOf(template))
        val mediator = mockk<Mediator>()
        coEvery { mediator.send<ListContentTemplatesQuery, ContentTemplatesResult>(any()) } returns result

        val response = ContentTemplatesController(mediator).list()

        assertEquals(result, response)
    }

    @Test
    fun `create returns created response and sends the template fields`() = runTest {
        val mediator = mockk<Mediator>()
        coEvery { mediator.send<CreateContentTemplateCommand, ContentTemplateResult>(any()) } returns template

        val response = ContentTemplatesController(mediator).create(
            ContentTemplateRequest("Weekly post", "Main content", "Read more", "Profile Tailors"),
        )

        assertEquals(HttpStatus.CREATED, response.statusCode)
        assertEquals(template, response.body)
        coVerify {
            mediator.send<CreateContentTemplateCommand, ContentTemplateResult>(
                CreateContentTemplateCommand("Weekly post", "Main content", "Read more", "Profile Tailors"),
            )
        }
    }

    @Test
    fun `update sends the selected template identifier and new fields`() = runTest {
        val mediator = mockk<Mediator>()
        coEvery { mediator.send<UpdateContentTemplateCommand, ContentTemplateResult>(any()) } returns template

        val response = ContentTemplatesController(mediator).update(
            template.id,
            ContentTemplateRequest("Updated", "Updated body", null, null),
        )

        assertEquals(template, response)
        coVerify {
            mediator.send<UpdateContentTemplateCommand, ContentTemplateResult>(
                UpdateContentTemplateCommand(template.id, "Updated", "Updated body", null, null),
            )
        }
    }

    @Test
    fun `delete returns no content and sends the selected identifier`() = runTest {
        val mediator = mockk<Mediator>()
        coEvery { mediator.send<DeleteContentTemplateCommand, Unit>(any()) } returns Unit

        val response = ContentTemplatesController(mediator).delete(template.id)

        assertEquals(HttpStatus.NO_CONTENT, response.statusCode)
        coVerify { mediator.send<DeleteContentTemplateCommand, Unit>(DeleteContentTemplateCommand(template.id)) }
    }

    private companion object {
        val template = ContentTemplateResult(
            id = "298962b2-35c5-508a-ac20-ba8a9e1c4409",
            workspaceId = "d3d9800f-120a-501e-ad01-401e54e8f766",
            name = "Weekly post",
            bodyText = "Main content",
            callToAction = "Read more",
            signature = "Profile Tailors",
            createdAt = Instant.parse("2026-08-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-08-01T00:00:00Z"),
        )
    }
}
