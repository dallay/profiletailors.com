# Exploration: Keycloak-First IAM Delegation

## Current State

Human authentication is already migrating to Keycloak through a Spring Security WebFlux BFF (`pt-app` and `pt-admin`) under [ADR-0035](../../../../docs/architecture/adr/0035-keycloak-human-authentication-bff.md) and [ADR-0039](../../../../docs/architecture/adr/0039-keycloak-claim-by-token-onboarding.md). However, platform authorization, workspace RBAC, and pre-cutover local authentication scaffolding remain in `server/smp`:

- **`identity` (128 Kotlin files):** Owns `principals`, `external_identity_links`, `user_identities`, `user_preferences`, `platform_operational_config`, plus pre-cutover `local_password_credentials`, `email_verification_tokens`, `password_reset_tokens`, and `LocalAuthController`.
- **`credentials` (33 Kotlin files):** Owns `api_key_credentials` (MCP exception), plus retiring `refresh_sessions` and non-MCP `service_account_credentials`.
- **`tenancy` (39 Kotlin files):** Owns `workspaces`, `workspace_ownerships`, `workspace_memberships`, and `WorkspaceContextWebFilter`.
- **`authorization` (37 Kotlin files):** Owns `WorkspaceAuthorizationDecider` and 7 database tables (`permissions`, `roles`, `role_permissions`, `membership_roles`, `workspace_direct_grants`, `workspace_target_scopes`, `workspace_entitlements`). Only **1 role** (`WORKSPACE_OWNER`) and **7 permissions** are seeded, consumed by **7 production files** (`authorization`, `governance`, `tenancy`). `workspace_direct_grants`, `workspace_target_scopes`, and `workspace_entitlements` have **zero HTTP write endpoints**.
- **`platformadmin` (138 Kotlin files):** Owns 4 static `PlatformRole` values mapped to 24 `PlatformPermission` values in `PlatformPermission.kt`, persisted in `platform_role_assignments` and mutated via `AdminOperatorController` and `CompleteOidcBootstrapHandler`.

### Empirical Spike Evidence (Keycloak 26.8.2)

Tested live against the target image `quay.io/keycloak/keycloak@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` (**Keycloak 26.8.2**):

1. `ORGANIZATION` is `DEFAULT` and enabled; `AUTHZEN` is `EXPERIMENTAL` and disabled.
2. Organization Groups (`POST /organizations/{orgId}/groups`) and Organization Group client role mappings (`POST /organizations/{orgId}/groups/{groupId}/role-mappings/clients/{clientUuid}`) work natively and reject non-org group mutations (`HTTP 400`).
3. Attaching `oidc-organization-group-membership-mapper` (`addGroupRoleMappings=true`) to the `organization` client scope emits strictly organization-scoped `groups` and `resource_access["pt-app"].roles` inside `organization.<alias>` across `id_token`, `access_token`, and `/userinfo`.
4. Setting `fullScopeAllowed=false` on `pt-app` eliminates cross-client leakage of `pt-admin` roles (`resource_access: null`, `realm_access: null` at token root).

## Affected Areas

- `docs/architecture/adr/0040-keycloak-first-platform-and-workspace-authorization.md` — New ADR partially amending ADR-0035 Decision #4
- `server/smp/src/main/kotlin/com/profiletailors/smp/identity/` — OIDC claim extraction (platform roles + org-scoped workspace roles), backchannel logout, removal of local auth lifecycle
- `server/smp/src/main/kotlin/com/profiletailors/smp/platformadmin/` — Consume `PlatformRole` from validated `pt-admin` OIDC claims; retire `platform_role_assignments`
- `server/smp/src/main/kotlin/com/profiletailors/smp/tenancy/` — Add `keycloak_org_id` to `workspaces`; coordinate organization membership/last-owner guard
- `server/smp/src/main/kotlin/com/profiletailors/smp/authorization/` — Replace R2DBC role/grant/scope resolvers with Keycloak-claims adapter behind `WorkspaceAuthorizationDecider` + static `WorkspaceRole -> PermissionKey` map
- `server/smp/src/main/kotlin/com/profiletailors/smp/credentials/` — Remove `refresh_sessions` and non-MCP `service_account_credentials`; keep MCP API-key verification
- `server/smp/src/main/resources/db/changelog/` — Add `workspaces.keycloak_org_id` and drop retired IAM tables

## Approaches

1. **Level A: AuthN + Platform Roles only**
   - Pros: Lowest Keycloak Admin API coupling; keeps all workspace mutations single-DB atomic.
   - Cons: Retains local workspace membership/role authority in PostgreSQL.
   - Effort: Low

2. **Level B: AuthN + Platform Roles + Workspace RBAC via Keycloak 26.8+ Organizations (Selected)**
   - Pros: Single IAM source of truth in Keycloak; zero per-request PDP calls; verified zero cross-workspace/cross-client role leakage; removes 6 authorization tables + `platform_role_assignments` + local auth tables.
   - Cons: Workspace creation/role changes require idempotent coordination with Keycloak Admin API; revocation depends on backchannel logout or `/userinfo` refresh.
   - Effort: Medium

3. **Level C: Full External PDP via Authorization Services / AuthZEN**
   - Pros: Externalized policy engine.
   - Cons: `AUTHZEN` is `EXPERIMENTAL` in 26.8.2; Organization Groups are unsupported in Authorization Services policies; adds latency and hard availability dependency to every data-plane request.
   - Effort: High

## Recommendation

Adopt **Level B** as defined in [ADR-0040](../../../../docs/architecture/adr/0040-keycloak-first-platform-and-workspace-authorization.md). Profile Tailors is in single-user pre-launch on a resettable VPS, so we can perform a clean hard cutover without dual-engine coexistence.

## Risks

- `fullScopeAllowed=true` on `pt-app` leaks `pt-admin` roles into `pt-app` tokens (mitigated by mandatory realm hardening + negative security tests).
- Matching organizations by mutable alias instead of `keycloak_org_id` could break tenant isolation on rename (mitigated by keying strictly on immutable `keycloak_org_id`).
- Stale BFF sessions after role revocation in Keycloak (mitigated by OIDC backchannel logout and bounded session TTL).

## Ready for Proposal

Yes — empirical spike passed and ADR-0040 is drafted.
