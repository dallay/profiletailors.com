export default {
  title: 'Acepta tu invitación',
  description:
    'Haz clic abajo para aceptar la invitación y unirte a tu espacio de trabajo de la beta privada.',
  signIn: 'Iniciar sesión',
  submit: 'Aceptar invitación',
  submitting: 'Aceptando…',
  accepted: 'Invitación aceptada.',
  workspaceReady: 'Cargando tu espacio de trabajo…',
  redirecting: 'Redirigiendo a tu espacio de trabajo…',
  checkingAvailability: 'Comprobando disponibilidad de aceptación de invitaciones…',
  unavailableTitle: 'La aceptación de invitaciones no está disponible',
  unavailableMessage:
    'No podemos aceptar invitaciones en este momento. Inténtalo de nuevo más tarde.',
  errors: {
    invalid: 'Este enlace de invitación ya no es válido. Solicita una nueva invitación.',
    expired: 'Este enlace de invitación ha expirado. Solicita una nueva invitación.',
    revoked: 'Este enlace de invitación fue revocado. Solicita una nueva invitación.',
    alreadyConsumed: 'Esta invitación ya fue utilizada.',
    replayed: 'Esta invitación ya fue utilizada.',
    emailMismatch: 'Inicia sesión con el correo invitado para aceptar esta invitación.',
    notAcceptable: 'Este enlace de invitación ya no es válido o ya fue utilizado.',
    notFound: 'No encontramos esta invitación. Puede haber sido revocada o ya aceptada.',
    signInAgain:
      'Tu invitación fue aceptada. Vuelve a iniciar sesión con Keycloak para abrir tu espacio de trabajo.',
    requiresLogin: 'Inicia sesión en tu cuenta para aceptar esta invitación.',
    rateLimited: 'Demasiados intentos. Espera un momento antes de volver a intentarlo.',
    missingToken: 'Al enlace de invitación le falta el token. Usa el enlace original del correo.',
    generic: 'No pudimos aceptar la invitación en este momento. Inténtalo de nuevo.',
  },
} as const
