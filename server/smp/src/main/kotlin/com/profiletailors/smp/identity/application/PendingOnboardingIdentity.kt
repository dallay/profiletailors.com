package com.profiletailors.smp.identity.application

import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal

data class PendingOnboardingIdentity(
    val registrationId: String,
    val issuer: String,
    val subject: String,
    val email: String,
    val emailVerified: Boolean,
)

interface PendingOnboardingSessionPort {
    suspend fun read(
        sessionAttributes: MutableMap<String, Any>,
        expectedRegistrationId: String? = null,
    ): PendingOnboardingIdentity?

    suspend fun promote(
        rotateSession: suspend () -> MutableMap<String, Any>,
        expectedIdentity: PendingOnboardingIdentity,
        principal: AuthenticatedPrincipal,
    ): Boolean

    companion object {
        val NOOP: PendingOnboardingSessionPort = object : PendingOnboardingSessionPort {
            override suspend fun read(
                sessionAttributes: MutableMap<String, Any>,
                expectedRegistrationId: String?,
            ): PendingOnboardingIdentity? = null

            override suspend fun promote(
                rotateSession: suspend () -> MutableMap<String, Any>,
                expectedIdentity: PendingOnboardingIdentity,
                principal: AuthenticatedPrincipal,
            ): Boolean = false
        }
    }
}
