package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.common.domain.bus.Mediator
import com.profiletailors.smp.publishing.application.ContentTemplateResult
import com.profiletailors.smp.publishing.application.ContentTemplatesResult
import com.profiletailors.smp.publishing.application.CreateContentTemplateCommand
import com.profiletailors.smp.publishing.application.DeleteContentTemplateCommand
import com.profiletailors.smp.publishing.application.ListContentTemplatesQuery
import com.profiletailors.smp.publishing.application.UpdateContentTemplateCommand
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/publishing/content-templates")
@Tag(name = "Publishing content templates", description = "Reusable workspace content templates")
class ContentTemplatesController(private val mediator: Mediator) {
    @Operation(summary = "List content templates for the active workspace")
    @GetMapping(version = "1")
    suspend fun list(): ContentTemplatesResult = mediator.send(ListContentTemplatesQuery)

    @Operation(summary = "Create a content template")
    @PostMapping(consumes = ["application/json"], version = "1")
    suspend fun create(@Valid @RequestBody request: ContentTemplateRequest): ResponseEntity<ContentTemplateResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(
            mediator.send(
                CreateContentTemplateCommand(
                    name = request.name,
                    bodyText = request.bodyText,
                    callToAction = request.callToAction,
                    signature = request.signature,
                ),
            ),
        )

    @Operation(summary = "Update a content template")
    @PatchMapping("/{templateId}", consumes = ["application/json"], version = "1")
    suspend fun update(
        @PathVariable templateId: String,
        @Valid @RequestBody request: ContentTemplateRequest,
    ): ContentTemplateResult = mediator.send(
        UpdateContentTemplateCommand(
            templateId = templateId,
            name = request.name,
            bodyText = request.bodyText,
            callToAction = request.callToAction,
            signature = request.signature,
        ),
    )

    @Operation(summary = "Delete a content template")
    @DeleteMapping("/{templateId}", version = "1")
    suspend fun delete(@PathVariable templateId: String): ResponseEntity<Unit> {
        mediator.send(DeleteContentTemplateCommand(templateId))
        return ResponseEntity.noContent().build()
    }
}

data class ContentTemplateRequest(
    @field:NotBlank
    @field:Size(max = 255)
    val name: String,
    @field:NotBlank
    val bodyText: String,
    val callToAction: String? = null,
    val signature: String? = null,
)
