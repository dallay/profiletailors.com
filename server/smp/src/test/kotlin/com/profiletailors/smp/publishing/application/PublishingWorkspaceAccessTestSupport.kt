package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import io.mockk.mockk

internal fun allowingPublishingWorkspaceAccess(
    resourceContextProvider: ResourceContextProvider,
): PublishingWorkspaceAccess = PublishingWorkspaceAccess(
    resourceContextProvider,
    mockk<WorkspaceMembershipGate>(relaxed = true),
)
