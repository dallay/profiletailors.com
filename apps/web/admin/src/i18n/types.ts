export type MessageSchema = {
  nav: {
    dashboard: string
    waitlist: string
    directInvitations: string
    users: string
    audit: string
    overview: string
    notifications: string
    governance: string
    configuration: string
    platformAdministration: string
    openNavigation: string
    groups: { operations: string; observability: string; trust: string; system: string }
  }
  planned: {
    message: string
  }
  common: {
    loading: string
    error: string
    noData: string
    confirm: string
    cancel: string
    save: string
    close: string
    actions: string
    status: string
    email: string
    createdAt: string
    updatedAt: string
    page: string
    of: string
    next: string
    previous: string
    yes: string
    no: string
    back: string
    retry: string
    sourceCode: string
  }
  auth: {
    signIn: string
    signOut: string
    platformAdmin: string
    email: string
    passwordLabel: string
    emailRequired: string
    emailInvalid: string
    passwordRequired: string
    invalidCredentials: string
    loginIdentityError: string
    loginEligibilityError: string
    loginAccessDenied: string
    loginError: string
    signingIn: string
    show: string
    hide: string
    showPassword: string
    hidePassword: string
    accessDenied: string
    accessDeniedMessage: string
    notAuthenticated: string
  }
  bootstrap: {
    title: string
    description: string
    loading: string
    requirementsUnavailable: string
    signInPrompt: string
    signInAction: string
    verifiedAccount: string
    termsVersion: string
    termsAcceptance: string
    submit: string
    submitting: string
    unavailable: string
    genericError: string
    invitationRequired: string
    goToSignIn: string
    tokenStorageUnavailable: string
    signInAgain: string
    completed: string
    openDashboard: string
  }
  dashboard: {
    title: string
    subtitle: string
    waitlistOverview: string
    invitationHealth: string
    systemHealth: string
    pendingEntries: string
    invitedEntries: string
    convertedEntries: string
    cancelledEntries: string
    activeInvitations: string
    expiringIn24h: string
    expiringIn7d: string
    failedDeliveries: string
    registrationsInPeriod: string
    period: string
    days: string
  }
  waitlist: {
    title: string
    entryId: string
    joinedAt: string
    invitedAt: string
    convertedAt: string
    cancelledAt: string
    source: string
    locale: string
    invite: string
    resend: string
    revoke: string
    cancel: string
    inviteConfirmTitle: string
    inviteConfirmMessage: string
    inviteActionMessage: string
    cancelConfirmTitle: string
    cancelConfirmMessage: string
    cancelReason: string
    cancelReasonRequired: string
    revokeConfirmTitle: string
    revokeConfirmMessage: string
    entries: string
    empty: string
    invitationHistory: string
    consentDetails: string
    earlyAccessConsent: string
    marketingConsent: string
    consentVersion: string
    metadata: string
    resendDialog: { title: string; message: string }
    bulkInvite: string
    bulkSelect: string
    bulkSelectAll: string
    bulkResults: string
    bulkSummary: string
    bulkTooMany: string
    statuses: { pending: string; invited: string; converted: string; cancelled: string }
    filters: {
      status: string
      search: string
      all: string
      waitlistKey: string
      joinedFrom: string
      joinedTo: string
      invitedFrom: string
      invitedTo: string
      advanced: string
    }
  }
  users: {
    title: string
    empty: string
    principalId: string
    displayName: string
    principalType: string
    accountState: string
    accountStates: { active: string; disabled: string }
    verificationState: string
    disable: string
    enable: string
    revokeSessions: string
    disableConfirm: string
    enableConfirm: string
    revokeSessionsConfirm: string
    lastAuthenticated: string
    authMethods: string
    workspaces: string
    platformRoles: string
    workspaceMemberships: string
    status: string
    deactivate: string
    reactivate: string
    deactivateConfirm: string
    reactivateConfirm: string
    deactivateSuccess: string
    reactivateSuccess: string
    deactivateError: string
    reactivateError: string
    active: string
    deactivated: string
    suspended: string
  }
  audit: {
    title: string
    eventId: string
    occurredAt: string
    operator: string
    systemBootstrap: string
    action: string
    targetType: string
    targetId: string
    result: string
    reason: string
    filterByAction: string
    allResults: string
    results: { succeeded: string; rejected: string; failed: string }
  }
  governance: {
    title: string
    reportId: string
    workspace: string
    assetId: string
    reportedBy: string
    reason: string
    status: string
    reportedAt: string
    reviewedAt: string
    reviewer: string
    rejectionReason: string
    reporterEmail: string
    mediaUrl: string
    filterByStatus: string
    allStatuses: string
    approve: string
    reject: string
    approveConfirm: string
    rejectConfirm: string
    noAssetStatus: string
    assetStatus: {
      active: string
      suspended: string
      deleted: string
    }
    statuses: {
      REPORTED: string
      APPROVED: string
      DISMISSED: string
    }
  }
  operators: {
    title: string
    assignRole: string
    revokeRole: string
    confirmAssign: string
    confirmRevoke: string
  }
  configuration: {
    title: string
    currentMode: string
    changeTo: string
    changeConfirm: string
    changeSuccess: string
  }
  system: {
    backendBuild: string
    backendVersion: string
    backendRevision: string
    backendBuiltAt: string
    backendUnavailable: string
  }
  notifications: {
    title: string
    channel: string
    template: string
    recipient: string
    error: string
    retry: string
    retryConfirm: string
    retrySuccess: string
    retryNotEligible: string
    empty: string
    allStatuses: string
    allChannels: string
    filterStatus: string
    filterChannel: string
    statuses: { pending: string; sent: string; failed: string }
  }
  directInvitations: {
    title: string
    subtitle: string
    form: {
      title: string
      emailPlaceholder: string
      target: string
      targetExisting: string
      targetNew: string
      workspaceId: string
      workspaceIdPlaceholder: string
      submit: string
      emailInvalid: string
    }
    success: {
      title: string
      id: string
      expiresAt: string
      revoke: string
      resend: string
      readOnlyNotice: string
      createdAnnouncement: string
    }
    revokeDialog: {
      title: string
      message: string
      confirm: string
    }
    list: {
      title: string
      search: string
      statusFilter: string
      allStatuses: string
      target: string
      expiresAt: string
      empty: string
      statuses: { active: string; accepted: string; expired: string; revoked: string }
      targets: { existingWorkspace: string; newWorkspace: string }
    }
  }
  errors: {
    PLATFORM_ACCESS_DENIED: string
    WAITLIST_ENTRY_NOT_FOUND: string
    WAITLIST_ENTRY_ALREADY_CONVERTED: string
    WAITLIST_ENTRY_ALREADY_CANCELLED: string
    INVITATION_NOT_FOUND: string
    INVITATION_ALREADY_ACTIVE: string
    INVITATION_RATE_LIMIT_EXCEEDED: string
    INVITATION_VERSION_CONFLICT: string
    OPTIMISTIC_LOCK_CONFLICT: string
    INTERNAL_ERROR: string
    NOTIFICATION_NOT_RETRYABLE: string
    IDEMPOTENCY_KEY_REUSED: string
  }
}
