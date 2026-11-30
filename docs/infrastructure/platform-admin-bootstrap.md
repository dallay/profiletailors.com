# Platform Admin Bootstrap

## Overview

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:79b4d0f2c547cb17d4f89f87e03698b0d96d79495eb29a5d7c2cedf3e2754a36 -->

The initial platform owner is invited through a private, interactive container command. The command
prints one invitation link to the terminal. The recipient signs in with the matching verified
Keycloak account through the `pt-admin` client and accepts the current Terms at the admin
`/bootstrap` route.

<!-- /coderabbit-ai-generated:v1 -->

The flow creates no workspace, membership, age-eligibility consent, or customer access. Bootstrap
Terms acceptance is recorded as ID-free `PLATFORM` consent. Initial invitation and owner-grant audit
events use the typed `SYSTEM_BOOTSTRAP` actor without a human principal UUID.

## Configuration and prerequisites

Set `SMP_ADMIN_PUBLIC_ORIGIN` to the public admin origin for the installation. For Profile Tailors,
the value is `https://admin.profiletailors.com`. A self-hosted installation must use its own origin.
Include the admin origin in `SMP_CORS_ALLOWED_ORIGINS`. Build the admin SPA with its installation's
`VITE_API_BASE_URL`.

For Keycloak BFF deployment, this admin origin is not either OIDC callback. The callbacks target the
backend API origin and must be registered separately for `pt-app` and `pt-admin`. See the
[production Docker Compose](./production-docker-compose.md) or
[production Docker Swarm](./production-docker-swarm.md) readiness gates.

Before using bootstrap, apply the accepted platform-consent, system-actor, and bootstrap-invitation
migrations. The consent and invitation changesets are gated by the explicit
`uuid-native-identifiers` Liquibase context. They require the database to satisfy the approved UUID
cutover preconditions. Do not enable that context during ordinary startup on a database that has not
completed the approved cutover. The default production `prod` context does not apply these gated
changesets.

## Usage

Run the command from the installation's production Compose project:

```bash
docker compose -f infra/apps/smp/production/compose.yaml run --rm --no-deps -it backend platform-admin-bootstrap
```

The command requires an interactive TTY before it opens the isolated database context. It prompts for
the email twice. If a pending invitation exists, type `REPLACE` at the confirmation prompt to replace
it. The command fails closed if a platform owner exists, owner status is unavailable, or the email
belongs to an account.

<!-- coderabbit-ai-generated:v1 -->

<!-- coderabbit-ai-generated-section:v1:5f16f9b140882ea6253faf73c0a56bfb35f89f94a7a089de92d10b36ca15c704 -->

Copy the printed link directly to the intended recipient. The link contains a one-use token and
expires after 30 minutes. Do not put the link in a ticket, log, shell history, or email. The recipient
opens the link, signs in with the invited Keycloak account, and accepts the current Terms. A
successful claim grants `PLATFORM_OWNER` and records its audit event in the same transaction.
If the browser cannot store the token, allow session storage and reopen the original link.
If the claim commits but the session does not start, sign in again to open the dashboard.

<!-- /coderabbit-ai-generated:v1 -->

## Troubleshooting

- **The command reports that an interactive console is required.** Run it with `-it` and do not pipe
  standard input.
- **The command reports that bootstrap is unavailable.** Check the database migration state and
  active owner state. Do not change the token or database directly.
- **The browser reports a network or CORS error.** Check that `SMP_ADMIN_PUBLIC_ORIGIN`,
  `SMP_CORS_ALLOWED_ORIGINS`, and the admin build's `VITE_API_BASE_URL` match the installation.
- **The invitation link has expired or was used.** Run the private command again and confirm
  replacement if a pending invitation exists.

## References

- [ADR-0031: Explicit platform consent scope](../architecture/adr/0031-explicit-platform-consent-scope.md)
- [ADR-0032: Bootstrap system actor provenance](../architecture/adr/0032-bootstrap-system-actor-provenance.md)
- [ADR-0033: Atomic bootstrap owner grant](../architecture/adr/0033-atomic-bootstrap-owner-grant.md)
- [ADR-0039: Keycloak claim-by-token onboarding](../architecture/adr/0039-keycloak-claim-by-token-onboarding.md)
- [Initial platform admin bootstrap change](../../.agents/sdd/changes/initial-platform-admin-bootstrap/proposal.md)
