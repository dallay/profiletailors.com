package com.profiletailors.smp.publishing.application

import com.profiletailors.smp.publishing.domain.ContentTemplate

internal fun ContentTemplate.toResult() = ContentTemplateResult(
    id = id,
    workspaceId = workspaceId,
    name = name,
    bodyText = bodyText,
    callToAction = callToAction,
    signature = signature,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
