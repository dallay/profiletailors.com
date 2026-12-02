package com.profiletailors.smp.identity.infrastructure.security

import com.profiletailors.smp.identity.infrastructure.OidcAuthorizationClaimsExtractor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser
import java.time.Instant

class OidcAuthorizationClaimsExtractorTest {
    private val extractor = OidcAuthorizationClaimsExtractor()

    @Test
    fun `extracts pt-admin platform roles when registration is pt-admin and acr is 2`() {
        val oidcUser = oidcUser(
            claims = mapOf(
                "acr" to "2",
                "resource_access" to mapOf(
                    "pt-admin" to mapOf("roles" to listOf("PLATFORM_OWNER", "AUDITOR")),
                    "pt-app" to mapOf("roles" to listOf("WORKSPACE_OWNER")),
                ),
            ),
        )

        val roles = extractor.extractPlatformRoles("pt-admin", oidcUser)

        assertEquals(setOf("PLATFORM_OWNER", "AUDITOR"), roles)
    }

    @Test
    fun `falls back to access token claims for pt-admin platform roles`() {
        val oidcUser = oidcUser(claims = mapOf("acr" to "2"))
        val accessTokenClaims = mapOf<String, Any>(
            "resource_access" to mapOf(
                "pt-admin" to mapOf("roles" to listOf("PLATFORM_OPERATOR")),
            ),
        )

        val roles = extractor.extractPlatformRoles("pt-admin", oidcUser, accessTokenClaims)

        assertEquals(setOf("PLATFORM_OPERATOR"), roles)
    }

    @Test
    fun `rejects platform roles when acr is not 2 or registration is pt-app`() {
        val lowAcrAdmin = oidcUser(
            claims = mapOf(
                "acr" to "1",
                "resource_access" to mapOf("pt-admin" to mapOf("roles" to listOf("PLATFORM_OWNER"))),
            ),
        )
        val appUser = oidcUser(
            claims = mapOf(
                "acr" to "2",
                "resource_access" to mapOf("pt-admin" to mapOf("roles" to listOf("PLATFORM_OWNER"))),
            ),
        )

        assertEquals(emptySet<String>(), extractor.extractPlatformRoles("pt-admin", lowAcrAdmin))
        assertEquals(emptySet<String>(), extractor.extractPlatformRoles("pt-app", appUser))
    }

    @Test
    fun `extracts strictly organization-scoped pt-app roles keyed by immutable organization id`() {
        val oidcUser = oidcUser(
            claims = mapOf(
                "organization" to mapOf(
                    "workspace-a-renamed" to mapOf(
                        "id" to "org-a",
                        "groups" to listOf("/owners"),
                        "resource_access" to mapOf("pt-app" to mapOf("roles" to listOf("WORKSPACE_OWNER"))),
                    ),
                    "workspace-b" to mapOf(
                        "id" to "org-b",
                        "groups" to listOf("/editors"),
                        "resource_access" to mapOf("pt-app" to mapOf("roles" to listOf("WORKSPACE_EDITOR"))),
                    ),
                ),
            ),
        )

        val orgRoles = extractor.extractOrganizationRoles("pt-app", oidcUser)

        assertEquals(
            mapOf(
                "org-a" to setOf("WORKSPACE_OWNER"),
                "org-b" to setOf("WORKSPACE_EDITOR"),
            ),
            orgRoles,
        )
    }

    @Test
    fun `ignores top-level realm_access and resource_access for workspace roles`() {
        val oidcUser = oidcUser(
            claims = mapOf(
                "realm_access" to mapOf("roles" to listOf("WORKSPACE_OWNER")),
                "resource_access" to mapOf("pt-app" to mapOf("roles" to listOf("WORKSPACE_OWNER"))),
            ),
        )

        assertEquals(emptyMap<String, Set<String>>(), extractor.extractOrganizationRoles("pt-app", oidcUser))
    }

    @Test
    fun `ignores organization entries missing immutable id and returns empty for pt-admin`() {
        val oidcUser = oidcUser(
            claims = mapOf(
                "organization" to mapOf(
                    "missing-id" to mapOf(
                        "resource_access" to mapOf("pt-app" to mapOf("roles" to listOf("WORKSPACE_OWNER"))),
                    ),
                    "valid-org" to mapOf(
                        "id" to "org-valid",
                        "resource_access" to mapOf("pt-app" to mapOf("roles" to listOf("WORKSPACE_VIEWER"))),
                    ),
                ),
            ),
        )

        assertEquals(
            mapOf("org-valid" to setOf("WORKSPACE_VIEWER")),
            extractor.extractOrganizationRoles("pt-app", oidcUser),
        )
        assertEquals(emptyMap<String, Set<String>>(), extractor.extractOrganizationRoles("pt-admin", oidcUser))
    }

    private fun oidcUser(claims: Map<String, Any>): DefaultOidcUser {
        val now = Instant.parse("2026-12-02T17:00:00Z")
        val merged = buildMap<String, Any> {
            put("sub", "oidc:user-1")
            put("iss", "https://keycloak.ahome.quest/realms/pt")
            putAll(claims)
        }
        val idToken = OidcIdToken("token-value", now, now.plusSeconds(300), merged)
        return DefaultOidcUser(emptyList(), idToken)
    }
}
