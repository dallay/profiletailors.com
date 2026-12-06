# ADR-0039: Keycloak Claim-by-Token Onboarding

- Status: Accepted
- Date: 2026-11-29
- Decision owners: @yacosta738
- Scope: `server/smp` identity and platformadmin; `apps/web/admin`; `apps/web/app`
- Supersedes: [ADR-0033](./0033-atomic-bootstrap-owner-grant.md)
- Superseded by: Partially superseded by [ADR-0040](./0040-keycloak-first-platform-and-workspace-authorization.md) (Decision #3 `pt-admin` `/api/bootstrap/complete` retired in favor of Keycloak-first `pt-admin` JIT operator provisioning; Decision #4 `pt-app` invitation claim-by-token remains active)
- Related:
  - Issues/PRs: [PR #1477](https://github.com/dallay/profiletailors.com/pull/1477)
  - ADRs:
    - [ADR-0034](./0034-platform-bootstrap-uses-governance-application-port.md)
    - [ADR-0035](./0035-keycloak-human-authentication-bff.md)
    - [ADR-0036](./0036-restricted-external-identity-link-provisioning.md)
  - Docs:
    - `docs/architecture/iam-platform.md`
    - `docs/infrastructure/platform-admin-bootstrap.md`
    - `apps/web/admin/PRODUCT.md`
    - `apps/web/app/PRODUCT.md`

## Context

Human browser authentication uses Keycloak through the reactive BFF defined by ADR-0035. The
platform-admin bootstrap and workspace invitation flows need to create a local principal and an
approved external identity link for a verified, previously unlinked Keycloak identity. A normal
OIDC login must not create principals or link accounts based on email equality alone.

The bootstrap flow previously used a local password and email-verification completion path described
by ADR-0033. The implemented claim flow instead requires a one-use bootstrap or workspace-invitation
token, a verified OIDC identity, and a pending onboarding session. It preserves atomic claim,
consent, role, membership, and audit outcomes where applicable.

The pending session is stored in the caller's `WebSession` for ten minutes. It records an OIDC
identity but does not establish an authenticated `SecurityContext`. Therefore, protected API routes
continue to return `401` until the claim commits and the session is promoted.

## Decision

1. Identity MUST create a pending onboarding session only for a validated OIDC identity with a
   verified, nonblank email and an allowed onboarding client. The pending record MUST expire after
   ten minutes and MUST NOT populate the authenticated `SecurityContext` or authorize protected API
   requests.
2. `GET /api/auth/onboarding-session` MAY report the current caller's pending session state without
   requiring an authenticated principal. It MUST NOT authenticate the caller or expose another
   session's identity.
3. *(Retired by [ADR-0040](./0040-keycloak-first-platform-and-workspace-authorization.md))* Platform
   operator onboarding no longer uses `POST /api/bootstrap/complete` or terminal-issued bootstrap
   tokens. Operators with a verified email, `acr=2`, and a recognized `pt-admin` client role in
   Keycloak are provisioned Just-In-Time on first `pt-admin` login.
4. `POST /api/invitations/accept` MAY accept an unauthenticated request only when the caller has a
   pending `pt-app` session and supplies a valid one-use invitation token whose recipient email
   matches the verified OIDC identity. The claim MUST atomically create the local principal when
   needed, approve the external identity link, and activate membership. Normal OIDC login without
   this token MUST NOT create or link a principal.
5. After a successful claim transaction, promotion MUST rotate the `WebSession` identifier before
   obtaining the session attributes used to write the authenticated security context. If promotion
   fails after the claim commits, the invitee MUST sign in again; the claim MUST NOT be replayed.
6. `PendingOnboardingSessionPort` MUST remain an application-level contract owned by `identity`.
   `platformadmin` MAY depend on the `identity :: application` named interface to read and promote
   pending state; it MUST NOT depend on `identity.infrastructure` or the concrete session manager.
7. This ADR supersedes ADR-0033's local-password and email-verification claim path. ADR-0033's atomic
   owner grant, `SYSTEM_BOOTSTRAP` provenance, platform consent, audit, and no-workspace constraints
   remain in force. ADR-0035 remains in force for BFF authentication and authorization boundaries.
   ADR-0036 remains in force for operator-driven identity-link provisioning; this ADR amends its
   principal-creation restriction only for the separate, verified, one-use invitation-claim path.
   Neither path permits email-only account linking.

## Scope and boundaries

`identity` owns pending state and exposes its read/promotion contract in `identity.application`;
`platformadmin` consumes that contract for claims. `platformadmin/ModuleMetadata.kt` permits this
named dependency. `ModularStructureTest` enforces module boundaries, and `HexagonalArchTest` enforces
layer direction; no duplicate module test is required. The `pt-admin` and `pt-app` claims remain
bound to the caller's browser session, not a reusable bearer credential.

## Alternatives Considered

### Reuse local password setup and email verification

Not adopted because it retains a local-password bootstrap path after human authentication moves to
Keycloak and requires a separate verification lifecycle.

### Link or create a principal during ordinary OIDC login

Not adopted because email equality is not proof of account ownership; principal creation and linking
require a valid one-use invitation or bootstrap token.

### Inject the concrete session manager into `platformadmin`

Not adopted because it couples a bounded context to another context's infrastructure; the named
application port leaves session implementation in Identity.

## Consequences

The one-use token and verified identity prevent email-only linking, and pending state cannot access
authenticated APIs before a successful claim. Bootstrap role, consent, audit, membership, and
session promotion remain explicit outcomes. The cross-context transaction adds coordination, and
the ten-minute in-memory session requires a fresh sign-in after expiry or process loss. If a claim
commits but promotion fails, the token is consumed and the recipient must sign in again. A future
multi-replica deployment requires a compatible shared session store.

## Compliance and enforcement

`ModularStructureTest` MUST enforce the declared `identity :: application` dependency, and
`HexagonalArchTest` MUST preserve layer direction. Unit tests MUST cover identity eligibility and
claim rejection; admin and app Playwright tests MUST cover claim and sign-in-again paths.

## Verification

- `PendingOnboardingSessionManagerTest`, `OidcAuthenticatedPrincipalResolverTest`, and
  `CompleteOidcBootstrapHandlerTest` cover pending-session, identity, and bootstrap rejection rules.
- Controller, handler, PostgreSQL rollback, BDD, `ModularStructureTest`, and `HexagonalArchTest`
  cover API, transaction, module, and layer boundaries.
- Admin and invitee Playwright suites run in the final CI gate.

## Migration or remediation

Admin clients must omit `password` and obtain a pending `pt-admin` session before bootstrap.
Unauthenticated invitation claims require a pending `pt-app` session. This follow-up adds no
persistence migration.

## Follow-up actions

- [x] Add unit/E2E coverage and the admin Playwright CI job; document the changed API contracts.
- [ ] Confirm the new admin Playwright job passes in remote GitHub Actions.

## Revisit conditions

Revisit this decision if session topology, token ownership, principal-creation boundaries, verified
email, or required admin MFA evidence changes.

## References

- [ADR-0033: Atomic bootstrap owner grant](./0033-atomic-bootstrap-owner-grant.md)
- [ADR-0034: Bootstrap Terms through governance application port](./0034-platform-bootstrap-uses-governance-application-port.md)
- [ADR-0035: Keycloak human authentication BFF](./0035-keycloak-human-authentication-bff.md)
- [ADR-0036: Restricted external identity-link provisioning](./0036-restricted-external-identity-link-provisioning.md)
- [`PendingOnboardingSessionPort`](../../../server/smp/src/main/kotlin/com/profiletailors/smp/identity/application/PendingOnboardingIdentity.kt)
- [`AdminOperatorJitProvisioningService`](../../../server/smp/src/main/kotlin/com/profiletailors/smp/identity/application/AdminOperatorJitProvisioningService.kt) (replaces retired `CompleteOidcBootstrapHandler`)
- [`AcceptOidcInvitationHandler` application use case](../../../server/smp/src/main/kotlin/com/profiletailors/smp/platformadmin/application/AcceptOidcInvitationHandler.kt)
