package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.bus.command.CommandWithResultHandler
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.identity.application.AuthFeature
import com.profiletailors.smp.identity.application.EmailVerificationPolicy
import com.profiletailors.smp.identity.application.NoOpPrincipalIdentityLookup
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.application.permissiveEmailVerificationPolicy
import com.profiletailors.smp.identity.application.requireEmailVerification
import com.profiletailors.smp.media.application.MediaAssetResolver
import com.profiletailors.smp.media.application.MediaServiceUnavailableException
import com.profiletailors.smp.publishing.domain.AssetSourceType
import com.profiletailors.smp.publishing.domain.FollowUpSpec
import com.profiletailors.smp.publishing.domain.NoOpPublicationEventPublisher
import com.profiletailors.smp.publishing.domain.ProviderCapabilityRegistry
import com.profiletailors.smp.publishing.domain.ProviderCapabilityValidationInput
import com.profiletailors.smp.publishing.domain.ProviderCapabilityValidator
import com.profiletailors.smp.publishing.domain.PublicationAsset
import com.profiletailors.smp.publishing.domain.PublicationAssetRepository
import com.profiletailors.smp.publishing.domain.PublicationAssetStatus
import com.profiletailors.smp.publishing.domain.PublicationDraft
import com.profiletailors.smp.publishing.domain.PublicationEvent
import com.profiletailors.smp.publishing.domain.PublicationEventPublisher
import com.profiletailors.smp.publishing.domain.PublicationEventType
import com.profiletailors.smp.publishing.domain.PublicationJob
import com.profiletailors.smp.publishing.domain.PublicationJobRepository
import com.profiletailors.smp.publishing.domain.PublicationLifecyclePolicy
import com.profiletailors.smp.publishing.domain.PublicationRepository
import com.profiletailors.smp.publishing.domain.PublicationSchedulingPolicy
import com.profiletailors.smp.publishing.domain.PublicationStatus
import com.profiletailors.smp.publishing.domain.PublicationThreadPolicy
import com.profiletailors.smp.publishing.domain.ScheduleMode
import com.profiletailors.smp.publishing.domain.SocialAccount
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Clock
import java.time.Instant
import java.util.UUID

/**
 * Creates a new publication draft, validates it through the lifecycle policy and provider
 * capability checks, resolves assets through the media context (or legacy lookup), and
 * enqueues a job for processing.
 */
@Suppress("LongParameterList")
@Service
internal class CreatePublicationHandler(
    private val principalContextProvider: PrincipalContextProvider,
    private val publishingWorkspaceAccess: PublishingWorkspaceAccess,
    private val socialAccountRepository: SocialAccountRepository,
    private val publicationRepository: PublicationRepository,
    private val publicationAssetRepository: PublicationAssetRepository,
    private val publicationJobRepository: PublicationJobRepository,
    private val transactionRunner: AtomicTransactionRunner,
    private val providerCapabilityValidator: ProviderCapabilityValidator,
    private val schedulingPolicy: PublicationSchedulingPolicy,
    private val mediaAssetResolver: MediaAssetResolver,
    private val mediaIntegrationSettings: PublishingMediaIntegrationSettings,
    private val clock: Clock,
    private val principalIdentityLookup: PrincipalIdentityLookup = NoOpPrincipalIdentityLookup(),
    private val emailVerificationPolicy: EmailVerificationPolicy =
        permissiveEmailVerificationPolicy,
    private val publicationEventPublisher: PublicationEventPublisher = NoOpPublicationEventPublisher,
    private val providerCapabilityRegistry: ProviderCapabilityRegistry? = null,
    private val channelNextSlotResolver: ChannelNextSlotResolver? = null,
) : CommandWithResultHandler<CreatePublicationCommand, PublicationResult> {
    /**
     * Validates and queues a publication in the current workspace, atomically saving its job.
     * Returns the persisted publication and attempts a created notification after the transaction.
     * Context, email verification, account lookup, media resolution, validation, and persistence
     * failures propagate. Media resolution times out after five seconds when enabled.
     * Publisher failures are swallowed except cancellation, which may propagate after commit.
     */
    override suspend fun handle(command: CreatePublicationCommand): PublicationResult {
        val principalCtx = principalContextProvider.require()
        requireEmailVerification(
            principalCtx,
            principalIdentityLookup,
            emailVerificationPolicy,
            AuthFeature.PUBLISH_CONTENT,
        )
        if (command.scheduleMode != ScheduleMode.NOW) {
            requireEmailVerification(
                principalCtx,
                principalIdentityLookup,
                emailVerificationPolicy,
                AuthFeature.SCHEDULE_POST,
            )
        }
        val workspaceId = publishingWorkspaceAccess.requireActiveWorkspace()
        val socialAccount = requireSocialAccount(workspaceId, command.socialAccountId)

        // Resolve assets through the media context when the integration is enabled,
        // otherwise fall back to the legacy repository lookup.
        // Short-circuit empty assetIds so zero-asset publications still succeed even when media is unavailable.
        val assets = resolveAssets(workspaceId, command.assetIds)

        val now = clock.instant()
        val draft = PublicationDraft(
            id = UUID.randomUUID().toString(),
            workspaceId = workspaceId,
            authorPrincipalId = principalCtx.principalId,
            provider = socialAccount.provider,
            socialAccountId = socialAccount.id,
            status = PublicationStatus.DRAFT,
            scheduleMode = command.scheduleMode,
            priority = command.priority,
            title = command.title,
            bodyText = command.bodyText,
            assetIds = command.assetIds,
            scheduledFor = command.scheduledFor,
            nextSlotAfter = command.nextSlotAfter,
        )
        PublicationLifecyclePolicy.validateForCreation(draft, now)
        PublicationThreadPolicy.validateFollowUps(
            socialAccount.provider,
            command.followUps.map { FollowUpSpec(it.bodyText, it.delayMinutes, it.assetIds) },
        )
        resolveCapabilityValidator(
            socialAccount.provider,
            providerCapabilityRegistry,
            providerCapabilityValidator,
        ).validate(
            ProviderCapabilityValidationInput(
                provider = socialAccount.provider,
                socialAccount = socialAccount,
                publication = draft,
                assets = assets,
            ),
        )
        val resolvedDueAt = resolveDueAt(workspaceId, draft, now)
        val queued = PublicationLifecyclePolicy.queue(draft, resolvedDueAt)
        val followUpDrafts = buildFollowUpDrafts(queued, command.followUps, resolvedDueAt, now)
        val persisted = persistPublicationChain(queued, followUpDrafts, now)
        emitCreated(workspaceId, persisted)
        return persisted.toResult()
    }

    private suspend fun persistPublicationChain(
        parent: PublicationDraft,
        followUps: List<PublicationDraft>,
        now: Instant,
    ): PublicationDraft = transactionRunner.runAtomically {
        val created = publicationRepository.createDraft(parent)
        publicationJobRepository.enqueue(newJobFor(created, now))
        for (child in followUps) {
            val createdChild = publicationRepository.createDraft(child)
            publicationJobRepository.enqueue(newJobFor(createdChild, now))
        }
        created
    }

    /**
     * Emits created metadata for the persisted publication using the current clock time.
     * Publisher failures are ignored except cancellation; blank workspace or publication IDs throw.
     */
    private fun buildFollowUpDrafts(
        parent: PublicationDraft,
        followUps: List<ThreadFollowUpItem>,
        parentDueAt: Instant,
        now: Instant,
    ): List<PublicationDraft> {
        var previousDueAt = parentDueAt
        return followUps.mapIndexed { index, item ->
            val childDueAt = PublicationThreadPolicy.computeChildScheduledAt(previousDueAt, item.delayMinutes)
            previousDueAt = childDueAt
            PublicationDraft(
                id = UUID.randomUUID().toString(),
                workspaceId = parent.workspaceId,
                authorPrincipalId = parent.authorPrincipalId,
                provider = parent.provider,
                socialAccountId = parent.socialAccountId,
                status = PublicationStatus.SCHEDULED,
                scheduleMode = ScheduleMode.SCHEDULED_AT,
                priority = parent.priority,
                title = parent.title,
                bodyText = item.bodyText,
                assetIds = item.assetIds,
                scheduledFor = childDueAt,
                groupId = parent.groupId,
                parentPublicationId = parent.id,
                delayMinutes = item.delayMinutes,
                threadPosition = index + 1,
                createdAt = now,
                updatedAt = now,
            )
        }
    }

    private suspend fun resolveDueAt(workspaceId: String, draft: PublicationDraft, now: Instant): Instant {
        if (draft.scheduleMode == ScheduleMode.NEXT_SLOT && channelNextSlotResolver != null) {
            val after = draft.nextSlotAfter?.takeIf { it.isAfter(now) } ?: now
            val resolved = channelNextSlotResolver.resolve(workspaceId, draft.socialAccountId, after)
            if (resolved.nextSlotAt != null) {
                return resolved.nextSlotAt
            }
        }
        return schedulingPolicy.resolveDueAt(draft, now)
    }

    private fun emitCreated(workspaceId: String, persisted: PublicationDraft) {
        publicationEventPublisher.publishBestEffort(
            PublicationEvent(
                type = PublicationEventType.CREATED,
                workspaceId = workspaceId,
                publicationId = persisted.id,
                socialAccountId = persisted.socialAccountId,
                occurredAt = clock.instant(),
            ),
        )
    }

    /**
     * Resolves assets through the media context or falls back to legacy lookup.
     *
     * When `mediaIntegrationSettings.enabled` is true and `assetIds` is non-empty:
     *   - Calls `mediaAssetResolver.resolveReadyAssets(workspaceId, assetIds)` with a 5-second timeout
     *   - Throws `MediaServiceUnavailableException` on timeout or infrastructure failure
     *   - Throws `AssetNotReadyException` for missing, cross-workspace, or non-READY assets
     *
     * When `mediaIntegrationSettings.enabled` is false or `assetIds` is empty:
     *   - Falls back to the legacy `publicationAssetRepository` lookup (no media context call)
     *
     * The 5-second timeout ensures that media context unavailability fails fast and returns
     * HTTP 503 rather than allowing publication creation to silently skip validation.
     */
    private suspend fun resolveAssets(workspaceId: String, assetIds: List<String>): List<PublicationAsset> {
        val shouldUseLegacyLookup = assetIds.isEmpty() || !mediaIntegrationSettings.enabled
        if (shouldUseLegacyLookup) {
            return legacyAssetLookup(workspaceId, assetIds)
        }

        return resolveReadyAssetsFromMedia(workspaceId, assetIds)
    }

    private suspend fun resolveReadyAssetsFromMedia(
        workspaceId: String,
        assetIds: List<String>,
    ): List<PublicationAsset> {
        val resolvedAssets = withTimeoutOrNull(TIMEOUT_MILLIS) {
            mediaAssetResolver.resolveReadyAssets(workspaceId, assetIds)
        } ?: throw MediaServiceUnavailableException(
            "Media asset resolution timed out after " +
                "${TIMEOUT_MILLIS / MILLIS_PER_SECOND} seconds",
        )

        return resolvedAssets.map { resolvedAsset ->
            PublicationAsset(
                id = resolvedAsset.assetId,
                workspaceId = resolvedAsset.workspaceId,
                sourceType = AssetSourceType.UPLOADED,
                mediaType = resolvedAsset.mediaType,
                storageKey = resolvedAsset.storageKey,
                status = PublicationAssetStatus.READY,
                createdByPrincipalId = MEDIA_CONTEXT_PRINCIPAL_ID,
            )
        }
    }

    private suspend fun legacyAssetLookup(workspaceId: String, assetIds: List<String>): List<PublicationAsset> =
        if (assetIds.isEmpty()) {
            emptyList()
        } else {
            publicationAssetRepository.findByWorkspaceAndIds(workspaceId, assetIds)
        }

    private suspend fun requireSocialAccount(workspaceId: String, socialAccountId: String): SocialAccount =
        socialAccountRepository.findByWorkspaceAndId(workspaceId, socialAccountId)
            ?: throw SocialAccountNotFoundException(socialAccountId)

    private fun newJobFor(publication: PublicationDraft, now: Instant): PublicationJob = replacementJobFor(
        publication,
        schedulingPolicy,
        now,
    )

    private companion object {
        /** 5-second timeout for media asset resolution, matching the design spec. */
        const val TIMEOUT_MILLIS = 5_000L
        const val MILLIS_PER_SECOND = 1_000L
    }
}
