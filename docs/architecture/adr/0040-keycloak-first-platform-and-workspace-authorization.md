# ADR-0040: Delegate Platform and Workspace RBAC to Keycloak 26.8+ Organizations

- Status: Accepted
- Date: 2026-12-02
- Last revised: 2026-12-06
- Decision owners: @yacosta738
- Scope: `server/smp` (`identity`, `tenancy`, `authorization`, `credentials`, `platformadmin`), Keycloak realm configuration (`pt-app`, `pt-admin`)
- Supersedes: Partially amends [ADR-0035](./0035-keycloak-human-authentication-bff.md) Decision #4 (authorization ownership); replaces [ADR-0039](./0039-keycloak-claim-by-token-onboarding.md) Decision #3 and amends Decisions #4 and #7 for `pt-admin` only
- Superseded by: None
- Related:
  - OpenSpec: [Keycloak-first IAM delegation](../../../.agents/sdd/changes/keycloak-first-iam-delegation/proposal.md), [Technical design](../../../.agents/sdd/changes/keycloak-first-iam-delegation/design.md)
  - ADRs:
    - [ADR-0008](./0008-application-level-multi-tenancy.md)
    - [ADR-0035](./0035-keycloak-human-authentication-bff.md)
    - [ADR-0039](./0039-keycloak-claim-by-token-onboarding.md)
  - Docs:
    - [IAM Platform Architecture](../iam-platform.md)

## Context

Profile Tailors is a social media management SaaS, not an IAM product. [ADR-0035](./0035-keycloak-human-authentication-bff.md) delegated human authentication to Keycloak through a Spring Security WebFlux BFF (`pt-app` and `pt-admin`), while retaining all platform and workspace authorization locally in `server/smp`.

A repository capability audit and live technical spike against the deployed Keycloak container image (`quay.io/keycloak/keycloak@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3`, **Keycloak 26.8.2**) established four decisive facts:

1. **Minimal active custom workspace RBAC usage:** Only one workspace role (`WORKSPACE_OWNER`) and seven permissions are seeded in Liquibase, consumed by seven production files. `workspace_direct_grants`, `workspace_target_scopes`, and `workspace_entitlements` have zero HTTP write endpoints.
2. **Native organization-scoped RBAC in Keycloak 26.8.2:** Keycloak 26.8.2 enables `ORGANIZATION` by default, supports isolated **Organization Groups** (`owners`, `admins`, `editors`, `viewers` per organization) with per-group client role mappings, and provides the native `oidc-organization-group-membership-mapper` (`addGroupRoleMappings=true`).
3. **Verified multi-tenant isolation without per-request PDP calls:** With `fullScopeAllowed=false` on `pt-app` and `oidc-organization-group-membership-mapper` on the `organization` client scope, Keycloak emits strictly organization-scoped `groups` and `resource_access["pt-app"].roles` inside `organization.<alias>` in `id_token`, `access_token`, and `/userinfo`, while top-level `realm_access` and `resource_access` remain `null`.
4. **AuthZEN is not production-ready:** `AUTHZEN` remains `EXPERIMENTAL` (`enabled: false`) in Keycloak 26.8.2, making a per-request external PDP (Level C) an unnecessary latency and availability risk.

Because Profile Tailors is currently in single-user pre-launch on a resettable VPS, we can adopt a clean Keycloak-first IAM architecture now without carrying legacy migration baggage or dual authorization engines.

## Decision drivers

- Minimize custom security-sensitive IAM code that must be built, audited, tested, and evolved.
- Preserve strict multi-tenant workspace isolation with zero cross-workspace or cross-client privilege escalation.
- Keep business invariants (resource ownership, plan entitlements, publishing/scheduling rules, governance audit, consent) inside Profile Tailors.
- Avoid per-request synchronous PDP calls on the WebFlux data plane.
- Preserve Hexagonal Architecture and Spring Modulith boundaries; domain and application layers MUST NOT depend on Keycloak SDKs or raw OIDC token types.
- Maintain strict isolation of MCP API-key and MCP workspace-scoped OAuth paths.

## Decision

1. **Delegate Platform RBAC to Keycloak (`pt-admin` client roles):**
   - `PLATFORM_OWNER`, `PLATFORM_OPERATOR`, `SUPPORT_AGENT`, and `AUDITOR` MUST be defined as client roles on the `pt-admin` OIDC client and assigned in Keycloak.
   - `server/smp` MUST map validated `pt-admin` client roles to static `PlatformPermission` sets via `PLATFORM_ROLE_PERMISSIONS` in `platformadmin.domain`.
   - `pt-admin` sign-in MUST require a verified, nonblank email, `acr=2`, and a recognized client role
     from the access token. On first sign-in, create the eligible operator's local principal and
     approved `(issuer, sub)` link atomically under ADR-0039 Decision #4. Keycloak grants the owner
     role and supplies its assignment audit evidence; ADR-0039 Decision #7 defines the separate
     consent and audit obligations.
   - The local `platform_role_assignments` table and local operator role-mutation persistence MUST be retired once the Keycloak adapter is cut over.

2. **Delegate Workspace RBAC and Organization Membership to Keycloak 26.8+ Organizations:**
   - Each Profile Tailors `Workspace` MUST link to a Keycloak Organization via an immutable `keycloak_org_id` column on `workspaces`.
   - Each Organization MUST contain isolated Organization Groups (`owners`, `admins`, `editors`, `viewers`) mapped to `pt-app` client roles (`WORKSPACE_OWNER`, `WORKSPACE_ADMIN`, `WORKSPACE_EDITOR`, `WORKSPACE_VIEWER`).
   - The `organization` client scope MUST configure `oidc-organization-membership-mapper` (`addOrganizationId=true`) and `oidc-organization-group-membership-mapper` (`addGroupRoleMappings=true`, emitted to `id_token`, `access_token`, and `userinfo`).
   - `pt-app` MUST request the `organization:*` scope during BFF OIDC login.

3. **Mandatory Client Scope Hardening (Zero Cross-Client / Cross-Org Bleed):**
   - Both `pt-app` and `pt-admin` MUST set `fullScopeAllowed = false` in Keycloak.
   - `server/smp` MUST resolve workspace roles **exclusively** from the verified organization claim entry matching the active workspace's `keycloak_org_id` (`organization[<entry>].resource_access["pt-app"].roles`).
   - `server/smp` MUST NEVER grant workspace permissions from top-level `realm_access`, top-level `resource_access`, or organization display names/aliases alone.
   - `server/smp` MUST NEVER grant platform permissions from `pt-app` tokens or without `acr=2` on `pt-admin`.

4. **Preserve Hexagonal Boundary and Simplify Local Workspace Permissions:**
   - [WorkspaceAuthorizationDecider](../../../server/smp/src/main/kotlin/com/profiletailors/smp/authorization/domain/WorkspaceAuthorizationDecider.kt) MUST remain the hexagonal port consumed by application use cases.
   - Workspace role-to-permission resolution MUST use a static domain mapping (`WorkspaceRole -> Set<PermissionKey>`) in `authorization.domain`, replacing database-managed `roles`, `permissions`, `role_permissions`, and `membership_roles`.
   - `workspace_direct_grants` and `workspace_target_scopes` MUST be retired as unused pre-launch scaffolding.

5. **Retain Business Invariants and Local Principal Reference in Profile Tailors:**
   - Profile Tailors MUST remain the sole authority for:
     - `workspaces` (product metadata, lifecycle, `keycloak_org_id` link)
     - `workspace_entitlements` (plan/feature gating)
     - Resource-to-workspace ownership, publishing/scheduling invariants, quotas, governance audit, and consent records
     - Simplified `principals` and `external_identity_links` (`(issuer, sub)` mapping)
     - MCP API-key authentication and MCP workspace-scoped OAuth
   - Last-owner protection MUST remain enforced by Profile Tailors when coordinating ownership/group changes with Keycloak.

6. **Revocation and Session Freshness:**
   - The BFF MUST support Keycloak OIDC backchannel logout to invalidate active `WebSession` state on revocation.
   - High-sensitivity authorization checks MAY refresh claims via `/userinfo` or token refresh; default workspace enforcement reads the verified BFF session claim snapshot without per-request Keycloak PDP calls.

7. **Partial Amendment to ADR-0035:**
   - This ADR amends [ADR-0035](./0035-keycloak-human-authentication-bff.md) Decision #4 solely for Platform RBAC and Workspace RBAC/membership authority. All other ADR-0035 decisions (BFF `oauth2Login`, no browser tokens, `(issuer, sub)` identity linking, CSRF, `pt-admin` `acr=2`, MCP separation, and removal of local passwords/JWT/refresh tokens) remain fully in force.

## Scope and boundaries

- `identity`: Retains simplified `principals`, `external_identity_links`, `user_preferences`, account state, and BFF OIDC session/claim extraction; retires local passwords, email verification tokens, and password reset tokens at cutover.
- `credentials`: Retains MCP API-key verification only; retires `refresh_sessions` and non-MCP `service_account_credentials`.
- `tenancy`: Retains `workspaces` (adding `keycloak_org_id`), active workspace resolution, and ownership guardrails; delegates membership/group authority to Keycloak Organizations.
- `authorization`: Retains `WorkspaceAuthorizationDecider`, static `WorkspaceRole -> PermissionKey` mapping, and `workspace_entitlements`; replaces R2DBC role/grant/scope resolvers with a Keycloak-claims adapter and drops unused authorization tables.
- `platformadmin`: Reads `PlatformRole` from validated `pt-admin` OIDC claims instead of `platform_role_assignments`; retains audit, invitations, waitlist, takedown, configuration, and user lifecycle orchestration.

## Alternatives considered

### Keep all authorization in PostgreSQL (ADR-0035 status quo)

- Description: Use Keycloak only for human authentication and maintain custom RBAC, role assignments, direct grants, and target scopes in `server/smp`.
- Advantages: Single-database R2DBC transactions for all membership and role mutations; zero Keycloak Admin API coupling.
- Disadvantages: Forces Profile Tailors to maintain, secure, and evolve a custom multi-tenant IAM engine alongside Keycloak.
- Reason rejected: Keycloak 26.8.2 natively provides isolated Organization Groups and role mappings with zero cross-workspace bleed.

### Full External PDP via Keycloak Authorization Services / AuthZEN (Level C)

- Description: Move fine-grained authorization evaluation into Keycloak Authorization Services and call Keycloak PDP on every protected WebFlux request.
- Advantages: Centralizes policy evaluation in Keycloak.
- Disadvantages: `AUTHZEN` is `EXPERIMENTAL` (`enabled: false`) in 26.8.2; Organization Groups are not directly usable in Authorization Services policies; adds network latency and a hard availability dependency to every data-plane request.
- Reason rejected: Operational cost and experimental status outweigh the benefits when static role-to-permission mapping + local entitlements satisfy product needs cleanly.

## Consequences

### Positive

- Eliminates custom local authentication, platform role storage, and six database-backed authorization tables (`roles`, `permissions`, `role_permissions`, `membership_roles`, `workspace_direct_grants`, `workspace_target_scopes`).
- Single source of truth in Keycloak for identity, MFA, platform roles, and workspace role assignments.
- Zero per-request network calls to Keycloak on the publishing/analytics/calendar data plane.
- Zero cross-workspace or cross-client privilege bleed verified empirically on Keycloak 26.8.2.

### Negative

- Keycloak becomes authoritative for both authentication and RBAC assignments, increasing operational criticality of realm configuration and backups.
- Mutations that create workspaces or alter workspace membership/roles require coordination between PostgreSQL and Keycloak Admin API (with idempotent reconciliation rather than single-DB transactions).
- Role revocation in Keycloak has bounded propagation delay unless backchannel logout or `/userinfo` refresh is triggered.

### Risks

- Misconfiguring `fullScopeAllowed=true` on `pt-app` leaks `pt-admin` roles into `pt-app` tokens.
- Matching organizations by mutable alias/name instead of immutable `keycloak_org_id` could break isolation on rename.
- Removing `platform_role_assignments` requires updating bootstrap/operator flows ([ADR-0039](./0039-keycloak-claim-by-token-onboarding.md)) so initial `PLATFORM_OWNER` is provisioned in Keycloak cleanly.

### Accepted trade-offs

- Dynamic tenant-defined custom roles, time-bound direct permission overrides (`workspace_direct_grants`), and per-resource target scopes (`workspace_target_scopes`) are intentionally retired; if future enterprise tiers require them, they will be designed deliberately rather than carried as unused schema.

## Compliance and enforcement

- Security and unit tests MUST verify that `pt-app` tokens with top-level `realm_access` or `resource_access` roles are ignored for workspace authorization.
- Multi-tenant isolation tests MUST verify that a principal who is `WORKSPACE_OWNER` in Organization A and `WORKSPACE_EDITOR` in Organization B is denied owner-only actions in Organization B.
- Admin security tests MUST verify `pt-admin` requires both `acr=2` and a valid `pt-admin` client role, and that `pt-app` sessions cannot access `/api/admin/**`.
- `HexagonalArchTest` and `ModularStructureTest` MUST continue passing with zero Keycloak SDK imports in `domain` or `application` layers.
- MCP API-key and workspace-scoped OAuth test suites MUST remain isolated and unaffected.

## Verification

- Empirical spike executed on 2026-12-02 against `quay.io/keycloak/keycloak@sha256:7e66a96e4739239070aeaf72e4c5decf0f7f682cfc725b9f7ea2b336eaba38b3` (Keycloak 26.8.2):
  - Verified `ORGANIZATION` (`DEFAULT`, enabled), Organization Groups (`HTTP 201`), Organization Group client role mappings (`HTTP 204`), and rejection of realm-level group APIs on org groups (`HTTP 400`).
  - Verified `oidc-organization-group-membership-mapper` (`addGroupRoleMappings=true`) emits isolated per-organization `groups` and `resource_access["pt-app"].roles` in `id_token`, `access_token`, and `/userinfo`.
  - Verified `fullScopeAllowed=false` prevents `pt-admin` role leakage into `pt-app` tokens (`resource_access: null`, `realm_access: null`).
- Implementation verification will be tracked in `.agents/sdd/changes/keycloak-first-iam-delegation/`.

## Migration or remediation

1. Finalize realm configuration (`pt-app` and `pt-admin` with `fullScopeAllowed=false`, `organization` client scope mappers, `pt-admin` client roles, `pt-app` workspace client roles).
2. Migrate `platformadmin` to resolve `PlatformRole` from validated `pt-admin` OIDC claims and retire `platform_role_assignments`.
3. Add `keycloak_org_id` to `workspaces` and implement the Keycloak-claims `WorkspaceAuthorizationDecider` adapter with static `WorkspaceRole -> PermissionKey` mapping.
4. Cut over and drop legacy local auth and unused authorization tables via clean Liquibase migrations (or greenfield VPS reset).

## Follow-up actions

- [ ] Ratify ADR-0040 and cross-link from ADR-0035 once approved.
- [ ] Execute SDD change `keycloak-first-iam-delegation` (specs, design, tasks, apply, verify).
- [ ] Update `docs/architecture/iam-platform.md` and `docs/infrastructure/production-docker-*.md` with Keycloak 26.8+ realm hardening requirements.

## Revisit conditions

Revisit this decision if Keycloak removes or breaks Organization Group role mappings, if enterprise requirements demand custom tenant-defined ABAC policies requiring a dedicated PDP (e.g., once AuthZEN reaches GA), or if multi-region latency requires local RBAC replication.
