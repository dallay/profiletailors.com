package com.profiletailors.smp.integration

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.controllers.GlobalExceptionHandler
import com.profiletailors.smp.identity.infrastructure.security.bffSessionCsrfMatcher
import com.profiletailors.smp.platform.infrastructure.http.WebFluxConfiguration
import com.profiletailors.smp.tenancy.application.CreateWorkspaceCommand
import com.profiletailors.smp.tenancy.application.WorkspaceSummary
import com.profiletailors.smp.tenancy.infrastructure.http.WorkspaceController
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.csrf
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockUser
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.springSecurity
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.reactive.config.ApiVersionConfigurer
import org.springframework.web.reactive.config.EnableWebFlux
import org.springframework.web.reactive.config.WebFluxConfigurer

@SpringJUnitConfig(
    WorkspaceCreationEndpointTest.HttpConfiguration::class,
    WorkspaceController::class,
    GlobalExceptionHandler::class,
)
class WorkspaceCreationEndpointTest {
    @Autowired
    private lateinit var context: ApplicationContext

    private lateinit var client: WebTestClient

    @BeforeEach
    fun setUp() {
        client = WebTestClient.bindToApplicationContext(context)
            .apply(springSecurity())
            .configureClient()
            .build()
    }

    @Test
    fun `creates workspace for authenticated session with csrf`() {
        val command = CreateWorkspaceCommand("Team")
        val mediator = context.getBean(Mediator::class.java)
        coEvery { mediator.send(command) } returns WorkspaceSummary("ws-created", "Team", "OWNER")

        createWorkspace(sessionClient().mutateWith(csrf()), command.name)
            .expectStatus().isCreated
            .expectBody()
            .jsonPath("$.workspaceId").isEqualTo("ws-created")
            .jsonPath("$.name").isEqualTo("Team")
            .jsonPath("$.role").isEqualTo("OWNER")

        coVerify(exactly = 1) { mediator.send(command) }
    }

    @Test
    fun `rejects unauthenticated creation`() {
        createWorkspace(client, "Team").expectStatus().isUnauthorized
    }

    @Test
    fun `rejects blank and oversized workspace names`() {
        val authenticated = sessionClient().mutateWith(csrf())
        for (name in listOf("   ", "a".repeat(256))) {
            createWorkspace(authenticated, name)
                .expectStatus().isBadRequest
                .expectBody()
                .jsonPath("$.errorCategory").isEqualTo("VALIDATION")
                .jsonPath("$.errors[0].field").isEqualTo("name")
        }
    }

    @Test
    fun `rejects authenticated session creation without csrf`() {
        createWorkspace(sessionClient(), "Team").expectStatus().isForbidden
    }

    private fun sessionClient(): WebTestClient = client.mutate()
        .defaultCookie("SESSION", "workspace-test-session")
        .build()
        .mutateWith(mockUser())

    private fun createWorkspace(client: WebTestClient, name: String): WebTestClient.ResponseSpec = client.post()
        .uri("/api/tenancy/workspaces")
        .contentType(MediaType.APPLICATION_JSON)
        .accept(MediaType.parseMediaType("application/vnd.api.v1+json"))
        .bodyValue(mapOf("name" to name))
        .exchange()

    @TestConfiguration(proxyBeanMethods = false)
    @EnableWebFlux
    @EnableWebFluxSecurity
    class HttpConfiguration : WebFluxConfigurer {
        override fun configureApiVersioning(configurer: ApiVersionConfigurer) {
            configurer.useVersionResolver(WebFluxConfiguration.MediaTypeVersionResolver())
        }

        @Bean
        fun mediator(): Mediator = mockk()

        @Bean
        fun securityWebFilterChain(http: ServerHttpSecurity): SecurityWebFilterChain = http
            .csrf { it.requireCsrfProtectionMatcher(bffSessionCsrfMatcher()) }
            .authorizeExchange { it.anyExchange().authenticated() }
            .build()
    }
}
