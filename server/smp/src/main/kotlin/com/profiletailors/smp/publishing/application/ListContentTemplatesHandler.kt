package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.query.QueryHandler
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import com.profiletailors.smp.publishing.domain.ContentTemplateRepository
import com.profiletailors.smp.tenancy.application.requireWorkspaceContext

@Service
internal class ListContentTemplatesHandler(
    private val resourceContextProvider: ResourceContextProvider,
    private val repository: ContentTemplateRepository,
    private val membershipGate: WorkspaceMembershipGate,
) : QueryHandler<ListContentTemplatesQuery, ContentTemplatesResult> {
    override suspend fun handle(query: ListContentTemplatesQuery): ContentTemplatesResult {
        val workspaceId = requireNotNull(resourceContextProvider.requireWorkspaceContext().workspaceId)
        membershipGate.requireActiveMember(workspaceId)
        return ContentTemplatesResult(repository.listByWorkspace(workspaceId).map { it.toResult() })
    }
}
