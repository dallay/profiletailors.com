package com.profiletailors.smp.tenancy.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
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
        principalType = PrincipalType.SERVICE_ACCOUNT,
        subject = "user-1",
        provider = "keycloak",
        displayIdentity = "Yuniel",
    )

    private val principalContextProvider = object : PrincipalContextProvider {
        override suspend fun current(): PrincipalContext = principalContext

        override suspend fun require(): PrincipalContext = principalContext
    }

    private val directTxRunner = object : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }

    @Test
    fun `creates workspace with trimmed name and returns owner summary`() = runTest {
        val captured = mutableListOf<Triple<String, PrincipalType, String>>()
        val handler = CreateWorkspaceHandler(
            principalContextProvider = principalContextProvider,
            workspaceCreator = WorkspaceCreator { principalId, principalType, name ->
                captured.add(Triple(principalId, principalType, name))
                CreatedWorkspace(
                    workspaceId = "ws-created-1",
                    name = name,
                )
            },
            transactionRunner = directTxRunner,
        )

        val result = handler.handle(CreateWorkspaceCommand("  Product Marketing  "))

        assertEquals(
            listOf(Triple(principalContext.principalId, PrincipalType.SERVICE_ACCOUNT, "Product Marketing")),
            captured,
        )
        assertEquals("ws-created-1", result.workspaceId)
        assertEquals("Product Marketing", result.name)
        assertEquals("OWNER", result.role)
        assertNull(result.icon)
    }

    @Test
    fun `rejects blank or oversized workspace names`() = runTest {
        val handler = CreateWorkspaceHandler(
            principalContextProvider = principalContextProvider,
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
