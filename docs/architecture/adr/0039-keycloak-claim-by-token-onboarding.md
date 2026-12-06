# ADR-0039: Keycloak Claim-by-Token Onboarding

- Status: Accepted
- Date: 2026-11-29
- Last revised: 2026-12-06
- Decision owners: @yacosta738
- Scope: `server/smp` identity and platformadmin; `apps/web/admin`; `apps/web/app`
- Supersedes: [ADR-0033](./0033-atomic-bootstrap-owner-grant.md)
- Superseded by: [ADR-0040](./0040-keycloak-first-platform-and-workspace-authorization.md) replaces Decision #3 and amends Decisions #4 and #7 for `pt-admin` only; `pt-app` invitation claims remain in force.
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

The original decision replaced the local password and email-verification bootstrap in ADR-0033
with a one-use bootstrap or workspace invitation token, a verified OIDC identity, and a pending
onboarding session. ADR-0040 later replaced the admin token claim with Keycloak-first setup. The
workspace invitation claim still uses a verified identity and a pending session.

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
   needed, approve the external identity link, and activate membership. Ordinary `pt-app` login MUST
   NOT create or link a principal. The `pt-admin` exception in ADR-0040 MAY atomically create a
   new principal and approved `(issuer, sub)` link for an eligible operator. It MUST reuse an
   existing approved link for an active local user and MUST NOT link a new subject to an existing
   account by matching its email.
5. After a successful claim transaction, promotion MUST rotate the `WebSession` identifier before
   obtaining the session attributes used to write the authenticated security context. If promotion
   fails after the claim commits, the invitee MUST sign in again; the claim MUST NOT be replayed.
6. `PendingOnboardingSessionPort` MUST remain an application-level contract owned by `identity`.
   `platformadmin` MAY depend on the `identity :: application` named interface to read and promote
   pending state; it MUST NOT depend on `identity.infrastructure` or the concrete session manager.
7. ADR-0040 replaces the local atomic `PLATFORM_OWNER` grant and its `SYSTEM_BOOTSTRAP` provenance
   with a role assignment in Keycloak. The JIT transaction writes the local identity records only:
   it MUST NOT grant a local owner role, synthesize a bootstrap audit event or platform consent
   from login, or create a workspace or membership. First-owner setup must still capture required
   `PLATFORM` Terms consent explicitly in Profile Tailors and retain audit evidence of the role
   assignment in Keycloak; neither is part of the JIT transaction. Profile Tailors retains audit
   requirements for actions performed in the application. ADR-0035 remains in force for BFF
   boundaries and ADR-0036 for operator-driven links. The verified one-use invitation claim and
   the eligible `pt-admin` JIT flow are the only onboarding exceptions described here.

## Scope and boundaries

`identity` owns pending state and exposes its read/promotion contract in `identity.application`;
`platformadmin` consumes that contract for claims. `platformadmin/ModuleMetadata.kt` permits this
named dependency. `ModularStructureTest` enforces module boundaries, and `HexagonalArchTest` enforces
layer direction; no duplicate module test is required. The `pt-app` claim remains bound to the
caller's browser session.

## Alternatives Considered

### Reuse local password setup and email verification

Not adopted because it retains a local-password bootstrap path after human authentication moves to
Keycloak and requires a separate verification lifecycle.

### Link or create a principal during ordinary OIDC login

Not adopted because email equality is not proof of account ownership; principal creation and linking
require a valid one-use invitation token for `pt-app` or the verified operator claims in ADR-0040
for `pt-admin`.

### Inject the concrete session manager into `platformadmin`

Not adopted because it couples a bounded context to another context's infrastructure; the named
application port leaves session implementation in Identity.

## Consequences

The one-use token and verified identity prevent email-only linking, and pending state cannot access
authenticated APIs before a successful claim. The invitation claim explicitly handles membership activation and session promotion. The cross-context transaction adds coordination, and
the ten-minute in-memory session requires a fresh sign-in after expiry or process loss. If a claim
commits but promotion fails, the token is consumed and the recipient must sign in again. A future
multi-replica deployment requires a compatible shared session store.

## Compliance and enforcement

`ModularStructureTest` MUST enforce the declared `identity :: application` dependency, and
`HexagonalArchTest` MUST preserve layer direction. Unit tests MUST cover identity eligibility and
claim rejection; admin and app Playwright tests MUST cover claim and sign-in-again paths.

## Verification

- `PendingOnboardingSessionManagerTest`, `OidcAuthenticatedPrincipalResolverTest`, and
  `AdminOperatorJitProvisioningServiceTest` cover pending sessions, identity validation, and JIT eligibility.
- Controller, handler, PostgreSQL rollback, BDD, `ModularStructureTest`, and `HexagonalArchTest`
  cover API, transaction, module, and layer boundaries.
- Admin and invitee Playwright suites run in the final CI gate.

## Migration or remediation

For platform operators, follow the [Keycloak-first setup guide](../../infrastructure/platform-admin-bootstrap.md).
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
