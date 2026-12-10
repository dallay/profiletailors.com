package com.profiletailors.smp.identity.infrastructure.security

import com.profiletailors.smp.identity.infrastructure.security.IdentitySecurityConfiguration.IdentityWebFilters
import org.springframework.http.HttpMethod
import org.springframework.security.config.web.server.SecurityWebFiltersOrder
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity.AuthorizeExchangeSpec
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.security.web.server.ServerAuthenticationEntryPoint
import org.springframework.security.web.server.authentication.ServerAuthenticationFailureHandler
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler
import org.springframework.web.server.WebFilter

data class BffLoginHandlers(
    val successHandler: ServerAuthenticationSuccessHandler,
    val failureHandler: ServerAuthenticationFailureHandler,
)

class IdentitySecurityChains(
    private val jwtPrincipalAuthenticationConverter: JwtPrincipalAuthenticationConverter,
    private val apiKeyPrincipalAuthenticationConverter: ApiKeyPrincipalAuthenticationConverter,
    private val filters: IdentityWebFilters,
    private val authenticationEntryPoint: ServerAuthenticationEntryPoint,
    private val bffLoginHandlers: BffLoginHandlers,
    private val adminMfaFilter: AdminMfaFilter,
) {
    fun legacyChain(http: ServerHttpSecurity): SecurityWebFilterChain = http
        .csrf { it.requireCsrfProtectionMatcher(bffSessionCsrfMatcher()) }
        .cors { }
        .authorizeExchange { it.applyLegacyAuthorization() }
        .exceptionHandling { it.authenticationEntryPoint(authenticationEntryPoint) }
        .oauth2ResourceServer { oauth2 ->
            oauth2.authenticationEntryPoint(authenticationEntryPoint)
            oauth2.jwt { it.jwtAuthenticationConverter(jwtPrincipalAuthenticationConverter) }
        }
        .oauth2Login {
            it.authenticationSuccessHandler(bffLoginHandlers.successHandler)
            it.authenticationFailureHandler(bffLoginHandlers.failureHandler)
        }
        .addFilterBefore(BffLoginReturnPathCaptureWebFilter(), SecurityWebFiltersOrder.HTTP_BASIC)
        .addFilterBefore(filters.refreshSessionOriginValidation, SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(MixedAuthenticationCredentialsWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(filters.revokedCredentialAudit, SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(apiKeyAuthenticationFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterAfter(filters.authenticatedPrincipalContext, SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterAfter(BffAbsoluteSessionExpiryWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(adminMfaAuthorizationFilter(), SecurityWebFiltersOrder.AUTHORIZATION)
        .build()

    fun targetHumanChain(http: ServerHttpSecurity): SecurityWebFilterChain = http
        .csrf { it.requireCsrfProtectionMatcher(bffSessionCsrfMatcher()) }
        .cors { }
        .authorizeExchange { it.applyTargetAuthorization() }
        .exceptionHandling { it.authenticationEntryPoint(authenticationEntryPoint) }
        .oauth2Login {
            it.authenticationSuccessHandler(bffLoginHandlers.successHandler)
            it.authenticationFailureHandler(bffLoginHandlers.failureHandler)
        }
        .addFilterBefore(BffLoginReturnPathCaptureWebFilter(), SecurityWebFiltersOrder.HTTP_BASIC)
        .addFilterBefore(filters.refreshSessionOriginValidation, SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(MixedAuthenticationCredentialsWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(filters.revokedCredentialAudit, SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterAfter(filters.authenticatedPrincipalContext, SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterAfter(BffAbsoluteSessionExpiryWebFilter(), SecurityWebFiltersOrder.AUTHENTICATION)
        .addFilterBefore(adminMfaAuthorizationFilter(), SecurityWebFiltersOrder.AUTHORIZATION)
        .build()

    private fun adminMfaAuthorizationFilter(): WebFilter = WebFilter { exchange, chain ->
        adminMfaFilter.filter(exchange, chain)
    }

    private fun apiKeyAuthenticationFilter() = ApiKeyAuthenticationWebFilter(
        apiKeyPrincipalAuthenticationConverter,
        authenticationEntryPoint,
    )

    private fun AuthorizeExchangeSpec.applyLegacyAuthorization() {
        pathMatchers(HttpMethod.GET, *PUBLIC_READ_PATHS).permitAll()
            .pathMatchers(HttpMethod.POST, "/api/auth/verify-email").permitAll()
            .pathMatchers(HttpMethod.POST, "/api/invitations/accept").permitAll()
            .pathMatchers(HttpMethod.POST, "/logout/connect/back-channel/*").permitAll()
            .pathMatchers(HttpMethod.POST, *LEGACY_PUBLIC_WRITE_PATHS).permitAll()
            .pathMatchers(HttpMethod.POST, "/api/waitlists/*/entries").permitAll()
            .pathMatchers(HttpMethod.POST, "/api/public/connect-links/*/initiate").permitAll()
            .anyExchange().authenticated()
    }

    private fun AuthorizeExchangeSpec.applyTargetAuthorization() {
        pathMatchers(HttpMethod.GET, *PUBLIC_READ_PATHS).permitAll()
            .pathMatchers(
                HttpMethod.POST,
                "/api/auth/logout",
                "/api/invitations/accept",
                "/logout/connect/back-channel/*",
            ).permitAll()
            .pathMatchers(HttpMethod.POST, "/api/waitlists/*/entries").permitAll()
            .pathMatchers(HttpMethod.POST, "/api/public/connect-links/*/initiate").permitAll()
            .anyExchange().authenticated()
    }

    private companion object {
        val PUBLIC_READ_PATHS = arrayOf(
            "/api/auth/csrf",
            "/api/auth/onboarding-session",
            "/actuator/health",
            "/actuator/health/**",
            "/api/capabilities/public",
            "/api/media/assets/*/preview",
            "/api/media/assets/*/content",
            "/api/media/proxy",
            "/api/public/previews/*",
            "/api/public/connect-links/*",
            "/{shortCode:[0-9A-Za-z]{1,32}}",
        )

        val LEGACY_PUBLIC_WRITE_PATHS = arrayOf(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh",
            "/api/auth/logout",
            "/api/auth/resend-verification",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
        )
    }
}
