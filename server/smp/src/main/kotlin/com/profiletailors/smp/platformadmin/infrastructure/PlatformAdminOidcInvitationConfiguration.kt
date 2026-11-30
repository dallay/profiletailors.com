package com.profiletailors.smp.platformadmin.infrastructure

import com.profiletailors.common.domain.bus.event.DomainEvent
import com.profiletailors.common.domain.bus.event.EventPublisher
import com.profiletailors.common.domain.persistence.AtomicTransactionRunner
import com.profiletailors.smp.identity.application.ExternalIdentityLinkGateway
import com.profiletailors.smp.identity.application.IdentityRegistrationGateway
import com.profiletailors.smp.identity.application.PrincipalIdentityLookup
import com.profiletailors.smp.platformadmin.application.AcceptOidcInvitationHandler
import com.profiletailors.smp.platformadmin.application.InvitationActivationCoordinator
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class PlatformAdminOidcInvitationConfiguration {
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
}
