package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.smp.publishing.domain.ChannelConnectLink
import com.profiletailors.smp.publishing.domain.ChannelConnectLinkRepository
import com.profiletailors.smp.publishing.domain.OAuthAuthorizationUrlBuilder
import com.profiletailors.smp.publishing.domain.OAuthStateSigner
import com.profiletailors.smp.publishing.domain.ProviderAuthorizationRegistry
import com.profiletailors.smp.publishing.domain.SocialProvider
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class ChannelConnectLinkTest {

    private val principalContextProvider = mockk<PrincipalContextProvider>()
    private val workspaceAccess = mockk<PublishingWorkspaceAccess>()
    private val clock = Clock.fixed(Instant.parse("2026-07-06T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `single-use connect link works once and rejects reuse`() = runTest {
        coEvery { principalContextProvider.require() } returns PrincipalContext(
            principalId = PRINCIPAL_ID,
            principalType = PrincipalType.USER,
            subject = "owner@profiletailors.com",
        )
        coEvery { workspaceAccess.requireActiveWorkspace() } returns WORKSPACE_ID

        var stored: ChannelConnectLink? = null
        val repo = object : ChannelConnectLinkRepository {
            override suspend fun create(link: ChannelConnectLink): ChannelConnectLink {
                stored = link
                return link
            }

            override suspend fun findByTokenHash(tokenHash: String): ChannelConnectLink? =
                stored?.takeIf { it.tokenHash == tokenHash }

            override suspend fun consumeByTokenHash(tokenHash: String, consumedAt: Instant): ChannelConnectLink? {
                val current = stored?.takeIf { it.tokenHash == tokenHash && it.isActiveAt(consumedAt) } ?: return null
                stored = current.copy(consumedAt = consumedAt)
                return stored
            }
        }

        val created = CreateChannelConnectLinkHandler(
            principalContextProvider,
            workspaceAccess,
            repo,
            clock,
        ).handle(CreateChannelConnectLinkCommand(SocialProvider.LINKEDIN, 12L))

        val inspected = GetPublicConnectLinkHandler(repo, clock).handle(GetPublicConnectLinkQuery(created.token))
        assertEquals(SocialProvider.LINKEDIN, inspected.provider)

        val builder = mockk<OAuthAuthorizationUrlBuilder>()
        every { builder.isConfigured() } returns true
        every { builder.isAllowedRedirectUri(any()) } returns true
        every { builder.buildAuthorizationUrl("signed-state", REDIRECT_URI) } returns "https://provider.example/auth"
        val registry = mockk<ProviderAuthorizationRegistry>()
        every { registry.builder(SocialProvider.LINKEDIN) } returns builder
        val signer = mockk<OAuthStateSigner>()
        every { signer.sign(any()) } returns "signed-state"

        val initiated = InitiatePublicConnectLinkHandler(repo, registry, signer, clock).handle(
            InitiatePublicConnectLinkCommand(created.token, REDIRECT_URI),
        )
        assertEquals("https://provider.example/auth", initiated.authorizationUrl)

        var threwNotFound = false
        try {
            InitiatePublicConnectLinkHandler(repo, registry, signer, clock).handle(
                InitiatePublicConnectLinkCommand(created.token, REDIRECT_URI),
            )
        } catch (_: PublicationNotFoundException) {
            threwNotFound = true
        }
        assertEquals(true, threwNotFound)
    }

    private companion object {
        const val WORKSPACE_ID = "11111111-1111-1111-1111-111111111111"
        const val PRINCIPAL_ID = "22222222-2222-2222-2222-222222222222"
        const val REDIRECT_URI = "https://app.profiletailors.com/integrations/linkedin/callback"
    }
}
