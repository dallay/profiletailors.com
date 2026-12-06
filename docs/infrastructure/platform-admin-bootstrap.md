# Platform Admin First-Owner Setup (Keycloak-First)

## Overview

In accordance with [ADR-0040](../architecture/adr/0040-keycloak-first-platform-and-workspace-authorization.md),
Keycloak is the sole source of truth for platform operator roles (`PLATFORM_OWNER`,
`PLATFORM_OPERATOR`, `SUPPORT_AGENT`, and `AUDITOR`).

There is **no** CLI bootstrap command, one-use invitation token, or `/bootstrap` route.
When an operator with a verified email, MFA (`acr=2`), and a recognized `pt-admin` client role
signs in at the admin portal for the first time, `server/smp` automatically provisions their
local principal and approved external identity link (Just-In-Time provisioning). The operator
can open pages allowed by their role.

Any Keycloak user **without** a recognized `pt-admin` client role, `acr=2`, or verified email is
rejected, including users who already have an approved identity link.

## Prerequisites

1. **Keycloak `pt-admin` client configured** (see
   [production Docker Swarm](./production-docker-swarm.md) or
   [production Docker Compose](./production-docker-compose.md)):
   - Client ID: `pt-admin` with `fullScopeAllowed = false`
   - Valid redirect URI pointing to the backend BFF callback:
     `https://api.profiletailors.com/login/oauth2/code/pt-admin`
   - Client roles defined on `pt-admin`:
     - `PLATFORM_OWNER`
     - `PLATFORM_OPERATOR`
     - `SUPPORT_AGENT`
     - `AUDITOR`
   - Authentication flow / ACR LoA mapping configured so MFA-authenticated sessions emit `acr = "2"`
     in the ID token.
   - Client role mapper emitting `resource_access["pt-admin"].roles` in the access token only. The
     ID token does not supply platform roles.
2. **Backend environment variables configured**:
   - `SMP_ADMIN_PUBLIC_ORIGIN=https://admin.profiletailors.com`
   - `SMP_CORS_ALLOWED_ORIGINS` includes `https://admin.profiletailors.com`
   - `spring.security.oauth2.client.provider.keycloak.issuer-uri` matches your Keycloak realm issuer
   - `pt-admin` OAuth2 client credentials configured on `server/smp`
3. **Admin SPA built** with `VITE_API_BASE_URL=https://api.profiletailors.com`.

## Step-by-step setup

### 1. Create or select your user in Keycloak

1. Open the Keycloak Admin Console and select your Profile Tailors realm.
2. Go to **Users** → **Add user** (or open your existing user).
3. Set your **Email** and toggle **Email verified** to **ON**.
4. Under **Credentials**, set a strong password.
5. Under **Required user actions**, add **Configure OTP** (or register your TOTP/WebAuthn
   authenticator) so your login achieves `acr = 2`.

### 2. Assign the `PLATFORM_OWNER` client role

1. Open your user in Keycloak → **Role mapping** → **Assign role**.
2. Filter by **clients** and select **`pt-admin`**.
3. Assign **`PLATFORM_OWNER`** (or `PLATFORM_OPERATOR` / `SUPPORT_AGENT` / `AUDITOR` for
   additional operators).

### 3. Sign in to the Admin Portal

1. Open `https://admin.profiletailors.com/login`. If your only role is `SUPPORT_AGENT`, start at
   `https://admin.profiletailors.com/users` instead. The sign-in flow returns you to Users, which
   requires `platform.users.read`. The default dashboard at `/` requires `platform.dashboard.read`
   and will send a support agent to Access Denied.
2. Click **Sign in with Keycloak** and complete password + MFA verification.
3. On the OIDC callback (`/login/oauth2/code/pt-admin`), `server/smp` validates:
   - `iss` matches the configured Keycloak realm issuer
   - `aud` and `azp` match `pt-admin`
   - `acr == "2"` (MFA verified)
   - `email_verified == true` with a non-blank email
   - `resource_access["pt-admin"].roles` contains at least one recognized platform role
4. On first login, `server/smp` atomically creates your local `principals`, `user_identities`, and
   approved `external_identity_links` rows if you do not already have an approved link. The callback
   returns you to the requested page, or to `/` when no page was requested.

## Adding more operators later

Repeat Steps 1 and 2 in Keycloak for the new operator and assign the appropriate `pt-admin` client
role (`PLATFORM_OPERATOR`, `SUPPORT_AGENT`, or `AUDITOR`). Their first login at
`https://admin.profiletailors.com/login` will provision their local principal automatically.

To revoke operator access, remove their `pt-admin` client role (or disable the user) in Keycloak
and trigger session logout.

## Troubleshooting

- **Redirected to `/login?error=invalid_oidc_identity`**:
  - Verify `acr` is `"2"` (MFA completed and mapped to LoA 2 in Keycloak).
  - Verify `azp` and `aud` include `pt-admin` and `iss` matches the backend's configured
    `issuer-uri`.
- **Redirected to `/login?error=local_principal_not_eligible`**:
  - Confirm the user has **Email verified = ON** in Keycloak.
  - Confirm the user has a recognized `pt-admin` client role (`PLATFORM_OWNER`,
    `PLATFORM_OPERATOR`, `SUPPORT_AGENT`, or `AUDITOR`) and that the client mapper includes
    `resource_access.pt-admin.roles` in the access token.
  - If a local `user_identities` row with the same email already exists without an external
    identity link, JIT provisioning fails closed to prevent email-based account hijacking; link
    the existing principal explicitly or use a clean account.
- **CORS or session cookie issues**:
  - Verify `SMP_ADMIN_PUBLIC_ORIGIN`, `SMP_CORS_ALLOWED_ORIGINS`, and the admin SPA's
    `VITE_API_BASE_URL` match your installation origins.

## References

- [ADR-0035: Keycloak human authentication BFF](../architecture/adr/0035-keycloak-human-authentication-bff.md)
- [ADR-0040: Delegate Platform and Workspace RBAC to Keycloak 26.8+ Organizations](../architecture/adr/0040-keycloak-first-platform-and-workspace-authorization.md)
- [IAM Platform Architecture](../architecture/iam-platform.md)
