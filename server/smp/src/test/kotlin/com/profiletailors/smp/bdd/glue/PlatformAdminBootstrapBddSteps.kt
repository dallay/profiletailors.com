package com.profiletailors.smp.bdd.glue

import com.profiletailors.smp.identity.application.PendingOnboardingIdentity
import com.profiletailors.smp.identity.infrastructure.security.IdentitySecurityConfiguration
import com.profiletailors.smp.identity.infrastructure.security.PendingOnboardingSessionManager
import com.profiletailors.smp.platformadmin.domain.BootstrapTokenDigest
import io.cucumber.java.Before
import io.cucumber.java.en.Given
import io.cucumber.java.en.Then
import io.cucumber.java.en.When
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpCookie
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.http.server.reactive.MockServerHttpRequest
import org.springframework.mock.web.server.MockServerWebExchange
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.security.oauth2.core.oidc.OidcIdToken
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.web.server.session.WebSessionManager
import java.time.Instant
import java.util.UUID

class PlatformAdminBootstrapBddSteps {
    @Autowired
    private lateinit var database: BddDatabaseSupport

    @Autowired
    private lateinit var databaseClient: DatabaseClient

    @Autowired
    private lateinit var client: WebTestClient

    @Autowired
    private lateinit var emailSender: RecordingEmailSender

    @Autowired
    private lateinit var webSessions: WebSessionManager

    @Autowired
    private lateinit var pendingSessions: PendingOnboardingSessionManager

    private var email = ""
    private var invitationToken = ""
    private var bootstrapStatus: Int? = null
    private var privateRoutesUnauthorized = false

    @Before("@bootstrap")
    fun resetBootstrapScenario() = runBlocking {
        database.resetDatabase()
        emailSender.reset()
        email = ""
        bootstrapStatus = null
        privateRoutesUnauthorized = false
    }

    @Given("a terminal-issued bootstrap invitation exists for {string}")
    fun seedInvitation(address: String) = runBlocking {
        email = address
        invitationToken = "terminal-only-${UUID.randomUUID()}"
        databaseClient.sql(
            """
            INSERT INTO platform_admin_bootstrap_invitations
                (singleton_id, email_normalized, token_hash, expires_at, created_at, status)
            VALUES (1, :email, :tokenHash, :expiresAt, :createdAt, 'PENDING')
            """.trimIndent(),
        ).bind("email", email)
            .bind("tokenHash", BootstrapTokenDigest.hash(invitationToken))
            .bind("expiresAt", Instant.now().plusSeconds(1800))
            .bind("createdAt", Instant.now())
            .fetch()
            .rowsUpdated()
            .awaitSingle()
    }

    @When("the Keycloak verified recipient claims the invitation and accepts current Terms")
    fun completeBootstrap() {
        val csrf = client.get().uri("/api/auth/csrf")
            .exchange()
            .expectStatus().isOk
            .expectBody(Map::class.java)
            .returnResult()
        val sessionCookie = requireNotNull(
            csrf.responseCookies.getFirst(IdentitySecurityConfiguration.BFF_SESSION_COOKIE_NAME),
        )
        val csrfToken = requireNotNull(csrf.responseBody?.get("token") as? String)
        storePendingIdentity(sessionCookie)
        val currentTermsVersion = requireNotNull(
            client.get().uri("/api/bootstrap/requirements")
                .exchange()
                .expectStatus().isOk
                .expectBody(Map::class.java)
                .returnResult().responseBody?.get("currentTermsVersion"),
        )

        bootstrapStatus = client.post().uri("/api/bootstrap/complete")
            .cookie(sessionCookie.name, sessionCookie.value)
            .header("X-CSRF-TOKEN", csrfToken)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(mapOf("invitationToken" to invitationToken, "acceptedTermsVersion" to currentTermsVersion))
            .exchange()
            .expectStatus().isAccepted
            .expectBody().returnResult().status.value()
    }

    private fun storePendingIdentity(sessionCookie: HttpCookie): Unit = runBlocking {
        val request = MockServerHttpRequest.get("/bootstrap").cookie(sessionCookie).build()
        val exchange = MockServerWebExchange.from(request)
        val session = webSessions.getSession(exchange).awaitSingle()
        val identity = PendingOnboardingIdentity(
            "pt-admin",
            "https://keycloak.example.test/realms/pt",
            subject(),
            email,
            true,
        )
        val now = Instant.now()
        val token = OidcIdToken(
            "test-id-token",
            now,
            now.plusSeconds(300),
            mapOf("sub" to identity.subject, "email" to email, "email_verified" to true),
        )
        pendingSessions.store(session, identity, DefaultOidcUser(emptyList(), token))
        check(session.id == sessionCookie.value)
        session.save().awaitSingleOrNull()
    }

    @When("an unauthenticated recipient submits the issued bootstrap token with a local password")
    fun submitWithoutPendingSession() {
        bootstrapStatus = client.post().uri("/api/bootstrap/complete")
            .header(HttpHeaders.ACCEPT, BddDatabaseSupport.API_VERSION_MEDIA_TYPE)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                mapOf(
                    "invitationToken" to invitationToken,
                    "password" to "bootstrap-password-2026",
                    "acceptedTermsVersion" to "terms-v1.0.0",
                ),
            )
            .exchange()
            .expectBody().returnResult().status.value()
    }

    @When("an unauthenticated client requests bootstrap status and issuance")
    fun requestPrivateBootstrapRoutes() {
        client.get().uri("/api/bootstrap/status").exchange().expectStatus().isUnauthorized
        client.post().uri("/api/bootstrap/issue").exchange().expectStatus().isUnauthorized
        privateRoutesUnauthorized = true
    }

    @Then("bootstrap completes without sending a verification email")
    fun verifyBootstrapDoesNotSendEmail() {
        assertEquals(202, bootstrapStatus)
        assertTrue(emailSender.messages.isEmpty())
    }

    @Then("the verified recipient has platform consent and no tenant data")
    fun verifyPlatformConsentAndNoTenantData() = runBlocking {
        val principalId = principalId()
        requireNotNull(principalId)
        val platformConsentCount = databaseClient.sql(
            """
            SELECT COUNT(*) FROM consent_records
            WHERE scope_kind = 'PLATFORM' AND workspace_id IS NULL AND waitlist_id IS NULL
              AND subject_kind = 'USER' AND subject_value = :principalId
              AND purpose = 'terms.acceptance' AND policy_version = 'terms-v1.0.0'
            """.trimIndent(),
        ).bind("principalId", principalId.toString())
            .map { row, _ -> requireNotNull(row.get(0, Long::class.javaObjectType)) }
            .one()
            .awaitSingle()
        assertEquals(1L, platformConsentCount)
        assertEquals(0L, countForPrincipal("workspace_memberships", "principal_id", principalId))
        assertEquals(0L, countForPrincipal("workspace_ownerships", "owner_principal_id", principalId))
        assertEquals(
            0L,
            databaseClient.sql(
                """
                SELECT COUNT(*) FROM consent_records
                WHERE subject_value = :principalId AND purpose = 'age-eligibility.18-plus'
                """.trimIndent(),
            ).bind("principalId", principalId.toString())
                .map { row, _ -> requireNotNull(row.get(0, Long::class.javaObjectType)) }.one().awaitSingle(),
        )
    }

    @Then("the owner grant audit identifies only the system bootstrap actor")
    fun verifySystemActorAudit() = runBlocking {
        val principalId = requireNotNull(principalId())
        val actor = databaseClient.sql(
            """
            SELECT assigned_by, actor_kind FROM platform_role_assignments
            WHERE principal_id = :principalId AND role = 'PLATFORM_OWNER' AND revoked_at IS NULL
            """.trimIndent(),
        ).bind("principalId", principalId).map { row, _ ->
            row.get("assigned_by", UUID::class.java) to requireNotNull(row.get("actor_kind", String::class.java))
        }.one().awaitSingle()
        assertNull(actor.first)
        assertEquals("SYSTEM_BOOTSTRAP", actor.second)
        val auditActor = databaseClient.sql(
            """
            SELECT actor_kind, operator_principal_id, operator_platform_roles, metadata
            FROM platform_admin_audit_events WHERE action = 'BOOTSTRAP_OWNER_GRANTED'
            """.trimIndent(),
        ).map { row, _ ->
            AuditActor(
                actorKind = requireNotNull(row.get("actor_kind", String::class.java)),
                operatorPrincipalId = row.get("operator_principal_id", UUID::class.java),
                operatorPlatformRoles = requireNotNull(row.get("operator_platform_roles", Array<String>::class.java))
                    .toList(),
                metadata = row.get("metadata", String::class.java),
            )
        }.one().awaitSingle()
        assertEquals("SYSTEM_BOOTSTRAP", auditActor.actorKind)
        assertNull(auditActor.operatorPrincipalId)
        assertEquals(emptyList<String>(), auditActor.operatorPlatformRoles)
        val metadata = requireNotNull(auditActor.metadata)
        assertFalse(metadata.contains(invitationToken))
        assertFalse(metadata.contains(BootstrapTokenDigest.hash(invitationToken)))
    }

    @Then("the bootstrap request is unauthorized")
    fun verifyBootstrapUnauthorized() = assertEquals(401, bootstrapStatus)

    @Then("no bootstrap owner or tenant data is created")
    fun verifyNoBootstrapMutation() = runBlocking {
        assertEquals(
            0L,
            databaseClient.sql("SELECT COUNT(*) FROM platform_role_assignments WHERE role = 'PLATFORM_OWNER'")
                .map { row, _ -> requireNotNull(row.get(0, Long::class.javaObjectType)) }.one().awaitSingle(),
        )
        assertEquals(
            0L,
            databaseClient.sql("SELECT COUNT(*) FROM user_identities WHERE email = 'bootstrap-owner@example.test'")
                .map { row, _ -> requireNotNull(row.get(0, Long::class.javaObjectType)) }.one().awaitSingle(),
        )
    }

    @Then("both requests are unauthorized")
    fun verifyPrivateRoutesAreUnauthenticated() = assertTrue(privateRoutesUnauthorized)

    private suspend fun principalId(): UUID? = databaseClient.sql(
        "SELECT id FROM principals WHERE subject = :subject",
    ).bind("subject", subject())
        .map { row, _ -> requireNotNull(row.get("id", UUID::class.java)) }
        .one()
        .awaitSingleOrNull()

    private suspend fun countForPrincipal(table: String, column: String, principalId: UUID): Long =
        databaseClient.sql("SELECT COUNT(*) FROM $table WHERE $column = :principalId")
            .bind("principalId", principalId)
            .map { row, _ -> requireNotNull(row.get(0, Long::class.javaObjectType)) }
            .one()
            .awaitSingle()

    private fun subject(): String = "keycloak-bootstrap:$email"

    private data class AuditActor(
        val actorKind: String,
        val operatorPrincipalId: UUID?,
        val operatorPlatformRoles: List<String>,
        val metadata: String?,
    )
}
