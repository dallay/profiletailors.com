package com.profiletailors.smp.publishing.domain

import com.profiletailors.common.domain.AggregateRoot
import java.time.Instant

@AggregateRoot
data class ContentTemplate(
    val id: String,
    val workspaceId: String,
    val name: String,
    val bodyText: String,
    val callToAction: String?,
    val signature: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    init {
        if (name.isBlank()) throw ContentTemplateNameBlankException()
        if (bodyText.isBlank()) throw ContentTemplateBodyBlankException()
    }
}
