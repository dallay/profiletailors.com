@file:Suppress("MaxLineLength", "ktlint:standard:max-line-length")

package com.profiletailors.smp.publishing.application

import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.common.domain.context.PrincipalContextProvider
import com.profiletailors.common.domain.context.PrincipalType
import com.profiletailors.common.domain.context.ResourceContext
import com.profiletailors.common.domain.context.ResourceContextProvider
import com.profiletailors.common.domain.context.ResourceContextType
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.authorization.application.WorkspaceMembershipGate
import com.profiletailors.smp.authorization.domain.AuthorizationDeniedException
import com.profiletailors.smp.media.application.MediaServiceUnavailableException
import com.profiletailors.smp.publishing.domain.BulkImportJob
import com.profiletailors.smp.publishing.domain.BulkImportJobRepository
import com.profiletailors.smp.publishing.domain.BulkJobStatus
import com.profiletailors.smp.publishing.domain.BulkValidationPipeline
import com.profiletailors.smp.publishing.domain.ProviderCapabilityValidator
import com.profiletailors.smp.publishing.domain.SocialAccount
import com.profiletailors.smp.publishing.domain.SocialAccountKind
import com.profiletailors.smp.publishing.domain.SocialAccountRepository
import com.profiletailors.smp.publishing.domain.SocialConnectionStatus
import com.profiletailors.smp.publishing.domain.SocialProvider
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.spyk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class BulkPublishingHandlersTest {
    private val validationPipeline =
        BulkValidationPipeline(
            ProviderCapabilityValidator {
            },
            Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneId.of("UTC")),
        )
    private val principalContextProvider = mockk<PrincipalContextProvider>(relaxed = true)
    private val resourceContextProvider = mockk<ResourceContextProvider>(relaxed = true)
    private val workspaceMembershipGate = mockk<WorkspaceMembershipGate>(relaxed = true)
    private val publishingWorkspaceAccess = PublishingWorkspaceAccess(resourceContextProvider, workspaceMembershipGate)
    private val bulkImportJobRepository = mockk<BulkImportJobRepository>(relaxed = true)
    private val publicationCreationService = mockk<PublicationCreationService>(relaxed = true)
    private val socialAccountRepository = mockk<SocialAccountRepository>(relaxed = true)
    private val transactionRunner = object : AtomicTransactionRunner {
        override suspend fun <T : Any> runAtomically(block: suspend () -> T): T = block()
    }
    private val clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneId.of("UTC"))

    private val scheduleHandler = ScheduleBulkHandler(
        principalContextProvider,
        publishingWorkspaceAccess,
        validationPipeline,
        bulkImportJobRepository,
        publicationCreationService,
        transactionRunner,
        clock,
        socialAccountRepository,
    )

    @Test
    fun `validate handler returns per-row errors no persistence`() = runTest {
        val handler = ValidateBulkHandler(validationPipeline, workspaceMembershipGate)
        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nHello,2026-02-01T12:00:00Z,UTC,,tag\n,not-a-date,UTC,,tag"
        val result = handler.handle(ValidateBulkCommand(workspaceId = "ws-1", csvText = csv))
        result.rows.size shouldBe 2
        result.rows[0].status shouldBe "VALID"
        result.rows[1].status shouldBe "INVALID"
    }

    @Test
    fun `validate handler requires active membership before validation`() = runTest {
        val workspaceId = "ws-denied"
        coEvery { workspaceMembershipGate.requireActiveMember(workspaceId) } throws AuthorizationDeniedException()

        val handler = ValidateBulkHandler(validationPipeline, workspaceMembershipGate)

        assertThrows<AuthorizationDeniedException> {
            handler.handle(ValidateBulkCommand(workspaceId = workspaceId, csvText = "bodyText\nPrivate"))
        }
    }

    @Test
    fun `validate handler waits for membership before validating`() = runTest {
        val workspaceId = "ws-pending"
        val csvText = "bodyText,scheduledFor,timezone,media_urls,hashtags\nHello,2026-02-01T12:00:00Z,UTC,,"
        val membershipCheckStarted = CompletableDeferred<Unit>()
        val membershipApproved = CompletableDeferred<Unit>()
        val gate = mockk<WorkspaceMembershipGate>()
        val pipeline = spyk(validationPipeline)
        coEvery { gate.requireActiveMember(workspaceId) } coAnswers {
            membershipCheckStarted.complete(Unit)
            membershipApproved.await()
        }
        val handler = ValidateBulkHandler(pipeline, gate)
        val validation = async {
            handler.handle(ValidateBulkCommand(workspaceId = workspaceId, csvText = csvText))
        }

        membershipCheckStarted.await()
        validation.isCompleted shouldBe false
        coVerify(exactly = 0) { pipeline.validate(workspaceId, csvText) }
        membershipApproved.complete(Unit)

        validation.await().rows.single().status shouldBe "VALID"
        coVerify(exactly = 1) { pipeline.validate(workspaceId, csvText) }
    }

    @Test
    fun `schedule handler requires active membership before workspace reads or writes`() = runTest {
        val workspaceId = "ws-denied"
        val principalId = "u-denied"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        coEvery { workspaceMembershipGate.requireActiveMember(workspaceId) } throws AuthorizationDeniedException()

        assertThrows<AuthorizationDeniedException> {
            scheduleHandler.handle(
                ScheduleBulkCommand(
                    workspaceId = workspaceId,
                    csvText = "bodyText,scheduledFor,timezone,media_urls,hashtags\nPrivate,2099-06-15T10:00:00Z,UTC,,",
                    csvHash = "hash",
                ),
            )
        }

        coVerify(exactly = 0) { bulkImportJobRepository.findByIdempotencyKey(any()) }
        coVerify(exactly = 0) { bulkImportJobRepository.save(any()) }
        coVerify(exactly = 0) { publicationCreationService.create(any(), any(), any(), any()) }
    }

    @Test
    fun `schedule handler chunked 50-100 with 200_207 partial`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        coEvery { bulkImportJobRepository.findByIdempotencyKey(any()) } returns null
        coEvery { bulkImportJobRepository.save(any()) } answers { it.invocation.args[0] as BulkImportJob }
        coEvery { bulkImportJobRepository.saveRows(any()) } answers {
            firstArg<List<com.profiletailors.smp.publishing.domain.BulkImportRow>>().forEach { row ->
                java.util.UUID.fromString(row.id).toString() shouldBe row.id
            }
        }
        coEvery { socialAccountRepository.findFirstActiveByWorkspace(workspaceId) } returns SocialAccount(
            id = "acc-1",
            socialConnectionId = "conn-1",
            workspaceId = workspaceId,
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "p-1",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            displayName = "Active",
            status = SocialConnectionStatus.ACTIVE,
        )
        coEvery {
            publicationCreationService.create(any(), any(), any(), any())
        } answers
            {
                val scheduling = it.invocation.args[3] as com.profiletailors.smp.publishing.application.PublicationCreationService.PublicationSchedulingConfig
                com.profiletailors.smp.publishing.domain.PublicationDraft(
                    id = "pub-${java.util.UUID.randomUUID()}", workspaceId = workspaceId, authorPrincipalId = principalId,
                    provider = com.profiletailors.smp.publishing.domain.SocialProvider.LINKEDIN, socialAccountId = "acc-1",
                    status = com.profiletailors.smp.publishing.domain.PublicationStatus.DRAFT, scheduleMode = com.profiletailors.smp.publishing.domain.ScheduleMode.SCHEDULED_AT,
                    priority = false, bodyText = it.invocation.args[2] as String?, scheduledFor = scheduling.scheduledFor,
                )
            }
        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nValid row,2026-02-01T12:00:00Z,UTC,,\n,not-a-date,UTC,,"
        val result = scheduleHandler.handle(
            ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = csv),
        )
        java.util.UUID.fromString(result.jobId).toString() shouldBe result.jobId
        result.totalRows shouldBe 2
        result.scheduledCount shouldBe 1
        result.failedCount shouldBe 1
    }

    @Test
    fun `schedule handler workspace mismatch throws 403`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns ResourceContext(ResourceContextType.WORKSPACE, "ws-other")
        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nHi,2026-02-01T12:00:00Z,UTC,,"
        assertThrows<BulkWorkspaceMismatchException> {
            scheduleHandler.handle(ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = csv))
        }
    }

    @Test
    fun `schedule handler conflict warn-only marks hasConflict`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        coEvery { bulkImportJobRepository.findByIdempotencyKey(any()) } returns null
        coEvery { bulkImportJobRepository.save(any()) } answers { it.invocation.args[0] as BulkImportJob }
        coEvery { bulkImportJobRepository.saveRows(any()) } returns Unit
        coEvery { socialAccountRepository.findFirstActiveByWorkspace(workspaceId) } returns SocialAccount(
            id = "acc-1",
            socialConnectionId = "conn-1",
            workspaceId = workspaceId,
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "p-1",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            displayName = "Active",
            status = SocialConnectionStatus.ACTIVE,
        )
        coEvery {
            publicationCreationService.create(any(), any(), any(), any())
        } answers
            {
                val scheduling = it.invocation.args[3] as com.profiletailors.smp.publishing.application.PublicationCreationService.PublicationSchedulingConfig
                com.profiletailors.smp.publishing.domain.PublicationDraft(
                    id = "pub-${java.util.UUID.randomUUID()}", workspaceId = workspaceId, authorPrincipalId = principalId,
                    provider = com.profiletailors.smp.publishing.domain.SocialProvider.LINKEDIN, socialAccountId = "acc-1",
                    status = com.profiletailors.smp.publishing.domain.PublicationStatus.DRAFT, scheduleMode = com.profiletailors.smp.publishing.domain.ScheduleMode.SCHEDULED_AT,
                    priority = false, bodyText = it.invocation.args[2] as String?, scheduledFor = scheduling.scheduledFor,
                )
            }
        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nPost A,2026-02-01T10:00:00Z,UTC,,\nPost B,2026-02-01T10:10:00Z,UTC,,"
        val result = scheduleHandler.handle(
            ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = csv),
        )
        result.rows.all { it.hasConflict } shouldBe true
        result.rows.size shouldBe 2
    }

    @Test
    fun `schedule handler fails when no active account`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        coEvery { bulkImportJobRepository.findByIdempotencyKey(any()) } returns null
        coEvery { bulkImportJobRepository.save(any()) } answers { it.invocation.args[0] as BulkImportJob }
        coEvery { socialAccountRepository.findFirstActiveByWorkspace(workspaceId) } returns null
        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nHi,2026-02-01T12:00:00Z,UTC,,"
        assertThrows<PublicationValidationException> {
            scheduleHandler.handle(ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = csv))
        }
    }

    @Test
    fun `schedule handler throws 409 on duplicate sha256`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        val existingJob = BulkImportJob(
            id = "bulk-existing",
            workspaceId = workspaceId,
            principalId = principalId,
            idempotencyKey = BulkImportJob.computeIdempotencyKey(workspaceId, principalId, "hash"),
            csvHash = "hash",
            status = BulkJobStatus.SCHEDULED,
            totalRows = 1,
            createdAt = Instant.now(),
        )
        coEvery { bulkImportJobRepository.findByIdempotencyKey(any()) } returns existingJob
        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nHello,2026-02-01T12:00:00Z,UTC,,"
        assertThrows<DuplicateBulkImportException> {
            scheduleHandler.handle(ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = "hash"))
        }
    }

    @Test
    fun `get job handler workspace scoped 404`() = runTest {
        val repo = mockk<BulkImportJobRepository>()
        coEvery { repo.findByWorkspaceAndId("ws-1", "job-1") } returns null
        val handler = GetBulkJobHandler(repo, workspaceMembershipGate)
        assertThrows<BulkJobNotFoundException> {
            handler.handle(GetBulkJobQuery(workspaceId = "ws-1", jobId = "job-1"))
        }
    }

    @Test
    fun `get job handler requires active membership before reading job rows`() = runTest {
        val workspaceId = "ws-denied"
        val jobId = "job-private"
        val gate = mockk<WorkspaceMembershipGate>()
        val repository = mockk<BulkImportJobRepository>(relaxed = true)
        coEvery { gate.requireActiveMember(workspaceId) } throws AuthorizationDeniedException()

        val handler = GetBulkJobHandler(repository, gate)

        assertThrows<AuthorizationDeniedException> {
            handler.handle(GetBulkJobQuery(workspaceId = workspaceId, jobId = jobId))
        }

        coVerify(exactly = 0) { repository.findByWorkspaceAndId(any(), any()) }
        coVerify(exactly = 0) { repository.findRows(any()) }
    }

    @Test
    fun `templates handler returns canonical header`() = runTest {
        val handler = BulkTemplatesHandler()
        val result = handler.handle(BulkTemplatesQuery(workspaceId = "ws-1"))
        result.templates.isNotEmpty() shouldBe true
        result.templates.first().header shouldBe "bodyText,scheduledFor,timezone,media_urls,hashtags"
    }

    @Test
    fun `get job handler returns job with rows when found`() = runTest {
        val jobId = "job-123"
        val workspaceId = "ws-1"
        val repo = mockk<BulkImportJobRepository>()
        val job = BulkImportJob(
            id = jobId,
            workspaceId = workspaceId,
            principalId = "user-1",
            idempotencyKey = "2ff0ee0d946cafd0c29e5534f406f194f313f925576ae4c7beef87d5bced8209",
            csvHash = "hash-1",
            status = BulkJobStatus.SCHEDULED,
            totalRows = 1,
            scheduledCount = 1,
            failedCount = 0,
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
        )
        val rows = listOf(
            com.profiletailors.smp.publishing.domain.BulkImportRow(
                id = "row-1",
                jobId = jobId,
                rowIndex = 0,
                status = com.profiletailors.smp.publishing.domain.BulkRowStatus.SCHEDULED,
                errors = emptyList(),
                publicationId = "pub-1",
                bodyText = "Hello",
                scheduledFor = Instant.parse("2026-02-01T12:00:00Z"),
                mediaUrls = emptyList(),
                hasConflict = false,
            ),
        )
        coEvery { repo.findByWorkspaceAndId(workspaceId, jobId) } returns job
        coEvery { repo.findRows(jobId) } returns rows

        val handler = GetBulkJobHandler(repo, workspaceMembershipGate)
        val result = handler.handle(GetBulkJobQuery(workspaceId = workspaceId, jobId = jobId))

        result.jobId shouldBe jobId
        result.status shouldBe "SCHEDULED"
        result.totalRows shouldBe 1
        result.scheduledCount shouldBe 1
        result.failedCount shouldBe 0
        result.rows.size shouldBe 1
        result.rows[0].rowIndex shouldBe 0
        result.rows[0].bodyText shouldBe "Hello"
        result.rows[0].status shouldBe "SCHEDULED"
    }

    @Test
    fun `template csv handler returns canonical header and csv`() = runTest {
        val handler = BulkTemplateCsvHandler()
        val result = handler.handle(BulkTemplateCsvQuery(workspaceId = "ws-1", templateId = "tmpl-1"))
        result.header shouldBe "bodyText,scheduledFor,timezone,media_urls,hashtags"
        result.csv shouldBe "bodyText,scheduledFor,timezone,media_urls,hashtags\n"
    }

    @Test
    fun `schedule handler rethrows MediaServiceUnavailableException`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        coEvery { bulkImportJobRepository.findByIdempotencyKey(any()) } returns null
        coEvery { bulkImportJobRepository.save(any()) } answers { it.invocation.args[0] as BulkImportJob }
        coEvery { bulkImportJobRepository.saveRows(any()) } returns Unit
        coEvery { socialAccountRepository.findFirstActiveByWorkspace(workspaceId) } returns SocialAccount(
            id = "acc-1",
            socialConnectionId = "conn-1",
            workspaceId = workspaceId,
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "p-1",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            displayName = "Active",
            status = SocialConnectionStatus.ACTIVE,
        )
        coEvery {
            publicationCreationService.create(any(), any(), any(), any())
        } throws MediaServiceUnavailableException("Media service down")

        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nValid row,2026-02-01T12:00:00Z,UTC,,"
        assertThrows<MediaServiceUnavailableException> {
            scheduleHandler.handle(ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = csv))
        }
    }

    @Test
    fun `schedule handler maps generic exception to failed row`() = runTest {
        val workspaceId = "ws-1"
        val principalId = "u-1"
        coEvery { principalContextProvider.require() } returns
            PrincipalContext(principalId, PrincipalType.USER, principalId)
        coEvery { resourceContextProvider.require() } returns
            ResourceContext(ResourceContextType.WORKSPACE, workspaceId)
        coEvery { bulkImportJobRepository.findByIdempotencyKey(any()) } returns null
        coEvery { bulkImportJobRepository.save(any()) } answers { it.invocation.args[0] as BulkImportJob }
        coEvery { bulkImportJobRepository.saveRows(any()) } returns Unit
        coEvery { socialAccountRepository.findFirstActiveByWorkspace(workspaceId) } returns SocialAccount(
            id = "acc-1",
            socialConnectionId = "conn-1",
            workspaceId = workspaceId,
            provider = SocialProvider.LINKEDIN,
            providerAccountId = "p-1",
            kind = SocialAccountKind.PERSONAL_PROFILE,
            displayName = "Active",
            status = SocialConnectionStatus.ACTIVE,
        )
        coEvery {
            publicationCreationService.create(any(), any(), any(), any())
        } throws RuntimeException("Unexpected error during creation")

        val csv = "bodyText,scheduledFor,timezone,media_urls,hashtags\nValid row,2026-02-01T12:00:00Z,UTC,,"
        val result = scheduleHandler.handle(
            ScheduleBulkCommand(workspaceId = workspaceId, csvText = csv, csvHash = csv),
        )

        result.totalRows shouldBe 1
        result.scheduledCount shouldBe 0
        result.failedCount shouldBe 1
        result.rows[0].status shouldBe "FAILED"
        result.rows[0].errors.first().code shouldBe "UNKNOWN"
    }
}
