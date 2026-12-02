package com.profiletailors.smp.bdd.glue

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.When
import kotlinx.coroutines.runBlocking
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.time.Instant

class NonMemberPublicationBddSteps {
    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Autowired
    private lateinit var bddDatabaseSupport: BddDatabaseSupport

    private val objectMapper = jacksonObjectMapper()
    private var workspaceId: String? = null
    private var publicationId: String? = null

    @Before
    fun resetNonMemberPublicationState() {
        workspaceId = null
        publicationId = null
    }

    @Given("workspace {string} has a connected LinkedIn account for a non-member")
    fun givenWorkspaceHasLinkedInAccountForNonMember(workspaceId: String) = runBlocking {
        PublishingAuthorizationBddFixtures.seedNonMemberAccount(bddDatabaseSupport, workspaceId)
        this@NonMemberPublicationBddSteps.workspaceId = workspaceId
    }

    @Given("the non-member workspace has a {string} publication")
    fun givenNonMemberWorkspaceHasPublication(status: String) = runBlocking {
        val selectedWorkspaceId = requireNotNull(workspaceId)
        val seededPublicationId = "19a9e3be-9d8a-5e1b-8a3c-6400017ecad3"
        when (status.lowercase()) {
            "draft" -> bddDatabaseSupport.seedDraftPublication(
                publicationId = seededPublicationId,
                socialAccountId = PublishingAuthorizationBddFixtures.NON_MEMBER_SOCIAL_ACCOUNT_ID,
                title = "Foreign draft",
                bodyText = "Private publication body",
                workspaceId = selectedWorkspaceId,
            )
            "scheduled" -> bddDatabaseSupport.seedScheduledPublication(
                publicationId = seededPublicationId,
                socialAccountId = PublishingAuthorizationBddFixtures.NON_MEMBER_SOCIAL_ACCOUNT_ID,
                scheduledFor = Instant.now().plus(java.time.Duration.ofDays(7)),
                title = "Foreign scheduled publication",
                bodyText = "Private scheduled body",
                workspaceId = selectedWorkspaceId,
            )
            "failed" -> bddDatabaseSupport.seedFailedPublication(
                publicationId = seededPublicationId,
                socialAccountId = PublishingAuthorizationBddFixtures.NON_MEMBER_SOCIAL_ACCOUNT_ID,
                workspaceId = selectedWorkspaceId,
            )
            else -> error("Unsupported non-member publication status: $status")
        }
        publicationId = seededPublicationId
    }

    @When("the non-member creates a publication in workspace {string}")
    fun whenNonMemberCreatesPublication(selectedWorkspaceId: String) {
        require(selectedWorkspaceId == workspaceId)
        val body = objectMapper.writeValueAsString(
            mapOf(
                "socialAccountId" to PublishingAuthorizationBddFixtures.NON_MEMBER_SOCIAL_ACCOUNT_ID,
                "bodyText" to "Private publication body",
                "scheduleMode" to "NOW",
            ),
        )
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/publications")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, selectedWorkspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member edits the publication in workspace {string}")
    fun whenNonMemberEditsPublication(selectedWorkspaceId: String) {
        require(selectedWorkspaceId == workspaceId)
        val body = objectMapper.writeValueAsString(
            mapOf(
                "socialAccountId" to PublishingAuthorizationBddFixtures.NON_MEMBER_SOCIAL_ACCOUNT_ID,
                "title" to "Updated foreign publication",
                "bodyText" to "Updated private body",
                "scheduleMode" to "NOW",
            ),
        )
        RecurringPublishingState.latestPublishingResponse = webTestClient.patch()
            .uri("/api/publishing/publications/${requireNotNull(publicationId)}")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, selectedWorkspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member deletes the publication in workspace {string}")
    fun whenNonMemberDeletesPublication(selectedWorkspaceId: String) {
        require(selectedWorkspaceId == workspaceId)
        RecurringPublishingState.latestPublishingResponse = webTestClient.delete()
            .uri("/api/publishing/publications/${requireNotNull(publicationId)}")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, selectedWorkspaceId)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member cancels the publication in workspace {string}")
    fun whenNonMemberCancelsPublication(selectedWorkspaceId: String) {
        require(selectedWorkspaceId == workspaceId)
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/publications/${requireNotNull(publicationId)}/cancel")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, selectedWorkspaceId)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member retries the publication in workspace {string}")
    fun whenNonMemberRetriesPublication(selectedWorkspaceId: String) {
        require(selectedWorkspaceId == workspaceId)
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/publications/${requireNotNull(publicationId)}/retry")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, selectedWorkspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"scheduleMode":"NOW"}""")
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member reschedules the publication in workspace {string}")
    fun whenNonMemberReschedulesPublication(selectedWorkspaceId: String) {
        require(selectedWorkspaceId == workspaceId)
        val body = objectMapper.writeValueAsString(
            mapOf(
                "scheduleMode" to "SCHEDULED_AT",
                "scheduledFor" to Instant.now().plus(java.time.Duration.ofDays(8)).toString(),
            ),
        )
        RecurringPublishingState.latestPublishingResponse = webTestClient.patch()
            .uri("/api/publishing/publications/${requireNotNull(publicationId)}/reschedule")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, selectedWorkspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(body)
            .exchange()
            .expectBody()
            .returnResult()
    }
}
