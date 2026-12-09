package com.profiletailors.smp.publishing.application

class ContentTemplateNotFoundException(val templateId: String) :
    RuntimeException("Content template not found: $templateId")

class ContentTemplateFieldTooLongException(val field: String, val maxLength: Int) :
    RuntimeException("Content template $field must not exceed $maxLength characters.")
