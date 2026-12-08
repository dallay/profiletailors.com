package com.profiletailors.smp.tenancy.application

import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EnsureDefaultWorkspaceServiceTest {
    private val directTxRunner = object : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }

    private class StubWorkspaceReadRepository(private val workspaces: List<WorkspaceSummary>) :
        WorkspaceReadRepository {
        override suspend fun findWorkspacesByPrincipal(principalId: String): List<WorkspaceSummary> = workspaces

        override suspend fun findMembershipsByPrincipal(principalId: String): List<WorkspaceMembershipSummary> =
            emptyList()
    }

    @Test
    fun `provisions default workspace when principal has no active workspaces`() = runTest {
        val provisioned = mutableListOf<Pair<String, String>>()
        val service = EnsureDefaultWorkspaceService(
            workspaceReadRepository = StubWorkspaceReadRepository(emptyList()),
            workspaceProvisioningService = WorkspaceProvisioningService { principalId, displayName ->
                provisioned.add(principalId to displayName)
                WorkspaceProvisioningService.ProvisionedWorkspace(
                    workspaceId = "ws-1",
                    name = "$displayName's Workspace",
                    membershipStatus = WorkspaceMembershipStatus.ACTIVE,
                )
            },
            transactionRunner = directTxRunner,
        )

        service.ensureForPrincipal("principal-1", "Yuniel")

        assertEquals(listOf("principal-1" to "Yuniel"), provisioned)
    }

    @Test
    fun `skips provisioning when principal already has an active workspace`() = runTest {
        var provisionCalls = 0
        val service = EnsureDefaultWorkspaceService(
            workspaceReadRepository = StubWorkspaceReadRepository(
                listOf(WorkspaceSummary(workspaceId = "ws-1", name = "Existing", role = "OWNER")),
            ),
            workspaceProvisioningService = WorkspaceProvisioningService { _, _ ->
                provisionCalls++
                error("Should not provision when workspace already exists")
            },
            transactionRunner = directTxRunner,
        )

        service.ensureForPrincipal("principal-1", "Yuniel")

        assertEquals(0, provisionCalls)
    }
}
