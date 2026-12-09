package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.bus.command.CommandWithResult
import com.profiletailors.common.domain.bus.query.Query
import java.time.Instant

data object ListContentTemplatesQuery : Query<ContentTemplatesResult>

data class CreateContentTemplateCommand(
    val name: String,
    val bodyText: String,
    val callToAction: String?,
    val signature: String?,
) : CommandWithResult<ContentTemplateResult>

data class UpdateContentTemplateCommand(
    val templateId: String,
    val name: String,
    val bodyText: String,
    val callToAction: String?,
    val signature: String?,
) : CommandWithResult<ContentTemplateResult>

data class DeleteContentTemplateCommand(val templateId: String) : CommandWithResult<Unit>

data class ContentTemplateResult(
    val id: String,
    val workspaceId: String,
    val name: String,
    val bodyText: String,
    val callToAction: String?,
    val signature: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class ContentTemplatesResult(val templates: List<ContentTemplateResult>)
