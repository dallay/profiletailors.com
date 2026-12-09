package com.profiletailors.smp.publishing.application

class ContentTemplateNotFoundException(val templateId: String) :
    RuntimeException("Content template not found: $templateId")

class ContentTemplateNameBlankException : RuntimeException("Content template name must not be blank.")

class ContentTemplateBodyBlankException : RuntimeException("Content template body must not be blank.")
