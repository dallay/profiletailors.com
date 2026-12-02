package com.profiletailors.smp.identity.infrastructure.security

import org.springframework.web.server.session.WebSessionStore
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.util.concurrent.ConcurrentHashMap

class BffOidcSessionRegistry(private val sessionStore: WebSessionStore) {
    private val sessionsBySid = ConcurrentHashMap<String, MutableSet<String>>()
    private val sessionsBySubject = ConcurrentHashMap<String, MutableSet<String>>()

    fun register(sessionId: String, issuer: String, subject: String, sid: String?) {
        sessionsBySubject.computeIfAbsent(compositeKey(issuer, subject)) { ConcurrentHashMap.newKeySet() }
            .add(sessionId)
        val normalizedSid = sid?.trim()?.takeIf(String::isNotEmpty)
        if (normalizedSid != null) {
            sessionsBySid.computeIfAbsent(compositeKey(issuer, normalizedSid)) { ConcurrentHashMap.newKeySet() }
                .add(sessionId)
        }
    }

    fun invalidateByLogoutToken(issuer: String, subject: String?, sid: String?): Mono<Int> {
        val normalizedSid = sid?.trim()?.takeIf(String::isNotEmpty)
        val normalizedSubject = subject?.trim()?.takeIf(String::isNotEmpty)
        val sessionIds = when {
            normalizedSid != null -> sessionsBySid.remove(compositeKey(issuer, normalizedSid)).orEmpty()
            normalizedSubject != null -> sessionsBySubject.remove(compositeKey(issuer, normalizedSubject)).orEmpty()
            else -> emptySet()
        }
        if (sessionIds.isEmpty()) return Mono.just(0)
        return Flux.fromIterable(sessionIds)
            .flatMap { sessionId -> sessionStore.removeSession(sessionId).thenReturn(1) }
            .reduce(0, Int::plus)
    }

    private fun compositeKey(issuer: String, identifier: String): String = "$issuer|$identifier"
}
