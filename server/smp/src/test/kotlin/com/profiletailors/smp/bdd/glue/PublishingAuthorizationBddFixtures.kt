package com.profiletailors.smp.bdd.glue

internal object PublishingAuthorizationBddFixtures {
    const val NON_MEMBER_CONNECTION_ID = "82dc702e-799e-53f0-8c44-54ae1f2bd373"
    const val NON_MEMBER_SOCIAL_ACCOUNT_ID = "fb939391-0fff-506d-a92e-b9008b859952"

    suspend fun seedNonMemberAccount(bddDatabaseSupport: BddDatabaseSupport, workspaceId: String) {
        bddDatabaseSupport.seedWorkspace(workspaceId)
        bddDatabaseSupport.ensureSocialAccount(
            accountId = NON_MEMBER_SOCIAL_ACCOUNT_ID,
            connectionId = NON_MEMBER_CONNECTION_ID,
            workspaceId = workspaceId,
            provider = "LINKEDIN",
            providerAccountId = "linkedin-foreign-workspace-profile",
            accountKind = "PERSONAL_PROFILE",
            displayName = "Foreign Workspace Profile",
        )
    }
}
