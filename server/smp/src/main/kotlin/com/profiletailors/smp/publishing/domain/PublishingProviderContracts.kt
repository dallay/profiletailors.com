package com.profiletailors.smp.publishing.domain

import kotlinx.coroutines.flow.Flow
import java.time.Instant

data class CompleteProviderConnectionCommand(
    val workspaceId: String,
    val actorPrincipalId: String,
    val authorizationCode: String,
    val redirectUri: String,
)

data class ProviderConnectionResult(
    val provider: SocialProvider,
    val providerConnectionRef: String,
    val credentialReference: String?,
    val account: ProviderAccountProfile,
)

data class ProviderAccountProfile(
    val providerAccountId: String,
    val displayName: String,
    val kind: SocialAccountKind,
    val profileUrn: String? = null,
    val avatarUrl: String? = null,
)

data class ProviderPublishCommand(
    val publicationId: String,
    val workspaceId: String,
    val socialAccount: SocialAccount,
    val publication: PublicationDraft,
    val assets: List<PublicationAsset>,
    val operationKey: String? = null,
    val replyToExternalPublicationId: String? = null,
)

data class ProviderPublishResult(
    val externalPublicationId: String,
    val publicUrl: String? = null,
    val providerMessage: String? = null,
    val providerOperationRef: String? = null,
)

data class ProviderMediaUrl(val url: String, val expiresAt: Instant)

fun interface ProviderMediaUrlResolver {
    suspend fun resolve(workspaceId: String, assets: List<PublicationAsset>, deadline: Instant): List<ProviderMediaUrl>
}

/**
 * Refresh-aware credential resolver port.
 * Returns a valid access token for the given social account.
 * Handles refresh-ahead, single-flight locking, and reconnect triggering.
 * Throws ReconnectRequiredException when refresh is impossible.
 */
fun interface RefreshAwareCredentialResolver {
    suspend fun resolve(account: SocialAccount): String
}

enum class ReconnectReason {
    REFRESH_TOKEN_EXPIRED,
    REFRESH_TOKEN_REVOKED,
    REFRESH_UNAVAILABLE,
    INVALID_GRANT,
    INSUFFICIENT_SCOPES,
}

class ReconnectRequiredException(message: String, val reason: ReconnectReason) : IllegalStateException(message)

data class ProviderCapabilityValidationInput(
    val provider: SocialProvider,
    val socialAccount: SocialAccount,
    val publication: PublicationDraft,
    val assets: List<PublicationAsset>,
)

fun interface SocialConnectionProvider {
    suspend fun completeConnection(command: CompleteProviderConnectionCommand): ProviderConnectionResult
}

fun interface LinkedInAvatarFetcher {
    suspend fun fetchAvatarUrl(accessToken: String): String?
}

fun interface SocialPublisher {
    suspend fun publish(command: ProviderPublishCommand): ProviderPublishResult
}

fun interface ProviderCapabilityValidator {
    fun validate(input: ProviderCapabilityValidationInput)
}

fun interface AssetUploader {
    suspend fun uploadAsset(
        asset: PublicationAsset,
        content: Flow<ByteArray>,
        context: AssetUploadContext,
    ): ProviderAssetRef
}

data class AssetUploadContext(
    val socialAccount: SocialAccount,
    val accessToken: String,
    val apiBaseUrl: String,
    val apiVersion: String,
)

class ProviderUploadException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

/**
 * Indicates that a provider request may have reached the provider but its outcome is unknown.
 *
 * Callers must reconcile the provider before retrying a publication rather than dispatching a
 * second create request blindly.
 */
class ProviderTransportUncertaintyException(cause: Throwable? = null, val providerOperationRef: String? = null) :
    RuntimeException("Provider transport outcome is uncertain.", cause)
