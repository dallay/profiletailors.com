package com.profiletailors.smp.infrastructure.db

import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import org.junit.jupiter.api.Test

class LiquibaseBaselineChangelogTest {

    @Test
    fun `master changelog includes all phase one baseline resources`() {
        val master = resourceText("db/changelog/db.changelog-master.yaml")

        expectedResources().forEach { resource ->
            master shouldContain resource
            javaClass.classLoader.getResource(resource).shouldNotBeNull()
        }
    }

    @Test
    fun `release configuration excludes development seed data by default`() {
        val application = resourceText("application.yaml")
        val development = resourceText("application-dev.yaml")
        val developmentSeed = resourceText("db/changelog/dev/001-seed-test-data.yaml")
        val shortlinksDevelopmentSeed = resourceText(
            "db/changelog/dev/002-seed-shortlink-second-user-workspace.yaml",
        )
        val master = resourceText("db/changelog/db.changelog-master.yaml")

        application shouldContain "contexts: \${SMP_LIQUIBASE_CONTEXTS:prod}"
        development shouldContain "contexts: \${SMP_LIQUIBASE_CONTEXTS:dev}"
        developmentSeed shouldContain "context: \"@dev\""
        shortlinksDevelopmentSeed shouldContain "context: \"@dev\""
        shortlinksDevelopmentSeed shouldContain "member principal must exist"
        shortlinksDevelopmentSeed shouldContain "00000000-0000-0000-0000-000000000006"
        shortlinksDevelopmentSeed shouldNotContain "tableName: links"
        master shouldContain "db/changelog/dev/002-seed-shortlink-second-user-workspace.yaml"
    }

    @Test
    fun `licence column changelog adds nullable column`() {
        val changelog = "db/changelog/media/007-add-licence-column.yaml"

        javaClass.classLoader.getResource(changelog).shouldNotBeNull()
        val changeset = resourceText(changelog)
        changeset shouldContain "licence"
        changeset shouldContain "VARCHAR(64)"
    }

    @Test
    fun `content template UUID foreign key stays opt-in and pending for varchar schemas`() {
        val changeset = resourceText("db/changelog/publishing/003-finalize-content-templates.yaml")
            .substringAfter("id: publishing-003-add-content-template-workspace-fk-uuid")

        changeset shouldContain "context: \"@uuid-native-identifiers\""
        changeset shouldContain "onFail: CONTINUE"
        changeset shouldContain "expectedResult: uuid"
        changeset shouldNotContain "onFail: MARK_RAN"
    }

    @Test
    fun `baseline changelogs define required phase one tables`() {
        val tables = listOf(
            "db/changelog/identity/001-create-principals.yaml" to "principals",
            "db/changelog/identity/002-create-user-identities.yaml" to "user_identities",
            "db/changelog/tenancy/001-create-workspaces.yaml" to "workspaces",
            "db/changelog/tenancy/002-create-workspace-ownerships.yaml" to "workspace_ownerships",
            "db/changelog/tenancy/003-create-workspace-memberships.yaml" to "workspace_memberships",
            "db/changelog/authorization/001-create-permissions.yaml" to "permissions",
            "db/changelog/authorization/002-create-roles.yaml" to "roles",
            "db/changelog/authorization/003-create-role-permissions.yaml" to "role_permissions",
            "db/changelog/authorization/004-create-membership-roles.yaml" to "membership_roles",
            "db/changelog/authorization/005-create-workspace-direct-grants.yaml" to "workspace_direct_grants",
            "db/changelog/authorization/006-create-workspace-entitlements.yaml" to "workspace_entitlements",
            "db/changelog/authorization/007-create-workspace-target-scopes.yaml" to "workspace_target_scopes",
            "db/changelog/governance/001-create-audit-events.yaml" to "audit_events",
            "db/changelog/credentials/002-create-api-key-credentials.yaml" to "api_key_credentials",
            "db/changelog/publishing/001-create-social-connections.yaml" to "social_connections",
            "db/changelog/publishing/002-create-social-accounts.yaml" to "social_accounts",
            "db/changelog/publishing/003-create-publication-assets.yaml" to "publication_assets",
            "db/changelog/publishing/004-create-publications.yaml" to "publications",
            "db/changelog/publishing/005-create-publication-asset-links.yaml" to "publication_asset_links",
            "db/changelog/publishing/006-create-publication-jobs.yaml" to "publication_jobs",
            "db/changelog/publishing/007-create-delivery-attempts.yaml" to "delivery_attempts",
        )
        tables.forEach { (path, table) -> assertHasTable(path, table) }
    }

    @Test
    fun `user control idempotency changelog defines durable replay storage`() {
        val path = "db/changelog/platform-admin/008-create-user-control-idempotency.yaml"
        val changelog = resourceText(path)
        changelog shouldContain "platform_admin_user_control_idempotency"
        changelog shouldContain "response_json"
        changelog shouldContain "uq_platform_admin_user_control_idempotency"
    }

    @Test
    fun `user control idempotency scope has one record per operator and key`() {
        val path = "db/changelog/platform-admin/009-fix-user-control-idempotency-scope.yaml"
        val changelog = resourceText(path)
        changelog shouldContain "dropIndex"
        changelog shouldContain "createIndex"
        changelog shouldContain "unique: true"
        changelog shouldContain "operator_principal_id"
        changelog shouldContain "idempotency_key"
    }

    @Test
    fun `platform consent migration backfills explicit scope and preserves event agreement`() {
        val changelog = resourceText("db/changelog/governance/008-platform-consent-scope.sql")

        changelog shouldContain "SET scope_kind = CASE"
        changelog shouldContain "WHEN workspace_id IS NOT NULL AND waitlist_id IS NULL THEN 'WORKSPACE'"
        changelog shouldContain "WHEN workspace_id IS NULL AND waitlist_id IS NOT NULL THEN 'WAITLIST'"
        changelog shouldContain "IS DISTINCT FROM (c.scope_kind, c.workspace_id, c.waitlist_id)"
        changelog shouldContain "ck_consent_records_scope"
        changelog shouldContain "ck_consent_record_events_scope"
        changelog shouldContain "uq_consent_active_platform"
    }

    @Test
    fun `bootstrap actor migration backfills historical actors as human`() {
        val changelog = resourceText("db/changelog/platform-admin/012-system-bootstrap-actors.sql")

        changelog shouldContain "UPDATE platform_role_assignments SET actor_kind = 'HUMAN'"
        changelog shouldContain "UPDATE platform_admin_audit_events SET actor_kind = 'HUMAN'"
        changelog shouldContain "actor_kind = 'SYSTEM_BOOTSTRAP'"
        changelog shouldContain "operator_principal_id IS NULL"
    }

    @Test
    fun `post-uuid publishing and analytics changelogs opt into uuid-native-identifiers context`() {
        val changelogs = listOf(
            "db/changelog/publishing/026-create-channel-posting-slots.yaml",
            "db/changelog/publishing/027-add-publication-thread-chain.yaml",
            "db/changelog/publishing/028-create-publishing-organization-tools.yaml",
            "db/changelog/analytics/001-create-analytics-metric-snapshots.yaml",
            "db/changelog/publishing/029-create-publication-review-and-previews.yaml",
            "db/changelog/publishing/030-create-channel-connect-links.yaml",
            "db/changelog/publishing/031-create-webhooks-and-workspace-api-keys.yaml",
            "db/changelog/publishing/032-create-rss-feeds-and-plugs.yaml",
        )
        changelogs.forEach { path ->
            resourceText(path) shouldContain "context: \"@uuid-native-identifiers\""
        }
    }

    private fun assertHasTable(path: String, tableName: String) {
        resourceText(path) shouldContain "tableName: $tableName"
    }

    private fun resourceText(path: String): String =
        requireNotNull(javaClass.classLoader.getResourceAsStream(path)) { "Missing resource $path" }
            .bufferedReader()
            .use { it.readText() }

    private fun expectedResources(): List<String> = listOf(
        "db/changelog/identity/001-create-principals.yaml",
        "db/changelog/identity/002-create-user-identities.yaml",
        "db/changelog/tenancy/001-create-workspaces.yaml",
        "db/changelog/tenancy/002-create-workspace-ownerships.yaml",
        "db/changelog/tenancy/003-create-workspace-memberships.yaml",
        "db/changelog/authorization/001-create-permissions.yaml",
        "db/changelog/authorization/002-create-roles.yaml",
        "db/changelog/authorization/003-create-role-permissions.yaml",
        "db/changelog/authorization/004-create-membership-roles.yaml",
        "db/changelog/authorization/005-create-workspace-direct-grants.yaml",
        "db/changelog/authorization/006-create-workspace-entitlements.yaml",
        "db/changelog/authorization/007-create-workspace-target-scopes.yaml",
        "db/changelog/governance/001-create-audit-events.yaml",
        "db/changelog/governance/008-platform-consent-scope.yaml",
        "db/changelog/platform-admin/012-system-bootstrap-actors.yaml",
        "db/changelog/platform-admin/013-bootstrap-invitations.yaml",
        "db/changelog/credentials/002-create-api-key-credentials.yaml",
        "db/changelog/publishing/001-create-social-connections.yaml",
        "db/changelog/publishing/002-create-social-accounts.yaml",
        "db/changelog/publishing/003-create-publication-assets.yaml",
        "db/changelog/publishing/004-create-publications.yaml",
        "db/changelog/publishing/005-create-publication-asset-links.yaml",
        "db/changelog/publishing/006-create-publication-jobs.yaml",
        "db/changelog/publishing/007-create-delivery-attempts.yaml",
    )
}
