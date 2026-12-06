package com.profiletailors.smp.identity.infrastructure

import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.integration.support.PostgresDatabaseTestBase
import com.profiletailors.smp.integration.support.PostgresTestContainerSupport
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@Tag("postgres")
@Testcontainers(disabledWithoutDocker = true)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class R2dbcPrincipalIdentityLookupTest : PostgresDatabaseTestBase() {

    override val postgres = postgresContainer

    private lateinit var lookup: PrincipalIdentityLookup

    @BeforeEach
    fun setUpLookup() {
        lookup = R2dbcPrincipalIdentityLookup(databaseClient)
    }

    @Test
    fun `loads principal plus user identity facts by subject and provider`() = runTest {
        databaseClient.sql(
            """
            INSERT INTO principals (id, principal_type, subject, provider, display_identity)
            VALUES ('00000000-0000-0000-0000-000000000011', 'USER', 'subject-123', 'https://issuer.example', 'yuniel')
            """.trimIndent(),
        ).fetch().rowsUpdated().awaitSingle()
        databaseClient.sql(
            """
            INSERT INTO user_identities (principal_id, email, username)
            VALUES ('00000000-0000-0000-0000-000000000011', '  Yuniel@Example.Com  ', 'yuniel')
            """.trimIndent(),
        ).fetch().rowsUpdated().awaitSingle()

        val facts = lookup.findBySubject(
            principalType = PrincipalType.USER,
            subject = "subject-123",
            provider = "https://issuer.example",
        )

        requireNotNull(facts)
        assertEquals("00000000-0000-0000-0000-000000000011", facts.principalId)
        assertEquals(PrincipalType.USER, facts.principalType)
        assertEquals("  Yuniel@Example.Com  ", facts.email)
        assertTrue(lookup.isNormalizedEmailOccupied("yuniel@example.com"))
        assertEquals("yuniel", facts.username)
        assertEquals("yuniel", facts.displayIdentity)
    }

    @Test
    fun `loads service-account principal facts without requiring user identity row`() = runTest {
        databaseClient.sql(
            """
            INSERT INTO principals (id, principal_type, subject, provider, display_identity)
            VALUES (
                '00000000-0000-0000-0000-000000000012', 'SERVICE_ACCOUNT',
                'service-account-subject', 'https://issuer.example', 'scheduler-bot'
            )
            """.trimIndent(),
        ).fetch().rowsUpdated().awaitSingle()

        val facts = lookup.findBySubject(
            principalType = PrincipalType.SERVICE_ACCOUNT,
            subject = "service-account-subject",
            provider = "https://issuer.example",
        )

        requireNotNull(facts)
        assertEquals("00000000-0000-0000-0000-000000000012", facts.principalId)
        assertEquals(PrincipalType.SERVICE_ACCOUNT, facts.principalType)
        assertEquals("scheduler-bot", facts.displayIdentity)
        assertNull(facts.email)
        assertNull(facts.username)
    }

    @Test
    fun `loads api key principal facts without requiring user identity row`() = runTest {
        databaseClient.sql(
            """
            INSERT INTO principals (id, principal_type, subject, provider, display_identity)
            VALUES ('00000000-0000-0000-0000-000000000013', 'API_KEY', 'api-key-subject', NULL, 'integration-key')
            """.trimIndent(),
        ).fetch().rowsUpdated().awaitSingle()

        val facts = lookup.findBySubject(
            principalType = PrincipalType.API_KEY,
            subject = "api-key-subject",
            provider = null,
        )

        requireNotNull(facts)
        assertEquals("00000000-0000-0000-0000-000000000013", facts.principalId)
        assertEquals(PrincipalType.API_KEY, facts.principalType)
        assertEquals("integration-key", facts.displayIdentity)
        assertNull(facts.email)
        assertNull(facts.username)
    }

    @Test
    fun `loads principal facts by email`() = runTest {
        databaseClient.sql(
            """
            INSERT INTO principals (id, principal_type, subject, provider, display_identity)
            VALUES ('00000000-0000-0000-0000-000000000014', 'USER', 'local:yuniel@example.com', NULL, 'yuniel')
            """.trimIndent(),
        ).fetch().rowsUpdated().awaitSingle()
        databaseClient.sql(
            """
            INSERT INTO user_identities (principal_id, email, username)
            VALUES ('00000000-0000-0000-0000-000000000014', 'yuniel@example.com', 'yuniel')
            """.trimIndent(),
        ).fetch().rowsUpdated().awaitSingle()

        val facts = lookup.findByEmail("yuniel@example.com")

        requireNotNull(facts)
        assertEquals("00000000-0000-0000-0000-000000000014", facts.principalId)
        assertEquals(PrincipalType.USER, facts.principalType)
        assertEquals("yuniel@example.com", facts.email)
    }

    @Test
    fun `loads principal facts by native UUID principal id`() = runTest {
        val principalId = java.util.UUID.randomUUID()
        databaseClient.sql(
            """
            INSERT INTO principals (id, principal_type, subject, provider, display_identity)
            VALUES (:id, 'USER', 'uuid-subject', 'https://issuer.example', 'uuid-user')
            """.trimIndent(),
        )
            .bind("id", principalId)
            .fetch().rowsUpdated().awaitSingle()
        databaseClient.sql(
            """
            INSERT INTO user_identities (principal_id, email, username)
            VALUES (:principalId, 'uuid@example.com', 'uuid-user')
            """.trimIndent(),
        )
            .bind("principalId", principalId)
            .fetch().rowsUpdated().awaitSingle()

        val facts = lookup.findByPrincipalId(principalId.toString())

        requireNotNull(facts)
        assertEquals(principalId.toString(), facts.principalId)
        assertEquals("uuid@example.com", facts.email)
    }

    @Test
    fun `returns null when no principal facts exist for subject`() = runTest {
        val facts = lookup.findBySubject(
            principalType = PrincipalType.USER,
            subject = "missing-subject",
            provider = "https://issuer.example",
        )

        assertNull(facts)
    }

    companion object {
        @Container
        val postgresContainer = PostgresTestContainerSupport.newContainer("principal_identity_lookup")
    }
}
