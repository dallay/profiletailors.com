# Architecture Decision Records (ADR)

This directory contains the Architecture Decision Records for the Profile Tailors project.

## Purpose

ADRs capture significant architectural decisions, their context, and their consequences. They serve
as a historical record and a guide for current and future development.

## Lifecycle

- **Proposed**: The decision is under review.
- **Accepted**: The decision has been approved and implemented (or is being implemented).
- **Experimental**: The decision is being evaluated in a limited scope.
- **Deprecated**: The decision is still in the codebase but should not be followed for new work.
- **Superseded**: The decision has been replaced by a newer ADR.

## Status Definitions

- **MUST**: Mandatory requirement.
- **SHOULD**: Recommended, exceptions must be justified.
- **MAY**: Optional implementation.

## Index

| ID   | Title                                                                                    | Status   | Date       |
|------|------------------------------------------------------------------------------------------|----------|------------|
| 0001 | [Use a Modular Monolith Backend](./0001-use-a-modular-monolith-backend.md)               | Accepted | 2026-06-21 |
| 0002 | [Adhere to Hexagonal Architecture](./0002-adhere-to-hexagonal-architecture.md)           | Accepted | 2026-06-21 |
| 0003 | [Mandatory Reactive Stack](./0003-mandatory-reactive-stack.md)                           | Accepted | 2026-06-21 |
| 0004 | [Implement CQRS via Mediator](./0004-implement-cqrs-via-mediator.md)                     | Accepted | 2026-06-21 |
| 0005 | [Use Prefixed String Identifiers](./0005-use-prefixed-string-identifiers.md)             | Superseded | 2026-06-21 |
| 0029 | [Use Raw UUID Identifiers for Internal Entities](./0029-use-raw-uuid-identifiers.md)     | Accepted | 2026-10-25 |
| 0006 | [Resource Creation via POST](./0006-resource-creation-via-post.md)                       | Accepted | 2026-06-21 |
| 0007 | [Astro & Vue Frontend Split](./0007-astro-and-vue-frontend-split.md)                     | Accepted | 2026-06-21 |
| 0008 | [Application-Level Multi-tenancy](./0008-application-level-multi-tenancy.md)             | Accepted | 2026-06-21 |
| 0009 | [JWT & HttpOnly Cookie Authentication](./0009-jwt-and-httponly-cookie-authentication.md) | Superseded | 2026-06-21 |
| 0010 | [Shared Kernel Governance](./0010-shared-kernel-governance.md)                           | Accepted | 2026-06-21 |
| 0011 | [Reusable Lead Capture Waitlist Capability](./0011-reusable-lead-capture-waitlist.md)    | Accepted | 2026-06-25 |
| 0012 | [AGPL-3.0 Commercial Strategy](./0012-agpl-commercial-strategy.md)                       | Accepted | 2026-07-17 |
| 0013 | [RateLimitTier vs SubscriptionPlan](./0013-ratelimit-tier-vs-subscription-plan.md)       | Accepted | 2026-07-22 |
| 0014 | [Future Billing Architecture](./0014-future-billing-architecture.md)                     | Accepted | 2026-07-22 |
| 0015 | [Aggregate Root Is the Sole Entry Point to an Aggregate](./0015-aggregate-root-as-sole-entry-point.md) | Accepted | 2026-08-08 |
| 0016 | [Aggregates Communicate by Identity Only Across Bounded Contexts](./0016-aggregates-communicate-by-identity-only.md) | Accepted | 2026-08-09 |
| 0017 | [Value Objects Are Immutable and Validate at Construction](./0017-value-objects-are-immutable.md) | Accepted | 2026-08-09 |
| 0018 | [Regional Data Residency and Controlled Transfer Architecture](./0018-regional-data-residency-and-controlled-transfer-architecture.md) | Accepted | 2026-08-26 |
| 0019 | [MCP Write Tools for Publication Lifecycle](./0019-mcp-write-tools.md) | Accepted | 2026-08-28 |
| 0020 | [Model Invitation as a First-Class Domain Capability](./0020-first-class-invitation-aggregate.md) | Accepted | 2026-09-02 |
| 0021 | [Shared Operational Event Safety Boundary](./0021-operational-event-safety-boundary.md) | Accepted | 2026-09-10 |
| 0022 | [Release-Driven Frontend Deployment to Cloudflare Pages](./0022-release-driven-frontend-deployment.md) | Accepted | 2026-09-18 |
| 0023 | [platformadmin May Consume governance Application Ports for Back Office Takedown](./0023-platformadmin-governance-application-takedown.md) | Accepted | 2026-09-21 |
| 0024 | [Durable Admin-Mutable Operational Configuration](./0024-durable-admin-mutable-operational-configuration.md) | Accepted | 2026-09-19 |
| 0025 | [Agent Knowledge Bundle Governance](./0025-agent-knowledge-bundle-governance.md) | Superseded | 2026-09-28 |
| 0026 | [Remove Automated Skill Doctor and Registry Generator](./0026-remove-automated-skill-doctor.md) | Accepted | 2026-09-30 |
| 0027 | [Conditional Sentry Error-Tracking Boundary](./0027-conditional-sentry-error-tracking-boundary.md) | Accepted | 2026-10-02 |
| 0028 | [Defer Shortlinks Capabilities Beyond Core V1](./0028-defer-shortlinks-beyond-core-v1.md) | Accepted | 2026-10-04 |
| 0030 | [Separate Public WAITLIST Consent from Tenant Workspaces](./0030-separate-public-waitlist-consent-scope.md) | Superseded | 2026-10-26 |
| 0031 | [Represent Platform Consent as an Explicit ID-Free Scope](./0031-explicit-platform-consent-scope.md) | Accepted | 2026-11-02 |
| 0032 | [Represent Initial Bootstrap as a System Actor](./0032-bootstrap-system-actor-provenance.md) | Accepted | 2026-11-02 |
| 0033 | [Complete Bootstrap Role Grant Within Email Verification](./0033-atomic-bootstrap-owner-grant.md) | Superseded | 2026-11-02 |
| 0034 | [Record Bootstrap Terms Through the Governance Application Port](./0034-platform-bootstrap-uses-governance-application-port.md) | Accepted | 2026-11-02 |
| 0035 | [Delegate Human Authentication to Keycloak Through a Reactive BFF](./0035-keycloak-human-authentication-bff.md) | Accepted | 2026-11-09 |
| 0036 | [Provision External Identity Links Through Platform Administration](./0036-restricted-external-identity-link-provisioning.md) | Accepted | 2026-11-10 |
| 0037 | [Isolate Request Context Per Reactive Subscription](./0037-isolate-request-context-per-reactive-subscription.md) | Accepted | 2026-11-10 |
| 0038 | [Public Static Changelog Feeds and Cross-App In-App Consumption](./0038-public-changelog-feeds-cross-app-consumption.md) | Accepted | 2026-11-27 |
| 0039 | [Keycloak Claim-by-Token Onboarding](./0039-keycloak-claim-by-token-onboarding.md) | Accepted | 2026-11-29 |
| 0040 | [Delegate Platform and Workspace RBAC to Keycloak 26.8+ Organizations](./0040-keycloak-first-platform-and-workspace-authorization.md) | Accepted | 2026-12-02 |

## Relationship with other docs

- **OpenSpec**: Describes specific changes or features.
- **C4**: Documents the current architecture visually.
- **AGENTS.md**: Defines implementation constraints for AI agents.
- **ADRs**: Preserve durable, cross-cutting architectural decisions.
