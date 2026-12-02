package com.profiletailors.smp.identity.infrastructure

import org.springframework.security.oauth2.core.oidc.user.OidcUser

class OidcAuthorizationClaimsExtractor {
    fun extractPlatformRoles(
        registrationId: String,
        oidcUser: OidcUser,
        accessTokenClaims: Map<String, Any> = emptyMap(),
    ): Set<String> {
        if (registrationId != ADMIN_CLIENT_ID) return emptySet()
        if (oidcUser.idToken.getClaimAsString(ACR) != ADMIN_ACR) return emptySet()
        val fromOidcUser = extractClientRoles(oidcUser.claims, ADMIN_CLIENT_ID)
        if (fromOidcUser.isNotEmpty()) return fromOidcUser
        return extractClientRoles(accessTokenClaims, ADMIN_CLIENT_ID)
    }

    fun extractOrganizationRoles(
        registrationId: String,
        oidcUser: OidcUser,
        accessTokenClaims: Map<String, Any> = emptyMap(),
    ): Map<String, Set<String>> {
        if (registrationId != APP_CLIENT_ID) return emptyMap()
        val organizationClaim = asStringKeyedMap(oidcUser.claims[ORGANIZATION_CLAIM])
            ?: asStringKeyedMap(accessTokenClaims[ORGANIZATION_CLAIM])
            ?: return emptyMap()

        return organizationClaim.values
            .mapNotNull(::parseOrganizationEntry)
            .toMap()
    }

    private fun parseOrganizationEntry(entryValue: Any): Pair<String, Set<String>>? {
        val orgMap = asStringKeyedMap(entryValue) ?: return null
        val orgId = (orgMap[ID_KEY] as? String)?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return orgId to extractClientRoles(orgMap, APP_CLIENT_ID)
    }

    private fun extractClientRoles(source: Map<String, Any>, clientId: String): Set<String> {
        val resourceAccess = asStringKeyedMap(source[RESOURCE_ACCESS_CLAIM]) ?: return emptySet()
        val clientAccess = asStringKeyedMap(resourceAccess[clientId]) ?: return emptySet()
        val roles = clientAccess[ROLES_KEY] as? Collection<*> ?: return emptySet()
        return roles.mapNotNull { (it as? String)?.trim()?.takeIf(String::isNotEmpty) }.toSet()
    }

    private fun asStringKeyedMap(value: Any?): Map<String, Any>? {
        val raw = value as? Map<*, *> ?: return null
        val mapped = linkedMapOf<String, Any>()
        for ((key, entryValue) in raw) {
            if (key is String && entryValue != null) {
                mapped[key] = entryValue
            }
        }
        return mapped
    }

    private companion object {
        const val APP_CLIENT_ID = "pt-app"
        const val ADMIN_CLIENT_ID = "pt-admin"
        const val ADMIN_ACR = "2"
        const val ACR = "acr"
        const val ORGANIZATION_CLAIM = "organization"
        const val RESOURCE_ACCESS_CLAIM = "resource_access"
        const val ROLES_KEY = "roles"
        const val ID_KEY = "id"
    }
}
