# Technical Design: Keycloak-First IAM Delegation

## 1. Architecture Overview

This design implements [ADR-0040](../../../../docs/architecture/adr/0040-keycloak-first-platform-and-workspace-authorization.md) without weakening `HexagonalArchTest` or `ModularStructureTest`.

```mermaid
flowchart LR
  KC["Keycloak 26.8.2\n(pt-app, pt-admin, Organizations)"] -->|"OIDC BFF Login\n(id_token / access_token / userinfo)"| BFF["identity.infrastructure\nOidcClaimsExtractor + Backchannel Logout"]
  BFF -->|"AuthenticatedPrincipal\n(platformRoles, orgRolesByOrgId)"| PA["platformadmin\nStatic PLATFORM_ROLE_PERMISSIONS"]
  BFF -->|"AuthenticatedPrincipal"| AUTH["authorization\nWorkspaceAuthorizationDecider"]
  AUTH -->|"keycloak_org_id lookup"| TEN["tenancy\nworkspaces (keycloak_org_id)"]
  AUTH -->|"entitlement check"| ENT["workspace_entitlements\n(PostgreSQL)"]
```

### Layer & Module Boundaries
- **`domain` and `application` layers NEVER import Keycloak SDKs, `OidcUser`, or raw JWT types.**
- `identity.infrastructure` extracts validated claims from the OIDC login / `/userinfo` response into immutable domain value objects exposed through `PrincipalContext`:
  - `platformRoles: Set<String>` (populated **only** for `pt-admin` sessions with `acr=2`)
  - `organizationRoles: Map<String, Set<String>>` (keyed by immutable Keycloak Organization `id`, populated **only** for `pt-app` sessions from `organization.<alias>.resource_access["pt-app"].roles`)
- `authorization` retains [WorkspaceAuthorizationDecider](../../../../server/smp/src/main/kotlin/com/profiletailors/smp/authorization/domain/WorkspaceAuthorizationDecider.kt) unchanged for all callers.

---

## 2. Keycloak 26.8.2 Realm Contract

### 2.1 `pt-admin` Client
- Confidential OIDC client, `fullScopeAllowed = false`.
- `Minimum ACR Value = 2` (`browser-admin-mfa` flow).
- Client roles: `PLATFORM_OWNER`, `PLATFORM_OPERATOR`, `SUPPORT_AGENT`, `AUDITOR`.
- Client scope mapper emits `resource_access["pt-admin"].roles` in the access token only. The BFF does not read platform roles from the ID token or UserInfo.

### 2.2 `pt-app` Client & `organization` Scope
- Confidential OIDC client, `fullScopeAllowed = false`.
- Requests `openid profile email organization:*`.
- Client roles: `WORKSPACE_OWNER`, `WORKSPACE_ADMIN`, `WORKSPACE_EDITOR`, `WORKSPACE_VIEWER`.
- `organization` client scope protocol mappers:
  1. `oidc-organization-membership-mapper`: `addOrganizationId=true`, emitted to `id_token`, `access_token`, `userinfo`.
  2. `oidc-organization-group-membership-mapper`: `addGroupRoleMappings=true`, emitted to `id_token`, `access_token`, `userinfo`.
- Per-workspace Organization in Keycloak contains isolated Organization Groups:
  - `/owners` → mapped to `pt-app` role `WORKSPACE_OWNER`
  - `/admins` → mapped to `pt-app` role `WORKSPACE_ADMIN`
  - `/editors` → mapped to `pt-app` role `WORKSPACE_EDITOR`
  - `/viewers` → mapped to `pt-app` role `WORKSPACE_VIEWER`

---

## 3. Backend Component Changes

### 3.1 `identity`
- Extend `AuthenticatedPrincipal` / `PrincipalContext` with immutable `platformRoles` and `organizationRoles` (defaulting to empty sets/maps for non-human MCP principals).
- Add `OidcAuthorizationClaimsExtractor` in `identity.infrastructure`:
  - Rejects or ignores top-level `realm_access` and top-level `resource_access` for workspace access.
  - Parses `organization` map entries strictly by each entry's `"id"` string and extracts `entry["resource_access"]["pt-app"]["roles"]`.
  - Parses `pt-admin` roles strictly from `resource_access["pt-admin"]["roles"]` when client registration is `pt-admin` and `acr == "2"`.
- Configure Spring Security 7 reactive OIDC backchannel logout endpoint to invalidate matching `WebSession` entries on signed Keycloak logout tokens.

### 3.2 `authorization`
- Introduce `WorkspaceRole` enum (`WORKSPACE_OWNER`, `WORKSPACE_ADMIN`, `WORKSPACE_EDITOR`, `WORKSPACE_VIEWER`) and `WORKSPACE_ROLE_PERMISSIONS: Map<WorkspaceRole, Set<PermissionKey>>` in `authorization.domain`.
- Replace `WorkspaceAuthorizationService`'s R2DBC role/direct-grant/target-scope resolution with:
  1. Resolve active workspace's `keycloakOrgId` via `tenancy` read port.
  2. Look up `principalContext.organizationRoles[keycloakOrgId]`. Missing entry → `DENY(MISSING_MEMBERSHIP)`.
  3. Map `WorkspaceRole`s via `WORKSPACE_ROLE_PERMISSIONS`.
  4. Check `requiredEntitlementKey` against `EntitlementResolver` (`workspace_entitlements`). Missing → `DENY(MISSING_ENTITLEMENT)`.
  5. Check `requiredPermission in effectivePermissions`. Present → `ALLOW(ROLE_PERMISSION)`, absent → `DENY(MISSING_PERMISSION)`.
- Remove `DirectGrantResolver`, `ScopeResolver`, `R2dbcDirectGrantResolver`, `R2dbcWorkspaceTargetScopeResolver`, and DB-backed role/permission repositories.

### 3.3 `tenancy`
- Add `keycloak_org_id UUID/VARCHAR UNIQUE` to `workspaces`.
- Introduce a `KeycloakOrganizationPort` in `tenancy.application` (implemented in `tenancy.infrastructure` via WebClient against Keycloak Admin REST API using a dedicated backend admin service client) for:
  - Creating an Organization + default groups (`owners`, `admins`, `editors`, `viewers`) with role mappings when a workspace is provisioned.
  - Adding/removing members in Organization Groups, always running local last-owner validation before mutating Keycloak.

### 3.4 `platformadmin`
- Resolve operator `PlatformRole`s from `PrincipalContext.platformRoles` instead of `PlatformRoleAssignmentRepository`.
- Simplify bootstrap ([ADR-0039](../../../../docs/architecture/adr/0039-keycloak-claim-by-token-onboarding.md)) so initial `PLATFORM_OWNER` is either pre-assigned in Keycloak (`pt-admin`) or granted through a bounded Keycloak Admin port during bootstrap, eliminating `platform_role_assignments`.
- Remove `platform_role_assignments` repository and DB persistence.

### 3.5 Database Schema Changes (Liquibase)
- **Add:** `workspaces.keycloak_org_id` (unique, non-null after cutover).
- **Drop (cutover / cleanup):**
  - `authorization`: `permissions`, `roles`, `role_permissions`, `membership_roles`, `workspace_direct_grants`, `workspace_target_scopes` (keep `workspace_entitlements`).
  - `platform-admin`: `platform_role_assignments`.
  - `identity`: `local_password_credentials`, `email_verification_tokens`, `password_reset_tokens`, `password_reset_notification_failures` (coordinate with ADR-0035 cutover).
  - `credentials`: `refresh_sessions`, non-MCP `service_account_credentials` (keep `api_key_credentials` for MCP).

---

## 4. Testing Strategy (TDD)

1. **Unit Tests (`just backend-test-fast`):**
   - `OidcAuthorizationClaimsExtractorTest`: verifies org-scoped parsing by `id`, ignores top-level `realm_access`/`resource_access`, isolates `pt-app` vs `pt-admin`, enforces `acr=2`.
   - `WorkspaceAuthorizationServiceTest`: verifies cross-workspace isolation (`OWNER` in A, `EDITOR` in B), `MISSING_MEMBERSHIP`, `MISSING_PERMISSION`, `MISSING_ENTITLEMENT`.
   - `PlatformAdminAuthorizationTest`: verifies `PlatformRole` resolution from claims without DB.
2. **WebFlux Security & Integration Tests:**
   - OIDC backchannel logout invalidates active `WebSession`.
   - `pt-app` session denied on `/api/admin/**`.
   - MCP API-key and workspace-scoped OAuth chains remain green and isolated.
3. **Architecture & Persistence Tests:**
   - `HexagonalArchTest`, `ModularStructureTest`, `just backend-test-postgres`, `just backend-bdd-fast`, and `just backend-lint`.
