package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.AssignPublicationTagsCommand
import com.profiletailors.smp.publishing.application.AssignedPublicationTagsResult
import com.profiletailors.smp.publishing.application.ChannelSetResult
import com.profiletailors.smp.publishing.application.ChannelSetsResult
import com.profiletailors.smp.publishing.application.CreateChannelSetCommand
import com.profiletailors.smp.publishing.application.CreatePublicationTagCommand
import com.profiletailors.smp.publishing.application.CreateSignatureCommand
import com.profiletailors.smp.publishing.application.ListChannelSetsQuery
import com.profiletailors.smp.publishing.application.PublicationTagResult
import com.profiletailors.smp.publishing.application.SignatureResult
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import java.time.Instant

class PublishingOrganizationControllerTest {

    @Test
    fun `channel set, signature, and tag endpoints return expected HTTP responses`() = runTest {
        val mediator = mockk<Mediator>()
        val now = Instant.parse("2026-07-06T08:00:00Z")
        val setResult = ChannelSetResult("s1", "w1", "Core", listOf("a1"), now, now)
        val sigResult = SignatureResult("sig1", "w1", "CTA", "Follow us", true, now, now)
        val tagResult = PublicationTagResult("t1", "w1", "Launch", "#6366f1", now)

        coEvery { mediator.send<ListChannelSetsQuery, ChannelSetsResult>(any()) } returns
            ChannelSetsResult(listOf(setResult))
        coEvery { mediator.send<CreateChannelSetCommand, ChannelSetResult>(any()) } returns setResult
        coEvery { mediator.send<CreateSignatureCommand, SignatureResult>(any()) } returns sigResult
        coEvery { mediator.send<CreatePublicationTagCommand, PublicationTagResult>(any()) } returns tagResult
        coEvery { mediator.send<AssignPublicationTagsCommand, AssignedPublicationTagsResult>(any()) } returns
            AssignedPublicationTagsResult("p1", listOf("t1"))

        val controller = PublishingOrganizationController(mediator)
        val tagsController = PublicationTagsController(mediator)

        assertEquals(listOf(setResult), controller.listChannelSets().channelSets)
        assertEquals(
            HttpStatus.CREATED,
            controller.createChannelSet(ChannelSetRequest("Core", listOf("a1"))).statusCode,
        )
        assertEquals(
            HttpStatus.CREATED,
            controller.createSignature(SignatureRequest("CTA", "Follow us", true)).statusCode,
        )
        assertEquals(
            HttpStatus.CREATED,
            tagsController.createTag(PublicationTagRequest("Launch", "#6366f1")).statusCode,
        )
        assertEquals(
            listOf("t1"),
            tagsController.assignPublicationTags("p1", AssignPublicationTagsRequest(listOf("t1"))).tagIds,
        )
    }
}
