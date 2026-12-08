package com.profiletailors.smp.tenancy.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.platform.infrastructure.http.WebFluxConfiguration
import com.profiletailors.smp.tenancy.application.CreateWorkspaceCommand
import com.profiletailors.smp.tenancy.application.WorkspaceOwnerAccessDeniedException
import com.profiletailors.smp.tenancy.application.WorkspaceSummary
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

class WorkspaceControllerWebTest {
    private val mediator = mockk<Mediator>()
    private val client = WebTestClient
        .bindToController(WorkspaceController(mediator))
        .controllerAdvice(TenancyProblemDetailsHandler())
        .apiVersioning {
            it.useVersionResolver(WebFluxConfiguration.MediaTypeVersionResolver())
        }
        .build()

    private fun WebTestClient.RequestBodySpec.withV1Accept(): WebTestClient.RequestBodySpec =
        header(HttpHeaders.ACCEPT, "application/vnd.api.v1+json")

    @Test
    fun `POST create workspace returns 201 with WorkspaceSummary body`() {
        coEvery { mediator.send(CreateWorkspaceCommand("Growth Team")) } returns WorkspaceSummary(
            workspaceId = "e6ff7f1f-08ce-47e7-b6bd-6af25a207d05",
            name = "Growth Team",
            role = "OWNER",
            icon = null,
        )

        client.post()
            .uri("/api/tenancy/workspaces")
            .withV1Accept()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"name":"Growth Team"}""")
            .exchange()
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.workspaceId").isEqualTo("e6ff7f1f-08ce-47e7-b6bd-6af25a207d05")
            .jsonPath("$.name").isEqualTo("Growth Team")
            .jsonPath("$.role").isEqualTo("OWNER")
            .jsonPath("$.icon").doesNotExist()

        coVerify(exactly = 1) { mediator.send(CreateWorkspaceCommand("Growth Team")) }
    }

    @Test
    fun `POST create workspace rejects blank name with 400`() {
        client.post()
            .uri("/api/tenancy/workspaces")
            .withV1Accept()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"name":"   "}""")
            .exchange()
            .expectStatus().isBadRequest

        coVerify(exactly = 0) { mediator.send(any<CreateWorkspaceCommand>()) }
    }

    @Test
    fun `POST create workspace rejects name over 255 characters with 400`() {
        val oversized = "a".repeat(256)

        client.post()
            .uri("/api/tenancy/workspaces")
            .withV1Accept()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"name":"$oversized"}""")
            .exchange()
            .expectStatus().isBadRequest

        coVerify(exactly = 0) { mediator.send(any<CreateWorkspaceCommand>()) }
    }

    @Test
    fun `POST create workspace maps non-user access denial to 403`() {
        coEvery { mediator.send(CreateWorkspaceCommand("Blocked Workspace")) } throws
            WorkspaceOwnerAccessDeniedException()

        client.post()
            .uri("/api/tenancy/workspaces")
            .withV1Accept()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"name":"Blocked Workspace"}""")
            .exchange()
            .expectStatus().isForbidden
            .expectBody()
            .jsonPath("$.title").isEqualTo("Workspace owner access denied")
    }
}
