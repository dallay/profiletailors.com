package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import com.profiletailors.smp.publishing.domain.WebhookEventType
import java.time.Instant

data class WorkspaceApiKeySummary(
    val id: String,
    val name: String,
    val keyPrefix: String,
    val revokedAt: Instant?,
    val createdAt: Instant,
)

data class WorkspaceApiKeysResult(val apiKeys: List<WorkspaceApiKeySummary>)

data class CreatedWorkspaceApiKeyResult(
    val id: String,
    val name: String,
    val keyPrefix: String,
    val rawKey: String,
    val createdAt: Instant,
)

data class WebhookSummary(
    val id: String,
    val name: String,
    val targetUrl: String,
    val events: Set<WebhookEventType>,
    val active: Boolean,
    val createdAt: Instant,
)

data class WebhooksResult(val webhooks: List<WebhookSummary>)

data class CreatedWebhookResult(
    val id: String,
    val name: String,
    val targetUrl: String,
    val signingSecret: String,
    val events: Set<WebhookEventType>,
    val active: Boolean,
    val createdAt: Instant,
)

data class WebhookTestResult(
    val webhookId: String,
    val signatureHeader: String,
    val timestampEpochSeconds: Long,
    val payload: String,
)

data object ListWorkspaceApiKeysQuery : Query<WorkspaceApiKeysResult>

data class CreateWorkspaceApiKeyCommand(val name: String) : CommandWithResult<CreatedWorkspaceApiKeyResult>

data class RevokeWorkspaceApiKeyCommand(val id: String) : CommandWithResult<Unit>

data object ListWebhooksQuery : Query<WebhooksResult>

data class CreateWebhookCommand(val name: String, val targetUrl: String, val events: Set<WebhookEventType>) :
    CommandWithResult<CreatedWebhookResult>

data class DeleteWebhookCommand(val id: String) : CommandWithResult<Unit>

data class TestWebhookCommand(val id: String) : CommandWithResult<WebhookTestResult>
