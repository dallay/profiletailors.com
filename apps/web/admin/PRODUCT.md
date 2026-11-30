# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

Vue 3 SPA (Vue Router 5, Pinia), shadcn-vue + Tailwind CSS 4, vue-i18n, Zod, Vitest.

## Users

Platform operator (Yuniel Acosta, the sole admin at early-access stage). Used for internal waitlist management, user administration, and audit review. The only public route is `/bootstrap`, which accepts terminal-issued recipient invitations and does not expose issuance or status.

## Product Purpose

Give the operator the tools to manage early-access operations: review waitlist signups, inspect user accounts, manage platform permissions, and audit system activity. The token-scoped `/bootstrap` route completes the first platform-owner setup. This remains an operations tool, not a user-facing product.

## Positioning

Internal tooling with the same visual language as the dashboard app. No differentiation needed — this surface is never seen by users. Security and correctness take priority over aesthetics.

## Operating Context

- Accessed via a separate portless app (`pt-admin.localhost`) — distinct from the user-facing dashboard app
- The production admin origin is configured per installation; bootstrap links use `SMP_ADMIN_PUBLIC_ORIGIN`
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
- `/bootstrap` is limited to invitation recipient completion via Keycloak (`pt-admin` MFA) claim-by-token; it does not issue invitations, collect local passwords, or expose invitation status
- The bootstrap invitation is delivered only through one-time terminal output; claiming it with a verified matching Keycloak email creates the local principal, approved `external_identity_links` entry, terms consent, and Platform Owner role atomically
- No multi-admin support at early-access stage

## Brand Commitments

Same root DESIGN.md visual language as the dashboard app. No additional branding constraints.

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
