package com.profiletailors.smp.tenancy.infrastructure

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.ClientRequest
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.ExchangeFunction
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

class KeycloakAdminOrganizationAdapterTest {
    private val properties = KeycloakAdminProperties(
        enabled = true,
        baseUrl = "https://keycloak.ahome.quest",
        realm = "pt",
        clientId = "pt-backend-admin",
        clientSecret = "secret",
        appClientId = "pt-app",
    )

    @Test
    fun `provisions organization with four default groups, client role mappings, and owner membership`() = runTest {
        val requests = mutableListOf<Pair<HttpMethod, String>>()
        val adapter = KeycloakAdminOrganizationAdapter(stubWebClient(requests), properties)

        val orgId = adapter.createOrganization(
            workspaceId = "ws-1",
            workspaceName = "Acme Workspace",
            ownerKeycloakUserId = "kc-user-1",
        )

        assertEquals("org-123", orgId)
        assertTrue(requests.any { it == HttpMethod.POST to "/admin/realms/pt/organizations" })
        assertEquals(
            4,
            requests.count { it == HttpMethod.POST to "/admin/realms/pt/organizations/org-123/groups" },
        )
        assertEquals(
            4,
            requests.count { (method, path) ->
                method == HttpMethod.POST &&
                    path.startsWith("/admin/realms/pt/organizations/org-123/groups/") &&
                    path.endsWith("/role-mappings/clients/client-uuid-1")
            },
        )
        assertTrue(requests.any { it == HttpMethod.POST to "/admin/realms/pt/organizations/org-123/members" })
        assertTrue(
            requests.any {
                it == HttpMethod.PUT to "/admin/realms/pt/organizations/org-123/groups/group-1/members/kc-user-1"
            },
        )
    }

    @Test
    fun `assigns and removes members through Keycloak organization group endpoints`() = runTest {
        val requests = mutableListOf<Pair<HttpMethod, String>>()
        val adapter = KeycloakAdminOrganizationAdapter(stubWebClient(requests), properties)

        adapter.assignMemberToGroup("org-123", "kc-user-2", "editors")
        adapter.removeMemberFromGroup("org-123", "kc-user-2", "editors")

        assertTrue(
            requests.any {
                it == HttpMethod.PUT to "/admin/realms/pt/organizations/org-123/groups/grp-editors/members/kc-user-2"
            },
        )
        assertTrue(
            requests.any {
                it == HttpMethod.DELETE to "/admin/realms/pt/organizations/org-123/groups/grp-editors/members/kc-user-2"
            },
        )
    }

    private fun stubWebClient(recorded: MutableList<Pair<HttpMethod, String>>): WebClient {
        var groupCounter = 0
        val exchange = ExchangeFunction { request: ClientRequest ->
            val path = request.url().rawPath + (request.url().rawQuery?.let { "?$it" } ?: "")
            recorded.add(request.method() to path)
            val response = when {
                path == "/realms/pt/protocol/openid-connect/token" ->
                    jsonResponse("""{"access_token":"admin-tok"}""")

                request.method() == HttpMethod.POST && path == "/admin/realms/pt/organizations" ->
                    createdResponse("https://keycloak.ahome.quest/admin/realms/pt/organizations/org-123")

                path.startsWith("/admin/realms/pt/clients?clientId=pt-app") ->
                    jsonResponse("""[{"id":"client-uuid-1","clientId":"pt-app"}]""")

                request.method() == HttpMethod.POST && path == "/admin/realms/pt/organizations/org-123/groups" ->
                    createdResponse(
                        "https://keycloak.ahome.quest/admin/realms/pt/organizations/org-123/groups/group-" +
                            "${++groupCounter}",
                    )

                request.method() == HttpMethod.GET && path == "/admin/realms/pt/organizations/org-123/groups" ->
                    jsonResponse("""[{"id":"grp-owners","name":"owners"},{"id":"grp-editors","name":"editors"}]""")

                path.startsWith("/admin/realms/pt/clients/client-uuid-1/roles/") ->
                    jsonResponse(
                        """{"id":"role-${path.substringAfterLast('/')}","name":"${path.substringAfterLast('/')}"}""",
                    )

                else -> ClientResponse.create(HttpStatus.NO_CONTENT).build()
            }
            Mono.just(response)
        }
        return WebClient.builder().baseUrl(properties.baseUrl).exchangeFunction(exchange).build()
    }

    private fun jsonResponse(body: String): ClientResponse = ClientResponse.create(HttpStatus.OK)
        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .body(body)
        .build()

    private fun createdResponse(location: String): ClientResponse = ClientResponse.create(HttpStatus.CREATED)
        .header(HttpHeaders.LOCATION, location)
        .build()
}
