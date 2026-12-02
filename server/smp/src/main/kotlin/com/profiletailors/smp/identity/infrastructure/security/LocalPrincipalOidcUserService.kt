package com.profiletailors.smp.identity.infrastructure.security

import com.nimbusds.jwt.JWTParser
import com.profiletailors.smp.identity.domain.AuthenticatedPrincipal
import com.profiletailors.smp.identity.infrastructure.OidcAuthenticatedPrincipalResolver
import kotlinx.coroutines.reactor.mono
import org.springframework.security.oauth2.client.oidc.userinfo.OidcReactiveOAuth2UserService
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest
import org.springframework.security.oauth2.client.userinfo.ReactiveOAuth2UserService
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import reactor.core.publisher.Mono
import java.text.ParseException

class LocalPrincipalOidcUserService(
    private val principalResolver: OidcAuthenticatedPrincipalResolver,
    private val delegate: ReactiveOAuth2UserService<OidcUserRequest, OidcUser> = OidcReactiveOAuth2UserService(),
) : ReactiveOAuth2UserService<OidcUserRequest, OidcUser> {
    override fun loadUser(userRequest: OidcUserRequest): Mono<OidcUser> = delegate.loadUser(userRequest)
        .flatMap { oidcUser ->
            val accessTokenClaims = parseJwtClaims(userRequest.accessToken.tokenValue)
            mono {
                principalResolver.resolveOrThrowUnlinked(
                    registrationId = userRequest.clientRegistration.registrationId,
                    oidcUser = oidcUser,
                    accessTokenClaims = accessTokenClaims,
                )
            }.map { principal -> ResolvedOidcUser(oidcUser, principal) }
        }

    private fun parseJwtClaims(tokenValue: String): Map<String, Any> = try {
        JWTParser.parse(tokenValue).jwtClaimsSet.claims
    } catch (_: ParseException) {
        emptyMap()
    }
}

class ResolvedOidcUser(private val delegate: OidcUser, val authenticatedPrincipal: AuthenticatedPrincipal) :
    OidcUser by delegate
