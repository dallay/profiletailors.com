# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

Vue 3 SPA (Vue Router 5, Pinia), shadcn-vue + Tailwind CSS 4, vue-i18n, Zod, Vitest.

## Users

Platform operator (Yuniel Acosta, the sole admin at early-access stage). Used for internal waitlist management, user administration, and audit review. Access is gated by Keycloak `pt-admin` MFA (`acr=2`) and `pt-admin` client roles per ADR-0040.

## Product Purpose

Give the operator the tools to manage early-access operations: review waitlist signups, inspect user accounts, manage platform permissions, and audit system activity. This remains an operations tool, not a user-facing product.

## Positioning

Internal tooling that shares the dashboard's component and interaction conventions. The product-wide
visual identity is `Undecided`. Security and correctness take priority over a separate admin brand.

## Operating Context

- Accessed via a separate portless app (`pt-admin.localhost`) — distinct from the user-facing dashboard app
- The production admin origin is configured per installation via `SMP_ADMIN_PUBLIC_ORIGIN`
- Requires platform-level permission (`platform.*` scope) in addition to regular auth
- After cutover, human login starts through the admin's separate `pt-admin` BFF initiation. Provider
  tokens do not enter browser JavaScript; authenticated browser state uses an HttpOnly session
  cookie, and unsafe session-authenticated requests require CSRF protection. This contract does not
  verify Keycloak realm or client configuration, callbacks, DNS, or deployment readiness
- Local password login and local credential lifecycle behavior are pre-cutover behavior only, not
  post-cutover admin authentication
- Separate auth store (`useAdminAuthStore`) from the main app
- Permission gates on every route (e.g., `platform.dashboard.read`, `platform.users.read`, `platform.waitlist.read`, `platform.audit.read`)
- Audit log surface shows system activity — sensitive; access is restricted to operator role

## Capabilities and Constraints

- Login (separate from user auth)
- Dashboard: high-level platform overview (waitlist count, user count, recent activity)
- Waitlist: list and inspect waitlist entries
- Users: browse all registered users, inspect individual account details
- Audit: search and filter system audit logs
- Access denied view for users who authenticate but lack required permissions

**Constraints:**

- No customer self-service or public platform administration
- Initial and subsequent operators are provisioned Just-In-Time on first `pt-admin` Keycloak login when they hold a verified email, `acr=2` MFA, and a recognized `pt-admin` client role (`PLATFORM_OWNER`, `PLATFORM_OPERATOR`, `SUPPORT_AGENT`, or `AUDITOR`)
- No multi-admin support at early-access stage

## Brand Commitments

Shares the dashboard's component and interaction conventions. The product-wide visual identity is
`Undecided`; there are no separate admin branding constraints.

## Evidence on Hand

- No user-facing content; all evidence is internal operational data
- Waitlist data originates from the marketing site's waitlist form (client-side only at this stage; backend persistence per ADR-0011)
- Audit logs are generated server-side by the Spring Boot backend

## Product Principles

1. Correct over fast — every action has appropriate confirmation and audit trail
2. Least privilege — routes are gated by specific permissions, not a single admin role
3. Readable data — tables and views prioritise information density and scanability
4. No magic — no bulk actions without explicit confirmation

## Accessibility & Inclusion

Same accessibility standards as the dashboard app. This surface is internal-only but not exempt — internal tools should also be accessible.

## Internal identifier format

Internal entity and aggregate IDs use canonical lowercase UUID strings without resource prefixes.
The client sends IDs unchanged, including `X-Workspace-Id`, under the existing
`application/vnd.api.v1+json` media type. Provider-owned IDs, credentials, tokens, idempotency keys,
and opaque keys retain their own formats. There is no permanent prefixed-ID compatibility path.

This contract follows [ADR-0029](../../../docs/architecture/adr/0029-use-raw-uuid-identifiers.md).
Local implementation does not certify production data conversion. Production deployment requires
operator-reviewed migration and production validation.

## Architecture References

- [ADR-0039: Keycloak claim-by-token onboarding](../../../docs/architecture/adr/0039-keycloak-claim-by-token-onboarding.md)
