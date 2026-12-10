// src/i18n/es.ts
export const es = {
  nav: {
    name: 'Profile Tailors',
    langSwitch: 'EN',
    langSwitchLabel: 'EN — Cambiar a inglés',
    product: 'Producto',
    how: 'Cómo funciona',
    changelog: 'Cambios',
    join: 'Unirme',
  },
  hero: {
    label: 'LINKEDIN · ACCESO ANTICIPADO',
    headline: 'Planifica LinkedIn con intención.\nPublica cuando esté listo.',
    sub: 'Un calendario para freelance y consultores que publican en LinkedIn a propósito. Datos en la UE. Sin una suite de 12 redes.',
    status: 'Hace falta JavaScript para unirte a la lista de espera.',
    previewCaption: 'Espacio de planificación de ejemplo. La publicación sigue restringida.',
    caveat: 'La publicación en LinkedIn abre tras la validación.',
    roadmap:
      'Hoja de ruta: publicación en LinkedIn tras la validación, luego Threads. Instagram solo cuando Threads funcione.',
    demoLink: 'Ver un espacio de ejemplo — no se publica nada.',
  },
  demo: {
    title: 'Un espacio de ejemplo, antes de unirte',
    intro: 'Tres borradores de ejemplo para LinkedIn, tal como se ven en el espacio.',
    sampleNote: 'Datos de ejemplo — aquí no se publica nada.',
    viewDraft: 'Ver borrador',
    hideDraft: 'Ocultar borrador',
    statusDraft: 'Borrador',
    statusReady: 'Listo',
    statusScheduled: 'Programado',
    posts: [
      {
        title: 'Precio sin discurso',
        hook: 'La mayoría de las propuestas esconden el precio hasta la última diapositiva. Yo lo pongo primero, y este es el motivo.',
        body: 'La mayoría de las propuestas esconden el precio hasta la última diapositiva.\n\nYo lo pongo primero. Si el precio descarta el proyecto, lo descubrimos en el minuto uno en vez de en la tercera semana.\n\nFiltra clientes que valoran el trabajo, no la negociación.',
      },
      {
        title: 'Notas de cliente, un post',
        hook: 'Una llamada con un cliente, un post. Las notas ya eran el borrador.',
        body: 'Una llamada con un cliente, un post.\n\nLas notas ya eran el borrador: la objeción, la solución y el resultado. Solo tuve que quitar la jerga y dejar los números.\n\nSi ya tomas notas, ya tienes el post de la semana que viene.',
      },
      {
        title: 'Resumen semanal',
        hook: 'Cinco cosas que envié, leí o arreglé esta semana, en un solo lugar.',
        body: 'Cinco cosas de esta semana:\n\n1. Publiqué la nueva vista de programación.\n2. Arreglé el borrador que perdía sus archivos.\n3. Leí un artículo largo sobre el alcance en LinkedIn, merece la pena.\n4. Dije que no a un proyecto que no encajaba.\n5. Reservé los posts de la semana que viene el lunes, no el viernes.\n\nLas semanas pequeñas se acumulan.',
      },
    ],
  },
  features: {
    title: 'Un espacio que se lee de un vistazo',
    items: [
      {
        tag: 'Calendario',
        title: 'Semana, día y mes.',
        desc: 'Ve qué está planificado y qué se ha quedado atascado antes de publicar.',
      },
      {
        tag: 'Borradores',
        title: 'Escribe antes de publicar.',
        desc: 'Redacta y organiza en un solo sitio. Publica cuando LinkedIn esté conectado de verdad.',
      },
      {
        tag: 'LinkedIn primero',
        title: 'Una red, bien hecha.',
        desc: 'Las demás, solo cuando funcionen. Sin un panel de 12 redes el primer día.',
      },
    ],
  },
  scope: {
    title: 'Qué entra en el acceso anticipado',
    includedTitle: 'Sí',
    excludedTitle: 'No',
    included: [
      'Calendario en semana, día y mes',
      'Borradores y media en un solo espacio',
      'Publicación en LinkedIn cuando esté validada',
    ],
    excluded: [
      'Un generador de posts con IA',
      'Una suite de agencia el primer día',
      'Ocho redes, o precios inventados',
    ],
  },
  preview: {
    week: 'Semana',
    linkedin: 'LinkedIn',
    days: [
      { name: 'Lun', date: '21', time: '09:00 borrador', title: 'Precio sin discurso' },
      { name: 'Mar', date: '22' },
      { name: 'Mié', date: '23', time: '11:00 listo', title: 'Notas de cliente, un post' },
      { name: 'Jue', date: '24' },
      { name: 'Vie', date: '25', time: '08:00 programado', title: 'Resumen semanal' },
    ],
    editor: {
      label: 'Borrador',
      body: 'La mayoría de las herramientas te piden publicar en todas partes. Empezamos por la red donde ya escribes con cuidado.',
      count: '248 / 3000',
      status: 'Listo para programar',
    },
    pipeline: [
      { col: 'Borrador', items: ['Desglose de oferta', 'Nota de contratación'] },
      { col: 'Listo', items: ['Caso de cliente'] },
      { col: 'Programado', items: ['Resumen del viernes'] },
    ],
  },
  product: {
    title: 'El espacio, en tres vistas',
    items: [
      {
        title: 'Calendario',
        desc: 'La semana de un vistazo. Borradores junto a lo programado.',
      },
      {
        title: 'Editor',
        desc: 'Escribe el post de LinkedIn en el mismo sitio donde lo planificas.',
      },
      {
        title: 'Pipeline',
        desc: 'Borrador, listo, programado. Nada se esconde en un tablero de 12 columnas.',
      },
    ],
  },
  linkedin: {
    title: 'Por qué LinkedIn primero',
    body: 'Marca personal, freelance y pequeño negocio ya escriben aquí con criterio. Profile Tailors empieza donde ocurre ese trabajo. Otras redes llegan solo cuando la publicación esté demostrada.',
  },
  trust: {
    title: 'Prueba que ya es cierta',
    items: [
      {
        title: 'Datos en la UE',
        body: 'La instancia alojada corre en Frankfurt. El GDPR es estructural, no una línea del pie.',
      },
      {
        title: 'Código abierto',
        body: 'El software es AGPL-3.0. Autohospeda si quieres el código, no un candado.',
      },
      {
        title: 'Operador',
        body: 'Yuniel Acosta opera esta instancia. Hecho para quien publica en LinkedIn a propósito.',
      },
    ],
    githubLabel: 'Código en GitHub',
    githubHref: 'https://github.com/dallay/profiletailors.com',
  },
  faq: {
    title: 'Preguntas antes de unirte',
    items: [
      {
        q: '¿Cuándo abre el acceso anticipado?',
        a: 'Por oleadas. Te escribimos cuando empiece una. Todavía no hay fecha pública.',
      },
      {
        q: '¿Solo LinkedIn?',
        a: 'Sí, de momento. Otras redes se añaden solo cuando la publicación esté validada.',
      },
      {
        q: '¿Es gratis?',
        a: 'La instancia alojada es gratis durante el acceso anticipado. El precio no está decidido.',
      },
      {
        q: '¿Puedo autohospedarlo?',
        a: 'Sí. El código es AGPL-3.0. Tu relación de privacidad con tus usuarios la defines tú.',
      },
      {
        q: '¿Dónde se guardan los datos?',
        a: 'Aplicación y base de datos en Frankfurt, Alemania. CDN en el borde global de Cloudflare.',
      },
    ],
  },
  finalCta: {
    title: 'Únete a la lista',
    sub: 'El mismo formulario. Te escribimos cuando abra una oleada.',
  },
  footer: {
    changelogLabel: 'Cambios',
    copy: 'Profile Tailors. Lista de espera de acceso anticipado.',
    tagline: 'Un espacio LinkedIn-first para contenido deliberado.',
    versionBadge: 'v{version} ({shortSha})',
    legalLinks: [
      { label: 'Política de Privacidad', href: '/es/privacy/' },
      { label: 'Términos del Servicio', href: '/es/terms/' },
      { label: 'Política de Cookies', href: '/es/cookies/' },
      { label: 'Uso Aceptable', href: '/es/acceptable-use/' },
      { label: 'Accesibilidad', href: '/es/accessibility/' },
    ],
  },
  meta: {
    title: 'Planifica contenido de LinkedIn con intención — Profile Tailors',
    description:
      'Calendario para redactar, programar y revisar posts de LinkedIn. Únete a la lista. Acceso por oleadas. Datos en Frankfurt.',
  },
  legal: {
    publication: {
      unavailableTitle: 'Documento legal todavía no disponible',
      unavailableBody:
        'Este documento está sometido a verificación factual y revisión jurídica cualificada. No está vigente ni ha sido aprobado para su publicación. Profile Tailors no solicita que se acepte ni se confíe en una política borrador.',
      unavailableAction: 'Volver a la página de inicio',
      unavailableHref: '/es/',
    },
    privacy: {
      title: 'Pol\u00EDtica de Privacidad — Profile Tailors',
      description:
        'C\u00F3mo Profile Tailors trata tus datos personales en la instancia alojada, incluyendo qu\u00E9 recogemos y tus derechos bajo el RGPD.',
      lastUpdated: '22 de julio de 2026',
      section1: '1. Qui\u00E9n Opera Esta Instancia',
      section2: '2. Qu\u00E9 Datos Personales Recogemos',
      section3: '3. Por Qu\u00E9 Tratamos Tus Datos y Base Jur\u00EDdica',
      section4: '4. Con Qui\u00E9n Compartimos Tus Datos',
      section5: '5. Cu\u00E1nto Tiempo Conservamos Tus Datos',
      section6: '6. D\u00F3nde Se Tratan Tus Datos',
      section7: '7. Tus Derechos',
      section8: '8. Cookies y Almacenamiento del Navegador',
      section9: '9. Cambios en Esta Pol\u00EDtica',
      section10: '10. Contacto',
      intro:
        'Esta pol\u00EDtica describe c\u00F3mo el operador de esta instancia de Profile Tailors trata los datos personales cuando usas la aplicaci\u00F3n alojada disponible en este dominio. El software Profile Tailors se distribuye bajo la licencia AGPL-3.0; esta pol\u00EDtica se aplica a la instancia operada aqu\u00ED, no a despliegues autogestionados.\n\nSi operas tu propia instancia, tu relaci\u00F3n de privacidad con tus usuarios se rige por tus propias pol\u00EDticas.\n\nEsta pol\u00EDtica refleja la configuraci\u00F3n actual de esta instancia. Se actualizar\u00E1 si los servicios, proveedores o pr\u00E1cticas de datos cambian.',
      dataController:
        'Esta instancia es operada por una persona f\u00EDsica que act\u00FAa como responsable del tratamiento seg\u00FAn la legislaci\u00F3n de protecci\u00F3n de datos aplicable, que opera bajo el nombre de Profile Tailors. El operador determina los fines y medios del tratamiento para esta instancia.\n\nLa identidad y los datos de contacto del operador figuran en la Secci\u00F3n 10.\n\n**Relaci\u00F3n de encargado:** Cuando usas esta instancia para programar y publicar contenido en plataformas de terceros (como LinkedIn), t\u00FA determinas el contenido y la instrucci\u00F3n de publicaci\u00F3n. El operador trata ese contenido siguiendo tus instrucciones como encargado del tratamiento para ese fin concreto. Para el resto del tratamiento (gesti\u00F3n de cuentas, seguridad, operaci\u00F3n del servicio), el operador act\u00FAa como responsable.',
      dataCollected:
        'Cuando usas esta instancia, recogemos:\n\n- **Datos de cuenta:** direcci\u00F3n de correo electr\u00F3nico, nombre visible, avatar y contrase\u00F1a (almacenada como hash con sal).\n- **Datos de sesi\u00F3n:** tokens de autenticaci\u00F3n, tokens de refresco y registros de actividad de sesi\u00F3n.\n- **Datos de espacio y membres\u00EDa:** nombre del espacio, lista de miembros, roles y permisos.\n- **Conexiones de redes sociales:** tokens OAuth e identificadores de cuentas de plataformas conectadas (ej. LinkedIn).\n- **Contenido y archivos multimedia:** publicaciones, borradores, contenido programado, archivos subidos y metadatos de publicaci\u00F3n.\n- **Claves API y credenciales:** verificadores de claves API con hash, metadatos de credenciales y registros de acceso.\n- **Registros de auditor\u00EDa y seguridad:** direcciones IP, cadenas de agente de usuario, rutas de solicitud, marcas de tiempo y patrones de acceso.\n- **Datos de soporte y lista de espera:** correo electr\u00F3nico de registro, registros de consentimiento y cualquier comunicaci\u00F3n que nos env\u00EDes.\n\nNo recogemos intencionadamente categor\u00EDas especiales de datos (salud, biometr\u00EDa, opini\u00F3n pol\u00EDtica, etc.). No subas ese tipo de datos a esta instancia.',
      dataUsage:
        'Tratamos tus datos para estas finalidades:\n\n**Creaci\u00F3n de cuenta, autenticaci\u00F3n y seguridad** \u2014 Necesidad contractual (prestaci\u00F3n del servicio al que te has registrado).\n\n**Prestaci\u00F3n del servicio de programaci\u00F3n y publicaci\u00F3n de contenido** \u2014 Necesidad contractual.\n\n**Ejecuci\u00F3n de tus instrucciones de publicaci\u00F3n en plataformas de terceros (ej. LinkedIn)** \u2014 Tu instrucci\u00F3n (direcci\u00F3n responsable-encargado).\n\n**Seguridad del servicio, prevenci\u00F3n de abusos y respuesta a incidentes** \u2014 Inter\u00E9s leg\u00EDtimo (proteger el servicio y sus usuarios).\n\n**Comunicaciones sobre cambios del servicio, seguridad o soporte** \u2014 Necesidad contractual o inter\u00E9s leg\u00EDtimo.\n\n**Comunicaciones opcionales de marketing o lista de espera** \u2014 Tu consentimiento (obtenido por separado).\n\n**Mejora del servicio y anal\u00EDtica (no identificativa)** \u2014 Inter\u00E9s leg\u00EDtimo (mejorar el servicio).\n\nCuando nos basamos en inter\u00E9s leg\u00EDtimo, puedes oponerte. Cuando nos basamos en consentimiento, puedes retirarlo en cualquier momento.',
      dataSharing:
        'Compartimos tus datos \u00FAnicamente con estas categor\u00EDas de destinatarios:\n\n**Proveedores de infraestructura:**\n- **Cloudflare, Inc.** \u2014 red de distribuci\u00F3n de contenido, DNS y seguridad perimetral. Cloudflare act\u00FAa como encargado del tratamiento. Datos: direcci\u00F3n IP, metadatos de solicitud, contenido en cach\u00E9. Regi\u00F3n: red global.\n- **Oracle Cloud** \u2014 alojamiento de la aplicaci\u00F3n y base de datos PostgreSQL. Act\u00FAa como encargado del tratamiento. Datos: todos los datos almacenados o tratados por la aplicaci\u00F3n. Regi\u00F3n: Frankfurt, Alemania.\n\n**Plataformas integradas (cuando las usas):**\n- **LinkedIn** \u2014 cuando conectas una cuenta de LinkedIn, tu contenido y credenciales se comparten con LinkedIn como responsable independiente o encargado seg\u00FAn la operaci\u00F3n. Consulta la pol\u00EDtica de privacidad de LinkedIn para m\u00E1s detalles.\n\nNo vendemos tus datos personales. No compartimos datos con redes publicitarias, corredores de datos ni proveedores de anal\u00EDtica m\u00E1s all\u00E1 de lo descrito anteriormente.\n\nTodos los proveedores de infraestructura est\u00E1n sujetos a acuerdos de tratamiento de datos que les exigen proteger tus datos y tratarlos \u00FAnicamente siguiendo nuestras instrucciones.',
      dataRetention:
        'Conservamos tus datos durante estos per\u00EDodos:\n\n- **Datos de cuenta:** hasta que elimines tu cuenta o se produzca la baja.\n- **Tokens de sesi\u00F3n:** hasta 7 d\u00EDas (token de refresco) o hasta el cierre de sesi\u00F3n.\n- **Contenido y archivos multimedia:** hasta que los elimines o se d\u00E9 de baja tu cuenta.\n- **Contenido publicado:** permanece en la plataforma de destino seg\u00FAn la pol\u00EDtica de retenci\u00F3n de dicha plataforma.\n- **Credenciales OAuth:** hasta que desconectes la cuenta social o elimines tu cuenta de Profile Tailors.\n- **Registros de auditor\u00EDa:** hasta 90 d\u00EDas.\n- **Datos de lista de espera:** hasta que retires el consentimiento o la lista se cierre.\n- **Copias de seguridad:** conservadas hasta 30 d\u00EDas tras la eliminaci\u00F3n y luego borradas de forma segura.\n\nCuando eliminas tu cuenta, iniciamos la supresi\u00F3n de tus datos activos en un plazo de 30 d\u00EDas, salvo que debamos conservarlos por obligaciones legales (ej. registros fiscales, si aplica).',
      internationalTransfers:
        'Tus datos se tratan en estas ubicaciones:\n\n- **Aplicaci\u00F3n y base de datos:** Frankfurt, Alemania.\n- **CDN y red perimetral:** red global de Cloudflare (centros de datos en todo el mundo).\n- **Plataformas integradas:** servidores de LinkedIn (la ubicaci\u00F3n depende de tu regi\u00F3n y la infraestructura de LinkedIn).\n\nCuando los datos se transfieren desde tu pa\u00EDs de residencia a otro pa\u00EDs, garantizamos las salvaguardas adecuadas:\n- **UE/EEE a terceros pa\u00EDses:** Cl\u00E1usulas Contractuales Tipo (SCC) con los proveedores de infraestructura.\n- **LinkedIn:** Cl\u00E1usulas Contractuales Tipo (SCC) u otro mecanismo de transferencia reconocido adoptado por LinkedIn Ireland.\n- **Otras regiones:** mecanismos de transferencia aplicables seg\u00FAn la legislaci\u00F3n local.\n\nContacta con nosotros (Secci\u00F3n 10) para obtener una copia de las salvaguardas relevantes.',
      yourRights:
        'Seg\u00FAn tu jurisdicci\u00F3n, puedes tener los siguientes derechos sobre tus datos personales:\n\n- **Acceso:** solicitar una copia de los datos que tenemos sobre ti.\n- **Rectificaci\u00F3n:** corregir datos inexactos o incompletos.\n- **Supresi\u00F3n:** solicitar la eliminaci\u00F3n de tus datos, sujeto a obligaciones legales de conservaci\u00F3n.\n- **Limitaci\u00F3n:** limitar el tratamiento en determinadas circunstancias.\n- **Oposici\u00F3n:** oponerte al tratamiento basado en inter\u00E9s leg\u00EDtimo.\n- **Portabilidad:** recibir tus datos en un formato estructurado, de uso com\u00FAn y lectura mec\u00E1nica.\n- **Retirar el consentimiento:** cuando el tratamiento se basa en tu consentimiento.\n- **Presentar una reclamaci\u00F3n:** ante tu autoridad de protecci\u00F3n de datos local.\n\nPara ejercer cualquiera de estos derechos, cont\u00E1ctanos mediante los datos de la Secci\u00F3n 10. Responderemos en el plazo exigido por la legislaci\u00F3n aplicable.\n\nSi est\u00E1s en la UE/EEE, tambi\u00E9n tienes derecho a presentar una reclamaci\u00F3n ante tu autoridad de control competente.',
      cookies:
        'Esta instancia utiliza almacenamiento m\u00EDnimo en el navegador:\n\n**Estrictamente necesarias:**\n- `pt_refresh` \u2014 cookie HttpOnly para refresco de sesi\u00F3n (caducidad 7 d\u00EDas, Secure, SameSite=Lax). Se elimina al cerrar sesi\u00F3n.\n- `sidebar_state` \u2014 cookie de preferencia accesible mediante JavaScript para el estado de la barra lateral (caducidad 7 d\u00EDas).\n- **Almacenamiento local:** preferencia de tema (sitio de marketing), configuraci\u00F3n de idioma y tema (panel), espacio activo, estado del panel y borradores de publicaciones.\n\n**Anal\u00EDtica:**\n- No se utilizan cookies de publicidad, seguimiento o anal\u00EDtica por defecto. Ahrefs Web Analytics puede cargarse condicionalmente si el operador lo configura; su implementaci\u00F3n predeterminada no usa cookies ni identificadores persistentes.\n\n**Terceros:**\n- Cuando conectas una cuenta de LinkedIn, LinkedIn puede establecer sus propias cookies seg\u00FAn su pol\u00EDtica de cookies. No controlamos las cookies de LinkedIn.\n\nPuedes gestionar las cookies mediante la configuraci\u00F3n de tu navegador. Bloquear las cookies estrictamente necesarias puede afectar la funcionalidad del servicio.',
      policyChanges:
        'Podemos actualizar esta pol\u00EDtica cuando cambien nuestras pr\u00E1cticas de datos, se a\u00F1adan nuevas funciones o evolucionen los requisitos legales. Los cambios materiales se notificar\u00E1n a trav\u00E9s de la aplicaci\u00F3n o por correo electr\u00F3nico.\n\nLa versi\u00F3n actual est\u00E1 siempre disponible en `/es/privacy/`. El uso continuado tras un cambio constituye aceptaci\u00F3n de la pol\u00EDtica actualizada.',
      contact:
        'Para consultas de privacidad, solicitudes de derechos de los interesados o reclamaciones, contacta con el operador:\n\n**Yuniel Acosta** (que opera bajo el nombre de Profile Tailors)\nCorreo electr\u00F3nico: [contact@profiletailors.com](mailto:contact@profiletailors.com)\n\nSi est\u00E1s en la UE/EEE y no est\u00E1s satisfecho con nuestra respuesta, puedes presentar una reclamaci\u00F3n ante tu autoridad de protecci\u00F3n de datos local.',
    },
    terms: {
      title: 'T\u00E9rminos del Servicio — Profile Tailors',
      description:
        'T\u00E9rminos que rigen el uso de la instancia de Profile Tailors, incluyendo elegibilidad, uso aceptable y l\u00EDmites de responsabilidad.',
      lastUpdated: '22 de julio de 2026',
      section1: '1. Licencia del Software vs. Servicio Alojado',
      section2: '2. Cuentas y Elegibilidad',
      section3: '3. Uso Aceptable',
      section4: '4. Disponibilidad del Servicio y Soporte',
      section5: '5. Tu Contenido y Propiedad Intelectual',
      section6: '6. Integraciones de Terceros',
      section7: '7. Exenci\u00F3n de Garant\u00EDas y Limitaci\u00F3n de Responsabilidad',
      section8: '8. Suspensi\u00F3n y Terminaci\u00F3n',
      section9: '9. Ley Aplicable',
      section10: '10. Contacto',
      serviceDescription:
        '**Licencia del software.** El código fuente de Profile Tailors se distribuye bajo la GNU Affero General Public License v3.0 (AGPL-3.0). Si descargas, modificas o alojas el software, tus derechos y obligaciones se rigen por esa licencia. La licencia no prohíbe el uso comercial ni la competencia, sujeto a sus términos.\n\n**Instancia alojada.** Este documento regula tu uso de la instancia de Profile Tailors operada en este dominio (el \u201cServicio\u201d). Se aplica a esta instancia alojada y no restringe los derechos otorgados por AGPL-3.0 sobre el software. Este proyecto personal no ofrece actualmente un servicio SaaS comercial.\n\nAl crear una cuenta o usar el Servicio, aceptas estos términos. Si no estás de acuerdo, no uses el Servicio.',
      accountTerms:
        '**Elegibilidad.** Debes tener al menos 16 a\u00F1os (o la edad de consentimiento digital en tu pa\u00EDs) para usar el Servicio. Al crear una cuenta, confirmas que cumples este requisito.\n\n**Registro.** Al crear una cuenta, debes proporcionar informaci\u00F3n precisa y completa. Eres responsable de mantener la confidencialidad de tus credenciales y de toda actividad bajo tu cuenta.\n\n**Aceptaci\u00F3n.** Al hacer clic en \u201cRegistrarse\u201d o equivalente, aceptas estos t\u00E9rminos. El operador registrar\u00E1 la versi\u00F3n, marca de tiempo e idioma de los t\u00E9rminos que aceptaste.',
      acceptableUse:
        'Solo puedes usar el Servicio para fines l\u00EDcitos y de acuerdo con nuestra Pol\u00EDtica de Uso Aceptable, incorporada a estos t\u00E9rminos por referencia.\n\nNo debes:\n- Usar el Servicio para infringir ninguna ley o normativa aplicable.\n- Intentar interrumpir, comprometer u obtener acceso no autorizado al Servicio, su infraestructura o las cuentas de otros usuarios.\n- Usar el Servicio para enviar spam, malware o contenido malicioso.\n- Usar el Servicio para publicar contenido ilegal, da\u00F1ino, amenazante, abusivo, acosador, difamatorio o que infrinja los derechos de terceros.\n\nEl incumplimiento de estas normas puede resultar en la suspensi\u00F3n o terminaci\u00F3n inmediata de tu acceso.',
      feesPayment:
        'El Servicio se proporciona actualmente de forma gratuita. El operador se reserva el derecho de introducir tarifas en el futuro, con un aviso razonable a los usuarios.\n\nSi se introducen planes de pago, se regir\u00E1n por t\u00E9rminos separados y tendr\u00E1s la opci\u00F3n de dejar de usar el Servicio en lugar de aceptar los nuevos t\u00E9rminos.',
      intellectualProperty:
        '**Software.** El software Profile Tailors tiene licencia AGPL-3.0. Nada en estos t\u00E9rminos restringe los derechos otorgados por esa licencia.\n\n**Tu contenido.** Conservas todos los derechos sobre el contenido que crees, subas o publiques a trav\u00E9s del Servicio. Concedes al operador una licencia limitada y no exclusiva para procesar, almacenar y transmitir tu contenido \u00FAnicamente para prestarte el Servicio.\n\n**Identidad del Servicio.** El nombre \u201cProfile Tailors\u201d, el logotipo y el dominio son propiedad del operador. Estos t\u00E9rminos no te conceden ning\u00FAn derecho a usarlos.',
      thirdPartyServices:
        'El Servicio se integra con plataformas de terceros (ej. LinkedIn) bajo tu direcci\u00F3n. Cuando conectas una cuenta o publicas contenido en una plataforma de terceros:\n- Tu uso de esa plataforma se rige por sus propios t\u00E9rminos.\n- El operador no es responsable de las acciones, disponibilidad o pr\u00E1cticas de datos de esa plataforma.\n- Declaras que tienes derecho a autorizar la conexi\u00F3n y publicaci\u00F3n.\n\nPlataformas actualmente integradas: LinkedIn. El operador puede a\u00F1adir o eliminar otras plataformas a su discreci\u00F3n.',
      limitationLiability:
        '**Exenci\u00F3n de garant\u00EDas.** EL SERVICIO SE PROPORCIONA \u201cTAL CUAL\u201d, SIN GARANT\u00CDAS DE NING\u00DAN TIPO, EXPRESAS O IMPL\u00CDCITAS, INCLUYENDO, PERO NO LIMITADO A, GARANT\u00CDAS DE COMERCIABILIDAD, IDONEIDAD PARA UN FIN PARTICULAR Y NO INFRACCI\u00D3N. ESTO NO AFECTA A LOS DERECHOS LEGALES QUE NO PUEDAN EXCLUIRSE SEG\u00DAN LA LEGISLACI\u00D3N APLICABLE.\n\n**Limitaci\u00F3n de responsabilidad.** EN LA M\u00C1XIMA MEDIDA PERMITIDA POR LA LEY APLICABLE, EL OPERADOR NO SER\u00C1 RESPONSABLE POR DA\u00D1OS INDIRECTOS, INCIDENTALES, ESPECIALES, CONSECUENTES O PUNITIVOS DERIVADOS DE O RELACIONADOS CON TU USO DEL SERVICIO.\n\n**No exclusi\u00F3n de derechos irrenunciables.** Algunas jurisdicciones no permiten la exclusi\u00F3n de ciertas garant\u00EDas o la limitaci\u00F3n de responsabilidad. En esas jurisdicciones, la responsabilidad del operador se limita a la m\u00E1xima extensi\u00F3n permitida por la ley. Nada en estos t\u00E9rminos excluye o limita la responsabilidad por muerte, lesiones personales, fraude o negligencia grave cuando dicha exclusi\u00F3n fuera ilegal.',
      termination:
        '**Por ti.** Puedes eliminar tu cuenta en cualquier momento. Tus datos se eliminar\u00E1n o anonimizar\u00E1n de acuerdo con la Pol\u00EDtica de Privacidad.\n\n**Por el operador.** El operador puede suspender o terminar tu acceso si incumples de forma grave estos t\u00E9rminos o la Pol\u00EDtica de Uso Aceptable, o si lo exige la ley. Cuando sea factible, el operador te notificar\u00E1 y te dar\u00E1 la oportunidad de subsanar el incumplimiento.\n\n**Efecto de la terminaci\u00F3n.** Al terminar, tu derecho a usar el Servicio cesa inmediatamente. El operador eliminar\u00E1 tus datos seg\u00FAn la Pol\u00EDtica de Privacidad, salvo que la ley exija su conservaci\u00F3n.\n\n**Supervivencia.** Las secciones 5 (Tu Contenido), 7 (Exenci\u00F3n de Garant\u00EDas), 9 (Ley Aplicable) y 10 (Contacto) sobreviven a la terminaci\u00F3n.',
      governingLaw:
        'Estos t\u00E9rminos se rigen por las leyes de Espa\u00F1a, sin consideraci\u00F3n a sus principios de conflicto de leyes.\n\nSi eres un consumidor en la UE/EEE, tambi\u00E9n puedes presentar demandas en tu pa\u00EDs de residencia. Nada en estos t\u00E9rminos te priva de la protecci\u00F3n de las leyes imperativas de protecci\u00F3n al consumidor de tu pa\u00EDs.',
      contact:
        'Si tienes preguntas sobre estos t\u00E9rminos, contacta con:\n\n**Profile Tailors**\nCorreo electr\u00F3nico: [contact@profiletailors.com](mailto:contact@profiletailors.com)',
    },
    cookies: {
      title: 'Pol\u00EDtica de Cookies y Almacenamiento — Profile Tailors',
      description:
        'C\u00F3mo Profile Tailors utiliza cookies y almacenamiento del navegador, incluyendo cookies de sesi\u00F3n obligatorias y c\u00F3mo gestionar tus preferencias.',
      lastUpdated: '22 de julio de 2026',
      section1: '1. Alcance y Definiciones',
      section2: '2. Almacenamiento Estrictamente Necesario',
      section3: '3. Anal\u00EDtica y Tecnolog\u00EDas Similares',
      section4: '4. Contextos de Terceros',
      section5: '5. Opciones y Retirada',
      section6: '6. Cambios y Contacto',
      whatAreCookies:
        'Esta pol\u00EDtica describe las cookies HTTP y el almacenamiento del navegador utilizados por el sitio de marketing y el panel de Profile Tailors. Se aplica \u00FAnicamente a la instancia alojada por el operador.\n\nLa Pol\u00EDtica de Privacidad explica c\u00F3mo tratamos los datos personales recogidos a trav\u00E9s de estas tecnolog\u00EDas.',
      essentialCookies:
        '**pt_refresh** \u2014 Cookie HttpOnly de refresco de sesi\u00F3n. Caduca tras 7 d\u00EDas. Secure, SameSite=Lax. Ruta: /api/auth. Se elimina al cerrar sesi\u00F3n.\n\n**sidebar_state** \u2014 Cookie de preferencia accesible mediante JavaScript para la barra lateral del panel. Caduca tras 7 d\u00EDas.\n\n**Almacenamiento local** \u2014 El sitio de marketing guarda una preferencia de tema. El panel guarda idioma, tema, espacio activo, estado de la barra lateral y borradores de publicaciones. Permanecen hasta que el usuario o la aplicaci\u00F3n los eliminan.',
      analyticsCookies:
        'Ahrefs Web Analytics puede cargarse si el operador configura una clave de anal\u00EDtica. Su implementaci\u00F3n predeterminada no usa cookies ni identificadores persistentes.\n\nNo se utilizan cookies de publicidad, seguimiento comportamental ni otras cookies de anal\u00EDtica.',
      thirdPartyCookies:
        'Cuando conectas una cuenta de LinkedIn a trav\u00E9s del Servicio, LinkedIn puede establecer sus propias cookies seg\u00FAn su pol\u00EDtica de cookies. El operador no controla las cookies de LinkedIn ni las de ninguna otra plataforma de terceros con la que interact\u00FAes a trav\u00E9s del Servicio.\n\nEsta instancia no establece ninguna otra cookie de terceros.',
      manageCookies:
        'Puedes gestionar las cookies mediante la configuraci\u00F3n de tu navegador. Bloquear las cookies estrictamente necesarias puede afectar la funcionalidad del Servicio.\n\nEl almacenamiento local puede eliminarse a trav\u00E9s de las herramientas de desarrollo o la configuraci\u00F3n de privacidad de tu navegador. Al eliminar tu cuenta, se eliminar\u00E1n los datos almacenados localmente asociados a ella.',
      contact:
        'Si tienes preguntas sobre esta pol\u00EDtica, contacta con:\n\n**Profile Tailors**\nCorreo electr\u00F3nico: [contact@profiletailors.com](mailto:contact@profiletailors.com)',
    },
    aup: {
      title: 'Pol\u00EDtica de Uso Aceptable — Profile Tailors',
      description:
        'Reglas para el uso aceptable de la instancia de Profile Tailors, incluyendo conductas prohibidas y c\u00F3mo denunciar infracciones.',
      lastUpdated: '22 de julio de 2026',
      section1: '1. Conductas y Contenidos Prohibidos',
      section2: '2. Aplicaci\u00F3n',
      section3: '3. Denuncias',
      section4: '4. Alcance, Cambios y Contacto',
      prohibitedActivities:
        'Al usar el Servicio (seg\u00Fan se define en los T\u00E9rminos del Servicio), no debes:\n\n- Infringir ninguna ley o normativa aplicable.\n- Acceder, interrumpir o comprometer el Servicio, su infraestructura o las cuentas de otros usuarios sin autorizaci\u00F3n.\n- Distribuir malware, spam o contenido malicioso.\n- Publicar, subir o compartir contenido ilegal, da\u00F1ino, amenazante, abusivo, acosador, difamatorio, obsceno o que infrinja los derechos de terceros.\n- Participar en fraudes, suplantaci\u00F3n de identidad o pr\u00E1cticas enga\u00F1osas.\n- Explotar, da\u00F1ar o poner en riesgo a menores.\n- Distribuir im\u00E1genes \u00EDntimas no consentidas o contenido similar.\n- Usar el Servicio para violar los t\u00E9rminos aplicables de cualquier plataforma de terceros integrada (ej. LinkedIn).\n\nEsta lista no es exhaustiva. El operador se reserva el derecho de interpretar y actualizar estas normas seg\u00FAn sea necesario para proteger el Servicio y sus usuarios.',
      enforcement:
        'El operador evaluar\u00E1 las denuncias de infracciones bas\u00E1ndose en la evidencia disponible y tomar\u00E1 medidas proporcionadas, que pueden incluir:\n- Advertir al usuario.\n- Restringir el acceso a funciones espec\u00EDficas.\n- Suspender o cancelar la cuenta del usuario.\n- Denunciar la actividad a las autoridades competentes cuando lo exija la ley.\n\nLas decisiones de aplicaci\u00F3n considerar\u00E1n la gravedad, la reincidencia, las obligaciones legales y la necesidad de proteger a otros usuarios. Cuando sea factible, el operador notificar\u00E1 al usuario la medida adoptada y sus motivos, y le dar\u00E1 la oportunidad de responder.',
      reporting:
        'Para denunciar una infracci\u00F3n de esta pol\u00EDtica, contacta con el operador en: [contact@profiletailors.com](mailto:contact@profiletailors.com)\n\nIncluye:\n- El contenido o comportamiento espec\u00EDfico que denuncias.\n- La informaci\u00F3n del usuario o cuenta relevante (si la conoces).\n- Cualquier evidencia que respalde tu denuncia.\n\nEl operador revisar\u00E1 las denuncias y tomar\u00E1 las medidas oportunas. Cuando lo exija la ley, las denuncias podr\u00E1n remitirse a las autoridades competentes.',
      contact:
        'Esta pol\u00EDtica est\u00E1 incorporada a los T\u00E9rminos del Servicio. Al usar el Servicio, aceptas cumplir con esta pol\u00EDtica.\n\nPara preguntas sobre esta pol\u00EDtica o para denunciar una infracci\u00F3n, contacta con:\n\n**Profile Tailors**\nCorreo electr\u00F3nico: [contact@profiletailors.com](mailto:contact@profiletailors.com)',
    },
    accessibility: {
      title: 'Declaraci\u00F3n de Accesibilidad — Profile Tailors',
      description:
        'Nuestro compromiso con la accesibilidad WCAG 2.2 AA en el sitio y panel, incluyendo limitaciones conocidas y c\u00F3mo informar de barreras.',
      lastUpdated: '31 de julio de 2026',
      intro: 'Profile Tailors se compromete a hacer su presencia web accesible para todos los usuarios, incluidas las personas con discapacidad. Esta declaraci\u00f3n describe nuestro nivel de conformidad actual, las limitaciones conocidas y c\u00f3mo contactarnos si encuentras una barrera de accesibilidad.',
      section1: '1. Estado de Conformidad',
      conformance: 'Nuestro objetivo es la conformidad con **WCAG 2.2 Nivel AA** en el sitio de marketing (profiletailors.com) y en la aplicaci\u00f3n de panel. Las comprobaciones automatizadas con axe-core se ejecutan en cada pull request como primera revisi\u00f3n. La revisi\u00f3n manual y las pruebas con lector de pantalla complementan las comprobaciones automatizadas.\n\nEstado actual: **Conformidad parcial** \u2014 Hemos completado una auditor\u00eda automatizada inicial de base. La revisi\u00f3n manual est\u00e1 en curso. Las brechas conocidas se enumeran en la Secci\u00f3n 3.',
      section2: '2. Especificaci\u00f3n T\u00e9cnica',
      techSpec: 'Este sitio utiliza las siguientes tecnolog\u00edas para la conformidad:\n\n- HTML5\n- CSS (Tailwind CSS 4)\n- JavaScript (Astro 6, Vue 3)\n- WAI-ARIA 1.2\n\nEl sitio se prueba con las siguientes combinaciones de navegador y tecnolog\u00eda de asistencia:\n\n- Chrome + NVDA (Windows)\n- Firefox + NVDA (Windows)\n- Safari + VoiceOver (macOS, iOS)\n- Navegaci\u00f3n solo con teclado (todos los navegadores compatibles)',
      section3: '3. Limitaciones Conocidas',
      knownLimitations: 'Los siguientes problemas son conocidos y se est\u00e1n abordando:\n\n- **Navegaci\u00f3n por teclado en el calendario:** La navegaci\u00f3n con teclas de flecha entre franjas horarias en la vista semanal del programador a\u00fan no est\u00e1 implementada. Soluci\u00f3n alternativa: usa Tab para moverte entre los controles interactivos.\n- **Arrastrar y soltar en el selector de medios:** La interfaz de reordenaci\u00f3n por arrastre no tiene una alternativa accesible por teclado en la versi\u00f3n actual. Soluci\u00f3n alternativa: los elementos multimedia se pueden reordenar mediante el men\u00fa de acci\u00f3n accesible con teclado.\n- **Incrustaciones de terceros:** Algunas vistas previas de plataformas sociales pueden no cumplir los requisitos de contraste. Estas son renderizadas por proveedores externos.\n\nEstamos trabajando activamente para resolver los problemas del calendario y el selector de medios en pr\u00f3ximos sprints.',
      section4: '4. Comentarios y Contacto',
      contact: 'Si encuentras una barrera de accesibilidad no indicada anteriormente, o si la soluci\u00f3n alternativa indicada no es suficiente para tus necesidades, cont\u00e1ctanos:\n\n**Correo electr\u00f3nico:** [accessibility@profiletailors.com](mailto:accessibility@profiletailors.com)\n\nNuestro objetivo es responder en un plazo de **5 d\u00edas h\u00e1biles**. Si no est\u00e1s satisfecho con nuestra respuesta, puedes contactar con el organismo nacional de aplicaci\u00f3n de accesibilidad de tu pa\u00eds.',
      section5: '5. Aplicabilidad de la EAA y Normativa',
      eaa: 'La **Ley Europea de Accesibilidad (EAA / Directiva 2019/882)** se aplica a ciertos productos y servicios digitales ofrecidos a consumidores en la UE desde junio de 2025. Profile Tailors es actualmente una plataforma en vista previa de acceso anticipado, no un producto de venta p\u00fablica. Estamos supervisando nuestras obligaciones regulatorias a medida que el producto se acerca a la disponibilidad general y actualizaremos esta declaraci\u00f3n en consecuencia.\n\nLos **Reglamentos de Accesibilidad de Organismos del Sector P\u00fablico** del Reino Unido no se aplican a este servicio, prestado por una entidad privada.',
      section6: '6. Aplicaci\u00f3n y Escalada',
      enforcement: 'Si no est\u00e1s satisfecho con nuestra respuesta a una preocupaci\u00f3n de accesibilidad, puedes escalar al organismo nacional de aplicaci\u00f3n correspondiente:\n\n- **UE:** Tu autoridad nacional responsable de implementar la EAA.\n- **Reino Unido:** Comisi\u00f3n de Igualdad y Derechos Humanos (EHRC).\n- **EE. UU.:** Departamento de Justicia (Secci\u00f3n 508 / ADA T\u00edtulo III).',
    },
  },
  waitlist: {
    formAriaLabel: 'Formulario de lista de espera de acceso anticipado',
    formAriaLabelFinal: 'Formulario de lista de espera al final de la página',
    emailLabel: 'Correo electrónico',
    emailInput: {
      placeholder: 'tu@empresa.com',
      ariaLabel: 'Correo electrónico',
    },
    consentMarketing: {
      label: 'Enviadme correos ocasionales del producto. Opcional.',
      ariaLabel: 'Consentimiento de marketing',
    },
    submit: 'Unirme a la lista',
    hint: 'Te escribimos cuando abra una oleada. Sin newsletter si no marcas la casilla.',
    errorValidEmail: 'Introduce un correo válido.',
    errorTooManyRequests: 'Demasiadas solicitudes. Inténtalo en un minuto.',
    errorGeneric: 'No se pudo registrar. Inténtalo de nuevo.',
    success: 'Estás en la lista.',
    successNext: 'Te escribiremos cuando abra una oleada.',
    waves:
      'El acceso anticipado abre por oleadas. Cada oleada incluye la planificación en LinkedIn y, una vez validada, la publicación en LinkedIn. Cuando abra una oleada, te escribimos — ese correo es tu siguiente paso.',
    shareLabel: 'Comparte la lista',
    shareTitle: 'Lista de espera de Profile Tailors',
    shareCopied: 'Enlace copiado',
    disabled: 'El registro a la lista no está activado aquí.',
  },
  consent: {
    banner: {
      heading: 'Usamos cookies',
      description:
        'Usamos cookies para mejorar tu experiencia. Puedes leer nuestra <a href="/es/privacy/">política de privacidad</a> para más detalles.',
    },
    category: {
      necessary: {
        label: 'Cookies necesarias',
        description: 'Requeridas para autenticación, seguridad y funcionalidad básica del sitio.',
      },
      analytics: {
        label: 'Cookies de análisis',
        description: 'Nos ayudan a entender cómo usas el sitio para mejorar tu experiencia.',
      },
    },
    action: {
      acceptAll: 'Aceptar todas',
      rejectAll: 'Rechazar todas',
      customize: 'Personalizar',
      back: 'Volver',
      savePreferences: 'Guardar preferencias',
    },
    footer: {
      cookieSettings: 'Configuración de cookies',
    },
    privacy: {
      link: 'política de privacidad',
    },
  },
  changelog: {
    metaTitle: 'Registro de cambios — Profile Tailors',
    metaDescription:
      'Sigue las novedades de producto, mejoras de flujo y avances de seguridad publicados en Profile Tailors para planificar LinkedIn y Threads.',
    label: 'CAMBIOS',
    heading: 'Novedades de producto',
    subtitle: 'Nuevas capacidades, mejoras y trabajo de seguridad publicados en Profile Tailors.',
    allCategories: 'Todo',
    readEntry: 'Leer nota completa',
    backToChangelog: 'Todas las novedades',
    copyLink: 'Copiar enlace',
    linkCopied: 'Enlace copiado',
    previousEntry: 'Novedad anterior',
    nextEntry: 'Siguiente novedad',
    rssLabel: 'RSS',
    jsonLabel: 'JSON',
    highlightsHeading: 'Destacados',
    emptyTimeline: 'Aún no se han publicado novedades.',
    emptyTitle: 'No hay novedades para este filtro.',
    categories: {
      feature: 'Novedad',
      improvement: 'Mejora',
      fix: 'Corrección',
      security: 'Seguridad',
    },
  },
} as const
