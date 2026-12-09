package com.profiletailors.smp.publishing.infrastructure.http

import com.profiletailors.smp.publishing.application.ContentTemplateFieldTooLongException
import com.profiletailors.smp.publishing.application.ContentTemplateNotFoundException
import com.profiletailors.smp.publishing.domain.ContentTemplateBodyBlankException
import com.profiletailors.smp.publishing.domain.ContentTemplateNameBlankException
import com.profiletailors.smp.publishing.domain.ContentTemplateQuotaExceededException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ContentTemplatesProblemDetailsHandler {
    @ExceptionHandler(ContentTemplateNotFoundException::class)
    fun handleNotFound(exception: ContentTemplateNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Content template not found.").apply {
            title = "Content template not found"
            setProperty("templateId", exception.templateId)
        }

    @ExceptionHandler(ContentTemplateNameBlankException::class)
    fun handleBlankName(): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Content template name must not be blank.").apply {
            title = "Invalid content template"
        }

    @ExceptionHandler(ContentTemplateBodyBlankException::class)
    fun handleBlankBody(): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Content template body must not be blank.").apply {
            title = "Invalid content template"
        }

    @ExceptionHandler(ContentTemplateFieldTooLongException::class)
    fun handleFieldTooLong(exception: ContentTemplateFieldTooLongException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.message).apply {
            title = "Invalid content template"
            setProperty("field", exception.field)
            setProperty("maxLength", exception.maxLength)
        }

    @ExceptionHandler(ContentTemplateQuotaExceededException::class)
    fun handleQuotaExceeded(exception: ContentTemplateQuotaExceededException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            "A workspace can save at most ${exception.limit} content templates.",
        ).apply {
            title = "Content template limit reached"
            setProperty("limit", exception.limit)
        }
}
