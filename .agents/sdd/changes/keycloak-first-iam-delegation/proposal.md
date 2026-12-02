# Proposal: Keycloak-First IAM Delegation (Platform & Workspace RBAC)

## Intent

Delegate Platform RBAC and Workspace RBAC/membership authority to **Keycloak 26.8.2** (building on ADR-0035's reactive BFF) so Profile Tailors eliminates custom IAM engine maintenance while preserving strict multi-tenant isolation, Hexagonal Architecture, and local ownership of business invariants.

## Scope

### In Scope
1. **Keycloak Realm Contract (`pt-app`, `pt-admin`, `organization` scope):**
   - Enforce `fullScopeAllowed=false` on both `pt-app` and `pt-admin`.
   - Define `pt-admin` client roles (`PLATFORM_OWNER`, `PLATFORM_OPERATOR`, `SUPPORT_AGENT`, `AUDITOR`).
   - Define `pt-app` workspace client roles (`WORKSPACE_OWNER`, `WORKSPACE_ADMIN`, `WORKSPACE_EDITOR`, `WORKSPACE_VIEWER`) mapped to Organization Groups (`owners`, `admins`, `editors`, `viewers`) with `oidc-organization-group-membership-mapper` (`addGroupRoleMappings=true`).
2. **Platform Authorization Delegation (`platformadmin` + `identity`):**
   - Resolve `PlatformRole` from validated `pt-admin` OIDC claims (`acr=2` required).
   - Retire `platform_role_assignments` and local DB-backed operator role persistence.
3. **Workspace Authorization Delegation (`authorization` + `tenancy` + `identity`):**
   - Link each `Workspace` to an immutable `keycloak_org_id`.
   - Implement a Keycloak-claims adapter behind `WorkspaceAuthorizationDecider` that resolves roles strictly by `keycloak_org_id` from the `organization` claim and evaluates permissions via a static `WorkspaceRole -> Set<PermissionKey>` map plus local `workspace_entitlements`.
   - Retire `roles`, `permissions`, `role_permissions`, `membership_roles`, `workspace_direct_grants`, and `workspace_target_scopes`.
4. **Revocation & Hard Cutover Cleanup:**
   - Wire OIDC backchannel logout in the WebFlux BFF to invalidate active sessions on revocation.
   - Remove retired local human-auth tables/controllers (`local_password_credentials`, `email_verification_tokens`, `password_reset_tokens`, `refresh_sessions`, non-MCP `service_account_credentials`) while preserving MCP API keys and MCP workspace-scoped OAuth untouched.
   - Update `docs/architecture/iam-platform.md` and operational docs.

### Out of Scope
- Keycloak Authorization Services / AuthZEN per-request PDP (explicitly rejected; `AUTHZEN` is experimental in 26.8.2).
- Moving business invariants (billing/plan entitlements, publishing/scheduling rules, resource ownership, governance audit, consent records) into Keycloak SPIs.
- Changing MCP API-key authentication or MCP workspace-scoped OAuth contracts.

## Approach

Execute in vertical, verifiable phases preserving `WorkspaceAuthorizationDecider` and all Spring Modulith / ArchUnit boundaries:
1. **Realm & BFF Claim Contract:** Extract validated `pt-admin` roles and organization-scoped `pt-app` roles in `identity.infrastructure` into framework-agnostic domain value objects.
2. **Platform RBAC Cutover:** Switch `platformadmin` authorization to consume BFF-extracted `PlatformRole`s and remove `platform_role_assignments`.
3. **Workspace RBAC & Tenancy Cutover:** Add `workspaces.keycloak_org_id`, introduce static `WorkspaceRole -> PermissionKey` mapping, switch `WorkspaceAuthorizationDecider` to the Keycloak-claims adapter, and coordinate Keycloak Organization provisioning/group membership with last-owner protection.
4. **Backchannel Logout & Legacy IAM Cleanup:** Enable OIDC backchannel logout, drop retired tables/controllers/endpoints, and sync docs.

## Affected Areas

- `docs/architecture/adr/0040-keycloak-first-platform-and-workspace-authorization.md`
- `docs/architecture/iam-platform.md`
- `server/smp` (`identity`, `tenancy`, `authorization`, `credentials`, `platformadmin`, Liquibase changelogs)
- `apps/web/admin` (if operator role assignment UI reflects Keycloak-backed operators)

## Success Criteria

- All `PlatformPermission` checks enforce `pt-admin` client roles + `acr=2` with zero dependency on `platform_role_assignments`.
- `WorkspaceAuthorizationDecider` enforces workspace permissions strictly from `organization.<entry>.resource_access["pt-app"].roles` matched by `workspaces.keycloak_org_id`, plus local `workspace_entitlements`.
- Security tests prove zero cross-workspace privilege escalation and zero `pt-admin`/`pt-app` role bleed.
- `HexagonalArchTest`, `ModularStructureTest`, `just backend-check`, `just backend-bdd-fast`, and `just backend-test-postgres` pass.
