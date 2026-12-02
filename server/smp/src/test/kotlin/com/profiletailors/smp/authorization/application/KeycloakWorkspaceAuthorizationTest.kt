package com.profiletailors.smp.authorization.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.context.ResourceContext
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.common.domain.context.ResourceContextType
import com.profiletailors.smp.authorization.domain.AuthorizationDecision
import com.profiletailors.smp.authorization.domain.AuthorizationReasonCode
import com.profiletailors.smp.authorization.domain.Entitlement
import com.profiletailors.smp.authorization.domain.EntitlementResolver
import com.profiletailors.smp.authorization.domain.PermissionKey
import com.profiletailors.smp.authorization.domain.WorkspaceKeycloakOrgIdResolver
import com.profiletailors.smp.authorization.domain.WorkspaceMembershipResolver
import com.profiletailors.smp.authorization.domain.WorkspaceMembershipRoleResolver
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class KeycloakWorkspaceAuthorizationTest {
    private val manageSettings = PermissionKey.of("workspace", "settings", "manage")
    private val readResource = PermissionKey.of("workspace", "resource", "read")
    private val orgMap = mapOf("ws-a" to "org-a", "ws-b" to "org-b")

    private val multiTenantPrincipal = PrincipalContext(
        principalId = "principal-1",
        principalType = PrincipalType.USER,
        subject = "oidc:user-1",
        authenticationMethod = "OIDC_BFF",
        organizationRoles = mapOf(
            "org-a" to setOf("WORKSPACE_OWNER"),
            "org-b" to setOf("WORKSPACE_EDITOR"),
        ),
    )

    @Test
    fun `enforces strict multi-workspace isolation between owner in workspace A and editor in workspace B`() = runTest {
        val serviceA = buildService(multiTenantPrincipal, workspaceContext("ws-a"))
        val serviceB = buildService(multiTenantPrincipal, workspaceContext("ws-b"))

        val ownerDecision = serviceA.decideDetailed(manageSettings)
        val editorSettingsDecision = serviceB.decideDetailed(manageSettings)
        val editorReadDecision = serviceB.decideDetailed(readResource)

        assertEquals(AuthorizationDecision.ALLOW, ownerDecision.decision)
        assertEquals(AuthorizationReasonCode.ROLE_PERMISSION, ownerDecision.reasonCode)
        assertEquals(setOf("WORKSPACE_OWNER"), ownerDecision.roleKeys)

        assertEquals(AuthorizationDecision.DENY, editorSettingsDecision.decision)
        assertEquals(AuthorizationReasonCode.MISSING_PERMISSION, editorSettingsDecision.reasonCode)
        assertEquals(setOf("WORKSPACE_EDITOR"), editorSettingsDecision.roleKeys)

        assertEquals(AuthorizationDecision.ALLOW, editorReadDecision.decision)
        assertEquals(AuthorizationReasonCode.ROLE_PERMISSION, editorReadDecision.reasonCode)
    }

    @Test
    fun `denies with MISSING_MEMBERSHIP when workspace has no keycloak org link or principal is not in org`() =
        runTest {
            val unlinkedService = buildService(multiTenantPrincipal, workspaceContext("ws-unlinked"))
            val outsiderPrincipal = multiTenantPrincipal.copy(organizationRoles = emptyMap())
            val outsiderService = buildService(outsiderPrincipal, workspaceContext("ws-a"))

            assertEquals(
                AuthorizationReasonCode.MISSING_MEMBERSHIP,
                unlinkedService.decideDetailed(readResource).reasonCode,
            )
            assertEquals(
                AuthorizationReasonCode.MISSING_MEMBERSHIP,
                outsiderService.decideDetailed(readResource).reasonCode,
            )
        }

    @Test
    fun `enforces local business entitlements even when Keycloak grants WORKSPACE_OWNER`() = runTest {
        val service = buildService(
            principal = multiTenantPrincipal,
            resourceContext = workspaceContext("ws-a"),
            entitlements = setOf(Entitlement(key = "advanced_analytics", enabled = false)),
        )

        val result = service.decideDetailed(manageSettings, requiredEntitlementKey = "advanced_analytics")

        assertEquals(AuthorizationDecision.DENY, result.decision)
        assertEquals(AuthorizationReasonCode.MISSING_ENTITLEMENT, result.reasonCode)
        assertEquals(setOf("WORKSPACE_OWNER"), result.roleKeys)
    }

    private fun workspaceContext(workspaceId: String) = ResourceContext(
        type = ResourceContextType.WORKSPACE,
        workspaceId = workspaceId,
    )

    private fun buildService(
        principal: PrincipalContext,
        resourceContext: ResourceContext,
        entitlements: Set<Entitlement> = emptySet(),
    ): WorkspaceAuthorizationService = WorkspaceAuthorizationService(
        principalContextProvider = object : PrincipalContextProvider {
            override suspend fun current(): PrincipalContext = principal
            override suspend fun require(): PrincipalContext = principal
        },
        resourceContextProvider = object : ResourceContextProvider {
            override suspend fun current(): ResourceContext = resourceContext
            override suspend fun require(): ResourceContext = resourceContext
        },
        workspaceMembershipResolver = WorkspaceMembershipResolver { _, _ ->
            error("Must not query local workspace_memberships for OIDC_BFF principals")
        },
        workspaceMembershipRoleResolver = WorkspaceMembershipRoleResolver {
            error("Must not query local membership_roles for OIDC_BFF principals")
        },
        entitlementResolver = EntitlementResolver { entitlements },
        workspaceKeycloakOrgIdResolver = WorkspaceKeycloakOrgIdResolver { workspaceId -> orgMap[workspaceId] },
    )
}
