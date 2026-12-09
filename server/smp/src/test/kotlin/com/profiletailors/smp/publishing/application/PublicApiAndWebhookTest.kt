package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.publishing.domain.DeveloperPlatformPolicy
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.PublishingWebhook
import com.profiletailors.smp.publishing.domain.PublishingWebhookRepository
import com.profiletailors.smp.publishing.domain.WebhookEventType
import com.profiletailors.smp.publishing.domain.WorkspaceApiKey
import com.profiletailors.smp.publishing.domain.WorkspaceApiKeyRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class PublicApiAndWebhookTest {

    private val principalContextProvider = mockk<PrincipalContextProvider>()
    private val workspaceAccess = mockk<PublishingWorkspaceAccess>()
    private val clock = Clock.fixed(Instant.parse("2026-07-06T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `webhook URL validation enforces public HTTPS and rejects SSRF targets`() {
        assertEquals(
            "https://hooks.example.com/profile-tailors",
            DeveloperPlatformPolicy.validateWebhookUrl("https://hooks.example.com/profile-tailors"),
        )
        assertThrows(PublicationValidationException::class.java) {
            DeveloperPlatformPolicy.validateWebhookUrl("http://hooks.example.com/insecure")
        }
        assertThrows(PublicationValidationException::class.java) {
            DeveloperPlatformPolicy.validateWebhookUrl("https://127.0.0.1/internal")
        }
        assertThrows(PublicationValidationException::class.java) {
            DeveloperPlatformPolicy.validateWebhookUrl("https://localhost/admin")
        }
    }

    @Test
    fun `HMAC webhook signing produces deterministic sha256 signature`() {
        val sig1 = DeveloperPlatformPolicy.signWebhookPayload("whsec_test", 1_720_000_000L, """{"ok":true}""")
        val sig2 = DeveloperPlatformPolicy.signWebhookPayload("whsec_test", 1_720_000_000L, """{"ok":true}""")

        assertTrue(sig1.startsWith("sha256="))
        assertEquals(sig1, sig2)
    }

    @Test
    fun `creates workspace API key storing hash only and signs webhook test delivery`() = runTest {
        coEvery { principalContextProvider.require() } returns PrincipalContext(
            principalId = PRINCIPAL_ID,
            principalType = PrincipalType.USER,
            subject = "dev@profiletailors.com",
        )
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID

        val apiKeyRepo = mockk<WorkspaceApiKeyRepository>()
        var storedKey: WorkspaceApiKey? = null
        coEvery { apiKeyRepo.create(any()) } answers {
            storedKey = firstArg()
            firstArg()
        }

        val createdKey = CreateWorkspaceApiKeyHandler(
            principalContextProvider,
            workspaceAccess,
            apiKeyRepo,
            clock,
        ).handle(CreateWorkspaceApiKeyCommand("CI Pipeline"))

        assertTrue(createdKey.rawKey.startsWith(createdKey.keyPrefix))
        assertEquals(64, storedKey?.keyHash?.length)

        val webhookRepo = mockk<PublishingWebhookRepository>()
        var storedHook: PublishingWebhook? = null
        coEvery { webhookRepo.create(any()) } answers {
            storedHook = firstArg()
            firstArg()
        }
        coEvery { webhookRepo.findByWorkspaceAndId(WORKSPACE_ID, any()) } answers { storedHook }

        val createdHook = CreateWebhookHandler(workspaceAccess, webhookRepo, clock).handle(
            CreateWebhookCommand(
                name = "Editorial Alerts",
                targetUrl = "https://hooks.example.com/pt",
                events = setOf(WebhookEventType.PUBLICATION_PUBLISHED),
            ),
        )
        val testResult = TestWebhookHandler(workspaceAccess, webhookRepo, clock).handle(
            TestWebhookCommand(createdHook.id),
        )

        assertTrue(testResult.signatureHeader.startsWith("sha256="))
        assertEquals(createdHook.id, testResult.webhookId)
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val PRINCIPAL_ID = "22222222-2222-2222-2222-222222222222"
    }
}
