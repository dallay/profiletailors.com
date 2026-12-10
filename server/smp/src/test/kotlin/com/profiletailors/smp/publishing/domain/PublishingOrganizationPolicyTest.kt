package com.profiletailors.smp.publishing.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class PublishingOrganizationPolicyTest {

    @Test
    fun `normalizeName trims valid names and rejects blank or oversized values`() {
        assertEquals("Personal Brand", PublishingOrganizationPolicy.normalizeName("  Personal Brand  "))
        assertThrows(PublicationValidationException::class.java) {
            PublishingOrganizationPolicy.normalizeName("   ")
        }
        assertThrows(PublicationValidationException::class.java) {
            PublishingOrganizationPolicy.normalizeName("a".repeat(121))
        }
    }

    @Test
    fun `normalizeChannelIds deduplicates and rejects empty lists`() {
        assertEquals(
            listOf("acc-1", "acc-2"),
            PublishingOrganizationPolicy.normalizeChannelIds(listOf(" acc-1 ", "acc-2", "acc-1", " ")),
        )
        assertThrows(PublicationValidationException::class.java) {
            PublishingOrganizationPolicy.normalizeChannelIds(listOf(" ", ""))
        }
    }

    @Test
    fun `normalizeTagColor defaults and validates 6-digit hex colors`() {
        assertEquals("#6366f1", PublishingOrganizationPolicy.normalizeTagColor(null))
        assertEquals("#10b981", PublishingOrganizationPolicy.normalizeTagColor("#10B981"))
        assertThrows(PublicationValidationException::class.java) {
            PublishingOrganizationPolicy.normalizeTagColor("red")
        }
    }

    @Test
    fun `normalizeSignatureBody trims valid content and rejects blank body`() {
        assertEquals(
            "— Team Profile Tailors",
            PublishingOrganizationPolicy.normalizeSignatureBody("  — Team Profile Tailors  "),
        )
        assertThrows(PublicationValidationException::class.java) {
            PublishingOrganizationPolicy.normalizeSignatureBody("   ")
        }
    }
}
