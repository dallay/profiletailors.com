package com.profiletailors.smp.tenancy.infrastructure

import com.profiletailors.smp.tenancy.application.KeycloakOrganizationPort
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import java.net.URI

@ConfigurationProperties(prefix = "app.keycloak.admin")
data class KeycloakAdminProperties(
    val enabled: Boolean = false,
    val baseUrl: String = "",
    val realm: String = "pt",
    val clientId: String = "pt-backend-admin",
    val clientSecret: String = "",
    val appClientId: String = "pt-app",
)

class NoOpKeycloakOrganizationPort : KeycloakOrganizationPort {
    override suspend fun createOrganization(
        workspaceId: String,
        workspaceName: String,
        ownerKeycloakUserId: String?,
    ): String = "org-$workspaceId"

    override suspend fun assignMemberToGroup(keycloakOrgId: String, keycloakUserId: String, groupName: String) = Unit

    override suspend fun removeMemberFromGroup(keycloakOrgId: String, keycloakUserId: String, groupName: String) = Unit
}

class KeycloakAdminOrganizationAdapter(
    private val webClient: WebClient,
    private val properties: KeycloakAdminProperties,
) : KeycloakOrganizationPort {
    override suspend fun createOrganization(
        workspaceId: String,
        workspaceName: String,
        ownerKeycloakUserId: String?,
    ): String {
        val token = fetchAdminAccessToken()
        val alias = "ws-${workspaceId.lowercase()}"
        val orgId = createKeycloakOrganization(token, workspaceName, alias)
        val appClientUuid = findClientUuid(token, properties.appClientId)
        val groupIds = provisionDefaultGroups(token, orgId, appClientUuid)

        if (!ownerKeycloakUserId.isNullOrBlank()) {
            addMemberToOrganization(token, orgId, ownerKeycloakUserId)
            val ownersGroupId = requireNotNull(groupIds[OWNERS_GROUP]) { "Owners group was not provisioned" }
            putGroupMember(token, orgId, ownersGroupId, ownerKeycloakUserId)
        }
        return orgId
    }

    override suspend fun assignMemberToGroup(keycloakOrgId: String, keycloakUserId: String, groupName: String) {
        val token = fetchAdminAccessToken()
        addMemberToOrganization(token, keycloakOrgId, keycloakUserId)
        val groupId = findOrganizationGroupId(token, keycloakOrgId, groupName)
        putGroupMember(token, keycloakOrgId, groupId, keycloakUserId)
    }

    override suspend fun removeMemberFromGroup(keycloakOrgId: String, keycloakUserId: String, groupName: String) {
        val token = fetchAdminAccessToken()
        val groupId = findOrganizationGroupId(token, keycloakOrgId, groupName)
        webClient.delete()
            .uri(orgGroupMemberPath(keycloakOrgId, groupId, keycloakUserId))
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .retrieve()
            .toBodilessEntity()
            .awaitSingleOrNull()
    }

    private suspend fun fetchAdminAccessToken(): String {
        val form = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", properties.clientId)
            add("client_secret", properties.clientSecret)
        }
        val response = webClient.post()
            .uri("/realms/${properties.realm}/protocol/openid-connect/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(BodyInserters.fromFormData(form))
            .retrieve()
            .bodyToMono(MAP_TYPE)
            .awaitSingle()
        return requireNotNull(response["access_token"] as? String) {
            "Keycloak admin token response did not include access_token"
        }
    }

    private suspend fun createKeycloakOrganization(token: String, name: String, alias: String): String {
        val entity = webClient.post()
            .uri("/admin/realms/${properties.realm}/organizations")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                mapOf(
                    "name" to name,
                    "alias" to alias,
                    "enabled" to true,
                    "domains" to listOf(mapOf("name" to "$alias.local", "verified" to true)),
                ),
            )
            .retrieve()
            .toBodilessEntity()
            .awaitSingle()
        return extractCreatedId(entity.headers.location, "organization")
    }

    private suspend fun findClientUuid(token: String, clientId: String): String {
        val clients = webClient.get()
            .uri("/admin/realms/${properties.realm}/clients?clientId={clientId}", clientId)
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .retrieve()
            .bodyToMono(LIST_OF_MAPS_TYPE)
            .awaitSingle()
        val match = clients.firstOrNull { it["clientId"] == clientId }
            ?: error("Keycloak client not found: $clientId")
        return requireNotNull(match["id"] as? String) { "Keycloak client missing id: $clientId" }
    }

    private suspend fun provisionDefaultGroups(
        token: String,
        orgId: String,
        appClientUuid: String,
    ): Map<String, String> {
        val created = linkedMapOf<String, String>()
        for ((groupName, roleName) in DEFAULT_GROUP_TO_ROLE) {
            val entity = webClient.post()
                .uri("/admin/realms/${properties.realm}/organizations/$orgId/groups")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("name" to groupName))
                .retrieve()
                .toBodilessEntity()
                .awaitSingle()
            val groupId = extractCreatedId(entity.headers.location, "organization group $groupName")
            val role = fetchClientRole(token, appClientUuid, roleName)
            webClient.post()
                .uri(
                    "/admin/realms/${properties.realm}/organizations/$orgId/groups/$groupId" +
                        "/role-mappings/clients/$appClientUuid",
                )
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(listOf(role))
                .retrieve()
                .toBodilessEntity()
                .awaitSingleOrNull()
            created[groupName] = groupId
        }
        return created
    }

    private suspend fun fetchClientRole(token: String, clientUuid: String, roleName: String): Map<String, Any> =
        webClient.get()
            .uri("/admin/realms/${properties.realm}/clients/$clientUuid/roles/$roleName")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .retrieve()
            .bodyToMono(MAP_TYPE)
            .awaitSingle()

    private suspend fun addMemberToOrganization(token: String, orgId: String, userId: String) {
        webClient.post()
            .uri("/admin/realms/${properties.realm}/organizations/$orgId/members")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(userId)
            .retrieve()
            .toBodilessEntity()
            .awaitSingleOrNull()
    }

    private suspend fun findOrganizationGroupId(token: String, orgId: String, groupName: String): String {
        val groups = webClient.get()
            .uri("/admin/realms/${properties.realm}/organizations/$orgId/groups")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .retrieve()
            .bodyToMono(LIST_OF_MAPS_TYPE)
            .awaitSingle()
        val match = groups.firstOrNull { it["name"] == groupName }
            ?: error("Keycloak organization group not found: $groupName")
        return requireNotNull(match["id"] as? String) { "Keycloak organization group missing id: $groupName" }
    }

    private suspend fun putGroupMember(token: String, orgId: String, groupId: String, userId: String) {
        webClient.put()
            .uri(orgGroupMemberPath(orgId, groupId, userId))
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .retrieve()
            .toBodilessEntity()
            .awaitSingleOrNull()
    }

    private fun orgGroupMemberPath(orgId: String, groupId: String, userId: String): String =
        "/admin/realms/${properties.realm}/organizations/$orgId/groups/$groupId/members/$userId"

    private fun extractCreatedId(location: URI?, label: String): String = location?.path
        ?.trimEnd('/')
        ?.substringAfterLast('/')
        ?.takeIf(String::isNotBlank)
        ?: error("Missing Location header when creating $label")

    private fun bearer(token: String): String = "Bearer $token"

    companion object {
        const val OWNERS_GROUP = "owners"
        private val MAP_TYPE = object : ParameterizedTypeReference<Map<String, Any>>() {}
        private val LIST_OF_MAPS_TYPE = object : ParameterizedTypeReference<List<Map<String, Any>>>() {}
        val DEFAULT_GROUP_TO_ROLE: Map<String, String> = linkedMapOf(
            OWNERS_GROUP to "WORKSPACE_OWNER",
            "admins" to "WORKSPACE_ADMIN",
            "editors" to "WORKSPACE_EDITOR",
            "viewers" to "WORKSPACE_VIEWER",
        )
    }
}

@Configuration
@EnableConfigurationProperties(KeycloakAdminProperties::class)
class KeycloakOrganizationConfiguration {
    @Bean
    @ConditionalOnProperty(prefix = "app.keycloak.admin", name = ["enabled"], havingValue = "true")
    fun keycloakAdminOrganizationPort(
        properties: KeycloakAdminProperties,
        webClientBuilder: WebClient.Builder,
    ): KeycloakOrganizationPort = KeycloakAdminOrganizationAdapter(
        webClient = webClientBuilder.baseUrl(properties.baseUrl).build(),
        properties = properties,
    )

    @Bean
    @ConditionalOnProperty(
        prefix = "app.keycloak.admin",
        name = ["enabled"],
        havingValue = "false",
        matchIfMissing = true,
    )
    fun noOpKeycloakOrganizationPort(): KeycloakOrganizationPort = NoOpKeycloakOrganizationPort()
}
