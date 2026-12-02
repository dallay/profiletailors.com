package com.profiletailors.smp.authorization.domain

import com.profiletailors.common.domain.ValueObject

@ValueObject
enum class WorkspaceRole {
    WORKSPACE_OWNER,
    WORKSPACE_ADMIN,
    WORKSPACE_EDITOR,
    WORKSPACE_VIEWER,
}

private const val WORKSPACE_DOMAIN = "workspace"
private const val ACTION_READ = "read"

private val WORKSPACE_SETTINGS_MANAGE = PermissionKey.of(WORKSPACE_DOMAIN, "settings", "manage")
private val WORKSPACE_AUDIT_READ = PermissionKey.of(WORKSPACE_DOMAIN, "audit", ACTION_READ)
private val WORKSPACE_RESOURCE_READ = PermissionKey.of(WORKSPACE_DOMAIN, "resource", ACTION_READ)
private val WORKSPACE_ACCESS_READ = PermissionKey.of(WORKSPACE_DOMAIN, "access", ACTION_READ)
private val WORKSPACE_CONSENT_READ = PermissionKey.of(WORKSPACE_DOMAIN, "consent", ACTION_READ)
private val WORKSPACE_GOVERNANCE_MEDIA_READ = PermissionKey.of(WORKSPACE_DOMAIN, "governance", "media-read")
private val WORKSPACE_GOVERNANCE_MEDIA_TAKEDOWN = PermissionKey.of(WORKSPACE_DOMAIN, "governance", "media-takedown")

val WORKSPACE_ROLE_PERMISSIONS: Map<WorkspaceRole, Set<PermissionKey>> = mapOf(
    WorkspaceRole.WORKSPACE_OWNER to setOf(
        WORKSPACE_SETTINGS_MANAGE,
        WORKSPACE_AUDIT_READ,
        WORKSPACE_RESOURCE_READ,
        WORKSPACE_ACCESS_READ,
        WORKSPACE_CONSENT_READ,
        WORKSPACE_GOVERNANCE_MEDIA_READ,
        WORKSPACE_GOVERNANCE_MEDIA_TAKEDOWN,
    ),
    WorkspaceRole.WORKSPACE_ADMIN to setOf(
        WORKSPACE_SETTINGS_MANAGE,
        WORKSPACE_AUDIT_READ,
        WORKSPACE_RESOURCE_READ,
        WORKSPACE_ACCESS_READ,
        WORKSPACE_CONSENT_READ,
        WORKSPACE_GOVERNANCE_MEDIA_READ,
        WORKSPACE_GOVERNANCE_MEDIA_TAKEDOWN,
    ),
    WorkspaceRole.WORKSPACE_EDITOR to setOf(
        WORKSPACE_RESOURCE_READ,
        WORKSPACE_ACCESS_READ,
        WORKSPACE_CONSENT_READ,
        WORKSPACE_GOVERNANCE_MEDIA_READ,
    ),
    WorkspaceRole.WORKSPACE_VIEWER to setOf(
        WORKSPACE_RESOURCE_READ,
        WORKSPACE_ACCESS_READ,
    ),
)

fun Set<WorkspaceRole>.effectivePermissions(): Set<PermissionKey> =
    flatMap { WORKSPACE_ROLE_PERMISSIONS[it].orEmpty() }.toSet()
