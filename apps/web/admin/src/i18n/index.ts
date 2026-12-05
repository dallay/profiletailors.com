import type { MessageSchema } from './types'

type LocalePair = readonly [english: string, spanish: string]
type LocaleTree = { readonly [key: string]: LocalePair | LocaleTree }
type Resolved<T> = { [K in keyof T]: T[K] extends LocalePair ? string : Resolved<T[K]> }

const locales = {
  nav: {
    dashboard: ['Dashboard', 'Panel'],
    waitlist: ['Waitlist', 'Lista de espera'],
    directInvitations: ['Direct Invitations', 'Invitaciones directas'],
    users: ['Users', 'Usuarios'],
    audit: ['Audit', 'Auditoría'],
    overview: ['Overview', 'Resumen'],
    notifications: ['Notifications', 'Notificaciones'],
    governance: ['Governance', 'Gobernanza'],
    configuration: ['Configuration', 'Configuración'],
    platformAdministration: [
      'Platform administration navigation',
      'Navegación de administración de plataforma',
    ],
    openNavigation: ['Open navigation', 'Abrir navegación'],
    groups: {
      operations: ['Operations', 'Operaciones'],
      observability: ['Observability', 'Observabilidad'],
      trust: ['Trust & Safety', 'Confianza y seguridad'],
      system: ['System', 'Sistema'],
    },
  },
  planned: {
    message: [
      'This area is planned and not yet available.',
      'Esta área está planificada y aún no está disponible.',
    ],
  },
  common: {
    loading: ['Loading...', 'Cargando...'],
    error: ['An error occurred.', 'Ocurrió un error.'],
    noData: ['No data available.', 'No hay datos disponibles.'],
    confirm: ['Confirm', 'Confirmar'],
    cancel: ['Cancel', 'Cancelar'],
    save: ['Save', 'Guardar'],
    close: ['Close', 'Cerrar'],
    actions: ['Actions', 'Acciones'],
    status: ['Status', 'Estado'],
    email: ['Email', 'Correo electrónico'],
    createdAt: ['Created', 'Creado'],
    updatedAt: ['Updated', 'Actualizado'],
    page: ['Page', 'Página'],
    of: ['of', 'de'],
    next: ['Next', 'Siguiente'],
    previous: ['Previous', 'Anterior'],
    yes: ['Yes', 'Sí'],
    no: ['No', 'No'],
    back: ['Back', 'Volver'],
    retry: ['Retry', 'Reintentar'],
    sourceCode: ['Source code', 'Código fuente'],
  },
  auth: {
    signIn: ['Sign In', 'Iniciar sesión'],
    signOut: ['Sign Out', 'Cerrar sesión'],
    platformAdmin: ['Platform Administration', 'Administración de plataforma'],
    adminSsoDescription: [
      'Continue to secure administrator sign-in. Admin access requires password and one-time code verification.',
      'Continúa con el acceso seguro de administración. El acceso requiere contraseña y verificación con un código de un solo uso.',
    ],
    email: ['Email', 'Correo electrónico'],
    passwordLabel: ['Password', 'Contraseña'],
    emailRequired: ['Enter your email address.', 'Introduce tu correo electrónico.'],
    emailInvalid: ['Enter a valid email address.', 'Introduce un correo electrónico válido.'],
    passwordRequired: ['Enter your password.', 'Introduce tu contraseña.'],
    invalidCredentials: [
      'The email or password is incorrect.',
      'El correo electrónico o la contraseña no son correctos.',
    ],
    loginIdentityError: [
      'We could not verify your account. Contact support for help signing in.',
      'No pudimos verificar tu cuenta. Ponte en contacto con el equipo de soporte para iniciar sesión.',
    ],
    loginEligibilityError: [
      'This account cannot sign in here. Contact support if you need access.',
      'Esta cuenta no puede iniciar sesión aquí. Ponte en contacto con el equipo de soporte si necesitas acceso.',
    ],
    loginAccessDenied: [
      'Sign-in was denied. Try again or contact support if you need access.',
      'Se denegó el inicio de sesión. Inténtalo de nuevo o ponte en contacto con el equipo de soporte si necesitas acceso.',
    ],
    loginError: [
      'Unable to sign in. Please try again.',
      'No se pudo iniciar sesión. Inténtalo de nuevo.',
    ],
    signingIn: ['Signing in…', 'Iniciando sesión…'],
    show: ['Show', 'Mostrar'],
    hide: ['Hide', 'Ocultar'],
    showPassword: ['Show password', 'Mostrar contraseña'],
    hidePassword: ['Hide password', 'Ocultar contraseña'],
    accessDenied: ['Access Denied', 'Acceso denegado'],
    accessDeniedMessage: [
      'You do not have the required platform role to access this area.',
      'No tienes el rol de plataforma necesario para acceder a esta área.',
    ],
    notAuthenticated: [
      'You must be signed in to access this page.',
      'Debes iniciar sesión para acceder a esta página.',
    ],
  },
  bootstrap: {
    title: ['Set Up Platform Access', 'Configurar acceso a la plataforma'],
    description: [
      'Sign in with Keycloak and accept the current Terms to link your platform owner account.',
      'Inicia sesión con Keycloak y acepta los Términos actuales para vincular tu cuenta de propietario de la plataforma.',
    ],
    loading: ['Loading requirements…', 'Cargando requisitos…'],
    requirementsUnavailable: [
      'Bootstrap is unavailable. Try again later.',
      'La configuración inicial no está disponible. Inténtalo más tarde.',
    ],
    signInPrompt: [
      'Continue with Keycloak to verify your operator identity before claiming this bootstrap invitation.',
      'Continúa con Keycloak para verificar tu identidad de operador antes de canjear esta invitación de configuración inicial.',
    ],
    signInAction: ['Continue with Keycloak', 'Continuar con Keycloak'],
    verifiedAccount: [
      'Verified Keycloak account: {email}',
      'Cuenta de Keycloak verificada: {email}',
    ],
    termsVersion: ['Current Terms version: {version}', 'Versión actual de los Términos: {version}'],
    termsAcceptance: [
      'I have reviewed and accept the current Terms of Service.',
      'He revisado y acepto los Términos del Servicio actuales.',
    ],
    submit: ['Complete Platform Setup', 'Completar configuración'],
    submitting: ['Completing setup…', 'Completando configuración…'],
    unavailable: [
      'Invitation unavailable. Check the link or ask the operator for a new one.',
      'La invitación no está disponible. Revisa el enlace o solicita uno nuevo al operador.',
    ],
    genericError: [
      'Unable to complete setup. Try again later.',
      'No se pudo completar la configuración. Inténtalo más tarde.',
    ],
    invitationRequired: [
      'Open your one-use bootstrap invitation link to set up platform access. If you already completed setup, sign in from the admin login page.',
      'Abre tu enlace de invitación de un solo uso para configurar el acceso a la plataforma. Si ya completaste la configuración, inicia sesión desde la página de acceso de administración.',
    ],
    goToSignIn: ['Go to Admin Sign In', 'Ir al acceso de administración'],
    tokenStorageUnavailable: [
      'Allow session storage in your browser, then reopen your invitation link before signing in.',
      'Permite el almacenamiento de sesión en tu navegador y vuelve a abrir el enlace de invitación antes de iniciar sesión.',
    ],
    signInAgain: [
      'Setup is complete. Sign in again with Keycloak to open the admin dashboard.',
      'La configuración está completa. Vuelve a iniciar sesión con Keycloak para abrir el panel de administración.',
    ],
    completed: [
      'Platform owner access is configured and linked to your Keycloak account.',
      'El acceso de propietario de la plataforma quedó configurado y vinculado a tu cuenta de Keycloak.',
    ],
    openDashboard: ['Open Admin Dashboard', 'Abrir panel de administración'],
  },
  dashboard: {
    title: ['Dashboard', 'Panel'],
    subtitle: [
      'A live view of early-access operations.',
      'Estado actual de las operaciones de acceso anticipado.',
    ],
    waitlistOverview: ['Waitlist overview', 'Resumen de lista de espera'],
    invitationHealth: ['Invitation health', 'Estado de invitaciones'],
    systemHealth: ['Delivery & activity', 'Entregas y actividad'],
    pendingEntries: ['Pending Entries', 'Pendientes'],
    invitedEntries: ['Invited', 'Invitados'],
    convertedEntries: ['Converted', 'Convertidos'],
    cancelledEntries: ['Cancelled', 'Cancelados'],
    activeInvitations: ['Active Invitations', 'Invitaciones activas'],
    expiringIn24h: ['Expiring in 24h', 'Vencen en 24h'],
    expiringIn7d: ['Expiring in 7 days', 'Vencen en 7 días'],
    failedDeliveries: ['Failed Deliveries', 'Entregas fallidas'],
    registrationsInPeriod: ['Registrations (period)', 'Registros (período)'],
    period: ['Period', 'Período'],
    days: ['{n} days', '{n} días'],
  },
  waitlist: {
    title: ['Waitlist', 'Lista de espera'],
    entryId: ['Entry ID', 'ID de entrada'],
    joinedAt: ['Joined', 'Unido'],
    invitedAt: ['Invited', 'Invitado'],
    convertedAt: ['Converted', 'Convertido'],
    cancelledAt: ['Cancelled', 'Cancelado'],
    source: ['Source', 'Origen'],
    locale: ['Locale', 'Idioma'],
    invite: ['Invite', 'Invitar'],
    resend: ['Resend Invitation', 'Reenviar invitación'],
    revoke: ['Revoke Invitation', 'Revocar invitación'],
    cancel: ['Cancel Entry', 'Cancelar entrada'],
    inviteConfirmTitle: ['Invite candidate?', '¿Invitar candidato?'],
    inviteConfirmMessage: [
      'An invitation will be sent to {email}. It will expire in {days} days.',
      'Se enviará una invitación a {email}. Vencerá en {days} días.',
    ],
    inviteActionMessage: ['Send an invitation to {email}?', '¿Enviar una invitación a {email}?'],
    cancelConfirmTitle: ['Cancel waitlist entry?', '¿Cancelar entrada de lista de espera?'],
    cancelConfirmMessage: [
      'This will cancel the entry for {email} and revoke any active invitation. This operation is not reversible.',
      'Se cancelará la entrada de {email} y se revocará cualquier invitación activa. Esta operación es irreversible.',
    ],
    cancelReason: ['Reason', 'Motivo'],
    cancelReasonRequired: ['A reason is required.', 'Se requiere un motivo.'],
    revokeConfirmTitle: ['Revoke invitation?', '¿Revocar invitación?'],
    revokeConfirmMessage: [
      'The active invitation for {email} will be revoked. The waitlist entry will remain invited.',
      'Se revocará la invitación activa de {email}. La entrada permanecerá como invitada.',
    ],
    entries: ['Waitlist entries', 'Entradas de la lista de espera'],
    empty: [
      'No entries match the current filters.',
      'Ninguna entrada coincide con los filtros actuales.',
    ],
    invitationHistory: ['Invitation History', 'Historial de invitaciones'],
    consentDetails: ['Consent Details', 'Detalles de consentimiento'],
    earlyAccessConsent: ['Early Access Consent', 'Consentimiento de acceso anticipado'],
    marketingConsent: ['Marketing Consent', 'Consentimiento marketing'],
    consentVersion: ['Consent Version', 'Versión de consentimiento'],
    metadata: ['Metadata', 'Metadatos'],
    resendDialog: {
      title: ['Resend Invitation', 'Reenviar invitación'],
      message: ['Resend invitation to {email}?', '¿Reenviar invitación a {email}?'],
    },
    bulkInvite: ['Invite selected ({count})', 'Invitar seleccionados ({count})'],
    bulkSelect: ['Select {email}', 'Seleccionar {email}'],
    bulkSelectAll: ['Select all entries', 'Seleccionar todas las entradas'],
    bulkResults: ['Bulk invite results', 'Resultados de la invitación masiva'],
    bulkSummary: [
      '{invited} invited · {skipped} skipped · {failed} failed',
      '{invited} invitados · {skipped} omitidos · {failed} fallidos',
    ],
    bulkTooMany: [
      'Select up to {max} entries at a time',
      'Selecciona hasta {max} entradas a la vez',
    ],
    statuses: {
      pending: ['Pending', 'Pendiente'],
      invited: ['Invited', 'Invitado'],
      converted: ['Converted', 'Convertido'],
      cancelled: ['Cancelled', 'Cancelado'],
    },
    filters: {
      status: ['Filter by status', 'Filtrar por estado'],
      search: ['Search by email', 'Buscar por correo'],
      all: ['All statuses', 'Todos los estados'],
      waitlistKey: ['Waitlist key', 'Clave de lista'],
      joinedFrom: ['Joined from', 'Inscrito desde'],
      joinedTo: ['Joined to', 'Inscrito hasta'],
      invitedFrom: ['Invited from', 'Invitado desde'],
      invitedTo: ['Invited to', 'Invitado hasta'],
      advanced: ['More filters', 'Más filtros'],
    },
  },
  users: {
    title: ['Users', 'Usuarios'],
    empty: ['No users match this search.', 'Ningún usuario coincide con esta búsqueda.'],
    principalId: ['Principal ID', 'ID de principal'],
    displayName: ['Name', 'Nombre'],
    principalType: ['Type', 'Tipo'],
    accountState: ['Account state', 'Estado de cuenta'],
    accountStates: {
      active: ['Active', 'Activo'],
      disabled: ['Disabled', 'Deshabilitado'],
    },
    verificationState: ['Verification state', 'Estado de verificación'],
    disable: ['Disable account', 'Deshabilitar cuenta'],
    enable: ['Enable account', 'Habilitar cuenta'],
    revokeSessions: ['Revoke sessions', 'Revocar sesiones'],
    disableConfirm: [
      'Disable this account and revoke all active sessions?',
      '¿Deshabilitar esta cuenta y revocar todas las sesiones activas?',
    ],
    enableConfirm: ['Enable this account?', '¿Habilitar esta cuenta?'],
    revokeSessionsConfirm: [
      'Revoke all active sessions for this account?',
      '¿Revocar todas las sesiones activas de esta cuenta?',
    ],
    lastAuthenticated: ['Last Authenticated', 'Último acceso'],
    authMethods: ['Auth Methods', 'Métodos de autenticación'],
    workspaces: ['Workspaces', 'Espacios de trabajo'],
    platformRoles: ['Platform Roles', 'Roles de plataforma'],
    workspaceMemberships: ['Workspace memberships', 'Membresías de espacios de trabajo'],
    status: ['Status', 'Estado'],
    deactivate: ['Deactivate', 'Desactivar'],
    reactivate: ['Reactivate', 'Reactivar'],
    deactivateConfirm: [
      'Deactivate this user? They will lose access immediately.',
      '¿Desactivar este usuario? Perderá acceso inmediatamente.',
    ],
    reactivateConfirm: [
      'Reactivate this user? They will regain access.',
      '¿Reactivar este usuario? Recobrará el acceso.',
    ],
    deactivateSuccess: ['User deactivated.', 'Usuario desactivado.'],
    reactivateSuccess: ['User reactivated.', 'Usuario reactivado.'],
    deactivateError: ['Failed to deactivate user.', 'Error al desactivar usuario.'],
    reactivateError: ['Failed to reactivate user.', 'Error al reactivar usuario.'],
    active: ['Active', 'Activo'],
    deactivated: ['Deactivated', 'Desactivado'],
    suspended: ['Suspended', 'Suspendido'],
  },
  audit: {
    title: ['Audit Events', 'Eventos de auditoría'],
    eventId: ['Event ID', 'ID de evento'],
    occurredAt: ['Occurred At', 'Ocurrido el'],
    operator: ['Operator', 'Operador'],
    systemBootstrap: ['System (bootstrap)', 'Sistema (configuración inicial)'],
    action: ['Action', 'Acción'],
    targetType: ['Target Type', 'Tipo de objetivo'],
    targetId: ['Target ID', 'ID de objetivo'],
    result: ['Result', 'Resultado'],
    reason: ['Reason', 'Motivo'],
    filterByAction: ['Filter by action', 'Filtrar por acción'],
    allResults: ['All results', 'Todos los resultados'],
    results: {
      succeeded: ['Succeeded', 'Exitoso'],
      rejected: ['Rejected', 'Rechazado'],
      failed: ['Failed', 'Fallido'],
    },
  },
  governance: {
    title: ['Takedown Governance', 'Gobernanza de Takedown'],
    reportId: ['Report ID', 'ID del Informe'],
    workspace: ['Workspace', 'Espacio de trabajo'],
    assetId: ['Asset ID', 'ID del Recurso'],
    reportedBy: ['Reported By', 'Reportado Por'],
    reason: ['Reason', 'Motivo'],
    status: ['Status', 'Estado'],
    reportedAt: ['Reported At', 'Fecha de Informe'],
    reviewedAt: ['Reviewed At', 'Fecha de Revisión'],
    reviewer: ['Reviewer', 'Revisor'],
    rejectionReason: ['Rejection Reason', 'Motivo del Rechazo'],
    reporterEmail: ['Reporter Email', 'Correo del Reportador'],
    mediaUrl: ['Media URL', 'URL del Medio'],
    filterByStatus: ['Filter by status', 'Filtrar por estado'],
    allStatuses: ['All statuses', 'Todos los estados'],
    approve: ['Approve Takedown', 'Aprobar Takedown'],
    reject: ['Reject Report', 'Rechazar Informe'],
    approveConfirm: ['Approve this takedown request?', '¿Aprobar esta solicitud de takedown?'],
    rejectConfirm: ['Reject this report?', '¿Rechazar este informe?'],
    noAssetStatus: ['No asset status available', 'Estado del recurso no disponible'],
    assetStatus: {
      active: ['Active', 'Activo'],
      suspended: ['Suspended', 'Suspendido'],
      deleted: ['Deleted', 'Eliminado'],
    },
    statuses: {
      REPORTED: ['Reported', 'Reportado'],
      APPROVED: ['Approved', 'Aprobado'],
      DISMISSED: ['Dismissed', 'Rechazado'],
    },
  },
  operators: {
    title: ['Operators', 'Operadores'],
    assignRole: ['Assign Role', 'Asignar rol'],
    revokeRole: ['Revoke Role', 'Revocar rol'],
    confirmAssign: [
      'Assign platform role {role} to {email}?',
      '¿Asignar rol de plataforma {role} a {email}?',
    ],
    confirmRevoke: [
      'Revoke platform role {role} from {email}? This takes effect immediately.',
      '¿Revocar rol de plataforma {role} de {email}? Tendrá efecto inmediato.',
    ],
  },
  configuration: {
    title: ['Registration Mode', 'Modo de registro'],
    currentMode: ['Current mode', 'Modo actual'],
    changeTo: ['Change mode', 'Cambiar modo'],
    changeConfirm: [
      'Change the registration mode to {mode}? This takes effect immediately.',
      '¿Cambiar el modo de registro a {mode}? Esto tiene efecto inmediato.',
    ],
    changeSuccess: ['Registration mode updated.', 'Modo de registro actualizado.'],
  },
  notifications: {
    title: ['Notifications', 'Notificaciones'],
    channel: ['Channel', 'Canal'],
    template: ['Template', 'Plantilla'],
    recipient: ['Recipient', 'Destinatario'],
    error: ['Error', 'Error'],
    retry: ['Retry', 'Reintentar'],
    retryConfirm: [
      'Retry delivery to {recipient}? A new attempt will be scheduled.',
      '¿Reintentar la entrega a {recipient}? Se programará un nuevo intento.',
    ],
    retrySuccess: ['Retry scheduled.', 'Reintento programado.'],
    retryNotEligible: [
      'This notification cannot be retried from Back Office.',
      'Esta notificación no se puede reintentar desde Back Office.',
    ],
    empty: [
      'No notifications match the current filters.',
      'Ninguna notificación coincide con los filtros actuales.',
    ],
    allStatuses: ['All statuses', 'Todos los estados'],
    allChannels: ['All channels', 'Todos los canales'],
    filterStatus: ['Filter by status', 'Filtrar por estado'],
    filterChannel: ['Filter by channel', 'Filtrar por canal'],
    statuses: {
      pending: ['Pending', 'Pendiente'],
      sent: ['Sent', 'Enviada'],
      failed: ['Failed', 'Fallida'],
    },
  },
  directInvitations: {
    title: ['Direct Invitations', 'Invitaciones directas'],
    subtitle: [
      'Issue or revoke invitations independently of the waitlist.',
      'Emite o revoca invitaciones de forma independiente de la lista de espera.',
    ],
    form: {
      title: ['Create a direct invitation', 'Crear una invitación directa'],
      emailPlaceholder: ["name{'@'}example.com", "nombre{'@'}ejemplo.com"],
      target: ['Target workspace', 'Espacio de trabajo de destino'],
      targetExisting: ['Existing workspace', 'Espacio de trabajo existente'],
      targetNew: ['New workspace', 'Nuevo espacio de trabajo'],
      workspaceId: ['Workspace ID', 'ID del espacio de trabajo'],
      workspaceIdPlaceholder: [
        '550e8400-e29b-41d4-a716-446655440000',
        '550e8400-e29b-41d4-a716-446655440000',
      ],
      submit: ['Create invitation', 'Crear invitación'],
      emailInvalid: ['Enter a valid email address.', 'Introduce un correo electrónico válido.'],
    },
    success: {
      title: ['Invitation created', 'Invitación creada'],
      id: ['Invitation ID', 'ID de la invitación'],
      expiresAt: ['Expires at', 'Vence'],
      revoke: ['Revoke invitation', 'Revocar invitación'],
      resend: ['Resend invitation', 'Reenviar invitación'],
      readOnlyNotice: [
        'You do not have permission to revoke this invitation.',
        'No tienes permiso para revocar esta invitación.',
      ],
      createdAnnouncement: [
        'Direct invitation created successfully.',
        'Invitación directa creada correctamente.',
      ],
    },
    revokeDialog: {
      title: ['Revoke invitation?', '¿Revocar invitación?'],
      message: [
        'The active invitation for {email} will be revoked immediately. This action cannot be undone.',
        'La invitación activa de {email} se revocará de inmediato. Esta acción no se puede deshacer.',
      ],
      confirm: ['Revoke invitation', 'Revocar invitación'],
    },
    list: {
      title: ['Existing invitations', 'Invitaciones existentes'],
      search: ['Search by email', 'Buscar por correo electrónico'],
      statusFilter: ['Filter by status', 'Filtrar por estado'],
      allStatuses: ['All statuses', 'Todos los estados'],
      target: ['Target', 'Destino'],
      expiresAt: ['Expires', 'Vence'],
      empty: [
        'No invitations match the current filters.',
        'Ninguna invitación coincide con los filtros actuales.',
      ],
      statuses: {
        active: ['Active', 'Activa'],
        accepted: ['Accepted', 'Aceptada'],
        expired: ['Expired', 'Vencida'],
        revoked: ['Revoked', 'Revocada'],
      },
      targets: {
        existingWorkspace: ['Existing workspace', 'Espacio de trabajo existente'],
        newWorkspace: ['New workspace', 'Nuevo espacio de trabajo'],
      },
    },
  },
  errors: {
    PLATFORM_ACCESS_DENIED: [
      'You do not have permission to perform this action.',
      'No tienes permiso para realizar esta acción.',
    ],
    WAITLIST_ENTRY_NOT_FOUND: [
      'Waitlist entry not found.',
      'Entrada de lista de espera no encontrada.',
    ],
    WAITLIST_ENTRY_ALREADY_CONVERTED: [
      'This entry has already been converted.',
      'Esta entrada ya fue convertida.',
    ],
    WAITLIST_ENTRY_ALREADY_CANCELLED: [
      'This entry has already been cancelled.',
      'Esta entrada ya fue cancelada.',
    ],
    INVITATION_NOT_FOUND: ['Invitation not found.', 'Invitación no encontrada.'],
    INVITATION_ALREADY_ACTIVE: [
      'An active invitation already exists for this entry.',
      'Ya existe una invitación activa para esta entrada.',
    ],
    INVITATION_RATE_LIMIT_EXCEEDED: [
      'Resend rate limit exceeded. Please try again later.',
      'Se superó el límite de reenvíos. Inténtalo de nuevo más tarde.',
    ],
    INVITATION_VERSION_CONFLICT: [
      'This invitation was modified by another operator. Reload and retry.',
      'Esta invitación fue modificada por otro operador. Recarga e inténtalo de nuevo.',
    ],
    OPTIMISTIC_LOCK_CONFLICT: [
      'The invitation changed while you were acting on it. Reload and retry.',
      'La invitación cambió mientras actuabas sobre ella. Recarga e inténtalo de nuevo.',
    ],
    INTERNAL_ERROR: [
      'An internal error occurred. Please try again.',
      'Ocurrió un error interno. Por favor, inténtalo de nuevo.',
    ],
    NOTIFICATION_NOT_RETRYABLE: [
      'This notification cannot be retried from Back Office.',
      'Esta notificación no se puede reintentar desde Back Office.',
    ],
    IDEMPOTENCY_KEY_REUSED: [
      'This retry was already submitted. Reload and try again.',
      'Este reintento ya se envió. Recarga e inténtalo de nuevo.',
    ],
  },
  system: {
    backendBuild: ['Backend build', 'Versión del backend'],
    backendVersion: ['Version', 'Versión'],
    backendRevision: ['Revision', 'Revisión'],
    backendBuiltAt: ['Built', 'Compilado'],
    backendUnavailable: [
      'Backend build information unavailable',
      'Información de compilación no disponible',
    ],
  },
} as const satisfies LocaleTree

function isLocalePair(value: LocalePair | LocaleTree): value is LocalePair {
  return Array.isArray(value)
}

function resolveLocale<T extends LocaleTree>(tree: T, language: 0 | 1): Resolved<T> {
  const resolved = Object.fromEntries(
    Object.entries(tree).map(([key, value]) => [
      key,
      isLocalePair(value) ? value[language] : resolveLocale(value, language),
    ]),
  )
  return resolved as Resolved<T>
}

export const en = resolveLocale(locales, 0) satisfies MessageSchema
export const es = resolveLocale(locales, 1) satisfies MessageSchema
export const messages = { en, es }
