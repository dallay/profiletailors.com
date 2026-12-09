package com.profiletailors.smp.publishing.domain

interface ContentTemplateRepository {
    suspend fun listByWorkspace(workspaceId: String): List<ContentTemplate>

    suspend fun findByWorkspaceAndId(workspaceId: String, templateId: String): ContentTemplate?

    suspend fun create(template: ContentTemplate): ContentTemplate

    suspend fun update(template: ContentTemplate): Boolean

    suspend fun delete(workspaceId: String, templateId: String): Boolean
}
