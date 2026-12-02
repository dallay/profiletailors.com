package com.profiletailors.smp.bdd.glue

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import io.cucumber.java.en.When
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

class NonMemberPublishingChannelsBddSteps {
    @Autowired
    private lateinit var webTestClient: WebTestClient

    private val objectMapper = jacksonObjectMapper()

    @When("the non-member lists connected channels in workspace {string}")
    fun whenNonMemberListsConnectedChannels(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.get()
            .uri("/api/publishing/channels")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member refreshes channel avatars in workspace {string}")
    fun whenNonMemberRefreshesChannelAvatars(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/channels/refresh-avatars")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member initiates a LinkedIn connection in workspace {string}")
    fun whenNonMemberInitiatesLinkedInConnection(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/linkedin/connections/initiate")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"redirectUri":"https://app.example.com/callback"}""")
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member completes a LinkedIn connection in workspace {string}")
    fun whenNonMemberCompletesLinkedInConnection(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/linkedin/connections/complete")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                objectMapper.writeValueAsString(
                    mapOf(
                        "authorizationCode" to "non-member-code",
                        "redirectUri" to "https://app.example.com/callback",
                        "state" to "invalid-state",
                    ),
                ),
            )
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member initiates a Threads provider connection in workspace {string}")
    fun whenNonMemberInitiatesThreadsProviderConnection(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/THREADS/connections/initiate")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue("""{"redirectUri":"https://app.example.com/callback"}""")
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member completes a Threads provider connection in workspace {string}")
    fun whenNonMemberCompletesThreadsProviderConnection(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.post()
            .uri("/api/publishing/THREADS/connections/complete")
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                objectMapper.writeValueAsString(
                    mapOf(
                        "authorizationCode" to "non-member-code",
                        "redirectUri" to "https://app.example.com/callback",
                        "state" to "invalid-state",
                    ),
                ),
            )
            .exchange()
            .expectBody()
            .returnResult()
    }

    @When("the non-member disconnects the LinkedIn connection in workspace {string}")
    fun whenNonMemberDisconnectsLinkedInConnection(workspaceId: String) {
        RecurringPublishingState.latestPublishingResponse = webTestClient.delete()
            .uri(
                "/api/publishing/LINKEDIN/connections/" +
                    PublishingAuthorizationBddFixtures.NON_MEMBER_CONNECTION_ID,
            )
            .header(HttpHeaders.AUTHORIZATION, BddDatabaseSupport.VERIFIED_USER_BEARER)
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .header(BddDatabaseSupport.WORKSPACE_HEADER, workspaceId)
            .exchange()
            .expectBody()
            .returnResult()
    }
}
