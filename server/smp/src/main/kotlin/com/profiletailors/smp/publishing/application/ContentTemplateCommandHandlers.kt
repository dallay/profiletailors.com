package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import com.profiletailors.smp.publishing.domain.ContentTemplate
import com.profiletailors.smp.publishing.domain.ContentTemplateLimits
import com.profiletailors.smp.publishing.domain.ContentTemplateRepository
import com.profiletailors.smp.tenancy.application.requireWorkspaceContext
import java.time.Clock
import java.util.UUID

@Service
internal class CreateContentTemplateHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val repository: ContentTemplateRepository,
    private val clock: Clock,
    private val membershipGate: WorkspaceMembershipGate,
) : CommandWithResultHandler<CreateContentTemplateCommand, ContentTemplateResult> {
    override suspend fun handle(command: CreateContentTemplateCommand): ContentTemplateResult {
        val name = validateTemplateField("name", command.name, ContentTemplateLimits.MAX_NAME_LENGTH).trim()
        val bodyText = validateTemplateField(
            "bodyText",
            command.bodyText,
            ContentTemplateLimits.MAX_BODY_TEXT_LENGTH,
        ).trim()
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        val now = clock.instant()
        val template = ContentTemplate(
            id = UUID.randomUUID().toString(),
            workspaceId = workspaceId,
            name = name,
            bodyText = bodyText,
            callToAction = normalizeOptionalTemplateField(
                command.callToAction,
                "callToAction",
                ContentTemplateLimits.MAX_CALL_TO_ACTION_LENGTH,
            ),
            signature = normalizeOptionalTemplateField(
                command.signature,
                "signature",
                ContentTemplateLimits.MAX_SIGNATURE_LENGTH,
            ),
            createdAt = now,
            updatedAt = now,
        )
        return repository.create(template).toResult()
    }
}

@Service
internal class UpdateContentTemplateHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val repository: ContentTemplateRepository,
    private val clock: Clock,
    private val membershipGate: WorkspaceMembershipGate,
) : CommandWithResultHandler<UpdateContentTemplateCommand, ContentTemplateResult> {
    override suspend fun handle(command: UpdateContentTemplateCommand): ContentTemplateResult {
        val name = validateTemplateField("name", command.name, ContentTemplateLimits.MAX_NAME_LENGTH).trim()
        val bodyText = validateTemplateField(
            "bodyText",
            command.bodyText,
            ContentTemplateLimits.MAX_BODY_TEXT_LENGTH,
        ).trim()
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        val existing = repository.findByWorkspaceAndId(workspaceId, command.templateId)
            ?: throw ContentTemplateNotFoundException(command.templateId)
        val updated = existing.copy(
            name = name,
            bodyText = bodyText,
            callToAction = normalizeOptionalTemplateField(
                command.callToAction,
                "callToAction",
                ContentTemplateLimits.MAX_CALL_TO_ACTION_LENGTH,
            ),
            signature = normalizeOptionalTemplateField(
                command.signature,
                "signature",
                ContentTemplateLimits.MAX_SIGNATURE_LENGTH,
            ),
            updatedAt = clock.instant(),
        )
        if (!repository.update(updated)) throw ContentTemplateNotFoundException(command.templateId)
        return updated.toResult()
    }
}

@Service
internal class DeleteContentTemplateHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val repository: ContentTemplateRepository,
    private val membershipGate: WorkspaceMembershipGate,
) : CommandWithResultHandler<DeleteContentTemplateCommand, Unit> {
    override suspend fun handle(command: DeleteContentTemplateCommand) {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        if (!repository.delete(workspaceId, command.templateId)) {
            throw ContentTemplateNotFoundException(command.templateId)
        }
    }
}

private fun normalizeOptionalTemplateField(value: String?, field: String, maxLength: Int): String? =
    value?.let { validateTemplateField(field, it, maxLength).trim().takeIf(String::isNotEmpty) }

private fun validateTemplateField(field: String, value: String, maxLength: Int): String {
    if (value.length > maxLength) throw ContentTemplateFieldTooLongException(field, maxLength)
    return value
}
