# Changelog

## [0.3.25](https://github.com/dallay/profiletailors.com/compare/app@v0.3.24...app@v0.3.25) (2026-12-12)


### Features

* **marketing:** hide AI assistant, align copy, add demo workspace ([#1524](https://github.com/dallay/profiletailors.com/issues/1524)) ([9d88146](https://github.com/dallay/profiletailors.com/commit/9d88146a183ab02cd49ee8289176bf6513cfb86c))
* **publishing:** add queue slots, threads, organization tools, analytics sync, review previews, connect links, public API, and automations ([#1535](https://github.com/dallay/profiletailors.com/issues/1535)) ([110b13b](https://github.com/dallay/profiletailors.com/commit/110b13b81c4b544b9ed3301ce43ae114cba70071))
* **publishing:** add reusable content templates ([#1520](https://github.com/dallay/profiletailors.com/issues/1520)) ([791e1e2](https://github.com/dallay/profiletailors.com/commit/791e1e24baa8d70c33393e50f61187be56f31978))
* **tenancy:** ensure default workspace and add workspace creation ([#1517](https://github.com/dallay/profiletailors.com/issues/1517)) ([d5b7e0a](https://github.com/dallay/profiletailors.com/commit/d5b7e0adaf2690bc3ff3e649deb5d4ac8109b438))


### Bug Fixes

* **auth:** proxy local OIDC routes to SMP ([#1540](https://github.com/dallay/profiletailors.com/issues/1540)) ([cca5d36](https://github.com/dallay/profiletailors.com/commit/cca5d36a6c9c8e7ec89d3d0a3e07f42b72f54146))
* **deps:** update tailwind css to ^4.3.5 ([#1497](https://github.com/dallay/profiletailors.com/issues/1497)) ([e1bf22a](https://github.com/dallay/profiletailors.com/commit/e1bf22abc371cff21051a7a7a9113476e867d69d))
* **publishing:** harden content templates after review ([#1525](https://github.com/dallay/profiletailors.com/issues/1525)) ([96e43b1](https://github.com/dallay/profiletailors.com/commit/96e43b126a478148ff7add719f36a73ac7588ffc))
* **publishing:** make posting slot ordering explicit ([#1541](https://github.com/dallay/profiletailors.com/issues/1541)) ([9a2c131](https://github.com/dallay/profiletailors.com/commit/9a2c131c5cce1aafedceba9947a4c1a8007b05b5))
* unblock CI and repair legal link checks ([#1526](https://github.com/dallay/profiletailors.com/issues/1526)) ([e73db4a](https://github.com/dallay/profiletailors.com/commit/e73db4a87e9f6f1629fcea722425f9d1f300ec5d))
* **workspace:** address mobile E2E, store reconciliation, barrel import, and BDD review items ([#1519](https://github.com/dallay/profiletailors.com/issues/1519)) ([fcd9a49](https://github.com/dallay/profiletailors.com/commit/fcd9a4975264364dc87ba80d226d5eb024b8cd95))

## [0.3.24](https://github.com/dallay/profiletailors.com/compare/app@v0.3.23...app@v0.3.24) (2026-12-07)


### Features

* **app:** apply shadcn-vue a2YOAc preset, fix Sonner/no-channel UX, and redesign sidebar account menu ([#1511](https://github.com/dallay/profiletailors.com/issues/1511)) ([3367c40](https://github.com/dallay/profiletailors.com/commit/3367c40fbee3afbb3834abb598a166b93e7dca87))

## [0.3.23](https://github.com/dallay/profiletailors.com/compare/app@v0.3.22...app@v0.3.23) (2026-12-05)


### Bug Fixes

* **deps:** update dependency vue-i18n to v11.4.22 [security] ([#1500](https://github.com/dallay/profiletailors.com/issues/1500)) ([3f186d6](https://github.com/dallay/profiletailors.com/commit/3f186d6070d42469039d7a93fafd9bcb5ec0f693))

## [0.3.22](https://github.com/dallay/profiletailors.com/compare/app@v0.3.21...app@v0.3.22) (2026-11-30)


### Features

* **identity:** implement Keycloak claim-by-token onboarding for bootstrap and invitations ([#1477](https://github.com/dallay/profiletailors.com/issues/1477)) ([7dc4083](https://github.com/dallay/profiletailors.com/commit/7dc408300c44acbdebd88b9881359dd371f68d08))


### Bug Fixes

* **identity:** close onboarding claim review gaps ([#1482](https://github.com/dallay/profiletailors.com/issues/1482)) ([a02de97](https://github.com/dallay/profiletailors.com/commit/a02de97ba38b189c53320aa3222bcd43dbef3696))

## [Unreleased]

### ⚠ BREAKING CHANGES

* **invitation:** Unauthenticated `POST /api/invitations/accept` claims require a pending `pt-app` onboarding session with a verified identity whose email matches the one-use invitation token.

## [0.3.21](https://github.com/dallay/profiletailors.com/compare/app@v0.3.20...app@v0.3.21) (2026-11-29)


### Bug Fixes

* **auth:** fail closed on unknown app routes and redirect BFF OIDC failures to app/admin login ([#1473](https://github.com/dallay/profiletailors.com/issues/1473)) ([064e5fb](https://github.com/dallay/profiletailors.com/commit/064e5fb22177c7552a452052476a545c6650a189))

## [0.3.20](https://github.com/dallay/profiletailors.com/compare/app@v0.3.19...app@v0.3.20) (2026-11-29)


### Bug Fixes

* **app:** prefix pt-app BFF login URL with configured API base URL ([#1471](https://github.com/dallay/profiletailors.com/issues/1471)) ([bf489ec](https://github.com/dallay/profiletailors.com/commit/bf489ec99a22484ff5b7169ed3f61ebc7efa9c89))

## [0.3.19](https://github.com/dallay/profiletailors.com/compare/app@v0.3.18...app@v0.3.19) (2026-11-28)


### Features

* **identity:** implement Keycloak BFF human authentication and restricted identity links ([#1462](https://github.com/dallay/profiletailors.com/issues/1462)) ([246f2ac](https://github.com/dallay/profiletailors.com/commit/246f2ac8294b8bc34293b244038bbd6a27b30d66))
* **identity:** migrate internal identifiers to native UUIDs ([#1421](https://github.com/dallay/profiletailors.com/issues/1421)) ([089f399](https://github.com/dallay/profiletailors.com/commit/089f399bd3c48e343bf3a398dc48529324b8f7db))
* **web:** add Linear-style public changelog and in-app updates modal ([#1468](https://github.com/dallay/profiletailors.com/issues/1468)) ([a1b65e7](https://github.com/dallay/profiletailors.com/commit/a1b65e7ad53b32d3e4194e185768d487ebb17146))


### Bug Fixes

* **deps:** update dependency zod to v4.6.7 ([#1380](https://github.com/dallay/profiletailors.com/issues/1380)) ([b46ecb0](https://github.com/dallay/profiletailors.com/commit/b46ecb0bee0164504fe23e445ee5467baf8e24e9))
* **deps:** update vue core ([#1411](https://github.com/dallay/profiletailors.com/issues/1411)) ([04848f3](https://github.com/dallay/profiletailors.com/commit/04848f31e338269490fb300bb0ca60bf2485dc5d))
* **deps:** update vue ui ([#1412](https://github.com/dallay/profiletailors.com/issues/1412)) ([e840809](https://github.com/dallay/profiletailors.com/commit/e8408095b7f8213e594249c81a05bb45f6da2c91))
* **quality:** remediate open sonarcloud findings on main ([#1448](https://github.com/dallay/profiletailors.com/issues/1448)) ([40fcd49](https://github.com/dallay/profiletailors.com/commit/40fcd498c9abfff7dc0841f4e72a91457aa37cef))
* **sonar:** remediate 34 reliability bugs for quality gate ([#1465](https://github.com/dallay/profiletailors.com/issues/1465)) ([c625f09](https://github.com/dallay/profiletailors.com/commit/c625f09a47a16c76f2104629709f58a7c6e1c5e6))
* Update OAuth endpoints and Node.js version in configuration ([#1386](https://github.com/dallay/profiletailors.com/issues/1386)) ([e2628c9](https://github.com/dallay/profiletailors.com/commit/e2628c9ab32810906aabf79983a915378768914c))

## [0.3.18](https://github.com/dallay/profiletailors.com/compare/app@v0.3.17...app@v0.3.18) (2026-10-21)


### Bug Fixes

* **publishing:** backoff reconexion sse y correcciones e2e calendario ([#1369](https://github.com/dallay/profiletailors.com/issues/1369)) ([f3ecbd8](https://github.com/dallay/profiletailors.com/commit/f3ecbd868b69f26dc9d771087ea283512b7df9d1))

## [0.3.17](https://github.com/dallay/profiletailors.com/compare/app@v0.3.16...app@v0.3.17) (2026-10-21)


### Features

* **agpl:** document strategy and source offers ([#1260](https://github.com/dallay/profiletailors.com/issues/1260)) ([ae26f8f](https://github.com/dallay/profiletailors.com/commit/ae26f8f8ea772a273fa7c4b7321535154a74bead))
* **app:** add library search to composer media picker ([#1271](https://github.com/dallay/profiletailors.com/issues/1271)) ([dea9ab7](https://github.com/dallay/profiletailors.com/commit/dea9ab737a1a5a22e834f4dfc55004517a094c8f))
* **publishing:** add multichannel batch composer ([ec1ecfc](https://github.com/dallay/profiletailors.com/commit/ec1ecfc68243032f645b6b1ac3a23f5ee1c2713b))
* **publishing:** add multichannel batch composer ([#1354](https://github.com/dallay/profiletailors.com/issues/1354)) ([083545b](https://github.com/dallay/profiletailors.com/commit/083545b685a02565460288ea1338937867616353))
* **publishing:** add multichannel batch composer ([#1360](https://github.com/dallay/profiletailors.com/issues/1360)) ([779f425](https://github.com/dallay/profiletailors.com/commit/779f425a109a4462972528a505d260a254bdb521))
* **publishing:** integrate provider capability registry for validation in publication handlers ([c929240](https://github.com/dallay/profiletailors.com/commit/c9292408ca9a29ea94989d7901d681a63b33dcab))
* **shared-web:** add privacy-safe Sentry sanitizer ([#1286](https://github.com/dallay/profiletailors.com/issues/1286)) ([5c7fef0](https://github.com/dallay/profiletailors.com/commit/5c7fef0b4de416312954de56e71a3be6176fbce2))
* **shortlinks:** workspace shortlinks with auto-replace and click metrics ([#1341](https://github.com/dallay/profiletailors.com/issues/1341)) ([6a8c847](https://github.com/dallay/profiletailors.com/commit/6a8c8477c33655f850dc91ec71c570af076c7f22))
* **wiremock:** rename LinkedIn WireMock service to social-api-wiremock and update related configurations ([4c01917](https://github.com/dallay/profiletailors.com/commit/4c01917dda708f9db6a351528f86df14dbadbc6b))


### Bug Fixes

* **app-e2e:** use agenda view in mobile invitee journey ([#1327](https://github.com/dallay/profiletailors.com/issues/1327)) ([ed17b2c](https://github.com/dallay/profiletailors.com/commit/ed17b2ca38b57d911b759cc9eb580676b203720e))
* **app:** address PR review comments - accessibility, i18n, docs, and tests ([2ac1bde](https://github.com/dallay/profiletailors.com/commit/2ac1bde6b50a9cddf1f08b9e42592aa6b603d0bd))
* **app:** address remaining CodeRabbit review findings ([7a59805](https://github.com/dallay/profiletailors.com/commit/7a59805140a8561d242e3e2e8d13708ae9a3430c))
* **app:** align navigation, scheduler, and cross-section states ([#1265](https://github.com/dallay/profiletailors.com/issues/1265)) ([5103310](https://github.com/dallay/profiletailors.com/commit/5103310ac38f18e082c30d8dd8a76a9345f7f58c))
* **app:** correct canSubmit override check and restore disabled binding ([34738d7](https://github.com/dallay/profiletailors.com/commit/34738d7626ed6e92f58b5f15a0f1fd903cc7f965))
* **app:** correct disabled button tests for over-limit and empty-text scenarios ([a1115d5](https://github.com/dallay/profiletailors.com/commit/a1115d5bb2aa0b6b8dd285053eb926ca62d8f4d8))
* **app:** harden markdown HTML stripping against spaced end tags ([#1284](https://github.com/dallay/profiletailors.com/issues/1284)) ([506987a](https://github.com/dallay/profiletailors.com/commit/506987a91a2fa77030aad465155cc4d0de2bd3bb))
* **app:** harden mobile scheduler interactions ([#1247](https://github.com/dallay/profiletailors.com/issues/1247)) ([fc312ea](https://github.com/dallay/profiletailors.com/commit/fc312eaf09480db3a0feaccea11db627d1c76521))
* **app:** refactor useSchedulerTimeline to use Vue 3.5 useTemplateRef ([#1344](https://github.com/dallay/profiletailors.com/issues/1344)) ([f9e46f3](https://github.com/dallay/profiletailors.com/commit/f9e46f3748a657194829a52aa391f08599f1f6e5))
* **app:** resolve remaining CodeRabbit pre-merge warnings ([7277798](https://github.com/dallay/profiletailors.com/commit/7277798bd4f22013c7b3952560b30d0d0b01d710))
* **app:** show no-channels-selected error when submitting with empty selection ([b259379](https://github.com/dallay/profiletailors.com/commit/b259379a2dd87544f238668abeec1723ad65ef7c))
* **bdd,frontend:** use distinct accounts in batch test; reset activeTabId on customize toggle ([91bb831](https://github.com/dallay/profiletailors.com/commit/91bb831252f67484567e80895e825ad26062e0a5))
* **composer:** pluralize base content account counts in English and Spanish ([95bc418](https://github.com/dallay/profiletailors.com/commit/95bc418d3fbd460db0ac0a1aee69d704f019fbd7))
* **deps:** update vue core ([#1337](https://github.com/dallay/profiletailors.com/issues/1337)) ([a37f58b](https://github.com/dallay/profiletailors.com/commit/a37f58bb6fa5477b89b042054cb80df77af60a6d))
* **deps:** update vue ui ([#1340](https://github.com/dallay/profiletailors.com/issues/1340)) ([825a54e](https://github.com/dallay/profiletailors.com/commit/825a54e4eec9f6dc8460ca7a0c76e6fb0c601818))
* **e2e,docs,frontend,kotlin:** address review comments from PR [#1354](https://github.com/dallay/profiletailors.com/issues/1354) ([8d1d8ac](https://github.com/dallay/profiletailors.com/commit/8d1d8ac5327ed659f3a2dd34be8a33a6fa73e1ad))
* improve mobile post creation and scheduler UX ([#1256](https://github.com/dallay/profiletailors.com/issues/1256)) ([60afdcc](https://github.com/dallay/profiletailors.com/commit/60afdcce4c9a30c9fe2e31f2564d2f88c133e6e7))
* **publishing:** improve mobile scheduler operational usability ([#1237](https://github.com/dallay/profiletailors.com/issues/1237)) ([280a00e](https://github.com/dallay/profiletailors.com/commit/280a00ee5cf5de13215034f38a1334f48ff173f0))
* **quality:** remediate SonarCloud findings ([#1267](https://github.com/dallay/profiletailors.com/issues/1267)) ([6669547](https://github.com/dallay/profiletailors.com/commit/66695476839383ff90193fc12def5f87553ae98a))
* **tests:** harden frontend test helpers flagged by CodeQL ([#1285](https://github.com/dallay/profiletailors.com/issues/1285)) ([5e75878](https://github.com/dallay/profiletailors.com/commit/5e75878c09de34ef366f03b009e892e21b26b4e1))


### Refactoring

* **app:** resolve scheduler timeline template ref via useTemplateRef ([#1359](https://github.com/dallay/profiletailors.com/issues/1359)) ([8f564fb](https://github.com/dallay/profiletailors.com/commit/8f564fb209e984d4b382f7ce6a12356ab1a06919))
* **publishing:** extract useSchedulerTimeline composable and update theme tokens ([#1246](https://github.com/dallay/profiletailors.com/issues/1246)) ([ccf8bd8](https://github.com/dallay/profiletailors.com/commit/ccf8bd8f5d14d497251e7b65aa938e3e8d980d8b))
* **tests:** enhance analytics and scheduler tests with improved data handling and validation ([a75fb40](https://github.com/dallay/profiletailors.com/commit/a75fb40b181e46e9e29303fb30383f8de6bfe0e4))


### Documentation

* **audit:** close documentation gaps across docs, product and architecture ([#1266](https://github.com/dallay/profiletailors.com/issues/1266)) ([eb1149f](https://github.com/dallay/profiletailors.com/commit/eb1149f66dd65005ef0a7bbc968ef9a4da3ce2e2))
* **specs:** reconcile business contracts with implementation ([#1296](https://github.com/dallay/profiletailors.com/issues/1296)) ([70fc7ca](https://github.com/dallay/profiletailors.com/commit/70fc7ca9fca32d4cc1ca9aee699d7704adb3747d))

## [0.3.16](https://github.com/dallay/profiletailors.com/compare/app@v0.3.15...app@v0.3.16) (2026-09-29)


### Bug Fixes

* **deps:** update vue core ([#1219](https://github.com/dallay/profiletailors.com/issues/1219)) ([9be2443](https://github.com/dallay/profiletailors.com/commit/9be24438f9c94dc1443ff8956a56e871d236474a))

## [0.3.15](https://github.com/dallay/profiletailors.com/compare/app@v0.3.14...app@v0.3.15) (2026-09-28)


### Features

* **app,scheduler:** mobile-first scheduler with Day / 3-Day / Week / Agenda ([#1205](https://github.com/dallay/profiletailors.com/issues/1205)) ([2e12864](https://github.com/dallay/profiletailors.com/commit/2e12864af5d03e7fded141c87b8a5971db5c8d27))
* **app:** installable PWA with resilient offline shell ([#1178](https://github.com/dallay/profiletailors.com/issues/1178)) ([d19ec00](https://github.com/dallay/profiletailors.com/commit/d19ec002202500cdb69e8f9c76c1b5c7838e9b5d))
* **scheduling:** reactive calendar browser-sync via SSE ([#1185](https://github.com/dallay/profiletailors.com/issues/1185)) ([f02b0e4](https://github.com/dallay/profiletailors.com/commit/f02b0e4b0e24275d943e7a7ce02e4ad267465f26))
* **skills,threads:** remediate knowledge bundle and integrate Threads provider ([#1209](https://github.com/dallay/profiletailors.com/issues/1209)) ([15f3469](https://github.com/dallay/profiletailors.com/commit/15f3469484b5e38543c661c7ac679c9b0038666e))
* **smp:** Threads provider integration ([#1186](https://github.com/dallay/profiletailors.com/issues/1186)) ([b825080](https://github.com/dallay/profiletailors.com/commit/b82508022bc6b0284205830870efe6f715ed66cc))


### Bug Fixes

* **app:** use te() to check key existence in AppShell pageTitle ([#1211](https://github.com/dallay/profiletailors.com/issues/1211)) ([2f273f2](https://github.com/dallay/profiletailors.com/commit/2f273f2ac291d11a002dce0c1a0106e11d313d67))
* Create Post modal responsive layout and scrolling ([#1184](https://github.com/dallay/profiletailors.com/issues/1184)) ([4c7676f](https://github.com/dallay/profiletailors.com/commit/4c7676f3ff8831fe87d8b92cc920663703af816a))
* **docs:** correct README badges and deployed-version validation ([#1193](https://github.com/dallay/profiletailors.com/issues/1193)) ([df5de9d](https://github.com/dallay/profiletailors.com/commit/df5de9df4f74789e925ae6d599abec7905f3cb4e))
* **marketing:** bypass Cloudflare email obfuscation for Ahrefs Site Audit ([#1166](https://github.com/dallay/profiletailors.com/issues/1166)) ([e74270b](https://github.com/dallay/profiletailors.com/commit/e74270bfa893ef5cb95a5a64fc98db6e4577cab1))
* **publishing:** graceful LinkedIn avatar degradation + refresh endpoint ([534f2e7](https://github.com/dallay/profiletailors.com/commit/534f2e750bbb3e96804a7cf9b9a826c89f88eb51))


### Documentation

* standardize technology, release, and deployed-version badges across READMEs ([#1188](https://github.com/dallay/profiletailors.com/issues/1188)) ([cf5120e](https://github.com/dallay/profiletailors.com/commit/cf5120e82c87bdb7f6af5c56e43ae0229a4169de))

## [0.3.14](https://github.com/dallay/profiletailors.com/compare/app@v0.3.13...app@v0.3.14) (2026-09-24)


### Features

* **a11y:** add focus trap, heading hierarchy, and semantic navigation ([#542](https://github.com/dallay/profiletailors.com/issues/542)) ([04a0cad](https://github.com/dallay/profiletailors.com/commit/04a0cad04cc97b43bd225d662806af8677217261))
* Add gallery view and refine ideas composer experience ([#923](https://github.com/dallay/profiletailors.com/issues/923)) ([52d85cb](https://github.com/dallay/profiletailors.com/commit/52d85cb5893ba4ec9db760620787c615b871bfb5))
* Add recurring post scheduling across publishing ([#552](https://github.com/dallay/profiletailors.com/issues/552)) ([b94fdfc](https://github.com/dallay/profiletailors.com/commit/b94fdfcd39b8b65de448b4658c01f26eb6b95c58))
* **analytics:** add post performance details ([#979](https://github.com/dallay/profiletailors.com/issues/979)) ([83d6e11](https://github.com/dallay/profiletailors.com/commit/83d6e1175e1cac8777a6eeeea46bc914cf426357))
* **app:** complete private beta invitation acceptance ([#853](https://github.com/dallay/profiletailors.com/issues/853)) ([e23aea9](https://github.com/dallay/profiletailors.com/commit/e23aea9eb15d9bcddecd2277f796b1d7fcb43fa3))
* **app:** prioritize primary dashboard KPI ([#1049](https://github.com/dallay/profiletailors.com/issues/1049)) ([68495da](https://github.com/dallay/profiletailors.com/commit/68495da13623fec3fbd6524d914d0ffda9a54dad))
* **automation:** rename agent artifacts to match task identity and harden finding lifecycle ([#830](https://github.com/dallay/profiletailors.com/issues/830)) ([72eed11](https://github.com/dallay/profiletailors.com/commit/72eed11589250954a38c2a99d1800959050f1a9a))
* **consent:** replace blocking consent modal with non-modal banner and harden privacy-browser behavior ([#775](https://github.com/dallay/profiletailors.com/issues/775)) ([26b10a8](https://github.com/dallay/profiletailors.com/commit/26b10a8da1d27b3a6357e8fbc977bca380f812ca))
* **ddd:** annotate Kotlin domain across contexts and add architecture governance skills ([#680](https://github.com/dallay/profiletailors.com/issues/680)) ([2d279fa](https://github.com/dallay/profiletailors.com/commit/2d279fa2bda598f82e88a1402baa2934e0cc9a73))
* **frontend:** release-driven deployment to Cloudflare Pages ([#1103](https://github.com/dallay/profiletailors.com/issues/1103)) ([ddd70b5](https://github.com/dallay/profiletailors.com/commit/ddd70b5f672c741e979276df941dee2f894c6d97))
* **ideas:** redesign idea canvas and unify idea composer with publishing handoff ([#914](https://github.com/dallay/profiletailors.com/issues/914)) ([ad61ee4](https://github.com/dallay/profiletailors.com/commit/ad61ee44845d3f4ac2cdec478e5906fd73882ac2))
* **invitation:** accept invitations registration flow (DALLAY-567) ([#1011](https://github.com/dallay/profiletailors.com/issues/1011)) ([15c1f67](https://github.com/dallay/profiletailors.com/commit/15c1f67a1a02351fedf22de637fdce57bf7d80a0))
* **invitation:** add registration preflight contract ([#1114](https://github.com/dallay/profiletailors.com/issues/1114)) ([41b893d](https://github.com/dallay/profiletailors.com/commit/41b893dc4e1375e4fd53e0a577845413ec00583b))
* isolate worktree runtimes and development services ([ee0c376](https://github.com/dallay/profiletailors.com/commit/ee0c37649c5bc3af829563c389f79cadd75310de))
* **platform-admin:** add waitlist invitation management with transactional boundary fix ([#544](https://github.com/dallay/profiletailors.com/issues/544)) ([841c65c](https://github.com/dallay/profiletailors.com/commit/841c65c4b25de08d856efeb85248b2303e40014f))
* **platform:** integrate app capabilities and security hardening ([#577](https://github.com/dallay/profiletailors.com/issues/577)) ([c194f7d](https://github.com/dallay/profiletailors.com/commit/c194f7d7e0a2a60311e0ab3613b3f383ec14d365))
* **publishing:** add bulk scheduling with CSV validation ([#922](https://github.com/dallay/profiletailors.com/issues/922)) ([2a1946b](https://github.com/dallay/profiletailors.com/commit/2a1946b667d0fac392ad8df93c79d67cef3c2526))
* **publishing:** add Markdown editor to post composer ([#848](https://github.com/dallay/profiletailors.com/issues/848)) ([ff2c023](https://github.com/dallay/profiletailors.com/commit/ff2c023c546ad22709f824756325ad4e2bf74182))
* Redesign settings center and add account, security, and user preferences management ([#978](https://github.com/dallay/profiletailors.com/issues/978)) ([b066f17](https://github.com/dallay/profiletailors.com/commit/b066f173a8d5330319de2490c0ca661fcfa6ab96))
* **settings:** redesign settings center IA and hierarchy ([#985](https://github.com/dallay/profiletailors.com/issues/985)) ([0de42fe](https://github.com/dallay/profiletailors.com/commit/0de42fe3f436e6a7133d81e8525fb4653a42c095))
* **version-badge:** add version badge to app, admin, and marketing ([#1089](https://github.com/dallay/profiletailors.com/issues/1089)) ([94f4435](https://github.com/dallay/profiletailors.com/commit/94f443508f1f2ff469bd4ced602c476e2bbb3819))


### Bug Fixes

* **a11y:** associate waitlist email label and fallback channel avatar alt text ([#1054](https://github.com/dallay/profiletailors.com/issues/1054)) ([da92132](https://github.com/dallay/profiletailors.com/commit/da9213293f343052908b0d1096434a48327e1c3e))
* **api:** reconcile verified contract drift ([#559](https://github.com/dallay/profiletailors.com/issues/559)) ([348f01d](https://github.com/dallay/profiletailors.com/commit/348f01d347078256de5a43715763b486a4edfa08))
* **app:** clean Biome lint warnings ([#924](https://github.com/dallay/profiletailors.com/issues/924)) ([bd6bdfa](https://github.com/dallay/profiletailors.com/commit/bd6bdfa9dbe97b8eac984c29d88c575455204146))
* **app:** stub SidebarNavSection in App.test.ts to eliminate RouterLink warning ([#926](https://github.com/dallay/profiletailors.com/issues/926)) ([a8f8fa5](https://github.com/dallay/profiletailors.com/commit/a8f8fa503e27e0193cf00d43da56b6380029ee70))
* **beta:** wire private beta activation flow ([#883](https://github.com/dallay/profiletailors.com/issues/883)) ([e1e7fcf](https://github.com/dallay/profiletailors.com/commit/e1e7fcfeb331416b1445a7868771fcf4d5419d38))
* **deps:** update dependency @lucide/vue to v1.27.0 ([#521](https://github.com/dallay/profiletailors.com/issues/521)) ([01d66f3](https://github.com/dallay/profiletailors.com/commit/01d66f3004d5acbe3660a2e307602a17614cf580))
* **deps:** update dependency @tanstack/vue-table to v9 ([#758](https://github.com/dallay/profiletailors.com/issues/758)) ([cabfa38](https://github.com/dallay/profiletailors.com/commit/cabfa380d71e0b660dc91393ae019fc271374602))
* **deps:** update dependency driver.js to ^1.8.0 ([#714](https://github.com/dallay/profiletailors.com/issues/714)) ([c40c28c](https://github.com/dallay/profiletailors.com/commit/c40c28c2a8ad58c5c4680a3ff7b24e9b9a895352))
* **deps:** update dependency shadcn-vue to v2.8.0 ([#522](https://github.com/dallay/profiletailors.com/issues/522)) ([17ff4e6](https://github.com/dallay/profiletailors.com/commit/17ff4e6fdad3cb0756eb9893245bf9426c5e1732))
* **deps:** update tailwind css to ^4.3.3 ([#604](https://github.com/dallay/profiletailors.com/issues/604)) ([d123cc2](https://github.com/dallay/profiletailors.com/commit/d123cc25af557ac2a652617e51594cfc16ec251d))
* **deps:** update vue core ([#622](https://github.com/dallay/profiletailors.com/issues/622)) ([6c0b9b8](https://github.com/dallay/profiletailors.com/commit/6c0b9b8479142d6626cdfc31efa14a240fc535ec))
* **deps:** update vue core ([#718](https://github.com/dallay/profiletailors.com/issues/718)) ([899e686](https://github.com/dallay/profiletailors.com/commit/899e68665bfd5379a6fcbe00360e8f0f8e3880c9))
* **e2e:** resolve Playwright strict mode violation on password label ([#541](https://github.com/dallay/profiletailors.com/issues/541)) ([d7396e6](https://github.com/dallay/profiletailors.com/commit/d7396e6cbcae1aa7706e9ca47017e53820589371))
* **frontend:** reconcile verified route drift ([#939](https://github.com/dallay/profiletailors.com/issues/939)) ([5d06123](https://github.com/dallay/profiletailors.com/commit/5d06123464ea0c6657efa92ddf9d800cf02e5b49))
* **ideas:** add missing input labels and remove redundant ternary operation ([#917](https://github.com/dallay/profiletailors.com/issues/917)) ([ccf550c](https://github.com/dallay/profiletailors.com/commit/ccf550c08715bf8b8f7e0e46848691e9f407fc5c))
* local E2E accessibility and landmark landmark findings ([#769](https://github.com/dallay/profiletailors.com/issues/769)) ([f620b59](https://github.com/dallay/profiletailors.com/commit/f620b59caf8018bae3e8682dd3600fad015fa44c))
* **notifications:** dispatch invitation emails ([#927](https://github.com/dallay/profiletailors.com/issues/927)) ([ed46918](https://github.com/dallay/profiletailors.com/commit/ed469186d873c1b2fb2078e7a496772f2925cdb0))
* prevent Playwright worktree hangs ([#976](https://github.com/dallay/profiletailors.com/issues/976)) ([fefd3db](https://github.com/dallay/profiletailors.com/commit/fefd3db76b51002dc47d90f3be310ae243e23651))
* **quality:** resolve SonarQube S107 and accessibility issues ([#1110](https://github.com/dallay/profiletailors.com/issues/1110)) ([0050aa7](https://github.com/dallay/profiletailors.com/commit/0050aa76116631143c9a2934dfad0256929d4776))
* raise dialog content above overlay ([#639](https://github.com/dallay/profiletailors.com/issues/639)) ([f6488f3](https://github.com/dallay/profiletailors.com/commit/f6488f39421a3bd40c24cf088ed3dfc4cc937514))
* **security:** remediate deep-audit findings in invitations, waitlist, storage and publishing ([#1122](https://github.com/dallay/profiletailors.com/issues/1122)) ([c4dae57](https://github.com/dallay/profiletailors.com/commit/c4dae5781bdf57e34ef323165a10bca4cc6e7ec4))
* **sonarqube:** batch remediation of quality-gate findings ([#1026](https://github.com/dallay/profiletailors.com/issues/1026)) ([861e2c0](https://github.com/dallay/profiletailors.com/commit/861e2c07b4764fc5b08b91ccbfc24b06675b3738))
* **sonar:** resolve open quality gate issues ([#1066](https://github.com/dallay/profiletailors.com/issues/1066)) ([5cb33c7](https://github.com/dallay/profiletailors.com/commit/5cb33c763ffd33cf7456fe266edabc54ea2e494f))
* **tools/compliance:** upgrade vitest to v4.1.11 ([#837](https://github.com/dallay/profiletailors.com/issues/837)) ([06c16f3](https://github.com/dallay/profiletailors.com/commit/06c16f33b5aa5c479135c686d3a3c562e6bba54f))


### Refactoring

* **web:** share app and admin UI primitives ([#1109](https://github.com/dallay/profiletailors.com/issues/1109)) ([73f2117](https://github.com/dallay/profiletailors.com/commit/73f21179c1d1a95e7e87c78beb3734ca3ecadee2))


### Documentation

* 📝 Add docstrings to `feat/private-beta-launch-config` ([#888](https://github.com/dallay/profiletailors.com/issues/888)) ([ca3e19b](https://github.com/dallay/profiletailors.com/commit/ca3e19bbcf21be13425bf8bee9209d61f250530d))
* **maintenance:** reconcile Node.js and pnpm version requirements across documentation ([#892](https://github.com/dallay/profiletailors.com/issues/892)) ([b62048b](https://github.com/dallay/profiletailors.com/commit/b62048b6ede9f2a1a99763c1864abe653bbd2e3f))
* **readme:** generate professional README for every subproject ([#847](https://github.com/dallay/profiletailors.com/issues/847)) ([0824ad7](https://github.com/dallay/profiletailors.com/commit/0824ad7daef98bf3bcc5d146663c750281a71856))
* reconcile documentation with current implementation ([#957](https://github.com/dallay/profiletailors.com/issues/957)) ([dff392d](https://github.com/dallay/profiletailors.com/commit/dff392d32a0687c4cbe846ffd2a35df527a9c268))
* Remediate WCAG 2.2 AA / European Accessibility Act Conformance ([#771](https://github.com/dallay/profiletailors.com/issues/771)) ([d9ef2c8](https://github.com/dallay/profiletailors.com/commit/d9ef2c8ddee0705577988efe4ecfeb5b50a870f6))
* remove dead repository references ([#610](https://github.com/dallay/profiletailors.com/issues/610)) ([2e9fb93](https://github.com/dallay/profiletailors.com/commit/2e9fb93a9882e3e72748ff135a633af092f56a45))

## [0.3.12](https://github.com/dallay/profiletailors.com/compare/app@v0.3.11...app@v0.3.12) (2026-09-22)


### Bug Fixes

* **security:** remediate deep-audit findings in invitations, waitlist, storage and publishing ([#1122](https://github.com/dallay/profiletailors.com/issues/1122)) ([c4dae57](https://github.com/dallay/profiletailors.com/commit/c4dae5781bdf57e34ef323165a10bca4cc6e7ec4))

## [0.3.11](https://github.com/dallay/profiletailors.com/compare/app@v0.3.10...app@v0.3.11) (2026-09-21)


### Features

* **invitation:** add registration preflight contract ([#1114](https://github.com/dallay/profiletailors.com/issues/1114)) ([41b893d](https://github.com/dallay/profiletailors.com/commit/41b893dc4e1375e4fd53e0a577845413ec00583b))

## [0.3.10](https://github.com/dallay/profiletailors.com/compare/app@v0.3.9...app@v0.3.10) (2026-09-20)


### Features

* **frontend:** release-driven deployment to Cloudflare Pages ([#1103](https://github.com/dallay/profiletailors.com/issues/1103)) ([ddd70b5](https://github.com/dallay/profiletailors.com/commit/ddd70b5f672c741e979276df941dee2f894c6d97))
* **version-badge:** add version badge to app, admin, and marketing ([#1089](https://github.com/dallay/profiletailors.com/issues/1089)) ([94f4435](https://github.com/dallay/profiletailors.com/commit/94f443508f1f2ff469bd4ced602c476e2bbb3819))


### Bug Fixes

* **quality:** resolve SonarQube S107 and accessibility issues ([#1110](https://github.com/dallay/profiletailors.com/issues/1110)) ([0050aa7](https://github.com/dallay/profiletailors.com/commit/0050aa76116631143c9a2934dfad0256929d4776))


### Refactoring

* **web:** share app and admin UI primitives ([#1109](https://github.com/dallay/profiletailors.com/issues/1109)) ([73f2117](https://github.com/dallay/profiletailors.com/commit/73f21179c1d1a95e7e87c78beb3734ca3ecadee2))

## [0.3.9](https://github.com/dallay/profiletailors.com/compare/app@v0.3.8...app@v0.3.9) (2026-09-18)


### Bug Fixes

* **sonar:** resolve open quality gate issues ([#1066](https://github.com/dallay/profiletailors.com/issues/1066)) ([5cb33c7](https://github.com/dallay/profiletailors.com/commit/5cb33c763ffd33cf7456fe266edabc54ea2e494f))

## [0.3.8](https://github.com/dallay/profiletailors.com/compare/app@v0.3.7...app@v0.3.8) (2026-09-15)


### Features

* **app:** prioritize primary dashboard KPI ([#1049](https://github.com/dallay/profiletailors.com/issues/1049)) ([68495da](https://github.com/dallay/profiletailors.com/commit/68495da13623fec3fbd6524d914d0ffda9a54dad))


### Bug Fixes

* **a11y:** associate waitlist email label and fallback channel avatar alt text ([#1054](https://github.com/dallay/profiletailors.com/issues/1054)) ([da92132](https://github.com/dallay/profiletailors.com/commit/da9213293f343052908b0d1096434a48327e1c3e))
* **sonarqube:** batch remediation of quality-gate findings ([#1026](https://github.com/dallay/profiletailors.com/issues/1026)) ([861e2c0](https://github.com/dallay/profiletailors.com/commit/861e2c07b4764fc5b08b91ccbfc24b06675b3738))

## [0.3.7](https://github.com/dallay/profiletailors.com/compare/app@v0.3.6...app@v0.3.7) (2026-09-11)


### Features

* Add gallery view and refine ideas composer experience ([#923](https://github.com/dallay/profiletailors.com/issues/923)) ([52d85cb](https://github.com/dallay/profiletailors.com/commit/52d85cb5893ba4ec9db760620787c615b871bfb5))
* **analytics:** add post performance details ([#979](https://github.com/dallay/profiletailors.com/issues/979)) ([83d6e11](https://github.com/dallay/profiletailors.com/commit/83d6e1175e1cac8777a6eeeea46bc914cf426357))
* **invitation:** accept invitations registration flow (DALLAY-567) ([#1011](https://github.com/dallay/profiletailors.com/issues/1011)) ([15c1f67](https://github.com/dallay/profiletailors.com/commit/15c1f67a1a02351fedf22de637fdce57bf7d80a0))
* **publishing:** add bulk scheduling with CSV validation ([#922](https://github.com/dallay/profiletailors.com/issues/922)) ([2a1946b](https://github.com/dallay/profiletailors.com/commit/2a1946b667d0fac392ad8df93c79d67cef3c2526))
* Redesign settings center and add account, security, and user preferences management ([#978](https://github.com/dallay/profiletailors.com/issues/978)) ([b066f17](https://github.com/dallay/profiletailors.com/commit/b066f173a8d5330319de2490c0ca661fcfa6ab96))
* **settings:** redesign settings center IA and hierarchy ([#985](https://github.com/dallay/profiletailors.com/issues/985)) ([0de42fe](https://github.com/dallay/profiletailors.com/commit/0de42fe3f436e6a7133d81e8525fb4653a42c095))


### Bug Fixes

* **app:** clean Biome lint warnings ([#924](https://github.com/dallay/profiletailors.com/issues/924)) ([bd6bdfa](https://github.com/dallay/profiletailors.com/commit/bd6bdfa9dbe97b8eac984c29d88c575455204146))
* **app:** stub SidebarNavSection in App.test.ts to eliminate RouterLink warning ([#926](https://github.com/dallay/profiletailors.com/issues/926)) ([a8f8fa5](https://github.com/dallay/profiletailors.com/commit/a8f8fa503e27e0193cf00d43da56b6380029ee70))
* **frontend:** reconcile verified route drift ([#939](https://github.com/dallay/profiletailors.com/issues/939)) ([5d06123](https://github.com/dallay/profiletailors.com/commit/5d06123464ea0c6657efa92ddf9d800cf02e5b49))
* **notifications:** dispatch invitation emails ([#927](https://github.com/dallay/profiletailors.com/issues/927)) ([ed46918](https://github.com/dallay/profiletailors.com/commit/ed469186d873c1b2fb2078e7a496772f2925cdb0))
* prevent Playwright worktree hangs ([#976](https://github.com/dallay/profiletailors.com/issues/976)) ([fefd3db](https://github.com/dallay/profiletailors.com/commit/fefd3db76b51002dc47d90f3be310ae243e23651))


### Documentation

* reconcile documentation with current implementation ([#957](https://github.com/dallay/profiletailors.com/issues/957)) ([dff392d](https://github.com/dallay/profiletailors.com/commit/dff392d32a0687c4cbe846ffd2a35df527a9c268))

## [0.3.6](https://github.com/dallay/profiletailors.com/compare/app@v0.3.5...app@v0.3.6) (2026-08-30)


### Features

* **ideas:** redesign idea canvas and unify idea composer with publishing handoff ([#914](https://github.com/dallay/profiletailors.com/issues/914)) ([ad61ee4](https://github.com/dallay/profiletailors.com/commit/ad61ee44845d3f4ac2cdec478e5906fd73882ac2))


### Bug Fixes

* **ideas:** add missing input labels and remove redundant ternary operation ([#917](https://github.com/dallay/profiletailors.com/issues/917)) ([ccf550c](https://github.com/dallay/profiletailors.com/commit/ccf550c08715bf8b8f7e0e46848691e9f407fc5c))

## [0.3.5](https://github.com/dallay/profiletailors.com/compare/app@v0.3.4...app@v0.3.5) (2026-08-29)


### Bug Fixes

* **beta:** wire private beta activation flow ([#883](https://github.com/dallay/profiletailors.com/issues/883)) ([e1e7fcf](https://github.com/dallay/profiletailors.com/commit/e1e7fcfeb331416b1445a7868771fcf4d5419d38))


### Documentation

* 📝 Add docstrings to `feat/private-beta-launch-config` ([#888](https://github.com/dallay/profiletailors.com/issues/888)) ([ca3e19b](https://github.com/dallay/profiletailors.com/commit/ca3e19bbcf21be13425bf8bee9209d61f250530d))
* **maintenance:** reconcile Node.js and pnpm version requirements across documentation ([#892](https://github.com/dallay/profiletailors.com/issues/892)) ([b62048b](https://github.com/dallay/profiletailors.com/commit/b62048b6ede9f2a1a99763c1864abe653bbd2e3f))

## [0.3.4](https://github.com/dallay/profiletailors.com/compare/app@v0.3.3...app@v0.3.4) (2026-08-26)


### Features

* **app:** complete private beta invitation acceptance ([#853](https://github.com/dallay/profiletailors.com/issues/853)) ([e23aea9](https://github.com/dallay/profiletailors.com/commit/e23aea9eb15d9bcddecd2277f796b1d7fcb43fa3))
* **publishing:** add Markdown editor to post composer ([#848](https://github.com/dallay/profiletailors.com/issues/848)) ([ff2c023](https://github.com/dallay/profiletailors.com/commit/ff2c023c546ad22709f824756325ad4e2bf74182))


### Documentation

* **readme:** generate professional README for every subproject ([#847](https://github.com/dallay/profiletailors.com/issues/847)) ([0824ad7](https://github.com/dallay/profiletailors.com/commit/0824ad7daef98bf3bcc5d146663c750281a71856))

## [0.3.3](https://github.com/dallay/profiletailors.com/compare/app@v0.3.2...app@v0.3.3) (2026-08-24)


### Features

* **automation:** rename agent artifacts to match task identity and harden finding lifecycle ([#830](https://github.com/dallay/profiletailors.com/issues/830)) ([72eed11](https://github.com/dallay/profiletailors.com/commit/72eed11589250954a38c2a99d1800959050f1a9a))
* isolate worktree runtimes and development services ([ee0c376](https://github.com/dallay/profiletailors.com/commit/ee0c37649c5bc3af829563c389f79cadd75310de))


### Bug Fixes

* **tools/compliance:** upgrade vitest to v4.1.11 ([#837](https://github.com/dallay/profiletailors.com/issues/837)) ([06c16f3](https://github.com/dallay/profiletailors.com/commit/06c16f33b5aa5c479135c686d3a3c562e6bba54f))

## [0.3.2](https://github.com/dallay/profiletailors.com/compare/app@v0.3.1...app@v0.3.2) (2026-08-14)


### Features

* **consent:** replace blocking consent modal with non-modal banner and harden privacy-browser behavior ([#775](https://github.com/dallay/profiletailors.com/issues/775)) ([26b10a8](https://github.com/dallay/profiletailors.com/commit/26b10a8da1d27b3a6357e8fbc977bca380f812ca))
* **ddd:** annotate Kotlin domain across contexts and add architecture governance skills ([#680](https://github.com/dallay/profiletailors.com/issues/680)) ([2d279fa](https://github.com/dallay/profiletailors.com/commit/2d279fa2bda598f82e88a1402baa2934e0cc9a73))


### Bug Fixes

* **deps:** update dependency @tanstack/vue-table to v9 ([#758](https://github.com/dallay/profiletailors.com/issues/758)) ([cabfa38](https://github.com/dallay/profiletailors.com/commit/cabfa380d71e0b660dc91393ae019fc271374602))
* **deps:** update dependency driver.js to ^1.8.0 ([#714](https://github.com/dallay/profiletailors.com/issues/714)) ([c40c28c](https://github.com/dallay/profiletailors.com/commit/c40c28c2a8ad58c5c4680a3ff7b24e9b9a895352))
* **deps:** update vue core ([#718](https://github.com/dallay/profiletailors.com/issues/718)) ([899e686](https://github.com/dallay/profiletailors.com/commit/899e68665bfd5379a6fcbe00360e8f0f8e3880c9))
* local E2E accessibility and landmark landmark findings ([#769](https://github.com/dallay/profiletailors.com/issues/769)) ([f620b59](https://github.com/dallay/profiletailors.com/commit/f620b59caf8018bae3e8682dd3600fad015fa44c))


### Documentation

* Remediate WCAG 2.2 AA / European Accessibility Act Conformance ([#771](https://github.com/dallay/profiletailors.com/issues/771)) ([d9ef2c8](https://github.com/dallay/profiletailors.com/commit/d9ef2c8ddee0705577988efe4ecfeb5b50a870f6))

## [0.3.1](https://github.com/dallay/profiletailors.com/compare/app@v0.3.0...app@v0.3.1) (2026-08-08)


### Features

* **a11y:** add focus trap, heading hierarchy, and semantic navigation ([#542](https://github.com/dallay/profiletailors.com/issues/542)) ([04a0cad](https://github.com/dallay/profiletailors.com/commit/04a0cad04cc97b43bd225d662806af8677217261))
* Add recurring post scheduling across publishing ([#552](https://github.com/dallay/profiletailors.com/issues/552)) ([b94fdfc](https://github.com/dallay/profiletailors.com/commit/b94fdfcd39b8b65de448b4658c01f26eb6b95c58))
* **platform-admin:** add waitlist invitation management with transactional boundary fix ([#544](https://github.com/dallay/profiletailors.com/issues/544)) ([841c65c](https://github.com/dallay/profiletailors.com/commit/841c65c4b25de08d856efeb85248b2303e40014f))
* **platform:** integrate app capabilities and security hardening ([#577](https://github.com/dallay/profiletailors.com/issues/577)) ([c194f7d](https://github.com/dallay/profiletailors.com/commit/c194f7d7e0a2a60311e0ab3613b3f383ec14d365))


### Bug Fixes

* **api:** reconcile verified contract drift ([#559](https://github.com/dallay/profiletailors.com/issues/559)) ([348f01d](https://github.com/dallay/profiletailors.com/commit/348f01d347078256de5a43715763b486a4edfa08))
* **deps:** update tailwind css to ^4.3.3 ([#604](https://github.com/dallay/profiletailors.com/issues/604)) ([d123cc2](https://github.com/dallay/profiletailors.com/commit/d123cc25af557ac2a652617e51594cfc16ec251d))
* **deps:** update vue core ([#622](https://github.com/dallay/profiletailors.com/issues/622)) ([6c0b9b8](https://github.com/dallay/profiletailors.com/commit/6c0b9b8479142d6626cdfc31efa14a240fc535ec))
* **e2e:** resolve Playwright strict mode violation on password label ([#541](https://github.com/dallay/profiletailors.com/issues/541)) ([d7396e6](https://github.com/dallay/profiletailors.com/commit/d7396e6cbcae1aa7706e9ca47017e53820589371))
* raise dialog content above overlay ([#639](https://github.com/dallay/profiletailors.com/issues/639)) ([f6488f3](https://github.com/dallay/profiletailors.com/commit/f6488f39421a3bd40c24cf088ed3dfc4cc937514))


### Documentation

* remove dead repository references ([#610](https://github.com/dallay/profiletailors.com/issues/610)) ([2e9fb93](https://github.com/dallay/profiletailors.com/commit/2e9fb93a9882e3e72748ff135a633af092f56a45))

## [0.3.0](https://github.com/dallay/profiletailors.com/compare/app@v0.2.3...app@v0.3.0) (2026-07-30)


### ⚠ BREAKING CHANGES

* **tests:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.

### Features

* accessibility audit fixes, focus trap composable, and publishing backend improvements ([#139](https://github.com/dallay/profiletailors.com/issues/139)) ([67c9444](https://github.com/dallay/profiletailors.com/commit/67c94447cdc224652788cdc355268fb4ab63f4c0))
* add E2E integration test suite for auth flow with WebKit fixes ([#80](https://github.com/dallay/profiletailors.com/issues/80)) ([11b8190](https://github.com/dallay/profiletailors.com/commit/11b8190136651e5662e89d4daefe5549dad99fe0))
* Add email verification status to user profile and infrastructure ([d6d6e7b](https://github.com/dallay/profiletailors.com/commit/d6d6e7b43e9663eb76ee418ce030a889c3295c85))
* add LinkedIn channel avatar support with backend persistence and frontend fallback ([743ae47](https://github.com/dallay/profiletailors.com/commit/743ae47dbf8ff621d4a4cef222dae44155a3e1bb))
* add state management for dashboard engagement and implement type safety in SparklineChart ([39a7ca0](https://github.com/dallay/profiletailors.com/commit/39a7ca08e54729f8fc1d98bffb0db977c4a2f17d))
* Add workspace icon support (Lucide icons, phase 1) ([#81](https://github.com/dallay/profiletailors.com/issues/81)) ([09ed42f](https://github.com/dallay/profiletailors.com/commit/09ed42fb77d4abe522a800645bd94b204a08f93c))
* **app:** add password recovery frontend flow ([#506](https://github.com/dallay/profiletailors.com/issues/506)) ([15d26f7](https://github.com/dallay/profiletailors.com/commit/15d26f77ee1b2a0b3ec749c93bcce5dc4faf94da))
* **app:** fix LinkedIn preview truncation — componentize preview by network ([#134](https://github.com/dallay/profiletailors.com/issues/134)) ([f4fa409](https://github.com/dallay/profiletailors.com/commit/f4fa409a767a3ffdae2b07cd1019875fe5250887))
* **app:** modularize auth, workspace, and settings into modules ([#311](https://github.com/dallay/profiletailors.com/issues/311)) ([35ee333](https://github.com/dallay/profiletailors.com/commit/35ee333048b1c448261444954ae7cd737921180c))
* **app:** modularize dashboard into feature module ([#327](https://github.com/dallay/profiletailors.com/issues/327)) ([0497e88](https://github.com/dallay/profiletailors.com/commit/0497e88d8b08e237fd73c8af34217a5fe634353c))
* **app:** modularize media into feature module (#DALLAY-469) ([c502a03](https://github.com/dallay/profiletailors.com/commit/c502a03815ec16f00ac23a498094739de8b74eb9))
* **app:** modularize media into feature module (#DALLAY-469) ([89dd52d](https://github.com/dallay/profiletailors.com/commit/89dd52d7c9821bdf8065b2f8d0146be1288fb34e))
* **app:** modularize publishing into feature module ([#330](https://github.com/dallay/profiletailors.com/issues/330)) ([4ff5d7d](https://github.com/dallay/profiletailors.com/commit/4ff5d7d075de57ead3f88148da30b42c286d19ac))
* **app:** Phase 5 — Shared, layouts, and cleanup ([#332](https://github.com/dallay/profiletailors.com/issues/332)) ([889f292](https://github.com/dallay/profiletailors.com/commit/889f292761d2a9ccfdf79b2c14cdaec42c634bf4))
* **app:** redesign login/register with responsive UI, capability gates, and accessibility ([#524](https://github.com/dallay/profiletailors.com/issues/524)) ([dfb500f](https://github.com/dallay/profiletailors.com/commit/dfb500f25cbe660578198f00cf0453b9bd11990e))
* **auth:** harden local auth, stabilize register-flow E2E, add coverage ([#111](https://github.com/dallay/profiletailors.com/issues/111)) ([7098431](https://github.com/dallay/profiletailors.com/commit/709843133719a84407ab93355a600d86ad4a9f23))
* **auth:** implement session refresh with HttpOnly cookie and in-memory access token ([#27](https://github.com/dallay/profiletailors.com/issues/27)) ([6ae3db0](https://github.com/dallay/profiletailors.com/commit/6ae3db00d1b8565e610ee4daf5005ab5543ab7fc))
* backend env loading, tenancy workspace, frontend dashboard, security fixes ([#78](https://github.com/dallay/profiletailors.com/issues/78)) ([7be0b4b](https://github.com/dallay/profiletailors.com/commit/7be0b4b48d97db515486574b150608446bed7b2e))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([8f94cd5](https://github.com/dallay/profiletailors.com/commit/8f94cd5022d2130ec1e8a18bea03d0be4d5858a3))
* **calendar:** add publication click event and improve accessibility in month view ([#145](https://github.com/dallay/profiletailors.com/issues/145)) ([b6f1d93](https://github.com/dallay/profiletailors.com/commit/b6f1d93ccbbcadcb03ade6a06f5e1aad8ee0b966))
* **calendar:** add thumbnail rendering in week view and improve layout ([f6698fc](https://github.com/dallay/profiletailors.com/commit/f6698fc0a1f5e325f14b5cedf8fcd4ddafce521f))
* **composer:** add media picker shell ([#242](https://github.com/dallay/profiletailors.com/issues/242)) ([dfa5ad4](https://github.com/dallay/profiletailors.com/commit/dfa5ad4cf7d21d263ec82782b1a6206a0fb60eea))
* **composer:** consolidate media attachment flow with compact rail, staged selection, upload reconciliation, and Unsplash provider ([#254](https://github.com/dallay/profiletailors.com/issues/254)) ([45bbc19](https://github.com/dallay/profiletailors.com/commit/45bbc19c94c2235c8f25cae433f04224289aab00))
* connect Vue SPA channels to Spring Boot LinkedIn backend ([#75](https://github.com/dallay/profiletailors.com/issues/75)) ([64e6ccc](https://github.com/dallay/profiletailors.com/commit/64e6ccc65c987147c170cd335f974406953dd123))
* **consent:** implement frontend consent management system ([#480](https://github.com/dallay/profiletailors.com/issues/480)) ([8d71ba7](https://github.com/dallay/profiletailors.com/commit/8d71ba7bf4c0a123a956d9bea56645d2623e1c62))
* dallay 433 media asset deduplication content addressed storage ([#463](https://github.com/dallay/profiletailors.com/issues/463)) ([a99cc59](https://github.com/dallay/profiletailors.com/commit/a99cc590e694b97b891d8d5e2f8ec0941b2f0f4c))
* **dashboard:** implement SMOS social media operations dashboard ([#77](https://github.com/dallay/profiletailors.com/issues/77)) ([a4d1cb4](https://github.com/dallay/profiletailors.com/commit/a4d1cb46a78759d578d94ea8e1f4bbd696faab2d))
* expand app shell, API versioning docs, and backend test coverage ([#29](https://github.com/dallay/profiletailors.com/issues/29)) ([2318f50](https://github.com/dallay/profiletailors.com/commit/2318f50fee6404116bc195da6552d47ac43b559b))
* **governance:** add DMCA takedown report UI and review dashboard (DALLAY-499 Phase 2) ([#417](https://github.com/dallay/profiletailors.com/issues/417)) ([0c3bd68](https://github.com/dallay/profiletailors.com/commit/0c3bd68afa86bd29d6b3150e195f8fa09abb7a5f))
* **identity:** add registration control gate and public capabilities API ([#395](https://github.com/dallay/profiletailors.com/issues/395)) ([e2dc7d9](https://github.com/dallay/profiletailors.com/commit/e2dc7d91aca3b8a1cb26dcfe38d6530d2a0d4fe2))
* **identity:** enforce age eligibility and terms acceptance during registration ([#387](https://github.com/dallay/profiletailors.com/issues/387)) ([2da26fb](https://github.com/dallay/profiletailors.com/commit/2da26fb9ee67a86e7542b2bf08e7c46072d358b3))
* **identity:** implement account closure feature (DALLAY-497) ([#430](https://github.com/dallay/profiletailors.com/issues/430)) ([f5e98be](https://github.com/dallay/profiletailors.com/commit/f5e98beda90a524e200e1a31cf19a510d66998fd))
* Implement workspace switcher in sidebar header ([#76](https://github.com/dallay/profiletailors.com/issues/76)) ([c0f1190](https://github.com/dallay/profiletailors.com/commit/c0f11901d02d371f2d637904d2ae381f9d6eca95))
* Introduce LinkedIn preview panel & truncation ([5c38c71](https://github.com/dallay/profiletailors.com/commit/5c38c71ef48cbbcdb86a0f354596dccb998825ca))
* **marketing:** bootstrap Vue 3 skeleton app ([#19](https://github.com/dallay/profiletailors.com/issues/19)) ([62fb05a](https://github.com/dallay/profiletailors.com/commit/62fb05aa730944e91711ae27bf9d587bd12ced86))
* **media-copyright-takedown:** complete SDD cycle — implement, verify, and archive ([4a53332](https://github.com/dallay/profiletailors.com/commit/4a5333212ba8f309f55aabdda1e57dbabea117f2))
* **media,ci:** workspace-level CAS media dedup + Postgres Testcontainers + detekt v2 + Biome root (size-exception) ([#174](https://github.com/dallay/profiletailors.com/issues/174)) ([baac461](https://github.com/dallay/profiletailors.com/commit/baac461c2e933991f9cbfa8c2493465cea512bbf))
* **media:** add centralized media library MVP ([#110](https://github.com/dallay/profiletailors.com/issues/110)) ([8f07e25](https://github.com/dallay/profiletailors.com/commit/8f07e25cf5ff00cb6959073e39b29dbd039b94b2))
* **media:** add licence schema and attribution display (DALLAY-499 Phase 1) ([#412](https://github.com/dallay/profiletailors.com/issues/412)) ([f53243b](https://github.com/dallay/profiletailors.com/commit/f53243be5e6ec30da5dccc901305cfb45a8465bc))
* **media:** add local auth and media library workflows ([#120](https://github.com/dallay/profiletailors.com/issues/120)) ([6e70486](https://github.com/dallay/profiletailors.com/commit/6e704868f3d1003d58973164f6fcbc0502207951))
* **media:** external asset metadata schema and H2 elimination ([#240](https://github.com/dallay/profiletailors.com/issues/240)) ([b432323](https://github.com/dallay/profiletailors.com/commit/b432323143548da8e1cb4bd70c6749622a1cf5bb))
* **media:** integrate Unsplash as first media provider ([#249](https://github.com/dallay/profiletailors.com/issues/249)) ([d06f833](https://github.com/dallay/profiletailors.com/commit/d06f83391eb2cee0f38263a1a1f99c31f8927a61))
* **privacy:** implement DSAR workflows for GDPR/CCPA compliance ([#392](https://github.com/dallay/profiletailors.com/issues/392)) ([9c46ac1](https://github.com/dallay/profiletailors.com/commit/9c46ac1d458b2b699921e1249d1181b9aa1d6eb9))
* **proxy:** add proxyImageUrl function for media URL handling ([70b2d86](https://github.com/dallay/profiletailors.com/commit/70b2d86dd9d5effe9395fa00e80c2901122d6fd6))
* **publishing:** add failure visibility and retry recovery for MVP core publishing ([#303](https://github.com/dallay/profiletailors.com/issues/303)) ([96efe6a](https://github.com/dallay/profiletailors.com/commit/96efe6a3bab94fe0838e651a3bdedf9827eb1fdb))
* **publishing:** add LinkedIn Publishing MVP with workspace-scoped social media management ([#39](https://github.com/dallay/profiletailors.com/issues/39)) ([3e17d7e](https://github.com/dallay/profiletailors.com/commit/3e17d7ea4e548471dfa0c911b88edf95d5c2cc06))
* **publishing:** add resolved provider catalog ([#464](https://github.com/dallay/profiletailors.com/issues/464)) ([e5e7fc1](https://github.com/dallay/profiletailors.com/commit/e5e7fc18a06666e68848fd1aeb0919a8978dd2a6))
* **publishing:** complete backend-integrated edit/delete for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#143](https://github.com/dallay/profiletailors.com/issues/143)) ([60bc76e](https://github.com/dallay/profiletailors.com/commit/60bc76e5070220036a8bb0508a401a3bd0441371))
* **publishing:** enhance provider catalog response with lowercase provider names ([07219d5](https://github.com/dallay/profiletailors.com/commit/07219d5a7f5b06b051722154e8ab960f52d2a35e))
* **publishing:** improve user-facing error messages for failed post publishing ([#335](https://github.com/dallay/profiletailors.com/issues/335)) ([dbd289a](https://github.com/dallay/profiletailors.com/commit/dbd289acfe793b806a5611a5403a9b1a5cedc52d))
* **publishing:** LinkedIn integration publication ([#99](https://github.com/dallay/profiletailors.com/issues/99)) ([5f15d0a](https://github.com/dallay/profiletailors.com/commit/5f15d0a0c9b2e81b4cfc7ab9eddd5d632a756b0c))
* **publishing:** real delete endpoint + persisted edit for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#138](https://github.com/dallay/profiletailors.com/issues/138)) ([ed06c17](https://github.com/dallay/profiletailors.com/commit/ed06c17e013d5dee68d2c47188b01a8d496a4d56))
* refactor App shell into 10 focused components and add image proxy API ([#88](https://github.com/dallay/profiletailors.com/issues/88)) ([62d313e](https://github.com/dallay/profiletailors.com/commit/62d313ed6fede794e6b1f3e35675a0a69d8a8501))
* refactor post scheduling to single-account selection and fix credential resolution path ([#86](https://github.com/dallay/profiletailors.com/issues/86)) ([961998d](https://github.com/dallay/profiletailors.com/commit/961998df27eec2984c4a9924f266f5c164949915))
* remove username field from registration flow ([#71](https://github.com/dallay/profiletailors.com/issues/71)) ([1d6640c](https://github.com/dallay/profiletailors.com/commit/1d6640cbd0d436574d311469ffd2bdc89b549003))
* restyle scheduler publication cards with provider icons ([#284](https://github.com/dallay/profiletailors.com/issues/284)) ([7973e48](https://github.com/dallay/profiletailors.com/commit/7973e485be5904c38aca27f1f0bed43a0fe4b9fd))
* **scheduler:** add canonical routes and URL codec composable ([#141](https://github.com/dallay/profiletailors.com/issues/141)) ([02c6e8f](https://github.com/dallay/profiletailors.com/commit/02c6e8f99ebed9d3043a77be3e354b3ba5e477d1))
* **scheduler:** E2E tests, CI workflow, and full-stack integration ([#101](https://github.com/dallay/profiletailors.com/issues/101)) ([12fd5a8](https://github.com/dallay/profiletailors.com/commit/12fd5a82fe07855758c8e549bd7c4f9a64c12977))
* **scheduler:** make calendar view URL-addressable with canonical routes and composable codec ([#154](https://github.com/dallay/profiletailors.com/issues/154)) ([eb36dcb](https://github.com/dallay/profiletailors.com/commit/eb36dcbd455d3756674c3b41a83aa64854f145eb))
* **scheduler:** replace calendar header dropdown emojis with Lucide SVG icons ([#301](https://github.com/dallay/profiletailors.com/issues/301)) ([c01cc42](https://github.com/dallay/profiletailors.com/commit/c01cc42263463790fd442154c1e7b853fb10e6fc))
* **scheduler:** standardize URL state and deep-linkable post details ([#292](https://github.com/dallay/profiletailors.com/issues/292)) ([7c3d63a](https://github.com/dallay/profiletailors.com/commit/7c3d63ae988eff4debaf6a1f3bcc0436b05bd2d0))
* **tenancy:** implement concrete R2DBC repositories and missing owner removal handler ([#271](https://github.com/dallay/profiletailors.com/issues/271)) ([5100bdd](https://github.com/dallay/profiletailors.com/commit/5100bdda8bba28cac67b266fca4962956bb5d552))
* **tests:** bootstrap Vitest for Vue app + backend publishing test coverage ([#64](https://github.com/dallay/profiletailors.com/issues/64)) ([5c716e7](https://github.com/dallay/profiletailors.com/commit/5c716e750722e50b9d7b679b675adfd537f64b5b))
* **transactions:** standardize reactive transaction strategy (closes [#195](https://github.com/dallay/profiletailors.com/issues/195)) ([#230](https://github.com/dallay/profiletailors.com/issues/230)) ([3e99e11](https://github.com/dallay/profiletailors.com/commit/3e99e117288130cc12e36596902fde5290e0cf2b))
* **verification:** add BDD scenarios and E2E tests for email verification media gate ([#216](https://github.com/dallay/profiletailors.com/issues/216)) ([fda809a](https://github.com/dallay/profiletailors.com/commit/fda809aec4d483ebb3cde0c5e9b6031318d71255))
* **web:** add visual content calendar with day/week/month views, drag-drop, and store integration ([#67](https://github.com/dallay/profiletailors.com/issues/67)) ([799f525](https://github.com/dallay/profiletailors.com/commit/799f5250fcc811d1aeac9e767bc7fcda2fa5208b)), closes [#52](https://github.com/dallay/profiletailors.com/issues/52)
* **web:** move channels into global sidebar, remove in-page channel manager ([#72](https://github.com/dallay/profiletailors.com/issues/72)) ([cc9bcaa](https://github.com/dallay/profiletailors.com/commit/cc9bcaa8e323ef2fdbe9be0d780918ad39777c2f))
* wrap multi-write operations in transactional boundaries for 3 handlers ([#227](https://github.com/dallay/profiletailors.com/issues/227)) ([af2c8dd](https://github.com/dallay/profiletailors.com/commit/af2c8dd0f4930c850fc2755f02afa66a0920b9fd))


### Bug Fixes

* 13 code-review findings across apps/web/app and openspec/specs ([#156](https://github.com/dallay/profiletailors.com/issues/156)) ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* address CodeRabbit review findings for App shell + image proxy ([#90](https://github.com/dallay/profiletailors.com/issues/90)) ([d418d3d](https://github.com/dallay/profiletailors.com/commit/d418d3dc06b88420e0c78d09949245bce7a97c19))
* address Kody AI code review findings — type safety and avatar fallback state reset ([0163975](https://github.com/dallay/profiletailors.com/commit/016397522f3c5988f35d6504b5d43b91c3cc6a82))
* **app:** address media module review feedback ([c046b3c](https://github.com/dallay/profiletailors.com/commit/c046b3c212889735b00b4947beed3565a601a4e8))
* **app:** preserve media polling error handling ([710174a](https://github.com/dallay/profiletailors.com/commit/710174af7a082f2fb0abb3ee09c7b284768c24e5))
* **app:** use distinct icons for navigation and composer controls ([1e64fcc](https://github.com/dallay/profiletailors.com/commit/1e64fcc4a38cbfc061e3845bb1a69ca60da4cc34))
* **auth:** assign WORKSPACE_OWNER role on provisioning, fix settings UX audit, and fix dialog transparency ([#91](https://github.com/dallay/profiletailors.com/issues/91)) ([5b337a0](https://github.com/dallay/profiletailors.com/commit/5b337a084934f382e0170bf4a3a9db06414a7a4c))
* **auth:** improve sign-in form semantics ([#494](https://github.com/dallay/profiletailors.com/issues/494)) ([c090a43](https://github.com/dallay/profiletailors.com/commit/c090a43b7186afcaae11ff5acc562719d892ce95))
* **calendar:** contain scroll to timeline and add thin native scrollbar utility ([#273](https://github.com/dallay/profiletailors.com/issues/273)) ([8457078](https://github.com/dallay/profiletailors.com/commit/8457078acd73d4ef7304348e7dc08b56ebb867c4))
* **chart:** restore missing Vue imports in ChartContainer ([b35d64c](https://github.com/dallay/profiletailors.com/commit/b35d64cd8f181ad5b5b298952ecdf3682c5ac1a7))
* **ci:** update stale workflow to common-actions v2.2.2 ([#269](https://github.com/dallay/profiletailors.com/issues/269)) ([d0a58ae](https://github.com/dallay/profiletailors.com/commit/d0a58ae65e8e71cd2633de344533d6d03740e065))
* CodeRabbit auto-fixes for PR [#498](https://github.com/dallay/profiletailors.com/issues/498) ([#501](https://github.com/dallay/profiletailors.com/issues/501)) ([be36730](https://github.com/dallay/profiletailors.com/commit/be36730cf2ea666abe710c8f0bba127109f1bd22))
* CodeRabbit auto-fixes for PR [#504](https://github.com/dallay/profiletailors.com/issues/504) ([#505](https://github.com/dallay/profiletailors.com/issues/505)) ([7a28f62](https://github.com/dallay/profiletailors.com/commit/7a28f621406e6fa5ddd4a16d61e99a610252da76))
* **composer:** wire selectedChannelId into media picker and fix effectiveAttachmentLimit ([ee509e4](https://github.com/dallay/profiletailors.com/commit/ee509e40a8276ffa41aba61952d2b86807b88ef9))
* **deps:** address ~74 Dependabot alerts - Spring Boot, Jackson, Netty, Astro, vite, undici, hono ([#162](https://github.com/dallay/profiletailors.com/issues/162)) ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* **deps:** update dependency @lucide/vue to v1.27.0 ([#521](https://github.com/dallay/profiletailors.com/issues/521)) ([01d66f3](https://github.com/dallay/profiletailors.com/commit/01d66f3004d5acbe3660a2e307602a17614cf580))
* **deps:** update dependency shadcn-vue to v2.8.0 ([#522](https://github.com/dallay/profiletailors.com/issues/522)) ([17ff4e6](https://github.com/dallay/profiletailors.com/commit/17ff4e6fdad3cb0756eb9893245bf9426c5e1732))
* **devops:** move backend HTTP port to 7638 (SMP_BACKEND_PORT) ([3abccd7](https://github.com/dallay/profiletailors.com/commit/3abccd78fdcb6b7a89278ab336d6d4a8fc1823a7))
* **dialog:** resolve Vue 3 self-recursion in Dialog components and clean E2E consent test suite ([#520](https://github.com/dallay/profiletailors.com/issues/520)) ([e8d09ee](https://github.com/dallay/profiletailors.com/commit/e8d09ee392a09d368daa52064f913c650b392757))
* **e2e:** restore composer media attachments fixtures and add E2E suite ([#272](https://github.com/dallay/profiletailors.com/issues/272)) ([b11b18b](https://github.com/dallay/profiletailors.com/commit/b11b18bf7ac874713c2357886ee069581137a41f))
* **i18n:** update Spanish translation for endpoint ([#74](https://github.com/dallay/profiletailors.com/issues/74)) ([117db77](https://github.com/dallay/profiletailors.com/commit/117db77ba3d9352c89ed2a8905e3bb09d2816927))
* **media:** transactional boundaries, compensation semantics, and CI alignment ([#229](https://github.com/dallay/profiletailors.com/issues/229)) ([405d8bc](https://github.com/dallay/profiletailors.com/commit/405d8bcd0bebe6d25d76aa4603166a9c326cd875))
* **platform:** enable rate limiting by default ([#182](https://github.com/dallay/profiletailors.com/issues/182)) ([0f2adf6](https://github.com/dallay/profiletailors.com/commit/0f2adf64baa1b2e4ae0ef0e4f23c49394054b728))
* **publishing:** reconcile backend publication identity on create and quick-create ([65a5d7c](https://github.com/dallay/profiletailors.com/commit/65a5d7c7315900c9ea619753d60946b52afbd93f))
* **publishing:** tri-state assetIds PATCH with edit hydration ([#223](https://github.com/dallay/profiletailors.com/issues/223)) ([2961147](https://github.com/dallay/profiletailors.com/commit/2961147b150423a48e8735997f9a79164d392fda))
* **quality:** align coverage reporting ([#116](https://github.com/dallay/profiletailors.com/issues/116)) ([62fed0f](https://github.com/dallay/profiletailors.com/commit/62fed0f78229de456186d08632d3b68ccb8c6a48))
* **quality:** resolve 14 SonarCloud issues blocking quality gate ([#436](https://github.com/dallay/profiletailors.com/issues/436)) ([1593ce7](https://github.com/dallay/profiletailors.com/commit/1593ce795490429a4703991422a559debb50923b))
* **quality:** resolve 3 SonarCloud issues blocking quality gate ([#437](https://github.com/dallay/profiletailors.com/issues/437)) ([f3de1a8](https://github.com/dallay/profiletailors.com/commit/f3de1a8f5721ea6447826ea0709b30649011c818))
* **quality:** resolve all SonarQube violations to pass quality gate ([#339](https://github.com/dallay/profiletailors.com/issues/339)) ([50bbf80](https://github.com/dallay/profiletailors.com/commit/50bbf80711f28f3d2eb5f80dddb5e5355291c875))
* resolve 19 SonarQube code smells and align Codecov exclusions ([#159](https://github.com/dallay/profiletailors.com/issues/159)) ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* **scheduler:** prevent scheduling publications in the past with 5-minute grace period ([#93](https://github.com/dallay/profiletailors.com/issues/93)) ([d7d866f](https://github.com/dallay/profiletailors.com/commit/d7d866f1ffd8444b9d70dc7935ff86a67eb79741))
* **scheduler:** restore post detail URL state ([d4ace06](https://github.com/dallay/profiletailors.com/commit/d4ace06b85ff01073d0572cf7d10e5271d225850))
* security vuln remediation ([#512](https://github.com/dallay/profiletailors.com/issues/512)) ([ec10d26](https://github.com/dallay/profiletailors.com/commit/ec10d26ba5820bb11eb4e8c9f40167f5401af48e))
* **security:** resolve 3 open code scanning alerts ([#187](https://github.com/dallay/profiletailors.com/issues/187)) ([1a9c580](https://github.com/dallay/profiletailors.com/commit/1a9c5809c616173a8afcde9a5256ac4b220eea0f))
* shell injection in setup-frontend GitHub Action — use env var ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* shell injection in setup-frontend GitHub Action — use env var ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* shell injection in setup-frontend GitHub Action — use env var ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* shell injection in setup-frontend GitHub Action — use env var ([ae84056](https://github.com/dallay/profiletailors.com/commit/ae8405615b105b9a0443f7262b130205251f4feb))
* Sidebar Responsiveness and Persistence ([#204](https://github.com/dallay/profiletailors.com/issues/204)) ([021b2b3](https://github.com/dallay/profiletailors.com/commit/021b2b302e8fcdf91e708a58c6230999f4f4aabf))
* **sonar:** quality gate - exclude shadcn wrappers, add coverage test, set v0.1.0 baseline ([#151](https://github.com/dallay/profiletailors.com/issues/151)) ([b5b2227](https://github.com/dallay/profiletailors.com/commit/b5b2227b4756b96ff9c3a0f2e5a3f03e622f5bd1))
* **sonar:** resolve SonarQube Quality Gate issues ([#411](https://github.com/dallay/profiletailors.com/issues/411)) ([2ddc7df](https://github.com/dallay/profiletailors.com/commit/2ddc7df2fe7a7611a7bc92cc8969d05332c76223))
* **test:** drop webkit from dashboard e2e matrix ([#331](https://github.com/dallay/profiletailors.com/issues/331)) ([a3909eb](https://github.com/dallay/profiletailors.com/commit/a3909eb63a3425d18112266f3b92c3785b98777f))
* **tests:** update proxyImageUrl test for improved readability ([7320f53](https://github.com/dallay/profiletailors.com/commit/7320f5356c1429e4b3df7613c4c0b79501e66c1c))
* **test:** unskip composer media e2e tests ([#343](https://github.com/dallay/profiletailors.com/issues/343)) ([bd15351](https://github.com/dallay/profiletailors.com/commit/bd153512f002dbbbc8d261110829536535af21a6))
* **test:** update CreatePostModal tests for channel-specific attachment limits ([e8b469d](https://github.com/dallay/profiletailors.com/commit/e8b469d9815595621518ab5cdfb51e2b6806b32a))
* unsplash image flow ([#329](https://github.com/dallay/profiletailors.com/issues/329)) ([e46ef4f](https://github.com/dallay/profiletailors.com/commit/e46ef4f723f9a7ed428042ab6cb85e16ffc26180))
* **ux:** prevent week grid overflow and add toast feedback on post creation ([#280](https://github.com/dallay/profiletailors.com/issues/280)) ([6146bf4](https://github.com/dallay/profiletailors.com/commit/6146bf425e4cbfefd53c4e1468a7fb726498508c))
* **web:** add missing vue imports in ChartContainer (toRefs, useId, computed, HTMLAttributes) ([40b8e90](https://github.com/dallay/profiletailors.com/commit/40b8e900261c62af0d2b306e4da6860c0b71f16e))


### Refactoring

* **composer:** extract media picker orchestration into useComposerMediaPicker composable ([68c05a0](https://github.com/dallay/profiletailors.com/commit/68c05a06e2bf52d6f1a43b0a47ddce7c1133043f))
* **publishing:** extract composer composables for testability ([#498](https://github.com/dallay/profiletailors.com/issues/498)) ([60e74fb](https://github.com/dallay/profiletailors.com/commit/60e74fb7ce7275a99319bdde35962397781bd4ea))
* **publishing:** extract ComposerSchedulePanel and ComposerChannelSelector ([#504](https://github.com/dallay/profiletailors.com/issues/504)) ([dc7cab4](https://github.com/dallay/profiletailors.com/commit/dc7cab4e6ee9e364bb49c347c84024c847a73774))
* Remove unsplashProviderEnabled feature flag — enable Unsplash permanently ([#294](https://github.com/dallay/profiletailors.com/issues/294)) ([16b2e9a](https://github.com/dallay/profiletailors.com/commit/16b2e9a04b1af42120d0a9508f6bf3fcf776c747))
* separate authorization domain interfaces and clean up unused code ([#18](https://github.com/dallay/profiletailors.com/issues/18)) ([9171a17](https://github.com/dallay/profiletailors.com/commit/9171a177f59949fd86611cd3f39dd94ae1f933ba))
* **web:** restructure sidebar into modular components ([#30](https://github.com/dallay/profiletailors.com/issues/30)) ([aa51b4e](https://github.com/dallay/profiletailors.com/commit/aa51b4ec39bdf2f3936038ac4b09e87185997673))


### Documentation

* reconcile documentation with current implementation ([#393](https://github.com/dallay/profiletailors.com/issues/393)) ([9946d90](https://github.com/dallay/profiletailors.com/commit/9946d90323785d392312be9447baab217bdf6edd))

## [0.2.3](https://github.com/dallay/profiletailors.com/compare/app@v0.2.2...app@v0.2.3) (2026-07-30)


### Bug Fixes

* **deps:** update dependency shadcn-vue to v2.8.0 ([#522](https://github.com/dallay/profiletailors.com/issues/522)) ([17ff4e6](https://github.com/dallay/profiletailors.com/commit/17ff4e6fdad3cb0756eb9893245bf9426c5e1732))

## [0.2.2](https://github.com/dallay/profiletailors.com/compare/app@v0.2.1...app@v0.2.2) (2026-07-30)


### Features

* **app:** redesign login/register with responsive UI, capability gates, and accessibility ([#524](https://github.com/dallay/profiletailors.com/issues/524)) ([dfb500f](https://github.com/dallay/profiletailors.com/commit/dfb500f25cbe660578198f00cf0453b9bd11990e))


### Bug Fixes

* **dialog:** resolve Vue 3 self-recursion in Dialog components and clean E2E consent test suite ([#520](https://github.com/dallay/profiletailors.com/issues/520)) ([e8d09ee](https://github.com/dallay/profiletailors.com/commit/e8d09ee392a09d368daa52064f913c650b392757))

## [0.2.1](https://github.com/dallay/profiletailors.com/compare/app@v0.2.0...app@v0.2.1) (2026-07-29)


### Features

* **app:** add password recovery frontend flow ([#506](https://github.com/dallay/profiletailors.com/issues/506)) ([15d26f7](https://github.com/dallay/profiletailors.com/commit/15d26f77ee1b2a0b3ec749c93bcce5dc4faf94da))
* **consent:** implement frontend consent management system ([#480](https://github.com/dallay/profiletailors.com/issues/480)) ([8d71ba7](https://github.com/dallay/profiletailors.com/commit/8d71ba7bf4c0a123a956d9bea56645d2623e1c62))
* dallay 433 media asset deduplication content addressed storage ([#463](https://github.com/dallay/profiletailors.com/issues/463)) ([a99cc59](https://github.com/dallay/profiletailors.com/commit/a99cc590e694b97b891d8d5e2f8ec0941b2f0f4c))
* **publishing:** add resolved provider catalog ([#464](https://github.com/dallay/profiletailors.com/issues/464)) ([e5e7fc1](https://github.com/dallay/profiletailors.com/commit/e5e7fc18a06666e68848fd1aeb0919a8978dd2a6))
* **publishing:** enhance provider catalog response with lowercase provider names ([07219d5](https://github.com/dallay/profiletailors.com/commit/07219d5a7f5b06b051722154e8ab960f52d2a35e))


### Bug Fixes

* **auth:** improve sign-in form semantics ([#494](https://github.com/dallay/profiletailors.com/issues/494)) ([c090a43](https://github.com/dallay/profiletailors.com/commit/c090a43b7186afcaae11ff5acc562719d892ce95))
* CodeRabbit auto-fixes for PR [#498](https://github.com/dallay/profiletailors.com/issues/498) ([#501](https://github.com/dallay/profiletailors.com/issues/501)) ([be36730](https://github.com/dallay/profiletailors.com/commit/be36730cf2ea666abe710c8f0bba127109f1bd22))
* CodeRabbit auto-fixes for PR [#504](https://github.com/dallay/profiletailors.com/issues/504) ([#505](https://github.com/dallay/profiletailors.com/issues/505)) ([7a28f62](https://github.com/dallay/profiletailors.com/commit/7a28f621406e6fa5ddd4a16d61e99a610252da76))
* security vuln remediation ([#512](https://github.com/dallay/profiletailors.com/issues/512)) ([ec10d26](https://github.com/dallay/profiletailors.com/commit/ec10d26ba5820bb11eb4e8c9f40167f5401af48e))


### Refactoring

* **publishing:** extract composer composables for testability ([#498](https://github.com/dallay/profiletailors.com/issues/498)) ([60e74fb](https://github.com/dallay/profiletailors.com/commit/60e74fb7ce7275a99319bdde35962397781bd4ea))
* **publishing:** extract ComposerSchedulePanel and ComposerChannelSelector ([#504](https://github.com/dallay/profiletailors.com/issues/504)) ([dc7cab4](https://github.com/dallay/profiletailors.com/commit/dc7cab4e6ee9e364bb49c347c84024c847a73774))

## [0.2.0](https://github.com/dallay/profiletailors.com/compare/app@v0.1.0...app@v0.2.0) (2026-07-23)


### ⚠ BREAKING CHANGES

* **tests:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.

### Features

* accessibility audit fixes, focus trap composable, and publishing backend improvements ([#139](https://github.com/dallay/profiletailors.com/issues/139)) ([67c9444](https://github.com/dallay/profiletailors.com/commit/67c94447cdc224652788cdc355268fb4ab63f4c0))
* add E2E integration test suite for auth flow with WebKit fixes ([#80](https://github.com/dallay/profiletailors.com/issues/80)) ([11b8190](https://github.com/dallay/profiletailors.com/commit/11b8190136651e5662e89d4daefe5549dad99fe0))
* Add email verification status to user profile and infrastructure ([d6d6e7b](https://github.com/dallay/profiletailors.com/commit/d6d6e7b43e9663eb76ee418ce030a889c3295c85))
* add LinkedIn channel avatar support with backend persistence and frontend fallback ([743ae47](https://github.com/dallay/profiletailors.com/commit/743ae47dbf8ff621d4a4cef222dae44155a3e1bb))
* add state management for dashboard engagement and implement type safety in SparklineChart ([39a7ca0](https://github.com/dallay/profiletailors.com/commit/39a7ca08e54729f8fc1d98bffb0db977c4a2f17d))
* Add workspace icon support (Lucide icons, phase 1) ([#81](https://github.com/dallay/profiletailors.com/issues/81)) ([09ed42f](https://github.com/dallay/profiletailors.com/commit/09ed42fb77d4abe522a800645bd94b204a08f93c))
* **app:** fix LinkedIn preview truncation — componentize preview by network ([#134](https://github.com/dallay/profiletailors.com/issues/134)) ([f4fa409](https://github.com/dallay/profiletailors.com/commit/f4fa409a767a3ffdae2b07cd1019875fe5250887))
* **app:** modularize auth, workspace, and settings into modules ([#311](https://github.com/dallay/profiletailors.com/issues/311)) ([35ee333](https://github.com/dallay/profiletailors.com/commit/35ee333048b1c448261444954ae7cd737921180c))
* **app:** modularize dashboard into feature module ([#327](https://github.com/dallay/profiletailors.com/issues/327)) ([0497e88](https://github.com/dallay/profiletailors.com/commit/0497e88d8b08e237fd73c8af34217a5fe634353c))
* **app:** modularize media into feature module (#DALLAY-469) ([c502a03](https://github.com/dallay/profiletailors.com/commit/c502a03815ec16f00ac23a498094739de8b74eb9))
* **app:** modularize media into feature module (#DALLAY-469) ([89dd52d](https://github.com/dallay/profiletailors.com/commit/89dd52d7c9821bdf8065b2f8d0146be1288fb34e))
* **app:** modularize publishing into feature module ([#330](https://github.com/dallay/profiletailors.com/issues/330)) ([4ff5d7d](https://github.com/dallay/profiletailors.com/commit/4ff5d7d075de57ead3f88148da30b42c286d19ac))
* **app:** Phase 5 — Shared, layouts, and cleanup ([#332](https://github.com/dallay/profiletailors.com/issues/332)) ([889f292](https://github.com/dallay/profiletailors.com/commit/889f292761d2a9ccfdf79b2c14cdaec42c634bf4))
* **auth:** harden local auth, stabilize register-flow E2E, add coverage ([#111](https://github.com/dallay/profiletailors.com/issues/111)) ([7098431](https://github.com/dallay/profiletailors.com/commit/709843133719a84407ab93355a600d86ad4a9f23))
* **auth:** implement session refresh with HttpOnly cookie and in-memory access token ([#27](https://github.com/dallay/profiletailors.com/issues/27)) ([6ae3db0](https://github.com/dallay/profiletailors.com/commit/6ae3db00d1b8565e610ee4daf5005ab5543ab7fc))
* backend env loading, tenancy workspace, frontend dashboard, security fixes ([#78](https://github.com/dallay/profiletailors.com/issues/78)) ([7be0b4b](https://github.com/dallay/profiletailors.com/commit/7be0b4b48d97db515486574b150608446bed7b2e))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([8f94cd5](https://github.com/dallay/profiletailors.com/commit/8f94cd5022d2130ec1e8a18bea03d0be4d5858a3))
* **calendar:** add publication click event and improve accessibility in month view ([#145](https://github.com/dallay/profiletailors.com/issues/145)) ([b6f1d93](https://github.com/dallay/profiletailors.com/commit/b6f1d93ccbbcadcb03ade6a06f5e1aad8ee0b966))
* **calendar:** add thumbnail rendering in week view and improve layout ([f6698fc](https://github.com/dallay/profiletailors.com/commit/f6698fc0a1f5e325f14b5cedf8fcd4ddafce521f))
* **composer:** add media picker shell ([#242](https://github.com/dallay/profiletailors.com/issues/242)) ([dfa5ad4](https://github.com/dallay/profiletailors.com/commit/dfa5ad4cf7d21d263ec82782b1a6206a0fb60eea))
* **composer:** consolidate media attachment flow with compact rail, staged selection, upload reconciliation, and Unsplash provider ([#254](https://github.com/dallay/profiletailors.com/issues/254)) ([45bbc19](https://github.com/dallay/profiletailors.com/commit/45bbc19c94c2235c8f25cae433f04224289aab00))
* connect Vue SPA channels to Spring Boot LinkedIn backend ([#75](https://github.com/dallay/profiletailors.com/issues/75)) ([64e6ccc](https://github.com/dallay/profiletailors.com/commit/64e6ccc65c987147c170cd335f974406953dd123))
* **dashboard:** implement SMOS social media operations dashboard ([#77](https://github.com/dallay/profiletailors.com/issues/77)) ([a4d1cb4](https://github.com/dallay/profiletailors.com/commit/a4d1cb46a78759d578d94ea8e1f4bbd696faab2d))
* expand app shell, API versioning docs, and backend test coverage ([#29](https://github.com/dallay/profiletailors.com/issues/29)) ([2318f50](https://github.com/dallay/profiletailors.com/commit/2318f50fee6404116bc195da6552d47ac43b559b))
* **governance:** add DMCA takedown report UI and review dashboard (DALLAY-499 Phase 2) ([#417](https://github.com/dallay/profiletailors.com/issues/417)) ([0c3bd68](https://github.com/dallay/profiletailors.com/commit/0c3bd68afa86bd29d6b3150e195f8fa09abb7a5f))
* **identity:** add registration control gate and public capabilities API ([#395](https://github.com/dallay/profiletailors.com/issues/395)) ([e2dc7d9](https://github.com/dallay/profiletailors.com/commit/e2dc7d91aca3b8a1cb26dcfe38d6530d2a0d4fe2))
* **identity:** enforce age eligibility and terms acceptance during registration ([#387](https://github.com/dallay/profiletailors.com/issues/387)) ([2da26fb](https://github.com/dallay/profiletailors.com/commit/2da26fb9ee67a86e7542b2bf08e7c46072d358b3))
* **identity:** implement account closure feature (DALLAY-497) ([#430](https://github.com/dallay/profiletailors.com/issues/430)) ([f5e98be](https://github.com/dallay/profiletailors.com/commit/f5e98beda90a524e200e1a31cf19a510d66998fd))
* Implement workspace switcher in sidebar header ([#76](https://github.com/dallay/profiletailors.com/issues/76)) ([c0f1190](https://github.com/dallay/profiletailors.com/commit/c0f11901d02d371f2d637904d2ae381f9d6eca95))
* Introduce LinkedIn preview panel & truncation ([5c38c71](https://github.com/dallay/profiletailors.com/commit/5c38c71ef48cbbcdb86a0f354596dccb998825ca))
* **marketing:** bootstrap Vue 3 skeleton app ([#19](https://github.com/dallay/profiletailors.com/issues/19)) ([62fb05a](https://github.com/dallay/profiletailors.com/commit/62fb05aa730944e91711ae27bf9d587bd12ced86))
* **media-copyright-takedown:** complete SDD cycle — implement, verify, and archive ([4a53332](https://github.com/dallay/profiletailors.com/commit/4a5333212ba8f309f55aabdda1e57dbabea117f2))
* **media,ci:** workspace-level CAS media dedup + Postgres Testcontainers + detekt v2 + Biome root (size-exception) ([#174](https://github.com/dallay/profiletailors.com/issues/174)) ([baac461](https://github.com/dallay/profiletailors.com/commit/baac461c2e933991f9cbfa8c2493465cea512bbf))
* **media:** add centralized media library MVP ([#110](https://github.com/dallay/profiletailors.com/issues/110)) ([8f07e25](https://github.com/dallay/profiletailors.com/commit/8f07e25cf5ff00cb6959073e39b29dbd039b94b2))
* **media:** add licence schema and attribution display (DALLAY-499 Phase 1) ([#412](https://github.com/dallay/profiletailors.com/issues/412)) ([f53243b](https://github.com/dallay/profiletailors.com/commit/f53243be5e6ec30da5dccc901305cfb45a8465bc))
* **media:** add local auth and media library workflows ([#120](https://github.com/dallay/profiletailors.com/issues/120)) ([6e70486](https://github.com/dallay/profiletailors.com/commit/6e704868f3d1003d58973164f6fcbc0502207951))
* **media:** external asset metadata schema and H2 elimination ([#240](https://github.com/dallay/profiletailors.com/issues/240)) ([b432323](https://github.com/dallay/profiletailors.com/commit/b432323143548da8e1cb4bd70c6749622a1cf5bb))
* **media:** integrate Unsplash as first media provider ([#249](https://github.com/dallay/profiletailors.com/issues/249)) ([d06f833](https://github.com/dallay/profiletailors.com/commit/d06f83391eb2cee0f38263a1a1f99c31f8927a61))
* **privacy:** implement DSAR workflows for GDPR/CCPA compliance ([#392](https://github.com/dallay/profiletailors.com/issues/392)) ([9c46ac1](https://github.com/dallay/profiletailors.com/commit/9c46ac1d458b2b699921e1249d1181b9aa1d6eb9))
* **proxy:** add proxyImageUrl function for media URL handling ([70b2d86](https://github.com/dallay/profiletailors.com/commit/70b2d86dd9d5effe9395fa00e80c2901122d6fd6))
* **publishing:** add failure visibility and retry recovery for MVP core publishing ([#303](https://github.com/dallay/profiletailors.com/issues/303)) ([96efe6a](https://github.com/dallay/profiletailors.com/commit/96efe6a3bab94fe0838e651a3bdedf9827eb1fdb))
* **publishing:** add LinkedIn Publishing MVP with workspace-scoped social media management ([#39](https://github.com/dallay/profiletailors.com/issues/39)) ([3e17d7e](https://github.com/dallay/profiletailors.com/commit/3e17d7ea4e548471dfa0c911b88edf95d5c2cc06))
* **publishing:** complete backend-integrated edit/delete for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#143](https://github.com/dallay/profiletailors.com/issues/143)) ([60bc76e](https://github.com/dallay/profiletailors.com/commit/60bc76e5070220036a8bb0508a401a3bd0441371))
* **publishing:** improve user-facing error messages for failed post publishing ([#335](https://github.com/dallay/profiletailors.com/issues/335)) ([dbd289a](https://github.com/dallay/profiletailors.com/commit/dbd289acfe793b806a5611a5403a9b1a5cedc52d))
* **publishing:** LinkedIn integration publication ([#99](https://github.com/dallay/profiletailors.com/issues/99)) ([5f15d0a](https://github.com/dallay/profiletailors.com/commit/5f15d0a0c9b2e81b4cfc7ab9eddd5d632a756b0c))
* **publishing:** real delete endpoint + persisted edit for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#138](https://github.com/dallay/profiletailors.com/issues/138)) ([ed06c17](https://github.com/dallay/profiletailors.com/commit/ed06c17e013d5dee68d2c47188b01a8d496a4d56))
* refactor App shell into 10 focused components and add image proxy API ([#88](https://github.com/dallay/profiletailors.com/issues/88)) ([62d313e](https://github.com/dallay/profiletailors.com/commit/62d313ed6fede794e6b1f3e35675a0a69d8a8501))
* refactor post scheduling to single-account selection and fix credential resolution path ([#86](https://github.com/dallay/profiletailors.com/issues/86)) ([961998d](https://github.com/dallay/profiletailors.com/commit/961998df27eec2984c4a9924f266f5c164949915))
* remove username field from registration flow ([#71](https://github.com/dallay/profiletailors.com/issues/71)) ([1d6640c](https://github.com/dallay/profiletailors.com/commit/1d6640cbd0d436574d311469ffd2bdc89b549003))
* restyle scheduler publication cards with provider icons ([#284](https://github.com/dallay/profiletailors.com/issues/284)) ([7973e48](https://github.com/dallay/profiletailors.com/commit/7973e485be5904c38aca27f1f0bed43a0fe4b9fd))
* **scheduler:** add canonical routes and URL codec composable ([#141](https://github.com/dallay/profiletailors.com/issues/141)) ([02c6e8f](https://github.com/dallay/profiletailors.com/commit/02c6e8f99ebed9d3043a77be3e354b3ba5e477d1))
* **scheduler:** E2E tests, CI workflow, and full-stack integration ([#101](https://github.com/dallay/profiletailors.com/issues/101)) ([12fd5a8](https://github.com/dallay/profiletailors.com/commit/12fd5a82fe07855758c8e549bd7c4f9a64c12977))
* **scheduler:** make calendar view URL-addressable with canonical routes and composable codec ([#154](https://github.com/dallay/profiletailors.com/issues/154)) ([eb36dcb](https://github.com/dallay/profiletailors.com/commit/eb36dcbd455d3756674c3b41a83aa64854f145eb))
* **scheduler:** replace calendar header dropdown emojis with Lucide SVG icons ([#301](https://github.com/dallay/profiletailors.com/issues/301)) ([c01cc42](https://github.com/dallay/profiletailors.com/commit/c01cc42263463790fd442154c1e7b853fb10e6fc))
* **scheduler:** standardize URL state and deep-linkable post details ([#292](https://github.com/dallay/profiletailors.com/issues/292)) ([7c3d63a](https://github.com/dallay/profiletailors.com/commit/7c3d63ae988eff4debaf6a1f3bcc0436b05bd2d0))
* **tenancy:** implement concrete R2DBC repositories and missing owner removal handler ([#271](https://github.com/dallay/profiletailors.com/issues/271)) ([5100bdd](https://github.com/dallay/profiletailors.com/commit/5100bdda8bba28cac67b266fca4962956bb5d552))
* **tests:** bootstrap Vitest for Vue app + backend publishing test coverage ([#64](https://github.com/dallay/profiletailors.com/issues/64)) ([5c716e7](https://github.com/dallay/profiletailors.com/commit/5c716e750722e50b9d7b679b675adfd537f64b5b))
* **transactions:** standardize reactive transaction strategy (closes [#195](https://github.com/dallay/profiletailors.com/issues/195)) ([#230](https://github.com/dallay/profiletailors.com/issues/230)) ([3e99e11](https://github.com/dallay/profiletailors.com/commit/3e99e117288130cc12e36596902fde5290e0cf2b))
* **verification:** add BDD scenarios and E2E tests for email verification media gate ([#216](https://github.com/dallay/profiletailors.com/issues/216)) ([fda809a](https://github.com/dallay/profiletailors.com/commit/fda809aec4d483ebb3cde0c5e9b6031318d71255))
* **web:** add visual content calendar with day/week/month views, drag-drop, and store integration ([#67](https://github.com/dallay/profiletailors.com/issues/67)) ([799f525](https://github.com/dallay/profiletailors.com/commit/799f5250fcc811d1aeac9e767bc7fcda2fa5208b)), closes [#52](https://github.com/dallay/profiletailors.com/issues/52)
* **web:** move channels into global sidebar, remove in-page channel manager ([#72](https://github.com/dallay/profiletailors.com/issues/72)) ([cc9bcaa](https://github.com/dallay/profiletailors.com/commit/cc9bcaa8e323ef2fdbe9be0d780918ad39777c2f))
* wrap multi-write operations in transactional boundaries for 3 handlers ([#227](https://github.com/dallay/profiletailors.com/issues/227)) ([af2c8dd](https://github.com/dallay/profiletailors.com/commit/af2c8dd0f4930c850fc2755f02afa66a0920b9fd))


### Bug Fixes

* 13 code-review findings across apps/web/app and openspec/specs ([#156](https://github.com/dallay/profiletailors.com/issues/156)) ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* address CodeRabbit review findings for App shell + image proxy ([#90](https://github.com/dallay/profiletailors.com/issues/90)) ([d418d3d](https://github.com/dallay/profiletailors.com/commit/d418d3dc06b88420e0c78d09949245bce7a97c19))
* address Kody AI code review findings — type safety and avatar fallback state reset ([0163975](https://github.com/dallay/profiletailors.com/commit/016397522f3c5988f35d6504b5d43b91c3cc6a82))
* **app:** address media module review feedback ([c046b3c](https://github.com/dallay/profiletailors.com/commit/c046b3c212889735b00b4947beed3565a601a4e8))
* **app:** preserve media polling error handling ([710174a](https://github.com/dallay/profiletailors.com/commit/710174af7a082f2fb0abb3ee09c7b284768c24e5))
* **app:** use distinct icons for navigation and composer controls ([1e64fcc](https://github.com/dallay/profiletailors.com/commit/1e64fcc4a38cbfc061e3845bb1a69ca60da4cc34))
* **auth:** assign WORKSPACE_OWNER role on provisioning, fix settings UX audit, and fix dialog transparency ([#91](https://github.com/dallay/profiletailors.com/issues/91)) ([5b337a0](https://github.com/dallay/profiletailors.com/commit/5b337a084934f382e0170bf4a3a9db06414a7a4c))
* **calendar:** contain scroll to timeline and add thin native scrollbar utility ([#273](https://github.com/dallay/profiletailors.com/issues/273)) ([8457078](https://github.com/dallay/profiletailors.com/commit/8457078acd73d4ef7304348e7dc08b56ebb867c4))
* **chart:** restore missing Vue imports in ChartContainer ([b35d64c](https://github.com/dallay/profiletailors.com/commit/b35d64cd8f181ad5b5b298952ecdf3682c5ac1a7))
* **ci:** update stale workflow to common-actions v2.2.2 ([#269](https://github.com/dallay/profiletailors.com/issues/269)) ([d0a58ae](https://github.com/dallay/profiletailors.com/commit/d0a58ae65e8e71cd2633de344533d6d03740e065))
* **composer:** wire selectedChannelId into media picker and fix effectiveAttachmentLimit ([ee509e4](https://github.com/dallay/profiletailors.com/commit/ee509e40a8276ffa41aba61952d2b86807b88ef9))
* **deps:** address ~74 Dependabot alerts - Spring Boot, Jackson, Netty, Astro, vite, undici, hono ([#162](https://github.com/dallay/profiletailors.com/issues/162)) ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* **devops:** move backend HTTP port to 7638 (SMP_BACKEND_PORT) ([3abccd7](https://github.com/dallay/profiletailors.com/commit/3abccd78fdcb6b7a89278ab336d6d4a8fc1823a7))
* **e2e:** restore composer media attachments fixtures and add E2E suite ([#272](https://github.com/dallay/profiletailors.com/issues/272)) ([b11b18b](https://github.com/dallay/profiletailors.com/commit/b11b18bf7ac874713c2357886ee069581137a41f))
* **i18n:** update Spanish translation for endpoint ([#74](https://github.com/dallay/profiletailors.com/issues/74)) ([117db77](https://github.com/dallay/profiletailors.com/commit/117db77ba3d9352c89ed2a8905e3bb09d2816927))
* **media:** transactional boundaries, compensation semantics, and CI alignment ([#229](https://github.com/dallay/profiletailors.com/issues/229)) ([405d8bc](https://github.com/dallay/profiletailors.com/commit/405d8bcd0bebe6d25d76aa4603166a9c326cd875))
* **platform:** enable rate limiting by default ([#182](https://github.com/dallay/profiletailors.com/issues/182)) ([0f2adf6](https://github.com/dallay/profiletailors.com/commit/0f2adf64baa1b2e4ae0ef0e4f23c49394054b728))
* **publishing:** reconcile backend publication identity on create and quick-create ([65a5d7c](https://github.com/dallay/profiletailors.com/commit/65a5d7c7315900c9ea619753d60946b52afbd93f))
* **publishing:** tri-state assetIds PATCH with edit hydration ([#223](https://github.com/dallay/profiletailors.com/issues/223)) ([2961147](https://github.com/dallay/profiletailors.com/commit/2961147b150423a48e8735997f9a79164d392fda))
* **quality:** align coverage reporting ([#116](https://github.com/dallay/profiletailors.com/issues/116)) ([62fed0f](https://github.com/dallay/profiletailors.com/commit/62fed0f78229de456186d08632d3b68ccb8c6a48))
* **quality:** resolve 14 SonarCloud issues blocking quality gate ([#436](https://github.com/dallay/profiletailors.com/issues/436)) ([1593ce7](https://github.com/dallay/profiletailors.com/commit/1593ce795490429a4703991422a559debb50923b))
* **quality:** resolve 3 SonarCloud issues blocking quality gate ([#437](https://github.com/dallay/profiletailors.com/issues/437)) ([f3de1a8](https://github.com/dallay/profiletailors.com/commit/f3de1a8f5721ea6447826ea0709b30649011c818))
* **quality:** resolve all SonarQube violations to pass quality gate ([#339](https://github.com/dallay/profiletailors.com/issues/339)) ([50bbf80](https://github.com/dallay/profiletailors.com/commit/50bbf80711f28f3d2eb5f80dddb5e5355291c875))
* resolve 19 SonarQube code smells and align Codecov exclusions ([#159](https://github.com/dallay/profiletailors.com/issues/159)) ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* **scheduler:** prevent scheduling publications in the past with 5-minute grace period ([#93](https://github.com/dallay/profiletailors.com/issues/93)) ([d7d866f](https://github.com/dallay/profiletailors.com/commit/d7d866f1ffd8444b9d70dc7935ff86a67eb79741))
* **scheduler:** restore post detail URL state ([d4ace06](https://github.com/dallay/profiletailors.com/commit/d4ace06b85ff01073d0572cf7d10e5271d225850))
* **security:** resolve 3 open code scanning alerts ([#187](https://github.com/dallay/profiletailors.com/issues/187)) ([1a9c580](https://github.com/dallay/profiletailors.com/commit/1a9c5809c616173a8afcde9a5256ac4b220eea0f))
* shell injection in setup-frontend GitHub Action — use env var ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* shell injection in setup-frontend GitHub Action — use env var ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* shell injection in setup-frontend GitHub Action — use env var ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* shell injection in setup-frontend GitHub Action — use env var ([ae84056](https://github.com/dallay/profiletailors.com/commit/ae8405615b105b9a0443f7262b130205251f4feb))
* Sidebar Responsiveness and Persistence ([#204](https://github.com/dallay/profiletailors.com/issues/204)) ([021b2b3](https://github.com/dallay/profiletailors.com/commit/021b2b302e8fcdf91e708a58c6230999f4f4aabf))
* **sonar:** quality gate - exclude shadcn wrappers, add coverage test, set v0.1.0 baseline ([#151](https://github.com/dallay/profiletailors.com/issues/151)) ([b5b2227](https://github.com/dallay/profiletailors.com/commit/b5b2227b4756b96ff9c3a0f2e5a3f03e622f5bd1))
* **sonar:** resolve SonarQube Quality Gate issues ([#411](https://github.com/dallay/profiletailors.com/issues/411)) ([2ddc7df](https://github.com/dallay/profiletailors.com/commit/2ddc7df2fe7a7611a7bc92cc8969d05332c76223))
* **test:** drop webkit from dashboard e2e matrix ([#331](https://github.com/dallay/profiletailors.com/issues/331)) ([a3909eb](https://github.com/dallay/profiletailors.com/commit/a3909eb63a3425d18112266f3b92c3785b98777f))
* **tests:** update proxyImageUrl test for improved readability ([7320f53](https://github.com/dallay/profiletailors.com/commit/7320f5356c1429e4b3df7613c4c0b79501e66c1c))
* **test:** unskip composer media e2e tests ([#343](https://github.com/dallay/profiletailors.com/issues/343)) ([bd15351](https://github.com/dallay/profiletailors.com/commit/bd153512f002dbbbc8d261110829536535af21a6))
* **test:** update CreatePostModal tests for channel-specific attachment limits ([e8b469d](https://github.com/dallay/profiletailors.com/commit/e8b469d9815595621518ab5cdfb51e2b6806b32a))
* unsplash image flow ([#329](https://github.com/dallay/profiletailors.com/issues/329)) ([e46ef4f](https://github.com/dallay/profiletailors.com/commit/e46ef4f723f9a7ed428042ab6cb85e16ffc26180))
* **ux:** prevent week grid overflow and add toast feedback on post creation ([#280](https://github.com/dallay/profiletailors.com/issues/280)) ([6146bf4](https://github.com/dallay/profiletailors.com/commit/6146bf425e4cbfefd53c4e1468a7fb726498508c))
* **web:** add missing vue imports in ChartContainer (toRefs, useId, computed, HTMLAttributes) ([40b8e90](https://github.com/dallay/profiletailors.com/commit/40b8e900261c62af0d2b306e4da6860c0b71f16e))


### Refactoring

* **composer:** extract media picker orchestration into useComposerMediaPicker composable ([68c05a0](https://github.com/dallay/profiletailors.com/commit/68c05a06e2bf52d6f1a43b0a47ddce7c1133043f))
* Remove unsplashProviderEnabled feature flag — enable Unsplash permanently ([#294](https://github.com/dallay/profiletailors.com/issues/294)) ([16b2e9a](https://github.com/dallay/profiletailors.com/commit/16b2e9a04b1af42120d0a9508f6bf3fcf776c747))
* separate authorization domain interfaces and clean up unused code ([#18](https://github.com/dallay/profiletailors.com/issues/18)) ([9171a17](https://github.com/dallay/profiletailors.com/commit/9171a177f59949fd86611cd3f39dd94ae1f933ba))
* **web:** restructure sidebar into modular components ([#30](https://github.com/dallay/profiletailors.com/issues/30)) ([aa51b4e](https://github.com/dallay/profiletailors.com/commit/aa51b4ec39bdf2f3936038ac4b09e87185997673))


### Documentation

* reconcile documentation with current implementation ([#393](https://github.com/dallay/profiletailors.com/issues/393)) ([9946d90](https://github.com/dallay/profiletailors.com/commit/9946d90323785d392312be9447baab217bdf6edd))

## Changelog

All notable changes to the Profile Tailors web application will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
