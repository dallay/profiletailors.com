package com.profiletailors.smp.bdd.glue

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.test.web.reactive.server.EntityExchangeResult
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

class ContentTemplatesBddSteps {
    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Autowired
    private lateinit var databaseClient: DatabaseClient

    private var latestResponse: EntityExchangeResult<ByteArray>? = null
    private var currentTemplateId: String? = null
    private val objectMapper = jacksonObjectMapper()

    @Before
    fun resetContentTemplateState() {
        latestResponse = null
        currentTemplateId = null
    }

    @When(
        "the client creates template {string} with text {string}, CTA {string}, and signature {string}",
    )
    fun createContentTemplate(name: String, bodyText: String, callToAction: String, signature: String) {
        postContentTemplate(name, bodyText, callToAction, signature)
    }

    @When("the client creates a content template named {string} with body {string} and no optional fields")
    fun createContentTemplateWithoutOptionalFields(name: String, bodyText: String) {
        postContentTemplate(name, bodyText, "", "")
    }

    @When("the client creates a content template with body text over the limit")
    fun createContentTemplateWithOversizedBodyText() {
        postContentTemplate("Weekly post", "x".repeat(MAX_BODY_TEXT_LENGTH + 1), "", "")
    }

    @When("the client creates a content template with whitespace-only body text over the limit")
    fun createContentTemplateWithOversizedWhitespaceBodyText() {
        postContentTemplate("Weekly post", " ".repeat(MAX_BODY_TEXT_LENGTH + 1), "", "")
    }

    @When("the client updates a content template with body text over the limit")
    fun updateContentTemplateWithOversizedBodyText() {
        val templateId = requireNotNull(currentTemplateId) { "No content template to update" }
        latestResponse = webTestClient.patch()
            .uri("$CONTENT_TEMPLATES_PATH/$templateId")
            .headers(::addWorkspaceHeaders)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(payload("Weekly post", "x".repeat(MAX_BODY_TEXT_LENGTH + 1), "", ""))
            .exchange()
            .expectBody()
            .returnResult()
    }

    @Given("the active workspace has the maximum number of content templates")
    fun seedWorkspaceTemplateQuota() = runBlocking {
        databaseClient.sql(
            """
                INSERT INTO publishing_content_templates (
                    id, workspace_id, name, body_text, call_to_action, signature, created_at, updated_at
                )
                SELECT md5('bdd-content-template-' || series)::uuid, :workspaceId, 'Template', 'Main content', '', '',
                    NOW(), NOW()
                FROM generate_series(1, $MAX_TEMPLATES_PER_WORKSPACE) AS series
            """.trimIndent(),
        )
            .bind("workspaceId", UUID.fromString(BddDatabaseSupport.WORKSPACE_ID))
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    @Given("a content template named {string} with body {string} exists")
    fun ensureContentTemplateExists(name: String, bodyText: String) {
        postContentTemplate(name, bodyText, "", "")
        assertEquals(201, latestResponse?.status?.value())
        currentTemplateId = responseBody().path("id").asText(null)
    }

    @When("the client lists content templates")
    fun listContentTemplates() {
        latestResponse = webTestClient.get()
            .uri(CONTENT_TEMPLATES_PATH)
            .headers(::addWorkspaceHeaders)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the client lists content templates in workspace {string}")
    fun listContentTemplatesInWorkspace(workspaceId: String) {
        latestResponse = webTestClient.get()
            .uri(CONTENT_TEMPLATES_PATH)
            .headers { headers ->
                headers.setBearerAuth(BddDatabaseSupport.USER_BEARER.removePrefix("Bearer "))
                headers.accept = listOf(MediaType.valueOf(BddDatabaseSupport.API_VERSION_MEDIA_TYPE))
                headers.set(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            }
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the client updates the content template name to {string} and body to {string}")
    fun updateContentTemplate(name: String, bodyText: String) {
        val templateId = requireNotNull(currentTemplateId) { "No content template to update" }
        latestResponse = webTestClient.patch()
            .uri("$CONTENT_TEMPLATES_PATH/$templateId")
            .headers(::addWorkspaceHeaders)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(payload(name, bodyText, "", ""))
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the client updates a content template with an invalid identifier")
    fun updateContentTemplateWithInvalidIdentifier() {
        latestResponse = webTestClient.patch()
            .uri("$CONTENT_TEMPLATES_PATH/not-a-uuid")
            .headers(::addWorkspaceHeaders)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(payload("Weekly post", "Main content", "", ""))
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the client deletes the content template")
    fun deleteContentTemplate() {
        val templateId = requireNotNull(currentTemplateId) { "No content template to delete" }
        latestResponse = webTestClient.delete()
            .uri("$CONTENT_TEMPLATES_PATH/$templateId")
            .headers(::addWorkspaceHeaders)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @Then("the content template response status should be {int}")
    fun verifyContentTemplateStatus(expectedStatus: Int) {
        assertEquals(expectedStatus, latestResponse?.status?.value(), "Unexpected HTTP status")
    }

    @Then("the content template size error should identify field {string} with limit {int}")
    fun verifyContentTemplateSizeProblemDetail(field: String, maximumLength: Int) {
        val problem = responseBody()
        assertEquals("Invalid content template", problem.path("title").asText())
        assertEquals(
            "Content template $field must not exceed $maximumLength characters.",
            problem.path("detail").asText(),
        )
        assertEquals(field, problem.path("field").asText())
        assertEquals(maximumLength, problem.path("maxLength").asInt())
    }

    @Then("the content template quota error should report a limit of {int}")
    fun verifyContentTemplateQuotaProblemDetail(maximumCount: Int) {
        val problem = responseBody()
        assertEquals("Content template limit reached", problem.path("title").asText())
        assertEquals(
            "A workspace can save at most $maximumCount content templates.",
            problem.path("detail").asText(),
        )
        assertEquals(maximumCount, problem.path("limit").asInt())
    }

    @Then("the content template name should be {string}")
    fun verifyContentTemplateName(expectedName: String) {
        assertEquals(expectedName, responseBody().path("name").asText())
    }

    @Then("the content template list should contain {int} item")
    fun verifyContentTemplateCount(expectedCount: Int) {
        val templates = responseBody().path("templates")
        assertTrue(templates.isArray)
        assertEquals(expectedCount, templates.size())
    }

    private fun postContentTemplate(name: String, bodyText: String, callToAction: String, signature: String) {
        latestResponse = webTestClient.post()
            .uri(CONTENT_TEMPLATES_PATH)
            .headers(::addWorkspaceHeaders)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(payload(name, bodyText, callToAction, signature))
            .exchange()
            .expectBody()
            .returnResult()
    }

    private fun payload(name: String, bodyText: String, callToAction: String, signature: String) =
        objectMapper.writeValueAsString(
            mapOf(
                "name" to name,
                "bodyText" to bodyText,
                "callToAction" to callToAction,
                "signature" to signature,
            ),
        )

    private fun addWorkspaceHeaders(headers: HttpHeaders) {
        headers.setBearerAuth(BddDatabaseSupport.USER_BEARER.removePrefix("Bearer "))
        headers.accept = listOf(MediaType.valueOf(BddDatabaseSupport.API_VERSION_MEDIA_TYPE))
        headers.set(BddDatabaseSupport.WORKSPACE_HEADER, BddDatabaseSupport.WORKSPACE_ID)
    }

    private fun responseBody() = objectMapper.readTree(
        latestResponse?.responseBody?.toString(Charsets.UTF_8) ?: "{}",
    )

    companion object {
        private const val MAX_BODY_TEXT_LENGTH = 10_000
        private const val MAX_TEMPLATES_PER_WORKSPACE = 100
        private const val CONTENT_TEMPLATES_PATH = "/api/publishing/content-templates"
    }
}
