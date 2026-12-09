package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.smp.publishing.domain.DeveloperPlatformPolicy
import com.profiletailors.smp.publishing.domain.PublicationReviewPolicy
import com.profiletailors.smp.publishing.domain.PublicationValidationException
import com.profiletailors.smp.publishing.domain.PublishingOrganizationPolicy
import com.profiletailors.smp.publishing.domain.PublishingWebhook
import com.profiletailors.smp.publishing.domain.PublishingWebhookRepository
import com.profiletailors.smp.publishing.domain.WorkspaceApiKey
import com.profiletailors.smp.publishing.domain.WorkspaceApiKeyRepository
import java.time.Clock
import java.util.UUID

@Service
internal class ListWorkspaceApiKeysHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val apiKeyRepository: WorkspaceApiKeyRepository,
) : QueryHandler<ListWorkspaceApiKeysQuery, WorkspaceApiKeysResult> {
    override suspend fun handle(query: ListWorkspaceApiKeysQuery): WorkspaceApiKeysResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val keys = apiKeyRepository.listByWorkspace(workspaceId).map { key ->
            WorkspaceApiKeySummary(
                id = key.id,
                name = key.name,
                keyPrefix = key.keyPrefix,
                revokedAt = key.revokedAt,
                createdAt = key.createdAt,
            )
        }
        return WorkspaceApiKeysResult(keys)
    }
}

@Service
internal class CreateWorkspaceApiKeyHandler(
    private val principalContextProvider: PrincipalContextProvider,
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val apiKeyRepository: WorkspaceApiKeyRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateWorkspaceApiKeyCommand, CreatedWorkspaceApiKeyResult> {
    override suspend fun handle(command: CreateWorkspaceApiKeyCommand): CreatedWorkspaceApiKeyResult {
        val principal = principalContextProvider.require()
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val (prefix, rawKey) = DeveloperPlatformPolicy.generateApiKey()
        val now = clock.instant()
        val created = apiKeyRepository.create(
            WorkspaceApiKey(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                principalId = principal.principalId,
                name = name,
                keyPrefix = prefix,
                keyHash = PublicationReviewPolicy.hashToken(rawKey),
                revokedAt = null,
                createdAt = now,
            ),
        )
        return CreatedWorkspaceApiKeyResult(
            id = created.id,
            name = created.name,
            keyPrefix = created.keyPrefix,
            rawKey = rawKey,
            createdAt = created.createdAt,
        )
    }
}

@Service
internal class RevokeWorkspaceApiKeyHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val apiKeyRepository: WorkspaceApiKeyRepository,
    private val clock: Clock,
) : CommandWithResultHandler<RevokeWorkspaceApiKeyCommand, Unit> {
    override suspend fun handle(command: RevokeWorkspaceApiKeyCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val revoked = apiKeyRepository.revoke(workspaceId, command.id, clock.instant())
        if (!revoked) {
            throw PublicationValidationException("API key '${command.id}' not found or already revoked.")
        }
    }
}

@Service
internal class ListWebhooksHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val webhookRepository: PublishingWebhookRepository,
) : QueryHandler<ListWebhooksQuery, WebhooksResult> {
    override suspend fun handle(query: ListWebhooksQuery): WebhooksResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val webhooks = webhookRepository.listByWorkspace(workspaceId).map { hook ->
            WebhookSummary(
                id = hook.id,
                name = hook.name,
                targetUrl = hook.targetUrl,
                events = hook.events,
                active = hook.active,
                createdAt = hook.createdAt,
            )
        }
        return WebhooksResult(webhooks)
    }
}

@Service
internal class CreateWebhookHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val webhookRepository: PublishingWebhookRepository,
    private val clock: Clock,
) : CommandWithResultHandler<CreateWebhookCommand, CreatedWebhookResult> {
    override suspend fun handle(command: CreateWebhookCommand): CreatedWebhookResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val name = PublishingOrganizationPolicy.normalizeName(command.name)
        val url = DeveloperPlatformPolicy.validateWebhookUrl(command.targetUrl)
        val events = DeveloperPlatformPolicy.validateEvents(command.events)
        val secret = DeveloperPlatformPolicy.generateWebhookSecret()
        val now = clock.instant()
        val created = webhookRepository.create(
            PublishingWebhook(
                id = UUID.randomUUID().toString(),
                workspaceId = workspaceId,
                name = name,
                targetUrl = url,
                signingSecret = secret,
                events = events,
                active = true,
                createdAt = now,
                updatedAt = now,
            ),
        )
        return CreatedWebhookResult(
            id = created.id,
            name = created.name,
            targetUrl = created.targetUrl,
            signingSecret = secret,
            events = created.events,
            active = created.active,
            createdAt = created.createdAt,
        )
    }
}

@Service
internal class DeleteWebhookHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val webhookRepository: PublishingWebhookRepository,
) : CommandWithResultHandler<DeleteWebhookCommand, Unit> {
    override suspend fun handle(command: DeleteWebhookCommand) {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        if (!webhookRepository.delete(workspaceId, command.id)) {
            throw PublicationValidationException("Webhook '${command.id}' not found.")
        }
    }
}

@Service
internal class TestWebhookHandler(
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val webhookRepository: PublishingWebhookRepository,
    private val clock: Clock,
) : CommandWithResultHandler<TestWebhookCommand, WebhookTestResult> {
    override suspend fun handle(command: TestWebhookCommand): WebhookTestResult {
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val webhook = webhookRepository.findByWorkspaceAndId(workspaceId, command.id)
            ?: throw PublicationValidationException("Webhook '${command.id}' not found.")
        val timestamp = clock.instant().epochSecond
        val payload = """{"event":"webhook.test","webhookId":"${webhook.id}","timestamp":$timestamp}"""
        val signature = DeveloperPlatformPolicy.signWebhookPayload(webhook.signingSecret, timestamp, payload)
        return WebhookTestResult(
            webhookId = webhook.id,
            signatureHeader = signature,
            timestampEpochSeconds = timestamp,
            payload = payload,
        )
    }
}
