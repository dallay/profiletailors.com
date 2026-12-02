# Implementation Tasks: Keycloak-First IAM Delegation

## Phase 1: Keycloak Realm & BFF Claim Extraction
- [x] 1.1 Document and verify Keycloak 26.8.2 realm configuration (`pt-app` and `pt-admin` with `fullScopeAllowed=false`, `pt-admin` client roles, `pt-app` workspace roles, `organization` client scope with `oidc-organization-membership-mapper` + `oidc-organization-group-membership-mapper`).
- [x] 1.2 Extend `AuthenticatedPrincipal` / `PrincipalContext` with immutable `platformRoles` and `organizationRoles` (defaulting empty for MCP/non-human principals).
- [x] 1.3 Write unit tests (`OidcAuthorizationClaimsExtractorTest`) and implement `OidcAuthorizationClaimsExtractor` in `identity.infrastructure` (strictly keying on `organization.<entry>.id`, ignoring top-level `realm_access`/`resource_access` for workspaces, requiring `pt-admin` + `acr=2` for platform roles).
- [x] 1.4 Wire OIDC backchannel logout in WebFlux BFF security configuration and add WebFlux security tests verifying session invalidation.

## Phase 2: Platform RBAC Cutover (`platformadmin`)
- [x] 2.1 Write unit/WebFlux tests verifying `platformadmin` handlers resolve `PlatformRole` from validated `pt-admin` claims and reject `pt-app` sessions.
- [x] 2.2 Switch `platformadmin` operator authorization to consume `PrincipalContext.platformRoles`.
- [ ] 2.3 Reconcile `CompleteOidcBootstrapHandler` and `AdminOperatorController` with Keycloak-owned `pt-admin` roles.
- [ ] 2.4 Remove `platform_role_assignments` repository, domain persistence, and add Liquibase drop migration.

## Phase 3: Workspace RBAC & Tenancy Cutover (`authorization` + `tenancy`)
- [x] 3.1 Add Liquibase migration adding `keycloak_org_id` to `workspaces` and update `Workspace` persistence/read ports.
- [x] 3.2 Define `WorkspaceRole` enum and static `WORKSPACE_ROLE_PERMISSIONS` map in `authorization.domain`.
- [x] 3.3 Write unit tests (`KeycloakWorkspaceAuthorizationTest`) covering multi-workspace isolation (`OWNER` in A vs `EDITOR` in B), top-level claim rejection, rename resilience (by `keycloak_org_id`), and `workspace_entitlements` gating.
- [x] 3.4 Switch `WorkspaceAuthorizationService` (implementing `WorkspaceAuthorizationDecider`) to resolve roles from `PrincipalContext.organizationRoles[keycloakOrgId]` + local `EntitlementResolver`.
- [x] 3.5 Implement `KeycloakOrganizationPort` in `tenancy` for workspace organization/group provisioning and membership updates while keeping local last-owner protection.
- [ ] 3.6 Remove `DirectGrantResolver`, `ScopeResolver`, `R2dbcDirectGrantResolver`, `R2dbcWorkspaceTargetScopeResolver`, and DB-backed role/permission repositories (deferred to final hard-cutover PR alongside legacy BDD/Postgres test suite migration).

## Phase 4: Hard Cutover Cleanup & Documentation Sync
- [ ] 4.1 Add Liquibase migration dropping `permissions`, `roles`, `role_permissions`, `membership_roles`, `workspace_direct_grants`, `workspace_target_scopes` (deferred to final hard-cutover PR alongside legacy BDD/Postgres test suite migration).
- [ ] 4.2 Remove remaining retired local human-auth artifacts (`LocalAuthController`, `local_password_credentials`, `email_verification_tokens`, `password_reset_tokens`, `refresh_sessions`, non-MCP `service_account_credentials`) while preserving MCP API-key and MCP OAuth tests green (deferred to final hard-cutover PR).
- [x] 4.3 Ratify `ADR-0040` (`Proposed` → `Accepted`), cross-link from `ADR-0035`, and update `docs/architecture/iam-platform.md` and `docs/infrastructure/production-docker-*.md`.
- [x] 4.4 Run verification gates (`:server:smp:detekt`, `:shared:security:detekt`, `just backend-test-fast`, `HexagonalArchTest`, `ModularStructureTest`).
