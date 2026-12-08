package com.profiletailors.smp.tenancy.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.common.domain.workspace.WorkspaceMembershipStatus
import com.profiletailors.smp.tenancy.domain.CreatedWorkspace
import com.profiletailors.smp.tenancy.domain.WorkspaceCreator
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import kotlin.test.assertFailsWith

class CreateWorkspaceHandlerTest {
    private val principalContext = PrincipalContext(
        principalId = "e6ff7f1f-08ce-47e7-b6bd-6af25a207d05",
        principalType = PrincipalType.USER,
        subject = "user-1",
        provider = "keycloak",
        displayIdentity = "Yuniel",
    )

    private val directTxRunner = object : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }

    private fun providerFor(context: PrincipalContext) = object : PrincipalContextProvider {
        override suspend fun current(): PrincipalContext = context

        override suspend fun require(): PrincipalContext = context
    }

    @Test
    fun `creates workspace with trimmed name and returns owner summary`() = runTest {
        val captured = mutableListOf<Triple<String, PrincipalType, String>>()
        val handler = CreateWorkspaceHandler(
            principalContextProvider = providerFor(principalContext),
            workspaceCreator = WorkspaceCreator { principalId, principalType, name ->
                captured.add(Triple(principalId, principalType, name))
                CreatedWorkspace(
                    workspaceId = "ws-created-1",
                    name = name,
                    membershipStatus = WorkspaceMembershipStatus.ACTIVE,
                )
            },
            transactionRunner = directTxRunner,
        )

        val result = handler.handle(CreateWorkspaceCommand("  Product Marketing  "))

        assertEquals(listOf(Triple(principalContext.principalId, PrincipalType.USER, "Product Marketing")), captured)
        assertEquals("ws-created-1", result.workspaceId)
        assertEquals("Product Marketing", result.name)
        assertEquals("OWNER", result.role)
        assertNull(result.icon)
    }

    @Test
    fun `rejects non-user principals before starting a transaction`() = runTest {
        val serviceAccountContext = principalContext.copy(principalType = PrincipalType.SERVICE_ACCOUNT)
        var transactionStarted = false
        val handler = CreateWorkspaceHandler(
            principalContextProvider = providerFor(serviceAccountContext),
            workspaceCreator = WorkspaceCreator { _, _, _ -> error("Should not be called") },
            transactionRunner = object : AtomicTransactionRunner {
                override suspend fun <T : Any> runAtomically(block: suspend () -> T): T {
                    transactionStarted = true
                    return block()
                }
            },
        )

        assertFailsWith<WorkspaceOwnerAccessDeniedException> {
            handler.handle(CreateWorkspaceCommand("Service Workspace"))
        }
        assertEquals(false, transactionStarted)
    }

    @Test
    fun `rejects blank or oversized workspace names`() = runTest {
        val handler = CreateWorkspaceHandler(
            principalContextProvider = providerFor(principalContext),
            workspaceCreator = WorkspaceCreator { _, _, _ -> error("Should not be called") },
            transactionRunner = directTxRunner,
        )

        assertFailsWith<IllegalArgumentException> {
            handler.handle(CreateWorkspaceCommand("   "))
        }
        assertFailsWith<IllegalArgumentException> {
            handler.handle(CreateWorkspaceCommand("a".repeat(256)))
        }
    }
}
