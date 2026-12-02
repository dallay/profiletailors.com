# Specification: Keycloak-First Platform and Workspace Authorization

## Purpose

Define the verifiable behavioral requirements for delegating Platform RBAC and Workspace RBAC/membership authority to Keycloak 26.8+ Organizations while keeping Profile Tailors authoritative for business invariants, entitlements, audit, consent, and MCP contracts.

---

## Requirements

### Requirement 1: Platform RBAC Delegation (`pt-admin`)
The backend MUST resolve a platform operator's `PlatformRole` set exclusively from validated `pt-admin` OIDC client roles (`PLATFORM_OWNER`, `PLATFORM_OPERATOR`, `SUPPORT_AGENT`, `AUDITOR`) and map them to `PlatformPermission` sets via `PLATFORM_ROLE_PERMISSIONS`.

#### Scenario: Operator with `PLATFORM_OWNER` client role and `acr=2` accesses admin endpoint
- **Given** a principal authenticated through the `pt-admin` BFF client with validated `acr=2` and `resource_access["pt-admin"].roles = ["PLATFORM_OWNER"]`
- **When** the principal calls an admin endpoint requiring `PlatformPermission.OPERATORS_MANAGE`
- **Then** the request MUST be authorized without querying `platform_role_assignments`

#### Scenario: `pt-app` session attempts to access `/api/admin/**`
- **Given** a principal authenticated through the `pt-app` BFF client
- **When** the principal calls any `/api/admin/**` endpoint
- **Then** the request MUST be rejected with HTTP `401` or `403` regardless of any roles present in the token

#### Scenario: `pt-admin` session missing `acr=2`
- **Given** a principal with `PLATFORM_OWNER` in `pt-admin` but `acr != 2`
- **When** the principal completes BFF login or calls `/api/admin/**`
- **Then** administrative access MUST fail closed

---

### Requirement 2: Organization-Scoped Workspace RBAC (`pt-app`)
The backend MUST resolve a principal's workspace roles exclusively from the `organization` OIDC claim entry whose immutable `id` matches the active workspace's `workspaces.keycloak_org_id`, reading `resource_access["pt-app"].roles`.

#### Scenario: Multi-workspace isolation prevents cross-tenant privilege escalation
- **Given** a principal who is `WORKSPACE_OWNER` in `Workspace A` (`keycloak_org_id = org-a`) and `WORKSPACE_EDITOR` in `Workspace B` (`keycloak_org_id = org-b`)
- **And** the OIDC `organization` claim contains both `org-a` (`WORKSPACE_OWNER`) and `org-b` (`WORKSPACE_EDITOR`)
- **When** the principal requests an action requiring `workspace:settings:manage` with active workspace `Workspace B`
- **Then** `WorkspaceAuthorizationDecider` MUST return `DENY` with reason `MISSING_PERMISSION`

#### Scenario: Top-level roles do not grant workspace access
- **Given** a `pt-app` token containing `WORKSPACE_OWNER` in top-level `realm_access` or top-level `resource_access`
- **And** no matching organization entry for the active workspace's `keycloak_org_id`
- **When** the principal requests any workspace-protected operation
- **Then** `WorkspaceAuthorizationDecider` MUST return `DENY` with reason `MISSING_MEMBERSHIP`

#### Scenario: Organization alias rename does not break authorization
- **Given** a workspace linked to `keycloak_org_id = org-a`
- **When** the Keycloak organization's alias or display name changes while `id` remains `org-a`
- **Then** `WorkspaceAuthorizationDecider` MUST continue resolving roles accurately by `id = org-a`

---

### Requirement 3: Business Entitlements and Local Invariants Remain Authoritative
Delegating RBAC to Keycloak MUST NOT bypass local business invariants (`workspace_entitlements`, workspace ownership/last-owner guard, resource-to-workspace ownership, publishing/billing quotas, consent, and audit).

#### Scenario: Valid Keycloak workspace role blocked by missing business entitlement
- **Given** a principal with `WORKSPACE_OWNER` in `Workspace A` via Keycloak `organization` claim
- **And** `workspace_entitlements` disables feature entitlement `advanced_analytics` for `Workspace A`
- **When** the principal requests an operation requiring `requiredEntitlementKey = "advanced_analytics"`
- **Then** `WorkspaceAuthorizationDecider` MUST return `DENY` with reason `MISSING_ENTITLEMENT`

#### Scenario: Last workspace owner cannot be removed
- **Given** a workspace with a single active owner
- **When** a request attempts to remove or demote that last owner
- **Then** Profile Tailors MUST reject the operation before mutating Keycloak Organization Group membership

---

### Requirement 4: Session Revocation via OIDC Backchannel Logout
The reactive BFF MUST invalidate the local `WebSession` when Keycloak delivers a valid OIDC backchannel logout token for that session's `(issuer, sid)` or `(issuer, sub)`.

#### Scenario: Revoked session cannot call protected APIs
- **Given** an authenticated BFF `WebSession` for `pt-app` or `pt-admin`
- **When** Keycloak sends a valid signed backchannel logout token for that session
- **Then** the BFF MUST invalidate the matching session so subsequent API requests return HTTP `401`

---

### Requirement 5: Clean Retirement of Legacy IAM and Preservation of MCP Isolation
After cutover, retired local human-authentication and unused authorization tables/endpoints MUST NOT remain active, while MCP API-key and MCP workspace-scoped OAuth contracts MUST remain unchanged and isolated from BFF sessions.

#### Scenario: MCP API-key and MCP OAuth remain unaffected
- **Given** a valid MCP API key or MCP workspace-scoped OAuth token calling `/api/mcp/**`
- **When** the request is processed after the Keycloak-first IAM cutover
- **Then** MCP authentication and workspace-scoped authorization MUST continue passing without requiring a BFF session or Keycloak organization claim
