package com.profiletailors.smp.platformadmin.application

import com.profiletailors.common.domain.Service
import com.profiletailors.common.domain.context.PrincipalContext
import com.profiletailors.smp.platformadmin.application.contracts.PlatformRoleAssignmentRepository
import com.profiletailors.smp.platformadmin.domain.PlatformRole
import java.util.UUID

data class OperatorAccess(val principalId: UUID, val roles: Set<PlatformRole>)

@Service
class OperatorAccessResolver(private val roleAssignmentRepository: PlatformRoleAssignmentRepository) {
    suspend fun resolve(principal: PrincipalContext): OperatorAccess {
        val principalId = PlatformPrincipalIds.toUuid(principal.principalId)
        if (principal.authenticationMethod == OIDC_BFF_AUTHENTICATION_METHOD) {
            val roles = principal.platformRoles
                .mapNotNull { roleName -> PlatformRole.entries.firstOrNull { it.name == roleName } }
                .toSet()
            return OperatorAccess(principalId, roles)
        }
        val assignments = roleAssignmentRepository.findActiveByPrincipalId(principalId)
        val roles = assignments.map { it.role }.toSet()
        return OperatorAccess(principalId, roles)
    }

    private companion object {
        const val OIDC_BFF_AUTHENTICATION_METHOD = "OIDC_BFF"
    }
}
