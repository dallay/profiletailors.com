package com.profiletailors.smp.publishing.domain

import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant

class ContentTemplateTest {
    @Test
    fun `rejects blank required fields when constructing or copying a template`() {
        assertThrows(IllegalArgumentException::class.java) { template(name = "  ") }
        assertThrows(IllegalArgumentException::class.java) { template(bodyText = "\n ") }
        assertThrows(IllegalArgumentException::class.java) { template().copy(name = "\t") }
        assertThrows(IllegalArgumentException::class.java) { template().copy(bodyText = "  ") }
    }

    private fun template(name: String = "Weekly post", bodyText: String = "Main content") = ContentTemplate(
        id = "template-1",
        workspaceId = "workspace-1",
        name = name,
        bodyText = bodyText,
        callToAction = null,
        signature = null,
        createdAt = Instant.parse("2026-08-01T00:00:00Z"),
        updatedAt = Instant.parse("2026-08-01T00:00:00Z"),
    )
}
