package com.profiletailors.smp.platformadmin.infrastructure

import com.profiletailors.common.domain.bus.event.DomainEvent
import com.profiletailors.common.domain.bus.event.EventPublisher
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.credentials.application.RefreshSessionLifecycleService
import com.profiletailors.smp.governance.application.AdminTakedownCommandPort
import com.profiletailors.smp.governance.application.AdminTakedownQueryPort
import com.profiletailors.smp.identity.application.AccountStateGateway
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.identity.application.PrincipalLifecycle
import com.profiletailors.smp.identity.application.RegistrationModeGateway
import com.profiletailors.smp.platformadmin.application.AcceptInvitationHandler
import com.profiletailors.smp.platformadmin.application.AcceptOidcInvitationHandler
import com.profiletailors.smp.platformadmin.application.ConfigurationIdempotencyCodec
import com.profiletailors.smp.platformadmin.application.ConfigurationIdempotencyService
import com.profiletailors.smp.platformadmin.application.ConfigurationIdempotencyStore
import com.profiletailors.smp.platformadmin.application.InvitationActivationCoordinator
import com.profiletailors.smp.platformadmin.application.UserControlIdempotencyCodec
import com.profiletailors.smp.platformadmin.application.UserControlIdempotencyService
import com.profiletailors.smp.platformadmin.application.UserControlIdempotencyStore
import com.profiletailors.smp.platformadmin.application.contracts.AcceptUrlTemplate
import com.profiletailors.smp.platformadmin.application.contracts.AdminWaitlistQuery
import com.profiletailors.smp.platformadmin.application.contracts.AdministrativeAuditPublisher
import com.profiletailors.smp.platformadmin.application.contracts.InvitationEventPublisher
import com.profiletailors.smp.platformadmin.application.contracts.InvitationRepository
import com.profiletailors.smp.platformadmin.application.contracts.InvitationTelemetry
import com.profiletailors.smp.platformadmin.application.contracts.InvitationTokenCandidateKey
import com.profiletailors.smp.platformadmin.application.contracts.NotificationEventPublisher
import com.profiletailors.smp.platformadmin.application.contracts.NotificationRepositoryPort
import com.profiletailors.smp.platformadmin.application.contracts.PlatformRoleAssignmentRepository
import com.profiletailors.smp.platformadmin.application.contracts.TokenHasher
import com.profiletailors.smp.platformadmin.application.contracts.UserControlTelemetry
import com.profiletailors.smp.platformadmin.application.contracts.WaitlistEntryAdmin
import com.profiletailors.smp.platformadmin.application.contracts.WaitlistInvitationRepository
import com.profiletailors.smp.platformadmin.application.handler.AdminTakedownHandlers
import com.profiletailors.smp.platformadmin.application.handler.AssignPlatformRoleHandler
import com.profiletailors.smp.platformadmin.application.handler.BulkInviteWaitlistEntriesHandler
import com.profiletailors.smp.platformadmin.application.handler.CancelWaitlistEntryHandler
import com.profiletailors.smp.platformadmin.application.handler.CreateInvitationHandler
import com.profiletailors.smp.platformadmin.application.handler.DeactivateUserHandler
import com.profiletailors.smp.platformadmin.application.handler.InviteWaitlistEntryHandler
import com.profiletailors.smp.platformadmin.application.handler.ReactivateUserHandler
import com.profiletailors.smp.platformadmin.application.handler.RegistrationModeHandlers
import com.profiletailors.smp.platformadmin.application.handler.ResendInvitationHandler
import com.profiletailors.smp.platformadmin.application.handler.ResendWaitlistInvitationHandler
import com.profiletailors.smp.platformadmin.application.handler.RetryNotificationHandler
import com.profiletailors.smp.platformadmin.application.handler.RevokeInvitationHandler
import com.profiletailors.smp.platformadmin.application.handler.RevokePlatformRoleHandler
import com.profiletailors.smp.platformadmin.application.handler.RevokeWaitlistInvitationHandler
import com.profiletailors.smp.platformadmin.application.handler.UserControlHandlers
import com.profiletailors.smp.tenancy.application.R2dbcWorkspaceMembershipProvisioner
import com.profiletailors.smp.tenancy.application.WorkspaceMembershipProvisioner
import com.profiletailors.smp.tenancy.application.WorkspaceMembershipRepository
import com.profiletailors.smp.tenancy.application.WorkspaceNameReader
import com.profiletailors.smp.tenancy.application.WorkspaceProvisioningService
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.transaction.reactive.TransactionalEventPublisher
import java.time.Clock
import java.time.Duration

@Configuration(proxyBeanMethods = false)
@Suppress("TooManyFunctions")
class PlatformAdminBootstrapConfiguration {

    @Bean
    fun operatorAccessResolver(
        roleAssignmentRepository: PlatformRoleAssignmentRepository,
    ): com.profiletailors.smp.platformadmin.application.OperatorAccessResolver =
        com.profiletailors.smp.platformadmin.application.OperatorAccessResolver(roleAssignmentRepository)

    @Bean
    fun tokenHasher(): TokenHasher = BCryptTokenHasher()

    @Bean
    fun membershipProvisioner(repository: WorkspaceMembershipRepository): WorkspaceMembershipProvisioner =
        R2dbcWorkspaceMembershipProvisioner(repository)

    @Bean
    fun deactivateUserHandler(
        principalLifecycleService: PrincipalLifecycle,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
    ): DeactivateUserHandler = DeactivateUserHandler(
        principalLifecycleService = principalLifecycleService,
        auditPublisher = auditPublisher,
        clock = clock,
    )

    @Bean
    fun reactivateUserHandler(
        principalLifecycleService: PrincipalLifecycle,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
    ): ReactivateUserHandler = ReactivateUserHandler(
        principalLifecycleService = principalLifecycleService,
        auditPublisher = auditPublisher,
        clock = clock,
    )

    @Bean
    @Suppress("S107") // Spring composition root: explicit bean wiring requires all dependencies as parameters
    fun invitationActivator(
        invitationRepository: InvitationRepository,
        tokenHasher: TokenHasher,
        principalIdentityLookup: PrincipalIdentityLookup,
        workspaceProvisioningService: WorkspaceProvisioningService,
        waitlistEntryAdmin: WaitlistEntryAdmin,
        membershipProvisioner: WorkspaceMembershipProvisioner,
        clock: Clock,
        telemetry: InvitationTelemetry,
    ): InvitationActivationCoordinator = InvitationActivationCoordinator(
        invitationRepository = invitationRepository,
        tokenHasher = tokenHasher,
        principalIdentityLookup = principalIdentityLookup,
        workspaceProvisioningService = workspaceProvisioningService,
        waitlistEntryAdmin = waitlistEntryAdmin,
        membershipProvisioner = membershipProvisioner,
        clock = clock,
        telemetry = telemetry,
    )

    @Bean
    fun acceptInvitationHandler(
        coordinator: InvitationActivationCoordinator,
        transactionRunner: AtomicTransactionRunner,
        eventPublisher: EventPublisher<DomainEvent>,
    ): AcceptInvitationHandler = AcceptInvitationHandler(
        coordinator = coordinator,
        transactionRunner = transactionRunner,
        eventPublisher = eventPublisher,
    )

    @Bean
    fun acceptOidcInvitationHandler(
        coordinator: InvitationActivationCoordinator,
        identityRegistrationGateway: IdentityRegistrationGateway,
        externalIdentityLinkGateway: ExternalIdentityLinkGateway,
        principalIdentityLookup: PrincipalIdentityLookup,
        transactionRunner: AtomicTransactionRunner,
        eventPublisher: EventPublisher<DomainEvent>,
    ): AcceptOidcInvitationHandler = AcceptOidcInvitationHandler(
        coordinator = coordinator,
        identityRegistrationGateway = identityRegistrationGateway,
        externalIdentityLinkGateway = externalIdentityLinkGateway,
        principalIdentityLookup = principalIdentityLookup,
        transactionRunner = transactionRunner,
        eventPublisher = eventPublisher,
    )

    @Bean
    fun acceptUrlTemplate(
        @Value("\${platform.admin.accept-url-base:https://app.profiletailors.com/invitations/accept}") base: String,
    ): AcceptUrlTemplate = AcceptUrlTemplate { rawToken -> "$base?token=$rawToken" }

    @Bean
    @Suppress("S107") // Spring composition root: explicit bean wiring requires all dependencies as parameters
    fun inviteWaitlistEntryHandler(
        waitlistEntryAdmin: WaitlistEntryAdmin,
        invitationRepository: WaitlistInvitationRepository,
        newInvitationRepository: InvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        eventPublisher: EventPublisher<DomainEvent>,
        clock: Clock,
        tokenHasher: TokenHasher,
        @Value("\${platform.admin.invitation.ttl-days:2}") ttlDays: Long,
    ): InviteWaitlistEntryHandler = InviteWaitlistEntryHandler(
        waitlistEntryAdmin = waitlistEntryAdmin,
        invitationRepository = invitationRepository,
        newInvitationRepository = newInvitationRepository,
        auditPublisher = auditPublisher,
        eventPublisher = eventPublisher,
        clock = clock,
        invitationTtl = Duration.ofDays(ttlDays),
        tokenHasher = tokenHasher,
    )

    @Bean
    @Suppress("S107") // Spring composition root: explicit bean wiring requires all dependencies as parameters
    fun resendWaitlistInviteHandler(
        invitationRepository: WaitlistInvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        eventPublisher: EventPublisher<DomainEvent>,
        clock: Clock,
        tokenHasher: TokenHasher,
        acceptUrlTemplate: AcceptUrlTemplate,
        waitlistEntryAdmin: WaitlistEntryAdmin,
        @Value("\${platform.admin.invitation.ttl-days:2}") ttlDays: Long,
        @Value("\${platform.admin.invitation.resend-limit:3}") resendLimit: Int,
        @Value("\${platform.admin.invitation.resend-window-hours:24}") resendWindowHours: Int,
    ): ResendWaitlistInvitationHandler = ResendWaitlistInvitationHandler(
        invitationRepository = invitationRepository,
        auditPublisher = auditPublisher,
        clock = clock,
        invitationTtl = Duration.ofDays(ttlDays),
        resendLimit = resendLimit,
        resendWindowHours = resendWindowHours,
        tokenHasher = tokenHasher,
        eventPublisher = eventPublisher,
        acceptUrlTemplate = acceptUrlTemplate,
        waitlistEntryAdmin = waitlistEntryAdmin,
    )

    @Bean
    fun bulkInviteHandler(
        inviteWaitlistEntryHandler: InviteWaitlistEntryHandler,
        waitlistEntryAdmin: WaitlistEntryAdmin,
        transactionRunner: AtomicTransactionRunner,
        auditPublisher: AdministrativeAuditPublisher,
        telemetry: InvitationTelemetry,
        clock: Clock,
    ): BulkInviteWaitlistEntriesHandler = BulkInviteWaitlistEntriesHandler(
        singleHandler = inviteWaitlistEntryHandler,
        waitlistEntryAdmin = waitlistEntryAdmin,
        transactionRunner = transactionRunner,
        auditPublisher = auditPublisher,
        telemetry = telemetry,
        clock = clock,
    )

    @Bean
    fun revokeWaitlistInviteHandler(
        invitationRepository: WaitlistInvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
    ): RevokeWaitlistInvitationHandler = RevokeWaitlistInvitationHandler(
        invitationRepository = invitationRepository,
        auditPublisher = auditPublisher,
        clock = clock,
    )

    @Bean
    fun cancelWaitlistEntryHandler(
        waitlistEntryAdmin: WaitlistEntryAdmin,
        invitationRepository: WaitlistInvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        adminWaitlistQuery: AdminWaitlistQuery,
        clock: Clock,
    ): CancelWaitlistEntryHandler = CancelWaitlistEntryHandler(
        waitlistEntryAdmin = waitlistEntryAdmin,
        invitationRepository = invitationRepository,
        auditPublisher = auditPublisher,
        adminWaitlistQuery = adminWaitlistQuery,
        clock = clock,
    )

    @Bean
    fun assignPlatformRoleHandler(
        roleAssignmentRepository: PlatformRoleAssignmentRepository,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
    ): AssignPlatformRoleHandler = AssignPlatformRoleHandler(
        roleAssignmentRepository = roleAssignmentRepository,
        auditPublisher = auditPublisher,
        clock = clock,
    )

    @Bean
    fun revokePlatformRoleHandler(
        roleAssignmentRepository: PlatformRoleAssignmentRepository,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
    ): RevokePlatformRoleHandler = RevokePlatformRoleHandler(
        roleAssignmentRepository = roleAssignmentRepository,
        auditPublisher = auditPublisher,
        clock = clock,
    )

    @Bean
    fun userControlHandlers(
        accountStateGateway: AccountStateGateway,
        refreshSessionLifecycleService: RefreshSessionLifecycleService,
        auditPublisher: AdministrativeAuditPublisher,
        transactionRunner: AtomicTransactionRunner,
        clock: Clock,
        telemetry: UserControlTelemetry,
    ): UserControlHandlers = UserControlHandlers(
        accountStateGateway = accountStateGateway,
        refreshSessionLifecycleService = refreshSessionLifecycleService,
        auditPublisher = auditPublisher,
        transactionRunner = transactionRunner,
        clock = clock,
        telemetry = telemetry,
    )

    @Bean
    fun userControlIdempotencyService(
        store: UserControlIdempotencyStore,
        codec: UserControlIdempotencyCodec,
        telemetry: UserControlTelemetry,
    ): UserControlIdempotencyService = UserControlIdempotencyService(store, codec, telemetry)

    @Bean
    fun registrationModeHandlers(
        registrationModeGateway: RegistrationModeGateway,
        auditPublisher: AdministrativeAuditPublisher,
        transactionRunner: AtomicTransactionRunner,
        clock: Clock,
    ): RegistrationModeHandlers = RegistrationModeHandlers(
        registrationModeGateway = registrationModeGateway,
        auditPublisher = auditPublisher,
        transactionRunner = transactionRunner,
        clock = clock,
    )

    @Bean
    fun configIdempotencyService(
        store: ConfigurationIdempotencyStore,
        codec: ConfigurationIdempotencyCodec,
    ): ConfigurationIdempotencyService = ConfigurationIdempotencyService(store, codec)

    @Bean
    fun transactionalEventPublisher(
        applicationEventPublisher: ApplicationEventPublisher,
    ): TransactionalEventPublisher = TransactionalEventPublisher(applicationEventPublisher)

    @Bean
    @Suppress("S107") // Spring composition root: explicit bean wiring requires all dependencies as parameters
    fun createInvitationHandler(
        invitationRepository: InvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        eventPublisher: InvitationEventPublisher,
        transactionRunner: AtomicTransactionRunner,
        workspaceNameReader: WorkspaceNameReader,
        clock: Clock,
        tokenHasher: TokenHasher,
        invitationTokenCandidateKey: InvitationTokenCandidateKey,
        telemetry: InvitationTelemetry,
        @Value("\${platform.admin.invitation.ttl-days:2}") ttlDays: Long,
    ): CreateInvitationHandler = CreateInvitationHandler(
        invitationRepository = invitationRepository,
        auditPublisher = auditPublisher,
        eventPublisher = eventPublisher,
        transactionRunner = transactionRunner,
        workspaceNameReader = workspaceNameReader,
        clock = clock,
        invitationTtl = Duration.ofDays(ttlDays),
        tokenHasher = tokenHasher,
        invitationTokenCandidateKey = invitationTokenCandidateKey,
        telemetry = telemetry,
    )

    @Bean
    fun revokeInvitationHandler(
        invitationRepository: InvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
        telemetry: InvitationTelemetry,
    ): RevokeInvitationHandler = RevokeInvitationHandler(
        invitationRepository = invitationRepository,
        auditPublisher = auditPublisher,
        clock = clock,
        telemetry = telemetry,
    )

    @Bean
    @Suppress("S107") // Spring composition root: explicit bean wiring requires all dependencies as parameters
    fun resendInvitationHandler(
        invitationRepository: InvitationRepository,
        auditPublisher: AdministrativeAuditPublisher,
        eventPublisher: InvitationEventPublisher,
        transactionRunner: AtomicTransactionRunner,
        workspaceNameReader: WorkspaceNameReader,
        clock: Clock,
        tokenHasher: TokenHasher,
        invitationTokenCandidateKey: InvitationTokenCandidateKey,
        acceptUrlTemplate: AcceptUrlTemplate,
        @Value("\${platform.admin.invitation.ttl-days:2}") ttlDays: Long,
    ): ResendInvitationHandler = ResendInvitationHandler(
        invitationRepository = invitationRepository,
        auditPublisher = auditPublisher,
        eventPublisher = eventPublisher,
        transactionRunner = transactionRunner,
        workspaceNameReader = workspaceNameReader,
        clock = clock,
        invitationTtl = Duration.ofDays(ttlDays),
        tokenHasher = tokenHasher,
        invitationTokenCandidateKey = invitationTokenCandidateKey,
        acceptUrlTemplateFn = acceptUrlTemplate,
    )

    @Bean
    fun retryNotificationHandler(
        notificationRepository: NotificationRepositoryPort,
        auditPublisher: AdministrativeAuditPublisher,
        eventPublisher: NotificationEventPublisher,
        transactionRunner: AtomicTransactionRunner,
        clock: Clock,
    ): RetryNotificationHandler = RetryNotificationHandler(
        notificationRepository = notificationRepository,
        auditPublisher = auditPublisher,
        eventPublisher = eventPublisher,
        transactionRunner = transactionRunner,
        clock = clock,
    )

    @Bean
    fun adminTakedownHandlers(
        queryPort: AdminTakedownQueryPort,
        commandPort: AdminTakedownCommandPort,
        auditPublisher: AdministrativeAuditPublisher,
        clock: Clock,
    ): AdminTakedownHandlers = AdminTakedownHandlers(
        queryPort = queryPort,
        commandPort = commandPort,
        auditPublisher = auditPublisher,
        clock = clock,
    )
}
