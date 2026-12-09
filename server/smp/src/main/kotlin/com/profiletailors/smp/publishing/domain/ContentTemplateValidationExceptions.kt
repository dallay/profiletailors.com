package com.profiletailors.smp.publishing.domain

class ContentTemplateNameBlankException : IllegalArgumentException("Content template name must not be blank.")

class ContentTemplateBodyBlankException : IllegalArgumentException("Content template body must not be blank.")
