# Changelog

## [0.5.22](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.21...smp@v0.5.22) (2026-12-12)


### Features

* **marketing:** hide AI assistant, align copy, add demo workspace ([#1524](https://github.com/dallay/profiletailors.com/issues/1524)) ([9d88146](https://github.com/dallay/profiletailors.com/commit/9d88146a183ab02cd49ee8289176bf6513cfb86c))
* **publishing:** add queue slots, threads, organization tools, analytics sync, review previews, connect links, public API, and automations ([#1535](https://github.com/dallay/profiletailors.com/issues/1535)) ([110b13b](https://github.com/dallay/profiletailors.com/commit/110b13b81c4b544b9ed3301ce43ae114cba70071))
* **publishing:** add reusable content templates ([#1520](https://github.com/dallay/profiletailors.com/issues/1520)) ([791e1e2](https://github.com/dallay/profiletailors.com/commit/791e1e24baa8d70c33393e50f61187be56f31978))
* **tenancy:** ensure default workspace and add workspace creation ([#1517](https://github.com/dallay/profiletailors.com/issues/1517)) ([d5b7e0a](https://github.com/dallay/profiletailors.com/commit/d5b7e0adaf2690bc3ff3e649deb5d4ac8109b438))


### Bug Fixes

* **auth:** proxy local OIDC routes to SMP ([#1540](https://github.com/dallay/profiletailors.com/issues/1540)) ([cca5d36](https://github.com/dallay/profiletailors.com/commit/cca5d36a6c9c8e7ec89d3d0a3e07f42b72f54146))
* **publishing:** harden content templates after review ([#1525](https://github.com/dallay/profiletailors.com/issues/1525)) ([96e43b1](https://github.com/dallay/profiletailors.com/commit/96e43b126a478148ff7add719f36a73ac7588ffc))
* **workspace:** address mobile E2E, store reconciliation, barrel import, and BDD review items ([#1519](https://github.com/dallay/profiletailors.com/issues/1519)) ([fcd9a49](https://github.com/dallay/profiletailors.com/commit/fcd9a4975264364dc87ba80d226d5eb024b8cd95))

## [0.5.21](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.20...smp@v0.5.21) (2026-12-06)


### Features

* **iam:** provision pt-admin operators JIT from Keycloak and retire CLI bootstrap ([#1506](https://github.com/dallay/profiletailors.com/issues/1506)) ([3c47239](https://github.com/dallay/profiletailors.com/commit/3c47239e154eff26ad998160ccec802f1622a7ca))

## [0.5.20](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.19...smp@v0.5.20) (2026-12-05)


### Bug Fixes

* **auth:** capture bootstrap return before OIDC redirect ([#1498](https://github.com/dallay/profiletailors.com/issues/1498)) ([222c7bc](https://github.com/dallay/profiletailors.com/commit/222c7bcb50e86a5cab4194934b5f2f09b15d6435))

## [0.5.19](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.18...smp@v0.5.19) (2026-12-02)


### Features

* **iam:** delegate platform and workspace RBAC to Keycloak 26.8+ Organizations (ADR-0040) ([#1491](https://github.com/dallay/profiletailors.com/issues/1491)) ([1b96896](https://github.com/dallay/profiletailors.com/commit/1b9689643a4578d303d51890fc9351cbab86a7ad))

## [0.5.18](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.17...smp@v0.5.18) (2026-12-02)


### Bug Fixes

* **publishing:** secure workspace access and persist post details ([#1484](https://github.com/dallay/profiletailors.com/issues/1484)) ([78231ce](https://github.com/dallay/profiletailors.com/commit/78231ce5e0c94ce4252c6c79684cafd70b53b26b))

## [0.5.17](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.16...smp@v0.5.17) (2026-11-30)


### Features

* **identity:** implement Keycloak claim-by-token onboarding for bootstrap and invitations ([#1477](https://github.com/dallay/profiletailors.com/issues/1477)) ([7dc4083](https://github.com/dallay/profiletailors.com/commit/7dc408300c44acbdebd88b9881359dd371f68d08))


### Bug Fixes

* **identity:** close onboarding claim review gaps ([#1482](https://github.com/dallay/profiletailors.com/issues/1482)) ([a02de97](https://github.com/dallay/profiletailors.com/commit/a02de97ba38b189c53320aa3222bcd43dbef3696))

## [Unreleased]

### ⚠ BREAKING CHANGES

* **bootstrap:** `POST /api/bootstrap/complete` no longer accepts `password` and now requires a pending `pt-admin` onboarding session. Requests without that session return `401` instead of `202`.
* **invitation:** Unauthenticated `POST /api/invitations/accept` claims require a pending `pt-app` onboarding session with a verified identity whose email matches the one-use invitation token.

### Features

* **identity:** Add public `GET /api/auth/onboarding-session` to report the current caller's pending OIDC onboarding state without authenticating the caller.

## [0.5.16](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.15...smp@v0.5.16) (2026-11-29)


### Bug Fixes

* **auth:** fail closed on unknown app routes and redirect BFF OIDC failures to app/admin login ([#1473](https://github.com/dallay/profiletailors.com/issues/1473)) ([064e5fb](https://github.com/dallay/profiletailors.com/commit/064e5fb22177c7552a452052476a545c6650a189))

## [0.5.15](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.14...smp@v0.5.15) (2026-11-28)


### Features

* **identity:** implement Keycloak BFF human authentication and restricted identity links ([#1462](https://github.com/dallay/profiletailors.com/issues/1462)) ([246f2ac](https://github.com/dallay/profiletailors.com/commit/246f2ac8294b8bc34293b244038bbd6a27b30d66))
* **platform-admin:** bootstrap initial platform owner ([#1441](https://github.com/dallay/profiletailors.com/issues/1441)) ([fd97978](https://github.com/dallay/profiletailors.com/commit/fd97978833dcf82715805b89de890d750192e101))
* **security:** tighten Content-Security-Policy with explicit script-src and style-src ([#1463](https://github.com/dallay/profiletailors.com/issues/1463)) ([bb87882](https://github.com/dallay/profiletailors.com/commit/bb878828373a3601e33d53a0abe7695881ded7e6))


### Bug Fixes

* **quality:** remediate open sonarcloud findings on main ([#1448](https://github.com/dallay/profiletailors.com/issues/1448)) ([40fcd49](https://github.com/dallay/profiletailors.com/commit/40fcd498c9abfff7dc0841f4e72a91457aa37cef))
* **sonar:** remediate 34 reliability bugs for quality gate ([#1465](https://github.com/dallay/profiletailors.com/issues/1465)) ([c625f09](https://github.com/dallay/profiletailors.com/commit/c625f09a47a16c76f2104629709f58a7c6e1c5e6))

## [0.5.14](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.13...smp@v0.5.14) (2026-10-27)


### Features

* **identity:** migrate internal identifiers to native UUIDs ([#1421](https://github.com/dallay/profiletailors.com/issues/1421)) ([089f399](https://github.com/dallay/profiletailors.com/commit/089f399bd3c48e343bf3a398dc48529324b8f7db))

## [0.5.13](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.12...smp@v0.5.13) (2026-10-23)


### Bug Fixes

* **threads:** update OAuth endpoints ([#1376](https://github.com/dallay/profiletailors.com/issues/1376)) ([05be74f](https://github.com/dallay/profiletailors.com/commit/05be74f6fbb84fb6f736628577926264ceeb687b))

## [0.5.12](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.11...smp@v0.5.12) (2026-10-22)


### Bug Fixes

* **authors:** update author names in database change logs ([50addaa](https://github.com/dallay/profiletailors.com/commit/50addaa7ac5c8937f5fa4c6597c78c3f6d69ee44))

## [0.5.11](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.10...smp@v0.5.11) (2026-10-21)


### Features

* **publishing:** add multichannel batch composer ([ec1ecfc](https://github.com/dallay/profiletailors.com/commit/ec1ecfc68243032f645b6b1ac3a23f5ee1c2713b))
* **publishing:** add multichannel batch composer ([#1354](https://github.com/dallay/profiletailors.com/issues/1354)) ([083545b](https://github.com/dallay/profiletailors.com/commit/083545b685a02565460288ea1338937867616353))
* **publishing:** credential retention slice 1 with disconnect tombstones and purge job ([#1250](https://github.com/dallay/profiletailors.com/issues/1250)) ([64886a7](https://github.com/dallay/profiletailors.com/commit/64886a7ecc93e53716d705ec4ef8f7930f68378e))
* **publishing:** integrate provider capability registry for validation in publication handlers ([c929240](https://github.com/dallay/profiletailors.com/commit/c9292408ca9a29ea94989d7901d681a63b33dcab))
* **publishing:** integrate provider capability registry for validation in publication handlers ([761a4f7](https://github.com/dallay/profiletailors.com/commit/761a4f7f9d17de44aeb3f10ae6637d373bab8a48))
* **shared-web:** add privacy-safe Sentry sanitizer ([#1286](https://github.com/dallay/profiletailors.com/issues/1286)) ([5c7fef0](https://github.com/dallay/profiletailors.com/commit/5c7fef0b4de416312954de56e71a3be6176fbce2))
* **shortlinks:** add Core V1 backend with idempotent management and safe redirect ([#1305](https://github.com/dallay/profiletailors.com/issues/1305)) ([3178a88](https://github.com/dallay/profiletailors.com/commit/3178a883c2936d04b083a9d184e81e6a921504c5))
* **shortlinks:** workspace shortlinks with auto-replace and click metrics ([#1341](https://github.com/dallay/profiletailors.com/issues/1341)) ([6a8c847](https://github.com/dallay/profiletailors.com/commit/6a8c8477c33655f850dc91ec71c570af076c7f22))
* Show backend build information in the admin console ([#1258](https://github.com/dallay/profiletailors.com/issues/1258)) ([b0ccdd5](https://github.com/dallay/profiletailors.com/commit/b0ccdd51a152331f669ebb0c2a5921c9ebe3d04b))
* **threads:** update body patterns and content type for OAuth and Threads requests ([6333a9b](https://github.com/dallay/profiletailors.com/commit/6333a9b6141c43de3ecdf8728114271929e8f76e))


### Bug Fixes

* **bdd,frontend:** use distinct accounts in batch test; reset activeTabId on customize toggle ([91bb831](https://github.com/dallay/profiletailors.com/commit/91bb831252f67484567e80895e825ad26062e0a5))
* **bdd:** remove groupId calendar step that references non-existent field ([a2e8124](https://github.com/dallay/profiletailors.com/commit/a2e812402c1790b95e2c76bb73fdd4046900d1e2))
* **deps:** bump Jackson to patched 2.22.3 and 3.2.3 ([#1281](https://github.com/dallay/profiletailors.com/issues/1281)) ([8363b1a](https://github.com/dallay/profiletailors.com/commit/8363b1a26bb05635b8d8c0f2532e2e3e894afee6))
* **deps:** declare patched Jackson BOMs as native platforms ([#1310](https://github.com/dallay/profiletailors.com/issues/1310)) ([699b246](https://github.com/dallay/profiletailors.com/commit/699b246bffab7a4ef14d7c0c69d6a14536a64bac))
* **deps:** enforce patched Jackson in shared Spring convention plugins ([#1303](https://github.com/dallay/profiletailors.com/issues/1303)) ([72e52af](https://github.com/dallay/profiletailors.com/commit/72e52af3cae192e52b42c8f28ad9b4d71ce0f8d0))
* **deps:** pin patched Jackson BOMs declaratively ([#1292](https://github.com/dallay/profiletailors.com/issues/1292)) ([123f6f6](https://github.com/dallay/profiletailors.com/commit/123f6f6d55f011cafe8bdbf474ec113cf7654db9))
* **e2e,docs,frontend,kotlin:** address review comments from PR [#1354](https://github.com/dallay/profiletailors.com/issues/1354) ([8d1d8ac](https://github.com/dallay/profiletailors.com/commit/8d1d8ac5327ed659f3a2dd34be8a33a6fa73e1ad))
* **publishing:** persist batch targets atomically ([4f8bae0](https://github.com/dallay/profiletailors.com/commit/4f8bae06608064629c104cc100ac7b28629b6acf))
* **quality:** remediate SonarCloud findings ([#1267](https://github.com/dallay/profiletailors.com/issues/1267)) ([6669547](https://github.com/dallay/profiletailors.com/commit/66695476839383ff90193fc12def5f87553ae98a))
* **tests:** drop CSRF disable in actuator test security chain ([#1295](https://github.com/dallay/profiletailors.com/issues/1295)) ([e0e5253](https://github.com/dallay/profiletailors.com/commit/e0e5253fbd4498ae2a440c32cfe19d8b0b3b70cc))


### Refactoring

* **backend:** remediate hexagonal architecture and ddd marker gaps ([#1252](https://github.com/dallay/profiletailors.com/issues/1252)) ([cb97da1](https://github.com/dallay/profiletailors.com/commit/cb97da1d77839017affbb911708eb3756fae7110))

## [0.5.10](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.9...smp@v0.5.10) (2026-09-29)


### Bug Fixes

* **lead-capture:** isolate waitlist transaction port ([#1226](https://github.com/dallay/profiletailors.com/issues/1226)) ([18d7114](https://github.com/dallay/profiletailors.com/commit/18d7114a852f686fc423cc3a1605d0facfb06c5b))

## [0.5.9](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.8...smp@v0.5.9) (2026-09-28)


### Bug Fixes

* **server:** upgrade Netty to 4.2.18.Final and suppress CVE-2026-53914 FP ([#1213](https://github.com/dallay/profiletailors.com/issues/1213)) ([1226d29](https://github.com/dallay/profiletailors.com/commit/1226d29defa9b1b808c4b11eddeb44e55fe7e5e9))

## [0.5.8](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.7...smp@v0.5.8) (2026-09-28)


### Features

* **backend:** establish mutflow 1.5.0 as Kotlin mutation testing guardrail ([#1192](https://github.com/dallay/profiletailors.com/issues/1192)) ([7fc0bf1](https://github.com/dallay/profiletailors.com/commit/7fc0bf107c655cd52eca70cdaff903426bbef3cc))
* **scheduling:** reactive calendar browser-sync via SSE ([#1185](https://github.com/dallay/profiletailors.com/issues/1185)) ([f02b0e4](https://github.com/dallay/profiletailors.com/commit/f02b0e4b0e24275d943e7a7ce02e4ad267465f26))
* **skills,threads:** remediate knowledge bundle and integrate Threads provider ([#1209](https://github.com/dallay/profiletailors.com/issues/1209)) ([15f3469](https://github.com/dallay/profiletailors.com/commit/15f3469484b5e38543c661c7ac679c9b0038666e))
* **smp:** Threads provider integration ([#1186](https://github.com/dallay/profiletailors.com/issues/1186)) ([b825080](https://github.com/dallay/profiletailors.com/commit/b82508022bc6b0284205830870efe6f715ed66cc))
* **waitlist:** add WithdrawWaitlistEntryHandler application service ([#1175](https://github.com/dallay/profiletailors.com/issues/1175)) ([02f666a](https://github.com/dallay/profiletailors.com/commit/02f666a68070049084ba3fc85d48ff09211d43f9))


### Bug Fixes

* **deps:** force FreeMarker to 2.3.35 as belt-and-suspenders ([4a7a439](https://github.com/dallay/profiletailors.com/commit/4a7a4391206b9137efc538b3d785e38056cc6fdc))
* **docs:** correct README badges and deployed-version validation ([#1193](https://github.com/dallay/profiletailors.com/issues/1193)) ([df5de9d](https://github.com/dallay/profiletailors.com/commit/df5de9df4f74789e925ae6d599abec7905f3cb4e))
* **publishing:** graceful LinkedIn avatar degradation + refresh endpoint ([534f2e7](https://github.com/dallay/profiletailors.com/commit/534f2e750bbb3e96804a7cf9b9a826c89f88eb51))
* **waitlist:** recover pending welcome emails after withdrawal ([#1172](https://github.com/dallay/profiletailors.com/issues/1172)) ([e53579a](https://github.com/dallay/profiletailors.com/commit/e53579a935757e027e47d4705d8b1a9dafe8f83d))
* **waitlist:** wire withdrawal env config for dev and prod ([7fc67a8](https://github.com/dallay/profiletailors.com/commit/7fc67a835a961af8fd867239dcb12db0b4e6c6cf))


### Documentation

* standardize technology, release, and deployed-version badges across READMEs ([#1188](https://github.com/dallay/profiletailors.com/issues/1188)) ([cf5120e](https://github.com/dallay/profiletailors.com/commit/cf5120e82c87bdb7f6af5c56e43ae0229a4169de))

## [0.5.7](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.6...smp@v0.5.7) (2026-09-24)


### Bug Fixes

* **security:** harden proxy and cross-tenant authorization ([#1149](https://github.com/dallay/profiletailors.com/issues/1149)) ([b233d14](https://github.com/dallay/profiletailors.com/commit/b233d143d250d1bbb0d3511d4cd5d66cfc3d4ab8))


### Documentation

* **architecture:** bump Last Updated date in 02-container.md ([b233d14](https://github.com/dallay/profiletailors.com/commit/b233d143d250d1bbb0d3511d4cd5d66cfc3d4ab8))
* unwrap dead private-beta-launch-readiness links to plain text ([b233d14](https://github.com/dallay/profiletailors.com/commit/b233d143d250d1bbb0d3511d4cd5d66cfc3d4ab8))

## [0.5.6](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.5...smp@v0.5.6) (2026-09-22)


### Features

* **platformadmin:** Back Office takedown governance ([#671](https://github.com/dallay/profiletailors.com/issues/671)) ([#1130](https://github.com/dallay/profiletailors.com/issues/1130)) ([a3e2386](https://github.com/dallay/profiletailors.com/commit/a3e2386ec8f6f680bb0436d0d260d47fa398ac69))


### Bug Fixes

* **security:** remediate deep-audit findings in invitations, waitlist, storage and publishing ([#1122](https://github.com/dallay/profiletailors.com/issues/1122)) ([c4dae57](https://github.com/dallay/profiletailors.com/commit/c4dae5781bdf57e34ef323165a10bca4cc6e7ec4))

## [0.5.5](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.4...smp@v0.5.5) (2026-09-21)


### Features

* **governance:** admin takedown ports and asset-status reader ([#671](https://github.com/dallay/profiletailors.com/issues/671)) ([#1125](https://github.com/dallay/profiletailors.com/issues/1125)) ([082b42f](https://github.com/dallay/profiletailors.com/commit/082b42fc3146a1f2846178528745b03588c11783))
* **invitation:** add registration preflight contract ([#1114](https://github.com/dallay/profiletailors.com/issues/1114)) ([41b893d](https://github.com/dallay/profiletailors.com/commit/41b893dc4e1375e4fd53e0a577845413ec00583b))
* **platformadmin:** notification admin queries and safe retry operations ([#670](https://github.com/dallay/profiletailors.com/issues/670)) ([#1119](https://github.com/dallay/profiletailors.com/issues/1119)) ([0e9107f](https://github.com/dallay/profiletailors.com/commit/0e9107f53c835ab7ba350d6ad466176d89249d78))


### Bug Fixes

* **media:** align DDD markers for MediaAsset and WorkspaceFileBlob ([#1108](https://github.com/dallay/profiletailors.com/issues/1108)) ([24727ec](https://github.com/dallay/profiletailors.com/commit/24727ec06b737163dd195da34839340c32b86b9a))

## [0.5.4](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.3...smp@v0.5.4) (2026-09-20)


### Features

* **identity:** persist registration mode in a DB-backed operational config table ([#1102](https://github.com/dallay/profiletailors.com/issues/1102)) ([e8d4b27](https://github.com/dallay/profiletailors.com/commit/e8d4b2735fbe39ea4ff5641bf32dcd4c9dfe1614))
* **platformadmin:** invitation token lifecycle — PR3 security + spec sync ([#1098](https://github.com/dallay/profiletailors.com/issues/1098)) ([ad35eb6](https://github.com/dallay/profiletailors.com/commit/ad35eb66ae837f392ffd9c5751436175af64b559))
* **platformadmin:** registration-mode configuration API, permissions, and audit ([#1105](https://github.com/dallay/profiletailors.com/issues/1105)) ([72d474e](https://github.com/dallay/profiletailors.com/commit/72d474e87f1c9ba6c28cda633ef3bc09651bcbc9))


### Bug Fixes

* **quality:** resolve SonarQube S107 and accessibility issues ([#1110](https://github.com/dallay/profiletailors.com/issues/1110)) ([0050aa7](https://github.com/dallay/profiletailors.com/commit/0050aa76116631143c9a2934dfad0256929d4776))

## [0.5.3](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.2...smp@v0.5.3) (2026-09-18)


### Features

* **admin:** add bulk invite BDD coverage, admin UI selection, and specs ([#1063](https://github.com/dallay/profiletailors.com/issues/1063)) ([980ad04](https://github.com/dallay/profiletailors.com/commit/980ad04699b85dfc61abf2c35ba97efe35ae56dc))
* **admin:** add bulk waitlist invitation handler with per-entry outcomes ([#1061](https://github.com/dallay/profiletailors.com/issues/1061)) ([b17c1d3](https://github.com/dallay/profiletailors.com/commit/b17c1d35481fcc2678c908b28725a915a222a4ed))
* **admin:** expose bulk waitlist invitation endpoint with telemetry ([#1062](https://github.com/dallay/profiletailors.com/issues/1062)) ([458f2d1](https://github.com/dallay/profiletailors.com/commit/458f2d1e9c598b7973393130ad36943450822466))
* **platform-admin:** user administration — disable/enable accounts, revoke sessions ([#1077](https://github.com/dallay/profiletailors.com/issues/1077)) ([35afaf6](https://github.com/dallay/profiletailors.com/commit/35afaf62ffa37c4160a64c27833f242a50685d3c))
* **platformadmin:** aggregate bulk invite metrics and honor CAS conflict ([#1076](https://github.com/dallay/profiletailors.com/issues/1076)) ([a1384c3](https://github.com/dallay/profiletailors.com/commit/a1384c3222ac6fe0cba7f0ffba041262b994980d))
* **platformadmin:** scope invitation bearer handoff and throttle accept attempts ([#1088](https://github.com/dallay/profiletailors.com/issues/1088)) ([a212e3f](https://github.com/dallay/profiletailors.com/commit/a212e3fc10f0f6a6488d7b080f178413ffe8d690))


### Bug Fixes

* **sonar:** resolve open quality gate issues ([#1066](https://github.com/dallay/profiletailors.com/issues/1066)) ([5cb33c7](https://github.com/dallay/profiletailors.com/commit/5cb33c763ffd33cf7456fe266edabc54ea2e494f))


### Refactoring

* **backend:** remediate cross-context infrastructure coupling ([#1065](https://github.com/dallay/profiletailors.com/issues/1065)) ([13f7af3](https://github.com/dallay/profiletailors.com/commit/13f7af352b5831d4f374cad3d88d2dc7adb03fc7))

## [0.5.2](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.1...smp@v0.5.2) (2026-09-15)


### Features

* **observability:** close vendor-neutral event migration ([#1027](https://github.com/dallay/profiletailors.com/issues/1027)) ([77c199c](https://github.com/dallay/profiletailors.com/commit/77c199c037989aaf68af01bc68f7405d3de0afc6))


### Bug Fixes

* **admin:** resolve backoffice review findings for users, waitlist and invitations ([#1057](https://github.com/dallay/profiletailors.com/issues/1057)) ([27825c5](https://github.com/dallay/profiletailors.com/commit/27825c5cb799712111df34870fd3bd8af7789cb5))
* **invitations:** deliver direct invitation emails reliably ([#1053](https://github.com/dallay/profiletailors.com/issues/1053)) ([3f5789e](https://github.com/dallay/profiletailors.com/commit/3f5789e9e956d6da3959106e1fc827253919c1fd))
* **sonarqube:** batch remediation of quality-gate findings ([#1026](https://github.com/dallay/profiletailors.com/issues/1026)) ([861e2c0](https://github.com/dallay/profiletailors.com/commit/861e2c07b4764fc5b08b91ccbfc24b06675b3738))


### Refactoring

* **backend:** remove 15 UNUSED_PARAMETER suppressions via rename-and-drop (R03 platform + R04 identity) ([#1059](https://github.com/dallay/profiletailors.com/issues/1059)) ([6322d36](https://github.com/dallay/profiletailors.com/commit/6322d36c06d89bd737ff82ab1b753d066efa691b))
* **platformadmin:** add Modulith metadata parity, drop domain exemptions ([#1056](https://github.com/dallay/profiletailors.com/issues/1056)) ([791582c](https://github.com/dallay/profiletailors.com/commit/791582c95b16ac43dcdd8294ac808e33136ae17b))
* **publishing:** remove 3 live UNUSED_PARAMETER suppressions via rename-and-drop ([#1047](https://github.com/dallay/profiletailors.com/issues/1047)) ([4b49e36](https://github.com/dallay/profiletailors.com/commit/4b49e36c59d9d408c02cbd420cbc3b5a8ff6b363))
* **publishing:** remove remaining 9 UNUSED_PARAMETER suppressions via rename-and-drop ([#1048](https://github.com/dallay/profiletailors.com/issues/1048)) ([438e557](https://github.com/dallay/profiletailors.com/commit/438e557aa1a6a2c19f9c43615b238e6dd69204e4))


### Documentation

* reconcile Java version declarations and documentation references ([#1023](https://github.com/dallay/profiletailors.com/issues/1023)) ([e53ed2f](https://github.com/dallay/profiletailors.com/commit/e53ed2f59d6433951401a819f95cd47a1ad0d9dc))

## [0.5.1](https://github.com/dallay/profiletailors.com/compare/smp@v0.5.0...smp@v0.5.1) (2026-09-11)


### Bug Fixes

* **smp:** address review findings on invitation hotfix ([#1018](https://github.com/dallay/profiletailors.com/issues/1018)) ([3674450](https://github.com/dallay/profiletailors.com/commit/3674450b68c4cd5a8bd7373d035cd8aedcb7af32))
* **smp:** store invitation issuer IDs with user- prefix ([#1016](https://github.com/dallay/profiletailors.com/issues/1016)) ([8e1007d](https://github.com/dallay/profiletailors.com/commit/8e1007dfeaa07d6735711d7ac0a1de13dd7256fb))

## [0.5.0](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.9...smp@v0.5.0) (2026-09-11)


### ⚠ BREAKING CHANGES

* **platform-admin:** complete Invitation aggregate with lifecycle and CAS ([#944](https://github.com/dallay/profiletailors.com/issues/944))

### Features

* dallay 564 first class invitation ([#950](https://github.com/dallay/profiletailors.com/issues/950)) ([93314c1](https://github.com/dallay/profiletailors.com/commit/93314c17269d12d099d0570f91362f35037e268e))
* Enforce safe vendor-neutral observability boundaries ([#1004](https://github.com/dallay/profiletailors.com/issues/1004)) ([4f6d050](https://github.com/dallay/profiletailors.com/commit/4f6d0507093dbfebc1baf8f2715bc0d1a0596e5e))
* first-class Invitation aggregate with lifecycle and notification integration ([#955](https://github.com/dallay/profiletailors.com/issues/955)) ([811752d](https://github.com/dallay/profiletailors.com/commit/811752d46b6e336076e1c05587755f79915841c6))
* **invitation:** accept invitations registration flow (DALLAY-567) ([#1011](https://github.com/dallay/profiletailors.com/issues/1011)) ([15c1f67](https://github.com/dallay/profiletailors.com/commit/15c1f67a1a02351fedf22de637fdce57bf7d80a0))
* **platform-admin:** complete Invitation aggregate with lifecycle and CAS ([#944](https://github.com/dallay/profiletailors.com/issues/944)) ([7556b5a](https://github.com/dallay/profiletailors.com/commit/7556b5aea5f3d9b7d51d355529d625fb070b2d91))
* **platformadmin:** direct invitation admin commands (DALLAY-568) ([#988](https://github.com/dallay/profiletailors.com/issues/988)) ([68cc405](https://github.com/dallay/profiletailors.com/commit/68cc40598797a71054f19bcffd8ed3bfc0bad4c9))
* **platformadmin:** remove orphaned administrative context, enforce redact() in publish() ([#974](https://github.com/dallay/profiletailors.com/issues/974)) ([4c69cb1](https://github.com/dallay/profiletailors.com/commit/4c69cb1c1f0b4383e972a39f6e23580e7d095c40))
* **publishing:** add bulk scheduling with CSV validation ([#922](https://github.com/dallay/profiletailors.com/issues/922)) ([2a1946b](https://github.com/dallay/profiletailors.com/commit/2a1946b667d0fac392ad8df93c79d67cef3c2526))
* Redesign settings center and add account, security, and user preferences management ([#978](https://github.com/dallay/profiletailors.com/issues/978)) ([b066f17](https://github.com/dallay/profiletailors.com/commit/b066f173a8d5330319de2490c0ca661fcfa6ab96))


### Bug Fixes

* **notifications:** dispatch invitation emails ([#927](https://github.com/dallay/profiletailors.com/issues/927)) ([ed46918](https://github.com/dallay/profiletailors.com/commit/ed469186d873c1b2fb2078e7a496772f2925cdb0))
* **platformadmin:** resolve admin denial handler ([#987](https://github.com/dallay/profiletailors.com/issues/987)) ([91a03ca](https://github.com/dallay/profiletailors.com/commit/91a03ca4e62a039efcf9c53eb3b9d2fc67bfe3d6))
* **test:** resolve PostgreSQL Testcontainers hang ([#943](https://github.com/dallay/profiletailors.com/issues/943)) ([d8ee58d](https://github.com/dallay/profiletailors.com/commit/d8ee58dba33310fe82b0b229c1381814b4803321))


### Refactoring

* **backend:** remediate hexagonal architecture and DDD contract findings ([#969](https://github.com/dallay/profiletailors.com/issues/969)) ([b8da699](https://github.com/dallay/profiletailors.com/commit/b8da69917c2e5fa0af590d2c4d78843e7d3163e7))
* **lint:** remediate unnecessary linter suppressions and audit remaining rules ([#960](https://github.com/dallay/profiletailors.com/issues/960)) ([d9a1750](https://github.com/dallay/profiletailors.com/commit/d9a175065a6f593fec9a380bebfb3486fb013abb))
* **observability:** decouple SMP application logging from the hexagonal core ([#984](https://github.com/dallay/profiletailors.com/issues/984)) ([050361b](https://github.com/dallay/profiletailors.com/commit/050361b3a869e331bee2e10f02d5f21dee0426c0))
* **smp:** migrate Modulith metadata to Kotlin ([#1010](https://github.com/dallay/profiletailors.com/issues/1010)) ([b6c6893](https://github.com/dallay/profiletailors.com/commit/b6c6893817c12c7b8963a166b9ca2832aea75887))


### Documentation

* **config:** reconcile Spring binding evidence ([#962](https://github.com/dallay/profiletailors.com/issues/962)) ([ff7c9b7](https://github.com/dallay/profiletailors.com/commit/ff7c9b7e2411b7d0990de701be27131862f52305))

## [Unreleased]

### ⚠ BREAKING CHANGES

* **mcp:** `IdempotencyGuard` now uses `MpJsonSerializer` instead of `ObjectMapper` — `McpJsonSerializer` is a narrower abstraction that produces only the JSON variant the MCP protocol requires. Custom `IdempotencyGuard` implementations that override `serialize(data: Any)` must now accept and produce `McpJson` values. Existing `ObjectMapper`-based logic should be replaced with `McpJsonSerializer` calls. See `IdempotencyGuard.kt`.

* **publishing:** `SocialAccountRepository` now requires `findFirstActiveByWorkspace(workspaceId)` — bulk scheduling uses `SocialAccountRepository.findFirstActiveByWorkspace` to resolve the active connection per workspace; implementations must return the first `ACTIVE` account or `null`. No migration for existing repos, but custom adapters must implement the new method. See `server/smp/src/main/kotlin/com/profiletailors/smp/publishing/domain/PublishingRepositories.kt`.

### Features

* **publishing:** bulk scheduling with CSV validation and chunked schedule (DALLAY-413) — `POST /bulk/validate`, `POST /bulk/schedule`, `GET /bulk/jobs/{jobId}`, `GET /bulk/templates` with `bulk_import_jobs`/`bulk_import_rows` tables.

## [0.4.9](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.8...smp@v0.4.9) (2026-08-30)


### Features

* **ideas:** redesign idea canvas and unify idea composer with publishing handoff ([#914](https://github.com/dallay/profiletailors.com/issues/914)) ([ad61ee4](https://github.com/dallay/profiletailors.com/commit/ad61ee44845d3f4ac2cdec478e5906fd73882ac2))
* **mcp:** add five write tools with idempotency and audit trail ([#900](https://github.com/dallay/profiletailors.com/issues/900)) ([c045148](https://github.com/dallay/profiletailors.com/commit/c0451482ecff9fd0e67f39a58252962a2fb83f04))


### Bug Fixes

* **mcp:** make tool methods return Mono to fix AsyncStatelessMcpToolProvider skips ([#908](https://github.com/dallay/profiletailors.com/issues/908)) ([feaa419](https://github.com/dallay/profiletailors.com/commit/feaa4199e04a4614b811ce6ddc8ac294fba920d8))
* **platformadmin:** normalize prefixed user principal ids ([#902](https://github.com/dallay/profiletailors.com/issues/902)) ([91a137b](https://github.com/dallay/profiletailors.com/commit/91a137b9d6b6b1deae9e88a3525af793db842146))
* **security:** patch Netty, HttpComponents, Jackson CVEs and mitigate Kotlin build-cache ([#904](https://github.com/dallay/profiletailors.com/issues/904)) ([d0c3cf6](https://github.com/dallay/profiletailors.com/commit/d0c3cf6f312457f66677f8e1038975f4c43b03cf))


### Documentation

* 📝 Add docstrings to `feat/private-beta-launch-config` ([#888](https://github.com/dallay/profiletailors.com/issues/888)) ([ca3e19b](https://github.com/dallay/profiletailors.com/commit/ca3e19bbcf21be13425bf8bee9209d61f250530d))

## [0.4.8](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.7...smp@v0.4.8) (2026-08-28)


### Bug Fixes

* **beta:** wire private beta activation flow ([#883](https://github.com/dallay/profiletailors.com/issues/883)) ([e1e7fcf](https://github.com/dallay/profiletailors.com/commit/e1e7fcfeb331416b1445a7868771fcf4d5419d38))

## [0.4.7](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.6...smp@v0.4.7) (2026-08-28)


### Features

* [Backend] Close PR2 HTTP and Spring context contract evidence gaps ([#868](https://github.com/dallay/profiletailors.com/issues/868)) ([be75737](https://github.com/dallay/profiletailors.com/commit/be757378b6760475eb77c653202619a884d5d367))
* **identity:** add typed registration policy modes ([#873](https://github.com/dallay/profiletailors.com/issues/873)) ([ffa1197](https://github.com/dallay/profiletailors.com/commit/ffa1197f14aa45851ad439d697d24476f831601d))

## [0.4.6](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.5...smp@v0.4.6) (2026-08-26)


### Features

* **security:** update BCryptPasswordHasher to use cost factor 12 and add unit tests ([#850](https://github.com/dallay/profiletailors.com/issues/850)) ([14efd1a](https://github.com/dallay/profiletailors.com/commit/14efd1ac1a34f6b6b964baaccf852843c3f2adb3))


### Bug Fixes

* **infra:** make release image smoke test reliable ([#864](https://github.com/dallay/profiletailors.com/issues/864)) ([1f67258](https://github.com/dallay/profiletailors.com/commit/1f67258714aa94e5da3f2469bc5c870ff47e3f35))


### Documentation

* 📝 Add docstrings to `OWASP` ([#851](https://github.com/dallay/profiletailors.com/issues/851)) ([8773207](https://github.com/dallay/profiletailors.com/commit/8773207961fcdcd64ee76a68f4d83b5cbe278e64))

## [0.4.5](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.4...smp@v0.4.5) (2026-08-26)


### Features

* **app:** complete private beta invitation acceptance ([#853](https://github.com/dallay/profiletailors.com/issues/853)) ([e23aea9](https://github.com/dallay/profiletailors.com/commit/e23aea9eb15d9bcddecd2277f796b1d7fcb43fa3))


### Bug Fixes

* **smp:** enforce hexagonal layer boundaries in media and platformadmin ([#844](https://github.com/dallay/profiletailors.com/issues/844)) ([90efe84](https://github.com/dallay/profiletailors.com/commit/90efe84b5208fb1c95352a197bf9923edd927adc))


### Refactoring

* replace H2 with PostgreSQL Testcontainers ([#855](https://github.com/dallay/profiletailors.com/issues/855)) ([d516309](https://github.com/dallay/profiletailors.com/commit/d516309aaffbbc9a955e512e8a7eae5e3ce01ec5))


### Documentation

* **readme:** generate professional README for every subproject ([#847](https://github.com/dallay/profiletailors.com/issues/847)) ([0824ad7](https://github.com/dallay/profiletailors.com/commit/0824ad7daef98bf3bcc5d146663c750281a71856))

## [0.4.4](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.3...smp@v0.4.4) (2026-08-24)


### Features

* isolate worktree runtimes and development services ([ee0c376](https://github.com/dallay/profiletailors.com/commit/ee0c37649c5bc3af829563c389f79cadd75310de))
* **platform-admin:** add waitlist query observability and BDD search/filter scenarios (DALLAY-571) ([#838](https://github.com/dallay/profiletailors.com/issues/838)) ([7b63a3d](https://github.com/dallay/profiletailors.com/commit/7b63a3db7678b4396bad2d474b16656a3259810d))
* **publishing:** add lease recovery and stale-job controls ([#836](https://github.com/dallay/profiletailors.com/issues/836)) ([17ebbf4](https://github.com/dallay/profiletailors.com/commit/17ebbf4afe7a593698e93b34f71582577596767b))

## [0.4.3](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.2...smp@v0.4.3) (2026-08-15)


### Features

* add OCI metadata to release images ([#798](https://github.com/dallay/profiletailors.com/issues/798)) ([1b1101d](https://github.com/dallay/profiletailors.com/commit/1b1101de62c3327b93435e12e903aa848be9c223))
* **platform-admin:** add invitation acceptance core ([#767](https://github.com/dallay/profiletailors.com/issues/767)) ([5f48454](https://github.com/dallay/profiletailors.com/commit/5f4845481f81dbe784c9869fde90341496aa8ff6))


### Bug Fixes

* **linkedin:** restore avatar proxy and release image build ([#792](https://github.com/dallay/profiletailors.com/issues/792)) ([032f2f4](https://github.com/dallay/profiletailors.com/commit/032f2f46fb6b8042f43217318217384f25087a99))

## [0.4.2](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.1...smp@v0.4.2) (2026-08-14)


### Features

* **ddd:** annotate Kotlin domain across contexts and add architecture governance skills ([#680](https://github.com/dallay/profiletailors.com/issues/680)) ([2d279fa](https://github.com/dallay/profiletailors.com/commit/2d279fa2bda598f82e88a1402baa2934e0cc9a73))


### Bug Fixes

* **linkedin:** escape commentary syntax before publishing ([#783](https://github.com/dallay/profiletailors.com/issues/783)) ([e9b0b45](https://github.com/dallay/profiletailors.com/commit/e9b0b451c00e380d1c49ece82745362306854a85))


### Documentation

* 📝 Add docstrings to `feat/corrige-dallay582-en-linkedin` ([#784](https://github.com/dallay/profiletailors.com/issues/784)) ([62d275d](https://github.com/dallay/profiletailors.com/commit/62d275dbe5071bd11aef60a27dc6e22c71596777))

## [0.4.1](https://github.com/dallay/profiletailors.com/compare/smp@v0.4.0...smp@v0.4.1) (2026-08-08)


### Features

* Add recurring post scheduling across publishing ([#552](https://github.com/dallay/profiletailors.com/issues/552)) ([b94fdfc](https://github.com/dallay/profiletailors.com/commit/b94fdfcd39b8b65de448b4658c01f26eb6b95c58))
* **identity:** seed dedicated QA user with workspace ([9408485](https://github.com/dallay/profiletailors.com/commit/940848591eccd542001bcbdc09cc5bb2f75d7e66))
* **mcp:** 4 read tools, error mapping, audit, and rate limiting (PR 3) ([#573](https://github.com/dallay/profiletailors.com/issues/573)) ([83ddcab](https://github.com/dallay/profiletailors.com/commit/83ddcab257c2766ec4c33cf2f1a8a4fcf809c574))
* **mcp:** BDD, workspace isolation, contract tests, and docs (PR 4) ([#574](https://github.com/dallay/profiletailors.com/issues/574)) ([b8609a3](https://github.com/dallay/profiletailors.com/commit/b8609a3dd04dbdfe8d1b4de544de4eb3d80dfb7c))
* **mcp:** MCP server security foundation (PR 2) ([#560](https://github.com/dallay/profiletailors.com/issues/560)) ([821e196](https://github.com/dallay/profiletailors.com/commit/821e196861579844826a55c3434c2514943a3738))
* **mcp:** server module foundation + compatibility spike ([#539](https://github.com/dallay/profiletailors.com/issues/539)) ([2895992](https://github.com/dallay/profiletailors.com/commit/28959924dbfb7863343a2d5995052e4da879d3de))
* **platform-admin:** add waitlist invitation management with transactional boundary fix ([#544](https://github.com/dallay/profiletailors.com/issues/544)) ([841c65c](https://github.com/dallay/profiletailors.com/commit/841c65c4b25de08d856efeb85248b2303e40014f))
* **platform:** integrate app capabilities and security hardening ([#577](https://github.com/dallay/profiletailors.com/issues/577)) ([c194f7d](https://github.com/dallay/profiletailors.com/commit/c194f7d7e0a2a60311e0ab3613b3f383ec14d365))
* **publishing:** add LinkedIn social content foundation ([#624](https://github.com/dallay/profiletailors.com/issues/624)) ([78e467e](https://github.com/dallay/profiletailors.com/commit/78e467e4230ff0294ab564f038ebc8dc1ef2e4ce))
* **publishing:** add LinkedIn social content sync, discovery and calendar APIs ([#625](https://github.com/dallay/profiletailors.com/issues/625)) ([e1eff7a](https://github.com/dallay/profiletailors.com/commit/e1eff7aaab44323602654c2a152264120fa4737b))

## [0.4.0](https://github.com/dallay/profiletailors.com/compare/smp@v0.3.5...smp@v0.4.0) (2026-07-30)


### ⚠ BREAKING CHANGES

* **tests:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.
* **publishing:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.

### Features

* accessibility audit fixes, focus trap composable, and publishing backend improvements ([#139](https://github.com/dallay/profiletailors.com/issues/139)) ([67c9444](https://github.com/dallay/profiletailors.com/commit/67c94447cdc224652788cdc355268fb4ab63f4c0))
* Add email verification status to user profile and infrastructure ([d6d6e7b](https://github.com/dallay/profiletailors.com/commit/d6d6e7b43e9663eb76ee418ce030a889c3295c85))
* add LinkedIn channel avatar support with backend persistence and frontend fallback ([743ae47](https://github.com/dallay/profiletailors.com/commit/743ae47dbf8ff621d4a4cef222dae44155a3e1bb))
* Add workspace icon support (Lucide icons, phase 1) ([#81](https://github.com/dallay/profiletailors.com/issues/81)) ([09ed42f](https://github.com/dallay/profiletailors.com/commit/09ed42fb77d4abe522a800645bd94b204a08f93c))
* **app:** add password recovery frontend flow ([#506](https://github.com/dallay/profiletailors.com/issues/506)) ([15d26f7](https://github.com/dallay/profiletailors.com/commit/15d26f77ee1b2a0b3ec749c93bcce5dc4faf94da))
* **app:** redesign login/register with responsive UI, capability gates, and accessibility ([#524](https://github.com/dallay/profiletailors.com/issues/524)) ([dfb500f](https://github.com/dallay/profiletailors.com/commit/dfb500f25cbe660578198f00cf0453b9bd11990e))
* **auth:** harden local auth, stabilize register-flow E2E, add coverage ([#111](https://github.com/dallay/profiletailors.com/issues/111)) ([7098431](https://github.com/dallay/profiletailors.com/commit/709843133719a84407ab93355a600d86ad4a9f23))
* **auth:** implement session refresh with HttpOnly cookie and in-memory access token ([#27](https://github.com/dallay/profiletailors.com/issues/27)) ([6ae3db0](https://github.com/dallay/profiletailors.com/commit/6ae3db00d1b8565e610ee4daf5005ab5543ab7fc))
* **auth:** migrate email/password hashing from BCrypt to Argon2id ([#250](https://github.com/dallay/profiletailors.com/issues/250)) ([07bf036](https://github.com/dallay/profiletailors.com/commit/07bf036e8f2481ca0d950c1bcb01fc1e9b150b49))
* **authorization:** add workspace target scopes and resource preview ([#5](https://github.com/dallay/profiletailors.com/issues/5)) ([69b7086](https://github.com/dallay/profiletailors.com/commit/69b708613525d4a186e564424b672fe6adc3c51c))
* backend env loading, tenancy workspace, frontend dashboard, security fixes ([#78](https://github.com/dallay/profiletailors.com/issues/78)) ([7be0b4b](https://github.com/dallay/profiletailors.com/commit/7be0b4b48d97db515486574b150608446bed7b2e))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([8f94cd5](https://github.com/dallay/profiletailors.com/commit/8f94cd5022d2130ec1e8a18bea03d0be4d5858a3))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([76d3ad3](https://github.com/dallay/profiletailors.com/commit/76d3ad3ded0fa2b1c8cbbc6ebb2468c5e57ca428))
* **bazel:** add native Bazel compilation targets for backend ([#3](https://github.com/dallay/profiletailors.com/issues/3)) ([040dfa8](https://github.com/dallay/profiletailors.com/commit/040dfa8847c2f934bdaeaf46177166f6f89f0a7b))
* **calendar:** add publication click event and improve accessibility in month view ([#145](https://github.com/dallay/profiletailors.com/issues/145)) ([b6f1d93](https://github.com/dallay/profiletailors.com/commit/b6f1d93ccbbcadcb03ade6a06f5e1aad8ee0b966))
* **compliance:** add release gate evaluation and evidence link management ([#438](https://github.com/dallay/profiletailors.com/issues/438)) ([04a8cfd](https://github.com/dallay/profiletailors.com/commit/04a8cfdbe51800ce917bd8cc6d99b1a3368851d1))
* **compliance:** Legal & Compliance Foundation — docs, ADR-0012, and validation tooling ([#368](https://github.com/dallay/profiletailors.com/issues/368)) ([f0b5ea3](https://github.com/dallay/profiletailors.com/commit/f0b5ea3c5d8d40dfc655e4ee76b0e74865b6bd70))
* connect Vue SPA channels to Spring Boot LinkedIn backend ([#75](https://github.com/dallay/profiletailors.com/issues/75)) ([64e6ccc](https://github.com/dallay/profiletailors.com/commit/64e6ccc65c987147c170cd335f974406953dd123))
* **coverage:** update Codecov configuration and align with SonarQube standards ([1d10e88](https://github.com/dallay/profiletailors.com/commit/1d10e8862c03d93eab25021deca74a1df723482e))
* dallay 433 media asset deduplication content addressed storage ([#463](https://github.com/dallay/profiletailors.com/issues/463)) ([a99cc59](https://github.com/dallay/profiletailors.com/commit/a99cc590e694b97b891d8d5e2f8ec0941b2f0f4c))
* **detekt:** add baseline configuration ([35f0c87](https://github.com/dallay/profiletailors.com/commit/35f0c87be4a4fac30f7fbdbd154cedd5009c08ea))
* **domain:** introduce core domain interfaces for command, query, and notification handling ([7e02325](https://github.com/dallay/profiletailors.com/commit/7e02325301206f72c64519ddac156a09ec20b1e3))
* **email:** add Resend adapter for transactional email delivery ([9589cb6](https://github.com/dallay/profiletailors.com/commit/9589cb60386fac956348ac838d751868692736c4))
* **email:** add Resend adapter for transactional email delivery ([866cb2b](https://github.com/dallay/profiletailors.com/commit/866cb2b77b56fae1509c2c65cb155e625c782a9c)), closes [#104](https://github.com/dallay/profiletailors.com/issues/104)
* **email:** add styled HTML verification email with plain-text fallback and env-aware URLs ([#220](https://github.com/dallay/profiletailors.com/issues/220)) ([1dda267](https://github.com/dallay/profiletailors.com/commit/1dda2672bf5757e2be01332490612f2ec018b844))
* **email:** configure Mailpit SMTP for dev and document production setup ([41d63b6](https://github.com/dallay/profiletailors.com/commit/41d63b680a223db28a4660384faa9c6d3aed3ee9)), closes [#103](https://github.com/dallay/profiletailors.com/issues/103)
* **email:** configure Mailpit SMTP for dev and document production setup ([#105](https://github.com/dallay/profiletailors.com/issues/105)) ([5422ffa](https://github.com/dallay/profiletailors.com/commit/5422ffa22c6e1fad853e4408208319872f58f74f))
* enable Docker Compose in application configuration ([3b57ee0](https://github.com/dallay/profiletailors.com/commit/3b57ee0fd2a6337bd07cf9d3813ccdb296bc74e4))
* expand app shell, API versioning docs, and backend test coverage ([#29](https://github.com/dallay/profiletailors.com/issues/29)) ([2318f50](https://github.com/dallay/profiletailors.com/commit/2318f50fee6404116bc195da6552d47ac43b559b))
* **governance:** add audit events API with cursor pagination ([ded1f4d](https://github.com/dallay/profiletailors.com/commit/ded1f4dc769c469b900490076d8b65f7bf433d41))
* **governance:** add DMCA takedown report UI and review dashboard (DALLAY-499 Phase 2) ([#417](https://github.com/dallay/profiletailors.com/issues/417)) ([0c3bd68](https://github.com/dallay/profiletailors.com/commit/0c3bd68afa86bd29d6b3150e195f8fa09abb7a5f))
* **governance:** add versioned consent records with CQRS handlers and waitlist integration ([#383](https://github.com/dallay/profiletailors.com/issues/383)) ([24ed347](https://github.com/dallay/profiletailors.com/commit/24ed3470e4bd49911fc9b64cea022c73d596a235))
* **identity:** add email verification flow with token-based verify and resend ([#85](https://github.com/dallay/profiletailors.com/issues/85)) ([b5a9644](https://github.com/dallay/profiletailors.com/commit/b5a9644bc7ecaee2f3d523019074891fb5385e1a))
* **identity:** add registration control gate and public capabilities API ([#395](https://github.com/dallay/profiletailors.com/issues/395)) ([e2dc7d9](https://github.com/dallay/profiletailors.com/commit/e2dc7d91aca3b8a1cb26dcfe38d6530d2a0d4fe2))
* **identity:** enforce age eligibility and terms acceptance during registration ([#387](https://github.com/dallay/profiletailors.com/issues/387)) ([2da26fb](https://github.com/dallay/profiletailors.com/commit/2da26fb9ee67a86e7542b2bf08e7c46072d358b3))
* **identity:** harden password recovery with retry, telemetry, cleanup, and audit ([#509](https://github.com/dallay/profiletailors.com/issues/509)) ([8ff6f71](https://github.com/dallay/profiletailors.com/commit/8ff6f71f2a226d0949b06ca46d669b3793a3aa7c))
* **identity:** implement account closure feature (DALLAY-497) ([#430](https://github.com/dallay/profiletailors.com/issues/430)) ([f5e98be](https://github.com/dallay/profiletailors.com/commit/f5e98beda90a524e200e1a31cf19a510d66998fd))
* **identity:** implement secure password recovery backend ([#499](https://github.com/dallay/profiletailors.com/issues/499)) ([4b4b6a6](https://github.com/dallay/profiletailors.com/commit/4b4b6a65020800815f83e6bd91f51ec62eac5cc0))
* **infra:** add production container deployments ([#388](https://github.com/dallay/profiletailors.com/issues/388)) ([cac929a](https://github.com/dallay/profiletailors.com/commit/cac929a98140ecd434d6fdb04758e8164f616afc))
* initialize project structure with core modules and configuration files ([30234c4](https://github.com/dallay/profiletailors.com/commit/30234c415d50aa43981017e62dc708a93a60b0de))
* integrate Detekt static analysis ([9c871be](https://github.com/dallay/profiletailors.com/commit/9c871bec2e4b8d39c373ec6ba626b3575eba7648))
* **lead-capture:** add waitlist persistence adapters ([#344](https://github.com/dallay/profiletailors.com/issues/344)) ([03a49b5](https://github.com/dallay/profiletailors.com/commit/03a49b50ec4b9797f739b1056d4a5bb80e82a3cd))
* **lead-capture:** complete welcome email notifier wiring ([#487](https://github.com/dallay/profiletailors.com/issues/487)) ([97da228](https://github.com/dallay/profiletailors.com/commit/97da228b72f0cf7717a11c5c60d5d23a3c7a20d5))
* **lead-capture:** expose POST waitlist join endpoint (DALLAY-439) ([#367](https://github.com/dallay/profiletailors.com/issues/367)) ([6c99039](https://github.com/dallay/profiletailors.com/commit/6c99039b48b1d4d1caaa2907cd3df79ee87befc6))
* **lead-capture:** rate limit waitlist joins ([#378](https://github.com/dallay/profiletailors.com/issues/378)) ([19793d2](https://github.com/dallay/profiletailors.com/commit/19793d2d10c52ccdcbfb11de3940094ed136fb14))
* **legal:** consolidate legal domain features — consent API, DSAR, compliance, identity, and policy ([#407](https://github.com/dallay/profiletailors.com/issues/407)) ([87ff2d9](https://github.com/dallay/profiletailors.com/commit/87ff2d9d07c75ab0edc7521fa131b7692813f0de))
* **media-copyright-takedown:** complete SDD cycle — implement, verify, and archive ([4a53332](https://github.com/dallay/profiletailors.com/commit/4a5333212ba8f309f55aabdda1e57dbabea117f2))
* **media,ci:** workspace-level CAS media dedup + Postgres Testcontainers + detekt v2 + Biome root (size-exception) ([#174](https://github.com/dallay/profiletailors.com/issues/174)) ([baac461](https://github.com/dallay/profiletailors.com/commit/baac461c2e933991f9cbfa8c2493465cea512bbf))
* **media:** add centralized media library MVP ([#110](https://github.com/dallay/profiletailors.com/issues/110)) ([8f07e25](https://github.com/dallay/profiletailors.com/commit/8f07e25cf5ff00cb6959073e39b29dbd039b94b2))
* **media:** add licence schema and attribution display (DALLAY-499 Phase 1) ([#412](https://github.com/dallay/profiletailors.com/issues/412)) ([f53243b](https://github.com/dallay/profiletailors.com/commit/f53243be5e6ec30da5dccc901305cfb45a8465bc))
* **media:** add local auth and media library workflows ([#120](https://github.com/dallay/profiletailors.com/issues/120)) ([6e70486](https://github.com/dallay/profiletailors.com/commit/6e704868f3d1003d58973164f6fcbc0502207951))
* **media:** external asset metadata schema and H2 elimination ([#240](https://github.com/dallay/profiletailors.com/issues/240)) ([b432323](https://github.com/dallay/profiletailors.com/commit/b432323143548da8e1cb4bd70c6749622a1cf5bb))
* **media:** integrate Unsplash as first media provider ([#249](https://github.com/dallay/profiletailors.com/issues/249)) ([d06f833](https://github.com/dallay/profiletailors.com/commit/d06f83391eb2cee0f38263a1a1f99c31f8927a61))
* notifications module + publishing refactor + privacy DTO typing ([#410](https://github.com/dallay/profiletailors.com/issues/410)) ([0a1dbdc](https://github.com/dallay/profiletailors.com/commit/0a1dbdcc5c716d0c8d71a3718b66945018885360))
* **platform:** add health check endpoint ([#528](https://github.com/dallay/profiletailors.com/issues/528)) ([cf3a1f1](https://github.com/dallay/profiletailors.com/commit/cf3a1f1f93ad428add97bf2752e316f08c2e9337))
* **privacy:** implement DSAR workflows for GDPR/CCPA compliance ([#392](https://github.com/dallay/profiletailors.com/issues/392)) ([9c46ac1](https://github.com/dallay/profiletailors.com/commit/9c46ac1d458b2b699921e1249d1181b9aa1d6eb9))
* **publishing:** add failure visibility and retry recovery for MVP core publishing ([#303](https://github.com/dallay/profiletailors.com/issues/303)) ([96efe6a](https://github.com/dallay/profiletailors.com/commit/96efe6a3bab94fe0838e651a3bdedf9827eb1fdb))
* **publishing:** add LinkedIn media upload support ([#51](https://github.com/dallay/profiletailors.com/issues/51)) ([9ea9869](https://github.com/dallay/profiletailors.com/commit/9ea986960e5801edc35d89ccdd3ec5cbc1f7f262))
* **publishing:** add LinkedIn Publishing MVP with workspace-scoped social media management ([#39](https://github.com/dallay/profiletailors.com/issues/39)) ([3e17d7e](https://github.com/dallay/profiletailors.com/commit/3e17d7ea4e548471dfa0c911b88edf95d5c2cc06))
* **publishing:** add resolved provider catalog ([#464](https://github.com/dallay/profiletailors.com/issues/464)) ([e5e7fc1](https://github.com/dallay/profiletailors.com/commit/e5e7fc18a06666e68848fd1aeb0919a8978dd2a6))
* **publishing:** complete backend-integrated edit/delete for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#143](https://github.com/dallay/profiletailors.com/issues/143)) ([60bc76e](https://github.com/dallay/profiletailors.com/commit/60bc76e5070220036a8bb0508a401a3bd0441371))
* **publishing:** enhance provider catalog response with lowercase provider names ([07219d5](https://github.com/dallay/profiletailors.com/commit/07219d5a7f5b06b051722154e8ab960f52d2a35e))
* **publishing:** improve user-facing error messages for failed post publishing ([#335](https://github.com/dallay/profiletailors.com/issues/335)) ([dbd289a](https://github.com/dallay/profiletailors.com/commit/dbd289acfe793b806a5611a5403a9b1a5cedc52d))
* **publishing:** LinkedIn integration publication ([#99](https://github.com/dallay/profiletailors.com/issues/99)) ([5f15d0a](https://github.com/dallay/profiletailors.com/commit/5f15d0a0c9b2e81b4cfc7ab9eddd5d632a756b0c))
* **publishing:** real delete endpoint + persisted edit for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#138](https://github.com/dallay/profiletailors.com/issues/138)) ([ed06c17](https://github.com/dallay/profiletailors.com/commit/ed06c17e013d5dee68d2c47188b01a8d496a4d56))
* **publishing:** structured worker lifecycle logs ([#338](https://github.com/dallay/profiletailors.com/issues/338)) ([e533a48](https://github.com/dallay/profiletailors.com/commit/e533a482b8a7195d46b95db6e6b376c5690d5e7e))
* refactor App shell into 10 focused components and add image proxy API ([#88](https://github.com/dallay/profiletailors.com/issues/88)) ([62d313e](https://github.com/dallay/profiletailors.com/commit/62d313ed6fede794e6b1f3e35675a0a69d8a8501))
* refactor post scheduling to single-account selection and fix credential resolution path ([#86](https://github.com/dallay/profiletailors.com/issues/86)) ([961998d](https://github.com/dallay/profiletailors.com/commit/961998df27eec2984c4a9924f266f5c164949915))
* remove username field from registration flow ([#71](https://github.com/dallay/profiletailors.com/issues/71)) ([1d6640c](https://github.com/dallay/profiletailors.com/commit/1d6640cbd0d436574d311469ffd2bdc89b549003))
* **scheduler:** E2E tests, CI workflow, and full-stack integration ([#101](https://github.com/dallay/profiletailors.com/issues/101)) ([12fd5a8](https://github.com/dallay/profiletailors.com/commit/12fd5a82fe07855758c8e549bd7c4f9a64c12977))
* **scheduler:** standardize URL state and deep-linkable post details ([#292](https://github.com/dallay/profiletailors.com/issues/292)) ([7c3d63a](https://github.com/dallay/profiletailors.com/commit/7c3d63ae988eff4debaf6a1f3bcc0436b05bd2d0))
* **security:** add production secrets docs and startup credentials validator ([#274](https://github.com/dallay/profiletailors.com/issues/274)) ([5825ea7](https://github.com/dallay/profiletailors.com/commit/5825ea7f98c087e73ebb88be4d2ea8a7d13ad07e))
* **smp:** add calendar repository queries, conflict detection policy, and activity thresholds ([#66](https://github.com/dallay/profiletailors.com/issues/66)) ([6203302](https://github.com/dallay/profiletailors.com/commit/6203302c476e77659bf8f22b048e6ee0753186b4))
* **smp:** add Detekt plugin and integrate with check ([476311a](https://github.com/dallay/profiletailors.com/commit/476311a0f90da985061e873b93ff9e5c8d0be724))
* **smp:** add direct grants persistence, service-account auth, and API key support ([edd5b34](https://github.com/dallay/profiletailors.com/commit/edd5b34c8d19de1ad65ac3edbcb359b44f06a464))
* **storage:** add R2 dedicated storage adapter with credentials wiring ([#65](https://github.com/dallay/profiletailors.com/issues/65)) ([a58e049](https://github.com/dallay/profiletailors.com/commit/a58e049fcc0acb56920c08632cc4ddb8bd06c8f9))
* **tenancy:** add multi-owner workspace ownership with audit ([99f6c80](https://github.com/dallay/profiletailors.com/commit/99f6c802198991d094427e4e4de47cc723285d9e))
* **tenancy:** implement concrete R2DBC repositories and missing owner removal handler ([#271](https://github.com/dallay/profiletailors.com/issues/271)) ([5100bdd](https://github.com/dallay/profiletailors.com/commit/5100bdda8bba28cac67b266fca4962956bb5d552))
* **tests:** bootstrap Vitest for Vue app + backend publishing test coverage ([#64](https://github.com/dallay/profiletailors.com/issues/64)) ([5c716e7](https://github.com/dallay/profiletailors.com/commit/5c716e750722e50b9d7b679b675adfd537f64b5b))
* **transactions:** standardize reactive transaction strategy (closes [#195](https://github.com/dallay/profiletailors.com/issues/195)) ([#230](https://github.com/dallay/profiletailors.com/issues/230)) ([3e99e11](https://github.com/dallay/profiletailors.com/commit/3e99e117288130cc12e36596902fde5290e0cf2b))
* **verification:** add BDD scenarios and E2E tests for email verification media gate ([#216](https://github.com/dallay/profiletailors.com/issues/216)) ([fda809a](https://github.com/dallay/profiletailors.com/commit/fda809aec4d483ebb3cde0c5e9b6031318d71255))
* wrap multi-write operations in transactional boundaries for 3 handlers ([#227](https://github.com/dallay/profiletailors.com/issues/227)) ([af2c8dd](https://github.com/dallay/profiletailors.com/commit/af2c8dd0f4930c850fc2755f02afa66a0920b9fd))


### Bug Fixes

* 13 code-review findings across apps/web/app and openspec/specs ([#156](https://github.com/dallay/profiletailors.com/issues/156)) ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* address CodeRabbit review findings for App shell + image proxy ([#90](https://github.com/dallay/profiletailors.com/issues/90)) ([d418d3d](https://github.com/dallay/profiletailors.com/commit/d418d3dc06b88420e0c78d09949245bce7a97c19))
* **architecture:** enforce hexagonal boundaries ([#115](https://github.com/dallay/profiletailors.com/issues/115)) ([94636b0](https://github.com/dallay/profiletailors.com/commit/94636b0a97f58a377d79803db814b31ce4fc3584))
* **auth:** assign WORKSPACE_OWNER role on provisioning, fix settings UX audit, and fix dialog transparency ([#91](https://github.com/dallay/profiletailors.com/issues/91)) ([5b337a0](https://github.com/dallay/profiletailors.com/commit/5b337a084934f382e0170bf4a3a9db06414a7a4c))
* **bdd:** enable email verification in seed and fix publishing BDD assertions ([#416](https://github.com/dallay/profiletailors.com/issues/416)) ([12bd603](https://github.com/dallay/profiletailors.com/commit/12bd603ca5c6f8f004ffedaedee49260c3771918))
* **ci:** resolve semgrep exit code, pnpm lockfile, gitleaks org license, and Java toolchain ([4ec374d](https://github.com/dallay/profiletailors.com/commit/4ec374db241f3c9d84dd1bde04bbd2c1fe1aa120))
* clear delivery attempts when replacing publication jobs ([#326](https://github.com/dallay/profiletailors.com/issues/326)) ([ffad235](https://github.com/dallay/profiletailors.com/commit/ffad235498b1a7aea3712c322cc52935153a8592))
* **common:** remove @Component from custom @Service to keep shared/common Spring-free ([9e48911](https://github.com/dallay/profiletailors.com/commit/9e489112daf71ae00561df7ec4aa1397a50f5834))
* **config:** update log file path in development configuration ([081f341](https://github.com/dallay/profiletailors.com/commit/081f341d0bd63d79f2f596ebc2d63a28919ee611))
* **deps:** address ~74 Dependabot alerts - Spring Boot, Jackson, Netty, Astro, vite, undici, hono ([#162](https://github.com/dallay/profiletailors.com/issues/162)) ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* **devops:** move backend HTTP port to 7638 (SMP_BACKEND_PORT) ([3abccd7](https://github.com/dallay/profiletailors.com/commit/3abccd78fdcb6b7a89278ab336d6d4a8fc1823a7))
* **dev:** set email_status to VERIFIED for dev seed user ([c699723](https://github.com/dallay/profiletailors.com/commit/c699723337077cc9a00630aedb87b439067ecf61))
* **email:** guard Resend adapter against empty api-key ([a83a613](https://github.com/dallay/profiletailors.com/commit/a83a613c7611579f0dd9fa1f7737a551d48eb945))
* **identity:** add permissive email verification policy for dev profile ([7daa41f](https://github.com/dallay/profiletailors.com/commit/7daa41f7cfd3522b292e89cf0cc251d9da589c11))
* **identity:** disable auth rate limiter in tests and fix BDD registration assertions ([#409](https://github.com/dallay/profiletailors.com/issues/409)) ([6591385](https://github.com/dallay/profiletailors.com/commit/659138505445529b5d9e8271b367feba065165ba))
* **identity:** rename UNVERIFIED→PENDING, add BOUNCED to EmailStatus enum ([fcff606](https://github.com/dallay/profiletailors.com/commit/fcff6068d89fb621b96a007cf4ef9cc0567564ee))
* **identity:** wrap user registration in reactive transaction to prevent partial writes ([#205](https://github.com/dallay/profiletailors.com/issues/205)) ([bfe026e](https://github.com/dallay/profiletailors.com/commit/bfe026e092fac14366971376735079bce7e8ff76))
* **lead-capture:** wire, secure, and default-off shared waitlist limiter ([#379](https://github.com/dallay/profiletailors.com/issues/379)) ([4fe5868](https://github.com/dallay/profiletailors.com/commit/4fe58681f650c94315b439d13e9d49a793a743dd))
* **media:** partial UNIQUE on workspace_id + file_hash for active assets to prevent duplicate images ([#198](https://github.com/dallay/profiletailors.com/issues/198)) ([53f42d7](https://github.com/dallay/profiletailors.com/commit/53f42d75183043b355b33d33cc80e27833a928c0))
* **media:** reject unknown signatures once header is complete ([1a1cbd3](https://github.com/dallay/profiletailors.com/commit/1a1cbd3cc4b53157161a6f4e3553a849c6030d6a))
* **media:** soft delete violates storage invariant constraint; fix filter re-subscription context ([#418](https://github.com/dallay/profiletailors.com/issues/418)) ([80f8bbd](https://github.com/dallay/profiletailors.com/commit/80f8bbde53c689c9433a1cc0960c60a6b077fc2c))
* **media:** transactional boundaries, compensation semantics, and CI alignment ([#229](https://github.com/dallay/profiletailors.com/issues/229)) ([405d8bc](https://github.com/dallay/profiletailors.com/commit/405d8bcd0bebe6d25d76aa4603166a9c326cd875))
* **modularity:** resolve authorization-to-audit boundary violation ([#291](https://github.com/dallay/profiletailors.com/issues/291)) ([4da19b6](https://github.com/dallay/profiletailors.com/commit/4da19b6f06e60c53f38ed176faa418ad8bd32062))
* **publishing:** address PR review — add notification rollback test + kill-servers ([27629ef](https://github.com/dallay/profiletailors.com/commit/27629eff8748c402b1c986d791f9f6f301ed215f))
* **publishing:** fail fast if PUBLISHING_CREDENTIALS_KEY is not set ([#188](https://github.com/dallay/profiletailors.com/issues/188)) ([7779fc0](https://github.com/dallay/profiletailors.com/commit/7779fc04c3e3e64bb080fe402ce83997c16125ed))
* **publishing:** make worker database writes atomic ([c9914b5](https://github.com/dallay/profiletailors.com/commit/c9914b588a23de97796cc0dbafc9a34810542be9))
* **publishing:** remove hardcoded encryption fallback key and fail fast when env is unset ([#245](https://github.com/dallay/profiletailors.com/issues/245)) ([0f1b142](https://github.com/dallay/profiletailors.com/commit/0f1b142cd5b246a225947a6317e676d892ed2acb))
* **publishing:** route attachments through a single shared binding (and unblock Postgres test suite) ([#277](https://github.com/dallay/profiletailors.com/issues/277)) ([a8382ad](https://github.com/dallay/profiletailors.com/commit/a8382adc1db7788e772ab827083ce9beb1ce65ef))
* **publishing:** tri-state assetIds PATCH with edit hydration ([#223](https://github.com/dallay/profiletailors.com/issues/223)) ([2961147](https://github.com/dallay/profiletailors.com/commit/2961147b150423a48e8735997f9a79164d392fda))
* **publishing:** workspace-scoped insertOrUpdate and 404 for update misses ([#224](https://github.com/dallay/profiletailors.com/issues/224) [#225](https://github.com/dallay/profiletailors.com/issues/225)) ([c1b67d9](https://github.com/dallay/profiletailors.com/commit/c1b67d9df05591cc6512ab5c1f953775220e9cad))
* **quality:** align coverage reporting ([#116](https://github.com/dallay/profiletailors.com/issues/116)) ([62fed0f](https://github.com/dallay/profiletailors.com/commit/62fed0f78229de456186d08632d3b68ccb8c6a48))
* **quality:** resolve 14 SonarCloud issues blocking quality gate ([#436](https://github.com/dallay/profiletailors.com/issues/436)) ([1593ce7](https://github.com/dallay/profiletailors.com/commit/1593ce795490429a4703991422a559debb50923b))
* **quality:** resolve 3 SonarCloud issues blocking quality gate ([#437](https://github.com/dallay/profiletailors.com/issues/437)) ([f3de1a8](https://github.com/dallay/profiletailors.com/commit/f3de1a8f5721ea6447826ea0709b30649011c818))
* **quality:** resolve all SonarQube violations to pass quality gate ([#339](https://github.com/dallay/profiletailors.com/issues/339)) ([50bbf80](https://github.com/dallay/profiletailors.com/commit/50bbf80711f28f3d2eb5f80dddb5e5355291c875))
* resolve 19 SonarQube code smells and align Codecov exclusions ([#159](https://github.com/dallay/profiletailors.com/issues/159)) ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* resolve all Detekt findings (15 issues across 8 files) ([e2e27e0](https://github.com/dallay/profiletailors.com/commit/e2e27e0d6840c866d6ff07a83156a0c9d0aa292f))
* resolve all SonarCloud quality gate issues ([#98](https://github.com/dallay/profiletailors.com/issues/98)) ([68aaf63](https://github.com/dallay/profiletailors.com/commit/68aaf63a71e0b57d115e1bf6d1386b5070b83dd8))
* resolve and retire brokenOnH2 backend tests ([#84](https://github.com/dallay/profiletailors.com/issues/84)) ([b62f176](https://github.com/dallay/profiletailors.com/commit/b62f1768d8860e19fe180acb5f68b562deb185aa))
* resolve SonarQube violations across backend and CI/CD pipelines ([#94](https://github.com/dallay/profiletailors.com/issues/94)) ([e6993f7](https://github.com/dallay/profiletailors.com/commit/e6993f7fc9f15da763be869d401a86f1e5321e5e))
* **scheduler:** prevent scheduling publications in the past with 5-minute grace period ([#93](https://github.com/dallay/profiletailors.com/issues/93)) ([d7d866f](https://github.com/dallay/profiletailors.com/commit/d7d866f1ffd8444b9d70dc7935ff86a67eb79741))
* **security:** harden auth and media signing controls ([#341](https://github.com/dallay/profiletailors.com/issues/341)) ([20adb23](https://github.com/dallay/profiletailors.com/commit/20adb239a6c8a9ebc21e04fb688970bcedcd4497))
* **security:** resolve 3 open code scanning alerts ([#187](https://github.com/dallay/profiletailors.com/issues/187)) ([1a9c580](https://github.com/dallay/profiletailors.com/commit/1a9c5809c616173a8afcde9a5256ac4b220eea0f))
* shell injection in setup-frontend GitHub Action — use env var ([c2b1758](https://github.com/dallay/profiletailors.com/commit/c2b17588b75c030bdcdf88e4e059368203deb2a5))
* shell injection in setup-frontend GitHub Action — use env var ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* shell injection in setup-frontend GitHub Action — use env var ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* shell injection in setup-frontend GitHub Action — use env var ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* shell injection in setup-frontend GitHub Action — use env var ([ae84056](https://github.com/dallay/profiletailors.com/commit/ae8405615b105b9a0443f7262b130205251f4feb))
* **smp:** add custom @Service annotation to component scan includeFilters ([73c6e1f](https://github.com/dallay/profiletailors.com/commit/73c6e1f7013308cbebbd1601dbc8563af764d9b4))
* **smp:** align infra/scripts with PUBLISHING_CREDENTIALS_ENCRYPTION_KEY rename ([3fce115](https://github.com/dallay/profiletailors.com/commit/3fce115f5f18803d4c40b3346240a5d98b2ad550))
* **smp:** align publishing credentials env var name across all layers ([e54456b](https://github.com/dallay/profiletailors.com/commit/e54456b499ccf74bd0642729697010adde83af94))
* **sonar:** resolve SonarQube Quality Gate issues ([#411](https://github.com/dallay/profiletailors.com/issues/411)) ([2ddc7df](https://github.com/dallay/profiletailors.com/commit/2ddc7df2fe7a7611a7bc92cc8969d05332c76223))
* **tenancy:** eliminate TOCTOU race in workspace ownership transfer ([#108](https://github.com/dallay/profiletailors.com/issues/108)) ([d6660c7](https://github.com/dallay/profiletailors.com/commit/d6660c718c728599b2abdc7ff2678e7135541b3e))
* **tenancy:** improve exception handling and remove code duplication ([e95499e](https://github.com/dallay/profiletailors.com/commit/e95499eadfec4074a6288b772e6746b1762b3a07))
* **tenancy:** wrap removeIfReplacementExists lock+delete in a reactive transaction ([#279](https://github.com/dallay/profiletailors.com/issues/279)) ([5f1c1ba](https://github.com/dallay/profiletailors.com/commit/5f1c1ba9021534941bcfb6497d891240d6836fbd))
* **test:** add local_password_credentials to cleanup and remove unused Tag imports ([#107](https://github.com/dallay/profiletailors.com/issues/107)) ([ac7a777](https://github.com/dallay/profiletailors.com/commit/ac7a77700a104ccfa0b20afcd40e3343f048a399)), closes [#83](https://github.com/dallay/profiletailors.com/issues/83)
* unsplash image flow ([#329](https://github.com/dallay/profiletailors.com/issues/329)) ([e46ef4f](https://github.com/dallay/profiletailors.com/commit/e46ef4f723f9a7ed428042ab6cb85e16ffc26180))
* **ux:** prevent week grid overflow and add toast feedback on post creation ([#280](https://github.com/dallay/profiletailors.com/issues/280)) ([6146bf4](https://github.com/dallay/profiletailors.com/commit/6146bf425e4cbfefd53c4e1468a7fb726498508c))


### Refactoring

* harden auth/media error handling and csrf-origin checks ([#456](https://github.com/dallay/profiletailors.com/issues/456)) ([108ca27](https://github.com/dallay/profiletailors.com/commit/108ca27cca6f0c76b021b7d46cf909abd4a24b34))
* **infra:** unify db credentials under SMP_DB_* vars ([#390](https://github.com/dallay/profiletailors.com/issues/390)) ([d20d5de](https://github.com/dallay/profiletailors.com/commit/d20d5de77180ada59f1d6b4bc7d5e5df2d7068c8))
* move AuditHook interface to domain package and update imports ([5ffb673](https://github.com/dallay/profiletailors.com/commit/5ffb67342de65d9dbf1c2f4127fd682bc2c73819))
* move AuditHook interface to domain package and update imports ([69e4648](https://github.com/dallay/profiletailors.com/commit/69e46483591e6ad40a5b9429e11850f24aca1f00))
* **publishing:** rename wiremock check-status mappings to get + update asset uploader ([87186c5](https://github.com/dallay/profiletailors.com/commit/87186c5cdc70978ec83cec31b80e2816f9d126b8))
* Remove unsplashProviderEnabled feature flag — enable Unsplash permanently ([#294](https://github.com/dallay/profiletailors.com/issues/294)) ([16b2e9a](https://github.com/dallay/profiletailors.com/commit/16b2e9a04b1af42120d0a9508f6bf3fcf776c747))
* reorganize domain packages and introduce common context types ([#24](https://github.com/dallay/profiletailors.com/issues/24)) ([f96d26b](https://github.com/dallay/profiletailors.com/commit/f96d26b07586238ec2808bb52ad739dd9c90b191))
* replace package-info.java with Kotlin ModuleMetadata ([#25](https://github.com/dallay/profiletailors.com/issues/25)) ([20cca54](https://github.com/dallay/profiletailors.com/commit/20cca5419de7d5c44e90c20f73d9129c74b75cb1))
* separate authorization domain interfaces and clean up unused code ([#18](https://github.com/dallay/profiletailors.com/issues/18)) ([9171a17](https://github.com/dallay/profiletailors.com/commit/9171a177f59949fd86611cd3f39dd94ae1f933ba))
* **smp:** drop restrictive component scan filter and normalize bean annotations ([64074da](https://github.com/dallay/profiletailors.com/commit/64074da4c2d54ea30c37097227cbcd9ae7059b0a))
* **smp:** extract shared SpringJwtClaimsMapper, remove identity duplication ([#462](https://github.com/dallay/profiletailors.com/issues/462)) ([af7c08a](https://github.com/dallay/profiletailors.com/commit/af7c08a55cda50e483aa17ad84a214b4bc3d784e))
* **smp:** move backend.Dockerfile to server/smp for Release Please detection ([e0839fb](https://github.com/dallay/profiletailors.com/commit/e0839fb4d16a01cdee05c8341964e907c8443d76))
* **test:** extract shared test infrastructure to reduce duplication ([#17](https://github.com/dallay/profiletailors.com/issues/17)) ([503a0d7](https://github.com/dallay/profiletailors.com/commit/503a0d7f0233eadff38dcf898dd42f65d133785f))
* **web:** restructure sidebar into modular components ([#30](https://github.com/dallay/profiletailors.com/issues/30)) ([aa51b4e](https://github.com/dallay/profiletailors.com/commit/aa51b4ec39bdf2f3936038ac4b09e87185997673))


### Documentation

* reconcile documentation with current implementation ([#393](https://github.com/dallay/profiletailors.com/issues/393)) ([9946d90](https://github.com/dallay/profiletailors.com/commit/9946d90323785d392312be9447baab217bdf6edd))
* reconcile documentation with current implementation state ([#244](https://github.com/dallay/profiletailors.com/issues/244)) ([08c0804](https://github.com/dallay/profiletailors.com/commit/08c0804f18235a3b98d4616c7564a2fea7760243))

## [0.3.5](https://github.com/dallay/profiletailors.com/compare/smp@v0.3.4...smp@v0.3.5) (2026-07-30)


### Features

* dallay 433 media asset deduplication content addressed storage ([#463](https://github.com/dallay/profiletailors.com/issues/463)) ([a99cc59](https://github.com/dallay/profiletailors.com/commit/a99cc590e694b97b891d8d5e2f8ec0941b2f0f4c))
* **identity:** harden password recovery with retry, telemetry, cleanup, and audit ([#509](https://github.com/dallay/profiletailors.com/issues/509)) ([8ff6f71](https://github.com/dallay/profiletailors.com/commit/8ff6f71f2a226d0949b06ca46d669b3793a3aa7c))
* **identity:** implement secure password recovery backend ([#499](https://github.com/dallay/profiletailors.com/issues/499)) ([4b4b6a6](https://github.com/dallay/profiletailors.com/commit/4b4b6a65020800815f83e6bd91f51ec62eac5cc0))
* **lead-capture:** complete welcome email notifier wiring ([#487](https://github.com/dallay/profiletailors.com/issues/487)) ([97da228](https://github.com/dallay/profiletailors.com/commit/97da228b72f0cf7717a11c5c60d5d23a3c7a20d5))
* **platform:** add health check endpoint ([#528](https://github.com/dallay/profiletailors.com/issues/528)) ([cf3a1f1](https://github.com/dallay/profiletailors.com/commit/cf3a1f1f93ad428add97bf2752e316f08c2e9337))
* **publishing:** add resolved provider catalog ([#464](https://github.com/dallay/profiletailors.com/issues/464)) ([e5e7fc1](https://github.com/dallay/profiletailors.com/commit/e5e7fc18a06666e68848fd1aeb0919a8978dd2a6))
* **publishing:** enhance provider catalog response with lowercase provider names ([07219d5](https://github.com/dallay/profiletailors.com/commit/07219d5a7f5b06b051722154e8ab960f52d2a35e))


### Refactoring

* harden auth/media error handling and csrf-origin checks ([#456](https://github.com/dallay/profiletailors.com/issues/456)) ([108ca27](https://github.com/dallay/profiletailors.com/commit/108ca27cca6f0c76b021b7d46cf909abd4a24b34))
* **smp:** extract shared SpringJwtClaimsMapper, remove identity duplication ([#462](https://github.com/dallay/profiletailors.com/issues/462)) ([af7c08a](https://github.com/dallay/profiletailors.com/commit/af7c08a55cda50e483aa17ad84a214b4bc3d784e))

## [0.3.4](https://github.com/dallay/profiletailors.com/compare/smp@v0.3.3...smp@v0.3.4) (2026-07-30)


### Features

* **app:** add password recovery frontend flow ([#506](https://github.com/dallay/profiletailors.com/issues/506)) ([15d26f7](https://github.com/dallay/profiletailors.com/commit/15d26f77ee1b2a0b3ec749c93bcce5dc4faf94da))
* **app:** redesign login/register with responsive UI, capability gates, and accessibility ([#524](https://github.com/dallay/profiletailors.com/issues/524)) ([dfb500f](https://github.com/dallay/profiletailors.com/commit/dfb500f25cbe660578198f00cf0453b9bd11990e))
* dallay 433 media asset deduplication content addressed storage ([#463](https://github.com/dallay/profiletailors.com/issues/463)) ([a99cc59](https://github.com/dallay/profiletailors.com/commit/a99cc590e694b97b891d8d5e2f8ec0941b2f0f4c))
* **identity:** harden password recovery with retry, telemetry, cleanup, and audit ([#509](https://github.com/dallay/profiletailors.com/issues/509)) ([8ff6f71](https://github.com/dallay/profiletailors.com/commit/8ff6f71f2a226d0949b06ca46d669b3793a3aa7c))
* **identity:** implement secure password recovery backend ([#499](https://github.com/dallay/profiletailors.com/issues/499)) ([4b4b6a6](https://github.com/dallay/profiletailors.com/commit/4b4b6a65020800815f83e6bd91f51ec62eac5cc0))
* **lead-capture:** complete welcome email notifier wiring ([#487](https://github.com/dallay/profiletailors.com/issues/487)) ([97da228](https://github.com/dallay/profiletailors.com/commit/97da228b72f0cf7717a11c5c60d5d23a3c7a20d5))
* **platform:** add health check endpoint ([#528](https://github.com/dallay/profiletailors.com/issues/528)) ([cf3a1f1](https://github.com/dallay/profiletailors.com/commit/cf3a1f1f93ad428add97bf2752e316f08c2e9337))
* **publishing:** add resolved provider catalog ([#464](https://github.com/dallay/profiletailors.com/issues/464)) ([e5e7fc1](https://github.com/dallay/profiletailors.com/commit/e5e7fc18a06666e68848fd1aeb0919a8978dd2a6))
* **publishing:** enhance provider catalog response with lowercase provider names ([07219d5](https://github.com/dallay/profiletailors.com/commit/07219d5a7f5b06b051722154e8ab960f52d2a35e))


### Bug Fixes

* **smp:** align infra/scripts with PUBLISHING_CREDENTIALS_ENCRYPTION_KEY rename ([3fce115](https://github.com/dallay/profiletailors.com/commit/3fce115f5f18803d4c40b3346240a5d98b2ad550))


### Refactoring

* harden auth/media error handling and csrf-origin checks ([#456](https://github.com/dallay/profiletailors.com/issues/456)) ([108ca27](https://github.com/dallay/profiletailors.com/commit/108ca27cca6f0c76b021b7d46cf909abd4a24b34))
* **smp:** extract shared SpringJwtClaimsMapper, remove identity duplication ([#462](https://github.com/dallay/profiletailors.com/issues/462)) ([af7c08a](https://github.com/dallay/profiletailors.com/commit/af7c08a55cda50e483aa17ad84a214b4bc3d784e))

## [0.3.3](https://github.com/dallay/profiletailors.com/compare/smp@v0.3.2...smp@v0.3.3) (2026-07-29)


### Features

* **app:** add password recovery frontend flow ([#506](https://github.com/dallay/profiletailors.com/issues/506)) ([15d26f7](https://github.com/dallay/profiletailors.com/commit/15d26f77ee1b2a0b3ec749c93bcce5dc4faf94da))
* dallay 433 media asset deduplication content addressed storage ([#463](https://github.com/dallay/profiletailors.com/issues/463)) ([a99cc59](https://github.com/dallay/profiletailors.com/commit/a99cc590e694b97b891d8d5e2f8ec0941b2f0f4c))
* **identity:** harden password recovery with retry, telemetry, cleanup, and audit ([#509](https://github.com/dallay/profiletailors.com/issues/509)) ([8ff6f71](https://github.com/dallay/profiletailors.com/commit/8ff6f71f2a226d0949b06ca46d669b3793a3aa7c))
* **identity:** implement secure password recovery backend ([#499](https://github.com/dallay/profiletailors.com/issues/499)) ([4b4b6a6](https://github.com/dallay/profiletailors.com/commit/4b4b6a65020800815f83e6bd91f51ec62eac5cc0))
* **lead-capture:** complete welcome email notifier wiring ([#487](https://github.com/dallay/profiletailors.com/issues/487)) ([97da228](https://github.com/dallay/profiletailors.com/commit/97da228b72f0cf7717a11c5c60d5d23a3c7a20d5))
* **publishing:** add resolved provider catalog ([#464](https://github.com/dallay/profiletailors.com/issues/464)) ([e5e7fc1](https://github.com/dallay/profiletailors.com/commit/e5e7fc18a06666e68848fd1aeb0919a8978dd2a6))
* **publishing:** enhance provider catalog response with lowercase provider names ([07219d5](https://github.com/dallay/profiletailors.com/commit/07219d5a7f5b06b051722154e8ab960f52d2a35e))


### Bug Fixes

* **smp:** align infra/scripts with PUBLISHING_CREDENTIALS_ENCRYPTION_KEY rename ([3fce115](https://github.com/dallay/profiletailors.com/commit/3fce115f5f18803d4c40b3346240a5d98b2ad550))
* **smp:** align publishing credentials env var name across all layers ([e54456b](https://github.com/dallay/profiletailors.com/commit/e54456b499ccf74bd0642729697010adde83af94))


### Refactoring

* harden auth/media error handling and csrf-origin checks ([#456](https://github.com/dallay/profiletailors.com/issues/456)) ([108ca27](https://github.com/dallay/profiletailors.com/commit/108ca27cca6f0c76b021b7d46cf909abd4a24b34))
* **smp:** extract shared SpringJwtClaimsMapper, remove identity duplication ([#462](https://github.com/dallay/profiletailors.com/issues/462)) ([af7c08a](https://github.com/dallay/profiletailors.com/commit/af7c08a55cda50e483aa17ad84a214b4bc3d784e))

## [0.3.2](https://github.com/dallay/profiletailors.com/compare/smp@v0.3.1...smp@v0.3.2) (2026-07-23)


### Refactoring

* **smp:** move backend.Dockerfile to server/smp for Release Please detection ([e0839fb](https://github.com/dallay/profiletailors.com/commit/e0839fb4d16a01cdee05c8341964e907c8443d76))

## [0.3.1](https://github.com/dallay/profiletailors.com/compare/smp@v0.3.0...smp@v0.3.1) (2026-07-22)


### Features

* **compliance:** add release gate evaluation and evidence link management ([#438](https://github.com/dallay/profiletailors.com/issues/438)) ([04a8cfd](https://github.com/dallay/profiletailors.com/commit/04a8cfdbe51800ce917bd8cc6d99b1a3368851d1))
* **identity:** implement account closure feature (DALLAY-497) ([#430](https://github.com/dallay/profiletailors.com/issues/430)) ([f5e98be](https://github.com/dallay/profiletailors.com/commit/f5e98beda90a524e200e1a31cf19a510d66998fd))
* **media-copyright-takedown:** complete SDD cycle — implement, verify, and archive ([4a53332](https://github.com/dallay/profiletailors.com/commit/4a5333212ba8f309f55aabdda1e57dbabea117f2))


### Bug Fixes

* **config:** update log file path in development configuration ([081f341](https://github.com/dallay/profiletailors.com/commit/081f341d0bd63d79f2f596ebc2d63a28919ee611))
* **identity:** add permissive email verification policy for dev profile ([7daa41f](https://github.com/dallay/profiletailors.com/commit/7daa41f7cfd3522b292e89cf0cc251d9da589c11))
* **quality:** resolve 14 SonarCloud issues blocking quality gate ([#436](https://github.com/dallay/profiletailors.com/issues/436)) ([1593ce7](https://github.com/dallay/profiletailors.com/commit/1593ce795490429a4703991422a559debb50923b))
* **quality:** resolve 3 SonarCloud issues blocking quality gate ([#437](https://github.com/dallay/profiletailors.com/issues/437)) ([f3de1a8](https://github.com/dallay/profiletailors.com/commit/f3de1a8f5721ea6447826ea0709b30649011c818))


### Refactoring

* **publishing:** rename wiremock check-status mappings to get + update asset uploader ([87186c5](https://github.com/dallay/profiletailors.com/commit/87186c5cdc70978ec83cec31b80e2816f9d126b8))

## [0.3.0](https://github.com/dallay/profiletailors.com/compare/smp@v0.2.0...smp@v0.3.0) (2026-07-21)


### ⚠ BREAKING CHANGES

* **tests:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.
* **publishing:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.

### Features

* accessibility audit fixes, focus trap composable, and publishing backend improvements ([#139](https://github.com/dallay/profiletailors.com/issues/139)) ([67c9444](https://github.com/dallay/profiletailors.com/commit/67c94447cdc224652788cdc355268fb4ab63f4c0))
* Add email verification status to user profile and infrastructure ([d6d6e7b](https://github.com/dallay/profiletailors.com/commit/d6d6e7b43e9663eb76ee418ce030a889c3295c85))
* add LinkedIn channel avatar support with backend persistence and frontend fallback ([743ae47](https://github.com/dallay/profiletailors.com/commit/743ae47dbf8ff621d4a4cef222dae44155a3e1bb))
* Add workspace icon support (Lucide icons, phase 1) ([#81](https://github.com/dallay/profiletailors.com/issues/81)) ([09ed42f](https://github.com/dallay/profiletailors.com/commit/09ed42fb77d4abe522a800645bd94b204a08f93c))
* **auth:** harden local auth, stabilize register-flow E2E, add coverage ([#111](https://github.com/dallay/profiletailors.com/issues/111)) ([7098431](https://github.com/dallay/profiletailors.com/commit/709843133719a84407ab93355a600d86ad4a9f23))
* **auth:** implement session refresh with HttpOnly cookie and in-memory access token ([#27](https://github.com/dallay/profiletailors.com/issues/27)) ([6ae3db0](https://github.com/dallay/profiletailors.com/commit/6ae3db00d1b8565e610ee4daf5005ab5543ab7fc))
* **auth:** migrate email/password hashing from BCrypt to Argon2id ([#250](https://github.com/dallay/profiletailors.com/issues/250)) ([07bf036](https://github.com/dallay/profiletailors.com/commit/07bf036e8f2481ca0d950c1bcb01fc1e9b150b49))
* **authorization:** add workspace target scopes and resource preview ([#5](https://github.com/dallay/profiletailors.com/issues/5)) ([69b7086](https://github.com/dallay/profiletailors.com/commit/69b708613525d4a186e564424b672fe6adc3c51c))
* backend env loading, tenancy workspace, frontend dashboard, security fixes ([#78](https://github.com/dallay/profiletailors.com/issues/78)) ([7be0b4b](https://github.com/dallay/profiletailors.com/commit/7be0b4b48d97db515486574b150608446bed7b2e))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([8f94cd5](https://github.com/dallay/profiletailors.com/commit/8f94cd5022d2130ec1e8a18bea03d0be4d5858a3))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([76d3ad3](https://github.com/dallay/profiletailors.com/commit/76d3ad3ded0fa2b1c8cbbc6ebb2468c5e57ca428))
* **bazel:** add native Bazel compilation targets for backend ([#3](https://github.com/dallay/profiletailors.com/issues/3)) ([040dfa8](https://github.com/dallay/profiletailors.com/commit/040dfa8847c2f934bdaeaf46177166f6f89f0a7b))
* **calendar:** add publication click event and improve accessibility in month view ([#145](https://github.com/dallay/profiletailors.com/issues/145)) ([b6f1d93](https://github.com/dallay/profiletailors.com/commit/b6f1d93ccbbcadcb03ade6a06f5e1aad8ee0b966))
* **compliance:** Legal & Compliance Foundation — docs, ADR-0012, and validation tooling ([#368](https://github.com/dallay/profiletailors.com/issues/368)) ([f0b5ea3](https://github.com/dallay/profiletailors.com/commit/f0b5ea3c5d8d40dfc655e4ee76b0e74865b6bd70))
* connect Vue SPA channels to Spring Boot LinkedIn backend ([#75](https://github.com/dallay/profiletailors.com/issues/75)) ([64e6ccc](https://github.com/dallay/profiletailors.com/commit/64e6ccc65c987147c170cd335f974406953dd123))
* **coverage:** update Codecov configuration and align with SonarQube standards ([1d10e88](https://github.com/dallay/profiletailors.com/commit/1d10e8862c03d93eab25021deca74a1df723482e))
* **detekt:** add baseline configuration ([35f0c87](https://github.com/dallay/profiletailors.com/commit/35f0c87be4a4fac30f7fbdbd154cedd5009c08ea))
* **domain:** introduce core domain interfaces for command, query, and notification handling ([7e02325](https://github.com/dallay/profiletailors.com/commit/7e02325301206f72c64519ddac156a09ec20b1e3))
* **email:** add Resend adapter for transactional email delivery ([9589cb6](https://github.com/dallay/profiletailors.com/commit/9589cb60386fac956348ac838d751868692736c4))
* **email:** add Resend adapter for transactional email delivery ([866cb2b](https://github.com/dallay/profiletailors.com/commit/866cb2b77b56fae1509c2c65cb155e625c782a9c)), closes [#104](https://github.com/dallay/profiletailors.com/issues/104)
* **email:** add styled HTML verification email with plain-text fallback and env-aware URLs ([#220](https://github.com/dallay/profiletailors.com/issues/220)) ([1dda267](https://github.com/dallay/profiletailors.com/commit/1dda2672bf5757e2be01332490612f2ec018b844))
* **email:** configure Mailpit SMTP for dev and document production setup ([41d63b6](https://github.com/dallay/profiletailors.com/commit/41d63b680a223db28a4660384faa9c6d3aed3ee9)), closes [#103](https://github.com/dallay/profiletailors.com/issues/103)
* **email:** configure Mailpit SMTP for dev and document production setup ([#105](https://github.com/dallay/profiletailors.com/issues/105)) ([5422ffa](https://github.com/dallay/profiletailors.com/commit/5422ffa22c6e1fad853e4408208319872f58f74f))
* enable Docker Compose in application configuration ([3b57ee0](https://github.com/dallay/profiletailors.com/commit/3b57ee0fd2a6337bd07cf9d3813ccdb296bc74e4))
* expand app shell, API versioning docs, and backend test coverage ([#29](https://github.com/dallay/profiletailors.com/issues/29)) ([2318f50](https://github.com/dallay/profiletailors.com/commit/2318f50fee6404116bc195da6552d47ac43b559b))
* **governance:** add audit events API with cursor pagination ([ded1f4d](https://github.com/dallay/profiletailors.com/commit/ded1f4dc769c469b900490076d8b65f7bf433d41))
* **governance:** add DMCA takedown report UI and review dashboard (DALLAY-499 Phase 2) ([#417](https://github.com/dallay/profiletailors.com/issues/417)) ([0c3bd68](https://github.com/dallay/profiletailors.com/commit/0c3bd68afa86bd29d6b3150e195f8fa09abb7a5f))
* **governance:** add versioned consent records with CQRS handlers and waitlist integration ([#383](https://github.com/dallay/profiletailors.com/issues/383)) ([24ed347](https://github.com/dallay/profiletailors.com/commit/24ed3470e4bd49911fc9b64cea022c73d596a235))
* **identity:** add email verification flow with token-based verify and resend ([#85](https://github.com/dallay/profiletailors.com/issues/85)) ([b5a9644](https://github.com/dallay/profiletailors.com/commit/b5a9644bc7ecaee2f3d523019074891fb5385e1a))
* **identity:** add registration control gate and public capabilities API ([#395](https://github.com/dallay/profiletailors.com/issues/395)) ([e2dc7d9](https://github.com/dallay/profiletailors.com/commit/e2dc7d91aca3b8a1cb26dcfe38d6530d2a0d4fe2))
* **identity:** enforce age eligibility and terms acceptance during registration ([#387](https://github.com/dallay/profiletailors.com/issues/387)) ([2da26fb](https://github.com/dallay/profiletailors.com/commit/2da26fb9ee67a86e7542b2bf08e7c46072d358b3))
* **infra:** add production container deployments ([#388](https://github.com/dallay/profiletailors.com/issues/388)) ([cac929a](https://github.com/dallay/profiletailors.com/commit/cac929a98140ecd434d6fdb04758e8164f616afc))
* initialize project structure with core modules and configuration files ([30234c4](https://github.com/dallay/profiletailors.com/commit/30234c415d50aa43981017e62dc708a93a60b0de))
* integrate Detekt static analysis ([9c871be](https://github.com/dallay/profiletailors.com/commit/9c871bec2e4b8d39c373ec6ba626b3575eba7648))
* **lead-capture:** add waitlist persistence adapters ([#344](https://github.com/dallay/profiletailors.com/issues/344)) ([03a49b5](https://github.com/dallay/profiletailors.com/commit/03a49b50ec4b9797f739b1056d4a5bb80e82a3cd))
* **lead-capture:** expose POST waitlist join endpoint (DALLAY-439) ([#367](https://github.com/dallay/profiletailors.com/issues/367)) ([6c99039](https://github.com/dallay/profiletailors.com/commit/6c99039b48b1d4d1caaa2907cd3df79ee87befc6))
* **lead-capture:** rate limit waitlist joins ([#378](https://github.com/dallay/profiletailors.com/issues/378)) ([19793d2](https://github.com/dallay/profiletailors.com/commit/19793d2d10c52ccdcbfb11de3940094ed136fb14))
* **legal:** consolidate legal domain features — consent API, DSAR, compliance, identity, and policy ([#407](https://github.com/dallay/profiletailors.com/issues/407)) ([87ff2d9](https://github.com/dallay/profiletailors.com/commit/87ff2d9d07c75ab0edc7521fa131b7692813f0de))
* **media,ci:** workspace-level CAS media dedup + Postgres Testcontainers + detekt v2 + Biome root (size-exception) ([#174](https://github.com/dallay/profiletailors.com/issues/174)) ([baac461](https://github.com/dallay/profiletailors.com/commit/baac461c2e933991f9cbfa8c2493465cea512bbf))
* **media:** add centralized media library MVP ([#110](https://github.com/dallay/profiletailors.com/issues/110)) ([8f07e25](https://github.com/dallay/profiletailors.com/commit/8f07e25cf5ff00cb6959073e39b29dbd039b94b2))
* **media:** add licence schema and attribution display (DALLAY-499 Phase 1) ([#412](https://github.com/dallay/profiletailors.com/issues/412)) ([f53243b](https://github.com/dallay/profiletailors.com/commit/f53243be5e6ec30da5dccc901305cfb45a8465bc))
* **media:** add local auth and media library workflows ([#120](https://github.com/dallay/profiletailors.com/issues/120)) ([6e70486](https://github.com/dallay/profiletailors.com/commit/6e704868f3d1003d58973164f6fcbc0502207951))
* **media:** external asset metadata schema and H2 elimination ([#240](https://github.com/dallay/profiletailors.com/issues/240)) ([b432323](https://github.com/dallay/profiletailors.com/commit/b432323143548da8e1cb4bd70c6749622a1cf5bb))
* **media:** integrate Unsplash as first media provider ([#249](https://github.com/dallay/profiletailors.com/issues/249)) ([d06f833](https://github.com/dallay/profiletailors.com/commit/d06f83391eb2cee0f38263a1a1f99c31f8927a61))
* notifications module + publishing refactor + privacy DTO typing ([#410](https://github.com/dallay/profiletailors.com/issues/410)) ([0a1dbdc](https://github.com/dallay/profiletailors.com/commit/0a1dbdcc5c716d0c8d71a3718b66945018885360))
* **privacy:** implement DSAR workflows for GDPR/CCPA compliance ([#392](https://github.com/dallay/profiletailors.com/issues/392)) ([9c46ac1](https://github.com/dallay/profiletailors.com/commit/9c46ac1d458b2b699921e1249d1181b9aa1d6eb9))
* **publishing:** add failure visibility and retry recovery for MVP core publishing ([#303](https://github.com/dallay/profiletailors.com/issues/303)) ([96efe6a](https://github.com/dallay/profiletailors.com/commit/96efe6a3bab94fe0838e651a3bdedf9827eb1fdb))
* **publishing:** add LinkedIn media upload support ([#51](https://github.com/dallay/profiletailors.com/issues/51)) ([9ea9869](https://github.com/dallay/profiletailors.com/commit/9ea986960e5801edc35d89ccdd3ec5cbc1f7f262))
* **publishing:** add LinkedIn Publishing MVP with workspace-scoped social media management ([#39](https://github.com/dallay/profiletailors.com/issues/39)) ([3e17d7e](https://github.com/dallay/profiletailors.com/commit/3e17d7ea4e548471dfa0c911b88edf95d5c2cc06))
* **publishing:** complete backend-integrated edit/delete for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#143](https://github.com/dallay/profiletailors.com/issues/143)) ([60bc76e](https://github.com/dallay/profiletailors.com/commit/60bc76e5070220036a8bb0508a401a3bd0441371))
* **publishing:** improve user-facing error messages for failed post publishing ([#335](https://github.com/dallay/profiletailors.com/issues/335)) ([dbd289a](https://github.com/dallay/profiletailors.com/commit/dbd289acfe793b806a5611a5403a9b1a5cedc52d))
* **publishing:** LinkedIn integration publication ([#99](https://github.com/dallay/profiletailors.com/issues/99)) ([5f15d0a](https://github.com/dallay/profiletailors.com/commit/5f15d0a0c9b2e81b4cfc7ab9eddd5d632a756b0c))
* **publishing:** real delete endpoint + persisted edit for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#138](https://github.com/dallay/profiletailors.com/issues/138)) ([ed06c17](https://github.com/dallay/profiletailors.com/commit/ed06c17e013d5dee68d2c47188b01a8d496a4d56))
* **publishing:** structured worker lifecycle logs ([#338](https://github.com/dallay/profiletailors.com/issues/338)) ([e533a48](https://github.com/dallay/profiletailors.com/commit/e533a482b8a7195d46b95db6e6b376c5690d5e7e))
* refactor App shell into 10 focused components and add image proxy API ([#88](https://github.com/dallay/profiletailors.com/issues/88)) ([62d313e](https://github.com/dallay/profiletailors.com/commit/62d313ed6fede794e6b1f3e35675a0a69d8a8501))
* refactor post scheduling to single-account selection and fix credential resolution path ([#86](https://github.com/dallay/profiletailors.com/issues/86)) ([961998d](https://github.com/dallay/profiletailors.com/commit/961998df27eec2984c4a9924f266f5c164949915))
* remove username field from registration flow ([#71](https://github.com/dallay/profiletailors.com/issues/71)) ([1d6640c](https://github.com/dallay/profiletailors.com/commit/1d6640cbd0d436574d311469ffd2bdc89b549003))
* **scheduler:** E2E tests, CI workflow, and full-stack integration ([#101](https://github.com/dallay/profiletailors.com/issues/101)) ([12fd5a8](https://github.com/dallay/profiletailors.com/commit/12fd5a82fe07855758c8e549bd7c4f9a64c12977))
* **scheduler:** standardize URL state and deep-linkable post details ([#292](https://github.com/dallay/profiletailors.com/issues/292)) ([7c3d63a](https://github.com/dallay/profiletailors.com/commit/7c3d63ae988eff4debaf6a1f3bcc0436b05bd2d0))
* **security:** add production secrets docs and startup credentials validator ([#274](https://github.com/dallay/profiletailors.com/issues/274)) ([5825ea7](https://github.com/dallay/profiletailors.com/commit/5825ea7f98c087e73ebb88be4d2ea8a7d13ad07e))
* **smp:** add calendar repository queries, conflict detection policy, and activity thresholds ([#66](https://github.com/dallay/profiletailors.com/issues/66)) ([6203302](https://github.com/dallay/profiletailors.com/commit/6203302c476e77659bf8f22b048e6ee0753186b4))
* **smp:** add Detekt plugin and integrate with check ([476311a](https://github.com/dallay/profiletailors.com/commit/476311a0f90da985061e873b93ff9e5c8d0be724))
* **smp:** add direct grants persistence, service-account auth, and API key support ([edd5b34](https://github.com/dallay/profiletailors.com/commit/edd5b34c8d19de1ad65ac3edbcb359b44f06a464))
* **storage:** add R2 dedicated storage adapter with credentials wiring ([#65](https://github.com/dallay/profiletailors.com/issues/65)) ([a58e049](https://github.com/dallay/profiletailors.com/commit/a58e049fcc0acb56920c08632cc4ddb8bd06c8f9))
* **tenancy:** add multi-owner workspace ownership with audit ([99f6c80](https://github.com/dallay/profiletailors.com/commit/99f6c802198991d094427e4e4de47cc723285d9e))
* **tenancy:** implement concrete R2DBC repositories and missing owner removal handler ([#271](https://github.com/dallay/profiletailors.com/issues/271)) ([5100bdd](https://github.com/dallay/profiletailors.com/commit/5100bdda8bba28cac67b266fca4962956bb5d552))
* **tests:** bootstrap Vitest for Vue app + backend publishing test coverage ([#64](https://github.com/dallay/profiletailors.com/issues/64)) ([5c716e7](https://github.com/dallay/profiletailors.com/commit/5c716e750722e50b9d7b679b675adfd537f64b5b))
* **transactions:** standardize reactive transaction strategy (closes [#195](https://github.com/dallay/profiletailors.com/issues/195)) ([#230](https://github.com/dallay/profiletailors.com/issues/230)) ([3e99e11](https://github.com/dallay/profiletailors.com/commit/3e99e117288130cc12e36596902fde5290e0cf2b))
* **verification:** add BDD scenarios and E2E tests for email verification media gate ([#216](https://github.com/dallay/profiletailors.com/issues/216)) ([fda809a](https://github.com/dallay/profiletailors.com/commit/fda809aec4d483ebb3cde0c5e9b6031318d71255))
* wrap multi-write operations in transactional boundaries for 3 handlers ([#227](https://github.com/dallay/profiletailors.com/issues/227)) ([af2c8dd](https://github.com/dallay/profiletailors.com/commit/af2c8dd0f4930c850fc2755f02afa66a0920b9fd))


### Bug Fixes

* 13 code-review findings across apps/web/app and openspec/specs ([#156](https://github.com/dallay/profiletailors.com/issues/156)) ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* address CodeRabbit review findings for App shell + image proxy ([#90](https://github.com/dallay/profiletailors.com/issues/90)) ([d418d3d](https://github.com/dallay/profiletailors.com/commit/d418d3dc06b88420e0c78d09949245bce7a97c19))
* **architecture:** enforce hexagonal boundaries ([#115](https://github.com/dallay/profiletailors.com/issues/115)) ([94636b0](https://github.com/dallay/profiletailors.com/commit/94636b0a97f58a377d79803db814b31ce4fc3584))
* **auth:** assign WORKSPACE_OWNER role on provisioning, fix settings UX audit, and fix dialog transparency ([#91](https://github.com/dallay/profiletailors.com/issues/91)) ([5b337a0](https://github.com/dallay/profiletailors.com/commit/5b337a084934f382e0170bf4a3a9db06414a7a4c))
* **bdd:** enable email verification in seed and fix publishing BDD assertions ([#416](https://github.com/dallay/profiletailors.com/issues/416)) ([12bd603](https://github.com/dallay/profiletailors.com/commit/12bd603ca5c6f8f004ffedaedee49260c3771918))
* **ci:** resolve semgrep exit code, pnpm lockfile, gitleaks org license, and Java toolchain ([4ec374d](https://github.com/dallay/profiletailors.com/commit/4ec374db241f3c9d84dd1bde04bbd2c1fe1aa120))
* clear delivery attempts when replacing publication jobs ([#326](https://github.com/dallay/profiletailors.com/issues/326)) ([ffad235](https://github.com/dallay/profiletailors.com/commit/ffad235498b1a7aea3712c322cc52935153a8592))
* **common:** remove @Component from custom @Service to keep shared/common Spring-free ([9e48911](https://github.com/dallay/profiletailors.com/commit/9e489112daf71ae00561df7ec4aa1397a50f5834))
* **deps:** address ~74 Dependabot alerts - Spring Boot, Jackson, Netty, Astro, vite, undici, hono ([#162](https://github.com/dallay/profiletailors.com/issues/162)) ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* **devops:** move backend HTTP port to 7638 (SMP_BACKEND_PORT) ([3abccd7](https://github.com/dallay/profiletailors.com/commit/3abccd78fdcb6b7a89278ab336d6d4a8fc1823a7))
* **dev:** set email_status to VERIFIED for dev seed user ([c699723](https://github.com/dallay/profiletailors.com/commit/c699723337077cc9a00630aedb87b439067ecf61))
* **email:** guard Resend adapter against empty api-key ([a83a613](https://github.com/dallay/profiletailors.com/commit/a83a613c7611579f0dd9fa1f7737a551d48eb945))
* **identity:** disable auth rate limiter in tests and fix BDD registration assertions ([#409](https://github.com/dallay/profiletailors.com/issues/409)) ([6591385](https://github.com/dallay/profiletailors.com/commit/659138505445529b5d9e8271b367feba065165ba))
* **identity:** rename UNVERIFIED→PENDING, add BOUNCED to EmailStatus enum ([fcff606](https://github.com/dallay/profiletailors.com/commit/fcff6068d89fb621b96a007cf4ef9cc0567564ee))
* **identity:** wrap user registration in reactive transaction to prevent partial writes ([#205](https://github.com/dallay/profiletailors.com/issues/205)) ([bfe026e](https://github.com/dallay/profiletailors.com/commit/bfe026e092fac14366971376735079bce7e8ff76))
* **lead-capture:** wire, secure, and default-off shared waitlist limiter ([#379](https://github.com/dallay/profiletailors.com/issues/379)) ([4fe5868](https://github.com/dallay/profiletailors.com/commit/4fe58681f650c94315b439d13e9d49a793a743dd))
* **media:** partial UNIQUE on workspace_id + file_hash for active assets to prevent duplicate images ([#198](https://github.com/dallay/profiletailors.com/issues/198)) ([53f42d7](https://github.com/dallay/profiletailors.com/commit/53f42d75183043b355b33d33cc80e27833a928c0))
* **media:** reject unknown signatures once header is complete ([1a1cbd3](https://github.com/dallay/profiletailors.com/commit/1a1cbd3cc4b53157161a6f4e3553a849c6030d6a))
* **media:** soft delete violates storage invariant constraint; fix filter re-subscription context ([#418](https://github.com/dallay/profiletailors.com/issues/418)) ([80f8bbd](https://github.com/dallay/profiletailors.com/commit/80f8bbde53c689c9433a1cc0960c60a6b077fc2c))
* **media:** transactional boundaries, compensation semantics, and CI alignment ([#229](https://github.com/dallay/profiletailors.com/issues/229)) ([405d8bc](https://github.com/dallay/profiletailors.com/commit/405d8bcd0bebe6d25d76aa4603166a9c326cd875))
* **modularity:** resolve authorization-to-audit boundary violation ([#291](https://github.com/dallay/profiletailors.com/issues/291)) ([4da19b6](https://github.com/dallay/profiletailors.com/commit/4da19b6f06e60c53f38ed176faa418ad8bd32062))
* **publishing:** address PR review — add notification rollback test + kill-servers ([27629ef](https://github.com/dallay/profiletailors.com/commit/27629eff8748c402b1c986d791f9f6f301ed215f))
* **publishing:** fail fast if PUBLISHING_CREDENTIALS_KEY is not set ([#188](https://github.com/dallay/profiletailors.com/issues/188)) ([7779fc0](https://github.com/dallay/profiletailors.com/commit/7779fc04c3e3e64bb080fe402ce83997c16125ed))
* **publishing:** make worker database writes atomic ([c9914b5](https://github.com/dallay/profiletailors.com/commit/c9914b588a23de97796cc0dbafc9a34810542be9))
* **publishing:** remove hardcoded encryption fallback key and fail fast when env is unset ([#245](https://github.com/dallay/profiletailors.com/issues/245)) ([0f1b142](https://github.com/dallay/profiletailors.com/commit/0f1b142cd5b246a225947a6317e676d892ed2acb))
* **publishing:** route attachments through a single shared binding (and unblock Postgres test suite) ([#277](https://github.com/dallay/profiletailors.com/issues/277)) ([a8382ad](https://github.com/dallay/profiletailors.com/commit/a8382adc1db7788e772ab827083ce9beb1ce65ef))
* **publishing:** tri-state assetIds PATCH with edit hydration ([#223](https://github.com/dallay/profiletailors.com/issues/223)) ([2961147](https://github.com/dallay/profiletailors.com/commit/2961147b150423a48e8735997f9a79164d392fda))
* **publishing:** workspace-scoped insertOrUpdate and 404 for update misses ([#224](https://github.com/dallay/profiletailors.com/issues/224) [#225](https://github.com/dallay/profiletailors.com/issues/225)) ([c1b67d9](https://github.com/dallay/profiletailors.com/commit/c1b67d9df05591cc6512ab5c1f953775220e9cad))
* **quality:** align coverage reporting ([#116](https://github.com/dallay/profiletailors.com/issues/116)) ([62fed0f](https://github.com/dallay/profiletailors.com/commit/62fed0f78229de456186d08632d3b68ccb8c6a48))
* **quality:** resolve all SonarQube violations to pass quality gate ([#339](https://github.com/dallay/profiletailors.com/issues/339)) ([50bbf80](https://github.com/dallay/profiletailors.com/commit/50bbf80711f28f3d2eb5f80dddb5e5355291c875))
* resolve 19 SonarQube code smells and align Codecov exclusions ([#159](https://github.com/dallay/profiletailors.com/issues/159)) ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* resolve all Detekt findings (15 issues across 8 files) ([e2e27e0](https://github.com/dallay/profiletailors.com/commit/e2e27e0d6840c866d6ff07a83156a0c9d0aa292f))
* resolve all SonarCloud quality gate issues ([#98](https://github.com/dallay/profiletailors.com/issues/98)) ([68aaf63](https://github.com/dallay/profiletailors.com/commit/68aaf63a71e0b57d115e1bf6d1386b5070b83dd8))
* resolve and retire brokenOnH2 backend tests ([#84](https://github.com/dallay/profiletailors.com/issues/84)) ([b62f176](https://github.com/dallay/profiletailors.com/commit/b62f1768d8860e19fe180acb5f68b562deb185aa))
* resolve SonarQube violations across backend and CI/CD pipelines ([#94](https://github.com/dallay/profiletailors.com/issues/94)) ([e6993f7](https://github.com/dallay/profiletailors.com/commit/e6993f7fc9f15da763be869d401a86f1e5321e5e))
* **scheduler:** prevent scheduling publications in the past with 5-minute grace period ([#93](https://github.com/dallay/profiletailors.com/issues/93)) ([d7d866f](https://github.com/dallay/profiletailors.com/commit/d7d866f1ffd8444b9d70dc7935ff86a67eb79741))
* **security:** harden auth and media signing controls ([#341](https://github.com/dallay/profiletailors.com/issues/341)) ([20adb23](https://github.com/dallay/profiletailors.com/commit/20adb239a6c8a9ebc21e04fb688970bcedcd4497))
* **security:** resolve 3 open code scanning alerts ([#187](https://github.com/dallay/profiletailors.com/issues/187)) ([1a9c580](https://github.com/dallay/profiletailors.com/commit/1a9c5809c616173a8afcde9a5256ac4b220eea0f))
* shell injection in setup-frontend GitHub Action — use env var ([c2b1758](https://github.com/dallay/profiletailors.com/commit/c2b17588b75c030bdcdf88e4e059368203deb2a5))
* shell injection in setup-frontend GitHub Action — use env var ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* shell injection in setup-frontend GitHub Action — use env var ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* shell injection in setup-frontend GitHub Action — use env var ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* shell injection in setup-frontend GitHub Action — use env var ([ae84056](https://github.com/dallay/profiletailors.com/commit/ae8405615b105b9a0443f7262b130205251f4feb))
* **smp:** add custom @Service annotation to component scan includeFilters ([73c6e1f](https://github.com/dallay/profiletailors.com/commit/73c6e1f7013308cbebbd1601dbc8563af764d9b4))
* **sonar:** resolve SonarQube Quality Gate issues ([#411](https://github.com/dallay/profiletailors.com/issues/411)) ([2ddc7df](https://github.com/dallay/profiletailors.com/commit/2ddc7df2fe7a7611a7bc92cc8969d05332c76223))
* **tenancy:** eliminate TOCTOU race in workspace ownership transfer ([#108](https://github.com/dallay/profiletailors.com/issues/108)) ([d6660c7](https://github.com/dallay/profiletailors.com/commit/d6660c718c728599b2abdc7ff2678e7135541b3e))
* **tenancy:** improve exception handling and remove code duplication ([e95499e](https://github.com/dallay/profiletailors.com/commit/e95499eadfec4074a6288b772e6746b1762b3a07))
* **tenancy:** wrap removeIfReplacementExists lock+delete in a reactive transaction ([#279](https://github.com/dallay/profiletailors.com/issues/279)) ([5f1c1ba](https://github.com/dallay/profiletailors.com/commit/5f1c1ba9021534941bcfb6497d891240d6836fbd))
* **test:** add local_password_credentials to cleanup and remove unused Tag imports ([#107](https://github.com/dallay/profiletailors.com/issues/107)) ([ac7a777](https://github.com/dallay/profiletailors.com/commit/ac7a77700a104ccfa0b20afcd40e3343f048a399)), closes [#83](https://github.com/dallay/profiletailors.com/issues/83)
* unsplash image flow ([#329](https://github.com/dallay/profiletailors.com/issues/329)) ([e46ef4f](https://github.com/dallay/profiletailors.com/commit/e46ef4f723f9a7ed428042ab6cb85e16ffc26180))
* **ux:** prevent week grid overflow and add toast feedback on post creation ([#280](https://github.com/dallay/profiletailors.com/issues/280)) ([6146bf4](https://github.com/dallay/profiletailors.com/commit/6146bf425e4cbfefd53c4e1468a7fb726498508c))


### Refactoring

* **infra:** unify db credentials under SMP_DB_* vars ([#390](https://github.com/dallay/profiletailors.com/issues/390)) ([d20d5de](https://github.com/dallay/profiletailors.com/commit/d20d5de77180ada59f1d6b4bc7d5e5df2d7068c8))
* move AuditHook interface to domain package and update imports ([5ffb673](https://github.com/dallay/profiletailors.com/commit/5ffb67342de65d9dbf1c2f4127fd682bc2c73819))
* move AuditHook interface to domain package and update imports ([69e4648](https://github.com/dallay/profiletailors.com/commit/69e46483591e6ad40a5b9429e11850f24aca1f00))
* Remove unsplashProviderEnabled feature flag — enable Unsplash permanently ([#294](https://github.com/dallay/profiletailors.com/issues/294)) ([16b2e9a](https://github.com/dallay/profiletailors.com/commit/16b2e9a04b1af42120d0a9508f6bf3fcf776c747))
* reorganize domain packages and introduce common context types ([#24](https://github.com/dallay/profiletailors.com/issues/24)) ([f96d26b](https://github.com/dallay/profiletailors.com/commit/f96d26b07586238ec2808bb52ad739dd9c90b191))
* replace package-info.java with Kotlin ModuleMetadata ([#25](https://github.com/dallay/profiletailors.com/issues/25)) ([20cca54](https://github.com/dallay/profiletailors.com/commit/20cca5419de7d5c44e90c20f73d9129c74b75cb1))
* separate authorization domain interfaces and clean up unused code ([#18](https://github.com/dallay/profiletailors.com/issues/18)) ([9171a17](https://github.com/dallay/profiletailors.com/commit/9171a177f59949fd86611cd3f39dd94ae1f933ba))
* **smp:** drop restrictive component scan filter and normalize bean annotations ([64074da](https://github.com/dallay/profiletailors.com/commit/64074da4c2d54ea30c37097227cbcd9ae7059b0a))
* **test:** extract shared test infrastructure to reduce duplication ([#17](https://github.com/dallay/profiletailors.com/issues/17)) ([503a0d7](https://github.com/dallay/profiletailors.com/commit/503a0d7f0233eadff38dcf898dd42f65d133785f))
* **web:** restructure sidebar into modular components ([#30](https://github.com/dallay/profiletailors.com/issues/30)) ([aa51b4e](https://github.com/dallay/profiletailors.com/commit/aa51b4ec39bdf2f3936038ac4b09e87185997673))


### Documentation

* reconcile documentation with current implementation ([#393](https://github.com/dallay/profiletailors.com/issues/393)) ([9946d90](https://github.com/dallay/profiletailors.com/commit/9946d90323785d392312be9447baab217bdf6edd))
* reconcile documentation with current implementation state ([#244](https://github.com/dallay/profiletailors.com/issues/244)) ([08c0804](https://github.com/dallay/profiletailors.com/commit/08c0804f18235a3b98d4616c7564a2fea7760243))

## [0.2.0](https://github.com/dallay/profiletailors.com/compare/smp@v0.1.0...smp@v0.2.0) (2026-07-21)


### ⚠ BREAKING CHANGES

* **tests:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.
* **publishing:** RealLinkedInAssetUploader.storage and RealLinkedInPublisher.storage are now Storage? (nullable). The !! call in buildAssetContentEntities is safe because that path is only reached in real mode where storage is always configured.

### Features

* accessibility audit fixes, focus trap composable, and publishing backend improvements ([#139](https://github.com/dallay/profiletailors.com/issues/139)) ([67c9444](https://github.com/dallay/profiletailors.com/commit/67c94447cdc224652788cdc355268fb4ab63f4c0))
* Add email verification status to user profile and infrastructure ([d6d6e7b](https://github.com/dallay/profiletailors.com/commit/d6d6e7b43e9663eb76ee418ce030a889c3295c85))
* add LinkedIn channel avatar support with backend persistence and frontend fallback ([743ae47](https://github.com/dallay/profiletailors.com/commit/743ae47dbf8ff621d4a4cef222dae44155a3e1bb))
* Add workspace icon support (Lucide icons, phase 1) ([#81](https://github.com/dallay/profiletailors.com/issues/81)) ([09ed42f](https://github.com/dallay/profiletailors.com/commit/09ed42fb77d4abe522a800645bd94b204a08f93c))
* **auth:** harden local auth, stabilize register-flow E2E, add coverage ([#111](https://github.com/dallay/profiletailors.com/issues/111)) ([7098431](https://github.com/dallay/profiletailors.com/commit/709843133719a84407ab93355a600d86ad4a9f23))
* **auth:** implement session refresh with HttpOnly cookie and in-memory access token ([#27](https://github.com/dallay/profiletailors.com/issues/27)) ([6ae3db0](https://github.com/dallay/profiletailors.com/commit/6ae3db00d1b8565e610ee4daf5005ab5543ab7fc))
* **auth:** migrate email/password hashing from BCrypt to Argon2id ([#250](https://github.com/dallay/profiletailors.com/issues/250)) ([07bf036](https://github.com/dallay/profiletailors.com/commit/07bf036e8f2481ca0d950c1bcb01fc1e9b150b49))
* **authorization:** add workspace target scopes and resource preview ([#5](https://github.com/dallay/profiletailors.com/issues/5)) ([69b7086](https://github.com/dallay/profiletailors.com/commit/69b708613525d4a186e564424b672fe6adc3c51c))
* backend env loading, tenancy workspace, frontend dashboard, security fixes ([#78](https://github.com/dallay/profiletailors.com/issues/78)) ([7be0b4b](https://github.com/dallay/profiletailors.com/commit/7be0b4b48d97db515486574b150608446bed7b2e))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([8f94cd5](https://github.com/dallay/profiletailors.com/commit/8f94cd5022d2130ec1e8a18bea03d0be4d5858a3))
* backend feature entitlements, credential lifecycle, and DevSecOps hardening ([76d3ad3](https://github.com/dallay/profiletailors.com/commit/76d3ad3ded0fa2b1c8cbbc6ebb2468c5e57ca428))
* **bazel:** add native Bazel compilation targets for backend ([#3](https://github.com/dallay/profiletailors.com/issues/3)) ([040dfa8](https://github.com/dallay/profiletailors.com/commit/040dfa8847c2f934bdaeaf46177166f6f89f0a7b))
* **calendar:** add publication click event and improve accessibility in month view ([#145](https://github.com/dallay/profiletailors.com/issues/145)) ([b6f1d93](https://github.com/dallay/profiletailors.com/commit/b6f1d93ccbbcadcb03ade6a06f5e1aad8ee0b966))
* **compliance:** Legal & Compliance Foundation — docs, ADR-0012, and validation tooling ([#368](https://github.com/dallay/profiletailors.com/issues/368)) ([f0b5ea3](https://github.com/dallay/profiletailors.com/commit/f0b5ea3c5d8d40dfc655e4ee76b0e74865b6bd70))
* connect Vue SPA channels to Spring Boot LinkedIn backend ([#75](https://github.com/dallay/profiletailors.com/issues/75)) ([64e6ccc](https://github.com/dallay/profiletailors.com/commit/64e6ccc65c987147c170cd335f974406953dd123))
* **coverage:** update Codecov configuration and align with SonarQube standards ([1d10e88](https://github.com/dallay/profiletailors.com/commit/1d10e8862c03d93eab25021deca74a1df723482e))
* **detekt:** add baseline configuration ([35f0c87](https://github.com/dallay/profiletailors.com/commit/35f0c87be4a4fac30f7fbdbd154cedd5009c08ea))
* **domain:** introduce core domain interfaces for command, query, and notification handling ([7e02325](https://github.com/dallay/profiletailors.com/commit/7e02325301206f72c64519ddac156a09ec20b1e3))
* **email:** add Resend adapter for transactional email delivery ([9589cb6](https://github.com/dallay/profiletailors.com/commit/9589cb60386fac956348ac838d751868692736c4))
* **email:** add Resend adapter for transactional email delivery ([866cb2b](https://github.com/dallay/profiletailors.com/commit/866cb2b77b56fae1509c2c65cb155e625c782a9c)), closes [#104](https://github.com/dallay/profiletailors.com/issues/104)
* **email:** add styled HTML verification email with plain-text fallback and env-aware URLs ([#220](https://github.com/dallay/profiletailors.com/issues/220)) ([1dda267](https://github.com/dallay/profiletailors.com/commit/1dda2672bf5757e2be01332490612f2ec018b844))
* **email:** configure Mailpit SMTP for dev and document production setup ([41d63b6](https://github.com/dallay/profiletailors.com/commit/41d63b680a223db28a4660384faa9c6d3aed3ee9)), closes [#103](https://github.com/dallay/profiletailors.com/issues/103)
* **email:** configure Mailpit SMTP for dev and document production setup ([#105](https://github.com/dallay/profiletailors.com/issues/105)) ([5422ffa](https://github.com/dallay/profiletailors.com/commit/5422ffa22c6e1fad853e4408208319872f58f74f))
* enable Docker Compose in application configuration ([3b57ee0](https://github.com/dallay/profiletailors.com/commit/3b57ee0fd2a6337bd07cf9d3813ccdb296bc74e4))
* expand app shell, API versioning docs, and backend test coverage ([#29](https://github.com/dallay/profiletailors.com/issues/29)) ([2318f50](https://github.com/dallay/profiletailors.com/commit/2318f50fee6404116bc195da6552d47ac43b559b))
* **governance:** add audit events API with cursor pagination ([ded1f4d](https://github.com/dallay/profiletailors.com/commit/ded1f4dc769c469b900490076d8b65f7bf433d41))
* **governance:** add DMCA takedown report UI and review dashboard (DALLAY-499 Phase 2) ([#417](https://github.com/dallay/profiletailors.com/issues/417)) ([0c3bd68](https://github.com/dallay/profiletailors.com/commit/0c3bd68afa86bd29d6b3150e195f8fa09abb7a5f))
* **governance:** add versioned consent records with CQRS handlers and waitlist integration ([#383](https://github.com/dallay/profiletailors.com/issues/383)) ([24ed347](https://github.com/dallay/profiletailors.com/commit/24ed3470e4bd49911fc9b64cea022c73d596a235))
* **identity:** add email verification flow with token-based verify and resend ([#85](https://github.com/dallay/profiletailors.com/issues/85)) ([b5a9644](https://github.com/dallay/profiletailors.com/commit/b5a9644bc7ecaee2f3d523019074891fb5385e1a))
* **identity:** add registration control gate and public capabilities API ([#395](https://github.com/dallay/profiletailors.com/issues/395)) ([e2dc7d9](https://github.com/dallay/profiletailors.com/commit/e2dc7d91aca3b8a1cb26dcfe38d6530d2a0d4fe2))
* **identity:** enforce age eligibility and terms acceptance during registration ([#387](https://github.com/dallay/profiletailors.com/issues/387)) ([2da26fb](https://github.com/dallay/profiletailors.com/commit/2da26fb9ee67a86e7542b2bf08e7c46072d358b3))
* **infra:** add production container deployments ([#388](https://github.com/dallay/profiletailors.com/issues/388)) ([cac929a](https://github.com/dallay/profiletailors.com/commit/cac929a98140ecd434d6fdb04758e8164f616afc))
* initialize project structure with core modules and configuration files ([30234c4](https://github.com/dallay/profiletailors.com/commit/30234c415d50aa43981017e62dc708a93a60b0de))
* integrate Detekt static analysis ([9c871be](https://github.com/dallay/profiletailors.com/commit/9c871bec2e4b8d39c373ec6ba626b3575eba7648))
* **lead-capture:** add waitlist persistence adapters ([#344](https://github.com/dallay/profiletailors.com/issues/344)) ([03a49b5](https://github.com/dallay/profiletailors.com/commit/03a49b50ec4b9797f739b1056d4a5bb80e82a3cd))
* **lead-capture:** expose POST waitlist join endpoint (DALLAY-439) ([#367](https://github.com/dallay/profiletailors.com/issues/367)) ([6c99039](https://github.com/dallay/profiletailors.com/commit/6c99039b48b1d4d1caaa2907cd3df79ee87befc6))
* **lead-capture:** rate limit waitlist joins ([#378](https://github.com/dallay/profiletailors.com/issues/378)) ([19793d2](https://github.com/dallay/profiletailors.com/commit/19793d2d10c52ccdcbfb11de3940094ed136fb14))
* **legal:** consolidate legal domain features — consent API, DSAR, compliance, identity, and policy ([#407](https://github.com/dallay/profiletailors.com/issues/407)) ([87ff2d9](https://github.com/dallay/profiletailors.com/commit/87ff2d9d07c75ab0edc7521fa131b7692813f0de))
* **media,ci:** workspace-level CAS media dedup + Postgres Testcontainers + detekt v2 + Biome root (size-exception) ([#174](https://github.com/dallay/profiletailors.com/issues/174)) ([baac461](https://github.com/dallay/profiletailors.com/commit/baac461c2e933991f9cbfa8c2493465cea512bbf))
* **media:** add centralized media library MVP ([#110](https://github.com/dallay/profiletailors.com/issues/110)) ([8f07e25](https://github.com/dallay/profiletailors.com/commit/8f07e25cf5ff00cb6959073e39b29dbd039b94b2))
* **media:** add licence schema and attribution display (DALLAY-499 Phase 1) ([#412](https://github.com/dallay/profiletailors.com/issues/412)) ([f53243b](https://github.com/dallay/profiletailors.com/commit/f53243be5e6ec30da5dccc901305cfb45a8465bc))
* **media:** add local auth and media library workflows ([#120](https://github.com/dallay/profiletailors.com/issues/120)) ([6e70486](https://github.com/dallay/profiletailors.com/commit/6e704868f3d1003d58973164f6fcbc0502207951))
* **media:** external asset metadata schema and H2 elimination ([#240](https://github.com/dallay/profiletailors.com/issues/240)) ([b432323](https://github.com/dallay/profiletailors.com/commit/b432323143548da8e1cb4bd70c6749622a1cf5bb))
* **media:** integrate Unsplash as first media provider ([#249](https://github.com/dallay/profiletailors.com/issues/249)) ([d06f833](https://github.com/dallay/profiletailors.com/commit/d06f83391eb2cee0f38263a1a1f99c31f8927a61))
* notifications module + publishing refactor + privacy DTO typing ([#410](https://github.com/dallay/profiletailors.com/issues/410)) ([0a1dbdc](https://github.com/dallay/profiletailors.com/commit/0a1dbdcc5c716d0c8d71a3718b66945018885360))
* **privacy:** implement DSAR workflows for GDPR/CCPA compliance ([#392](https://github.com/dallay/profiletailors.com/issues/392)) ([9c46ac1](https://github.com/dallay/profiletailors.com/commit/9c46ac1d458b2b699921e1249d1181b9aa1d6eb9))
* **publishing:** add failure visibility and retry recovery for MVP core publishing ([#303](https://github.com/dallay/profiletailors.com/issues/303)) ([96efe6a](https://github.com/dallay/profiletailors.com/commit/96efe6a3bab94fe0838e651a3bdedf9827eb1fdb))
* **publishing:** add LinkedIn media upload support ([#51](https://github.com/dallay/profiletailors.com/issues/51)) ([9ea9869](https://github.com/dallay/profiletailors.com/commit/9ea986960e5801edc35d89ccdd3ec5cbc1f7f262))
* **publishing:** add LinkedIn Publishing MVP with workspace-scoped social media management ([#39](https://github.com/dallay/profiletailors.com/issues/39)) ([3e17d7e](https://github.com/dallay/profiletailors.com/commit/3e17d7ea4e548471dfa0c911b88edf95d5c2cc06))
* **publishing:** complete backend-integrated edit/delete for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#143](https://github.com/dallay/profiletailors.com/issues/143)) ([60bc76e](https://github.com/dallay/profiletailors.com/commit/60bc76e5070220036a8bb0508a401a3bd0441371))
* **publishing:** improve user-facing error messages for failed post publishing ([#335](https://github.com/dallay/profiletailors.com/issues/335)) ([dbd289a](https://github.com/dallay/profiletailors.com/commit/dbd289acfe793b806a5611a5403a9b1a5cedc52d))
* **publishing:** LinkedIn integration publication ([#99](https://github.com/dallay/profiletailors.com/issues/99)) ([5f15d0a](https://github.com/dallay/profiletailors.com/commit/5f15d0a0c9b2e81b4cfc7ab9eddd5d632a756b0c))
* **publishing:** real delete endpoint + persisted edit for unpublished posts ([#131](https://github.com/dallay/profiletailors.com/issues/131)) ([#138](https://github.com/dallay/profiletailors.com/issues/138)) ([ed06c17](https://github.com/dallay/profiletailors.com/commit/ed06c17e013d5dee68d2c47188b01a8d496a4d56))
* **publishing:** structured worker lifecycle logs ([#338](https://github.com/dallay/profiletailors.com/issues/338)) ([e533a48](https://github.com/dallay/profiletailors.com/commit/e533a482b8a7195d46b95db6e6b376c5690d5e7e))
* refactor App shell into 10 focused components and add image proxy API ([#88](https://github.com/dallay/profiletailors.com/issues/88)) ([62d313e](https://github.com/dallay/profiletailors.com/commit/62d313ed6fede794e6b1f3e35675a0a69d8a8501))
* refactor post scheduling to single-account selection and fix credential resolution path ([#86](https://github.com/dallay/profiletailors.com/issues/86)) ([961998d](https://github.com/dallay/profiletailors.com/commit/961998df27eec2984c4a9924f266f5c164949915))
* remove username field from registration flow ([#71](https://github.com/dallay/profiletailors.com/issues/71)) ([1d6640c](https://github.com/dallay/profiletailors.com/commit/1d6640cbd0d436574d311469ffd2bdc89b549003))
* **scheduler:** E2E tests, CI workflow, and full-stack integration ([#101](https://github.com/dallay/profiletailors.com/issues/101)) ([12fd5a8](https://github.com/dallay/profiletailors.com/commit/12fd5a82fe07855758c8e549bd7c4f9a64c12977))
* **scheduler:** standardize URL state and deep-linkable post details ([#292](https://github.com/dallay/profiletailors.com/issues/292)) ([7c3d63a](https://github.com/dallay/profiletailors.com/commit/7c3d63ae988eff4debaf6a1f3bcc0436b05bd2d0))
* **security:** add production secrets docs and startup credentials validator ([#274](https://github.com/dallay/profiletailors.com/issues/274)) ([5825ea7](https://github.com/dallay/profiletailors.com/commit/5825ea7f98c087e73ebb88be4d2ea8a7d13ad07e))
* **smp:** add calendar repository queries, conflict detection policy, and activity thresholds ([#66](https://github.com/dallay/profiletailors.com/issues/66)) ([6203302](https://github.com/dallay/profiletailors.com/commit/6203302c476e77659bf8f22b048e6ee0753186b4))
* **smp:** add Detekt plugin and integrate with check ([476311a](https://github.com/dallay/profiletailors.com/commit/476311a0f90da985061e873b93ff9e5c8d0be724))
* **smp:** add direct grants persistence, service-account auth, and API key support ([edd5b34](https://github.com/dallay/profiletailors.com/commit/edd5b34c8d19de1ad65ac3edbcb359b44f06a464))
* **storage:** add R2 dedicated storage adapter with credentials wiring ([#65](https://github.com/dallay/profiletailors.com/issues/65)) ([a58e049](https://github.com/dallay/profiletailors.com/commit/a58e049fcc0acb56920c08632cc4ddb8bd06c8f9))
* **tenancy:** add multi-owner workspace ownership with audit ([99f6c80](https://github.com/dallay/profiletailors.com/commit/99f6c802198991d094427e4e4de47cc723285d9e))
* **tenancy:** implement concrete R2DBC repositories and missing owner removal handler ([#271](https://github.com/dallay/profiletailors.com/issues/271)) ([5100bdd](https://github.com/dallay/profiletailors.com/commit/5100bdda8bba28cac67b266fca4962956bb5d552))
* **tests:** bootstrap Vitest for Vue app + backend publishing test coverage ([#64](https://github.com/dallay/profiletailors.com/issues/64)) ([5c716e7](https://github.com/dallay/profiletailors.com/commit/5c716e750722e50b9d7b679b675adfd537f64b5b))
* **transactions:** standardize reactive transaction strategy (closes [#195](https://github.com/dallay/profiletailors.com/issues/195)) ([#230](https://github.com/dallay/profiletailors.com/issues/230)) ([3e99e11](https://github.com/dallay/profiletailors.com/commit/3e99e117288130cc12e36596902fde5290e0cf2b))
* **verification:** add BDD scenarios and E2E tests for email verification media gate ([#216](https://github.com/dallay/profiletailors.com/issues/216)) ([fda809a](https://github.com/dallay/profiletailors.com/commit/fda809aec4d483ebb3cde0c5e9b6031318d71255))
* wrap multi-write operations in transactional boundaries for 3 handlers ([#227](https://github.com/dallay/profiletailors.com/issues/227)) ([af2c8dd](https://github.com/dallay/profiletailors.com/commit/af2c8dd0f4930c850fc2755f02afa66a0920b9fd))


### Bug Fixes

* 13 code-review findings across apps/web/app and openspec/specs ([#156](https://github.com/dallay/profiletailors.com/issues/156)) ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* address CodeRabbit review findings for App shell + image proxy ([#90](https://github.com/dallay/profiletailors.com/issues/90)) ([d418d3d](https://github.com/dallay/profiletailors.com/commit/d418d3dc06b88420e0c78d09949245bce7a97c19))
* **architecture:** enforce hexagonal boundaries ([#115](https://github.com/dallay/profiletailors.com/issues/115)) ([94636b0](https://github.com/dallay/profiletailors.com/commit/94636b0a97f58a377d79803db814b31ce4fc3584))
* **auth:** assign WORKSPACE_OWNER role on provisioning, fix settings UX audit, and fix dialog transparency ([#91](https://github.com/dallay/profiletailors.com/issues/91)) ([5b337a0](https://github.com/dallay/profiletailors.com/commit/5b337a084934f382e0170bf4a3a9db06414a7a4c))
* **bdd:** enable email verification in seed and fix publishing BDD assertions ([#416](https://github.com/dallay/profiletailors.com/issues/416)) ([12bd603](https://github.com/dallay/profiletailors.com/commit/12bd603ca5c6f8f004ffedaedee49260c3771918))
* **ci:** resolve semgrep exit code, pnpm lockfile, gitleaks org license, and Java toolchain ([4ec374d](https://github.com/dallay/profiletailors.com/commit/4ec374db241f3c9d84dd1bde04bbd2c1fe1aa120))
* clear delivery attempts when replacing publication jobs ([#326](https://github.com/dallay/profiletailors.com/issues/326)) ([ffad235](https://github.com/dallay/profiletailors.com/commit/ffad235498b1a7aea3712c322cc52935153a8592))
* **common:** remove @Component from custom @Service to keep shared/common Spring-free ([9e48911](https://github.com/dallay/profiletailors.com/commit/9e489112daf71ae00561df7ec4aa1397a50f5834))
* **deps:** address ~74 Dependabot alerts - Spring Boot, Jackson, Netty, Astro, vite, undici, hono ([#162](https://github.com/dallay/profiletailors.com/issues/162)) ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* **devops:** move backend HTTP port to 7638 (SMP_BACKEND_PORT) ([3abccd7](https://github.com/dallay/profiletailors.com/commit/3abccd78fdcb6b7a89278ab336d6d4a8fc1823a7))
* **dev:** set email_status to VERIFIED for dev seed user ([c699723](https://github.com/dallay/profiletailors.com/commit/c699723337077cc9a00630aedb87b439067ecf61))
* **email:** guard Resend adapter against empty api-key ([a83a613](https://github.com/dallay/profiletailors.com/commit/a83a613c7611579f0dd9fa1f7737a551d48eb945))
* **identity:** disable auth rate limiter in tests and fix BDD registration assertions ([#409](https://github.com/dallay/profiletailors.com/issues/409)) ([6591385](https://github.com/dallay/profiletailors.com/commit/659138505445529b5d9e8271b367feba065165ba))
* **identity:** rename UNVERIFIED→PENDING, add BOUNCED to EmailStatus enum ([fcff606](https://github.com/dallay/profiletailors.com/commit/fcff6068d89fb621b96a007cf4ef9cc0567564ee))
* **identity:** wrap user registration in reactive transaction to prevent partial writes ([#205](https://github.com/dallay/profiletailors.com/issues/205)) ([bfe026e](https://github.com/dallay/profiletailors.com/commit/bfe026e092fac14366971376735079bce7e8ff76))
* **lead-capture:** wire, secure, and default-off shared waitlist limiter ([#379](https://github.com/dallay/profiletailors.com/issues/379)) ([4fe5868](https://github.com/dallay/profiletailors.com/commit/4fe58681f650c94315b439d13e9d49a793a743dd))
* **media:** partial UNIQUE on workspace_id + file_hash for active assets to prevent duplicate images ([#198](https://github.com/dallay/profiletailors.com/issues/198)) ([53f42d7](https://github.com/dallay/profiletailors.com/commit/53f42d75183043b355b33d33cc80e27833a928c0))
* **media:** reject unknown signatures once header is complete ([1a1cbd3](https://github.com/dallay/profiletailors.com/commit/1a1cbd3cc4b53157161a6f4e3553a849c6030d6a))
* **media:** soft delete violates storage invariant constraint; fix filter re-subscription context ([#418](https://github.com/dallay/profiletailors.com/issues/418)) ([80f8bbd](https://github.com/dallay/profiletailors.com/commit/80f8bbde53c689c9433a1cc0960c60a6b077fc2c))
* **media:** transactional boundaries, compensation semantics, and CI alignment ([#229](https://github.com/dallay/profiletailors.com/issues/229)) ([405d8bc](https://github.com/dallay/profiletailors.com/commit/405d8bcd0bebe6d25d76aa4603166a9c326cd875))
* **modularity:** resolve authorization-to-audit boundary violation ([#291](https://github.com/dallay/profiletailors.com/issues/291)) ([4da19b6](https://github.com/dallay/profiletailors.com/commit/4da19b6f06e60c53f38ed176faa418ad8bd32062))
* **publishing:** address PR review — add notification rollback test + kill-servers ([27629ef](https://github.com/dallay/profiletailors.com/commit/27629eff8748c402b1c986d791f9f6f301ed215f))
* **publishing:** fail fast if PUBLISHING_CREDENTIALS_KEY is not set ([#188](https://github.com/dallay/profiletailors.com/issues/188)) ([7779fc0](https://github.com/dallay/profiletailors.com/commit/7779fc04c3e3e64bb080fe402ce83997c16125ed))
* **publishing:** make worker database writes atomic ([c9914b5](https://github.com/dallay/profiletailors.com/commit/c9914b588a23de97796cc0dbafc9a34810542be9))
* **publishing:** remove hardcoded encryption fallback key and fail fast when env is unset ([#245](https://github.com/dallay/profiletailors.com/issues/245)) ([0f1b142](https://github.com/dallay/profiletailors.com/commit/0f1b142cd5b246a225947a6317e676d892ed2acb))
* **publishing:** route attachments through a single shared binding (and unblock Postgres test suite) ([#277](https://github.com/dallay/profiletailors.com/issues/277)) ([a8382ad](https://github.com/dallay/profiletailors.com/commit/a8382adc1db7788e772ab827083ce9beb1ce65ef))
* **publishing:** tri-state assetIds PATCH with edit hydration ([#223](https://github.com/dallay/profiletailors.com/issues/223)) ([2961147](https://github.com/dallay/profiletailors.com/commit/2961147b150423a48e8735997f9a79164d392fda))
* **publishing:** workspace-scoped insertOrUpdate and 404 for update misses ([#224](https://github.com/dallay/profiletailors.com/issues/224) [#225](https://github.com/dallay/profiletailors.com/issues/225)) ([c1b67d9](https://github.com/dallay/profiletailors.com/commit/c1b67d9df05591cc6512ab5c1f953775220e9cad))
* **quality:** align coverage reporting ([#116](https://github.com/dallay/profiletailors.com/issues/116)) ([62fed0f](https://github.com/dallay/profiletailors.com/commit/62fed0f78229de456186d08632d3b68ccb8c6a48))
* **quality:** resolve all SonarQube violations to pass quality gate ([#339](https://github.com/dallay/profiletailors.com/issues/339)) ([50bbf80](https://github.com/dallay/profiletailors.com/commit/50bbf80711f28f3d2eb5f80dddb5e5355291c875))
* resolve 19 SonarQube code smells and align Codecov exclusions ([#159](https://github.com/dallay/profiletailors.com/issues/159)) ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* resolve all Detekt findings (15 issues across 8 files) ([e2e27e0](https://github.com/dallay/profiletailors.com/commit/e2e27e0d6840c866d6ff07a83156a0c9d0aa292f))
* resolve all SonarCloud quality gate issues ([#98](https://github.com/dallay/profiletailors.com/issues/98)) ([68aaf63](https://github.com/dallay/profiletailors.com/commit/68aaf63a71e0b57d115e1bf6d1386b5070b83dd8))
* resolve and retire brokenOnH2 backend tests ([#84](https://github.com/dallay/profiletailors.com/issues/84)) ([b62f176](https://github.com/dallay/profiletailors.com/commit/b62f1768d8860e19fe180acb5f68b562deb185aa))
* resolve SonarQube violations across backend and CI/CD pipelines ([#94](https://github.com/dallay/profiletailors.com/issues/94)) ([e6993f7](https://github.com/dallay/profiletailors.com/commit/e6993f7fc9f15da763be869d401a86f1e5321e5e))
* **scheduler:** prevent scheduling publications in the past with 5-minute grace period ([#93](https://github.com/dallay/profiletailors.com/issues/93)) ([d7d866f](https://github.com/dallay/profiletailors.com/commit/d7d866f1ffd8444b9d70dc7935ff86a67eb79741))
* **security:** harden auth and media signing controls ([#341](https://github.com/dallay/profiletailors.com/issues/341)) ([20adb23](https://github.com/dallay/profiletailors.com/commit/20adb239a6c8a9ebc21e04fb688970bcedcd4497))
* **security:** resolve 3 open code scanning alerts ([#187](https://github.com/dallay/profiletailors.com/issues/187)) ([1a9c580](https://github.com/dallay/profiletailors.com/commit/1a9c5809c616173a8afcde9a5256ac4b220eea0f))
* shell injection in setup-frontend GitHub Action — use env var ([c2b1758](https://github.com/dallay/profiletailors.com/commit/c2b17588b75c030bdcdf88e4e059368203deb2a5))
* shell injection in setup-frontend GitHub Action — use env var ([2935ea6](https://github.com/dallay/profiletailors.com/commit/2935ea644863af36b16d3531c707f846f40e5630))
* shell injection in setup-frontend GitHub Action — use env var ([a8abfad](https://github.com/dallay/profiletailors.com/commit/a8abfad3e753c517956d875f00289198b8326779))
* shell injection in setup-frontend GitHub Action — use env var ([5a14905](https://github.com/dallay/profiletailors.com/commit/5a14905ecb8098798fd324f8d4d64548cf2611ef))
* shell injection in setup-frontend GitHub Action — use env var ([ae84056](https://github.com/dallay/profiletailors.com/commit/ae8405615b105b9a0443f7262b130205251f4feb))
* **smp:** add custom @Service annotation to component scan includeFilters ([73c6e1f](https://github.com/dallay/profiletailors.com/commit/73c6e1f7013308cbebbd1601dbc8563af764d9b4))
* **sonar:** resolve SonarQube Quality Gate issues ([#411](https://github.com/dallay/profiletailors.com/issues/411)) ([2ddc7df](https://github.com/dallay/profiletailors.com/commit/2ddc7df2fe7a7611a7bc92cc8969d05332c76223))
* **tenancy:** eliminate TOCTOU race in workspace ownership transfer ([#108](https://github.com/dallay/profiletailors.com/issues/108)) ([d6660c7](https://github.com/dallay/profiletailors.com/commit/d6660c718c728599b2abdc7ff2678e7135541b3e))
* **tenancy:** improve exception handling and remove code duplication ([e95499e](https://github.com/dallay/profiletailors.com/commit/e95499eadfec4074a6288b772e6746b1762b3a07))
* **tenancy:** wrap removeIfReplacementExists lock+delete in a reactive transaction ([#279](https://github.com/dallay/profiletailors.com/issues/279)) ([5f1c1ba](https://github.com/dallay/profiletailors.com/commit/5f1c1ba9021534941bcfb6497d891240d6836fbd))
* **test:** add local_password_credentials to cleanup and remove unused Tag imports ([#107](https://github.com/dallay/profiletailors.com/issues/107)) ([ac7a777](https://github.com/dallay/profiletailors.com/commit/ac7a77700a104ccfa0b20afcd40e3343f048a399)), closes [#83](https://github.com/dallay/profiletailors.com/issues/83)
* unsplash image flow ([#329](https://github.com/dallay/profiletailors.com/issues/329)) ([e46ef4f](https://github.com/dallay/profiletailors.com/commit/e46ef4f723f9a7ed428042ab6cb85e16ffc26180))
* **ux:** prevent week grid overflow and add toast feedback on post creation ([#280](https://github.com/dallay/profiletailors.com/issues/280)) ([6146bf4](https://github.com/dallay/profiletailors.com/commit/6146bf425e4cbfefd53c4e1468a7fb726498508c))


### Refactoring

* **infra:** unify db credentials under SMP_DB_* vars ([#390](https://github.com/dallay/profiletailors.com/issues/390)) ([d20d5de](https://github.com/dallay/profiletailors.com/commit/d20d5de77180ada59f1d6b4bc7d5e5df2d7068c8))
* move AuditHook interface to domain package and update imports ([5ffb673](https://github.com/dallay/profiletailors.com/commit/5ffb67342de65d9dbf1c2f4127fd682bc2c73819))
* move AuditHook interface to domain package and update imports ([69e4648](https://github.com/dallay/profiletailors.com/commit/69e46483591e6ad40a5b9429e11850f24aca1f00))
* Remove unsplashProviderEnabled feature flag — enable Unsplash permanently ([#294](https://github.com/dallay/profiletailors.com/issues/294)) ([16b2e9a](https://github.com/dallay/profiletailors.com/commit/16b2e9a04b1af42120d0a9508f6bf3fcf776c747))
* reorganize domain packages and introduce common context types ([#24](https://github.com/dallay/profiletailors.com/issues/24)) ([f96d26b](https://github.com/dallay/profiletailors.com/commit/f96d26b07586238ec2808bb52ad739dd9c90b191))
* replace package-info.java with Kotlin ModuleMetadata ([#25](https://github.com/dallay/profiletailors.com/issues/25)) ([20cca54](https://github.com/dallay/profiletailors.com/commit/20cca5419de7d5c44e90c20f73d9129c74b75cb1))
* separate authorization domain interfaces and clean up unused code ([#18](https://github.com/dallay/profiletailors.com/issues/18)) ([9171a17](https://github.com/dallay/profiletailors.com/commit/9171a177f59949fd86611cd3f39dd94ae1f933ba))
* **smp:** drop restrictive component scan filter and normalize bean annotations ([64074da](https://github.com/dallay/profiletailors.com/commit/64074da4c2d54ea30c37097227cbcd9ae7059b0a))
* **test:** extract shared test infrastructure to reduce duplication ([#17](https://github.com/dallay/profiletailors.com/issues/17)) ([503a0d7](https://github.com/dallay/profiletailors.com/commit/503a0d7f0233eadff38dcf898dd42f65d133785f))
* **web:** restructure sidebar into modular components ([#30](https://github.com/dallay/profiletailors.com/issues/30)) ([aa51b4e](https://github.com/dallay/profiletailors.com/commit/aa51b4ec39bdf2f3936038ac4b09e87185997673))


### Documentation

* reconcile documentation with current implementation ([#393](https://github.com/dallay/profiletailors.com/issues/393)) ([9946d90](https://github.com/dallay/profiletailors.com/commit/9946d90323785d392312be9447baab217bdf6edd))
* reconcile documentation with current implementation state ([#244](https://github.com/dallay/profiletailors.com/issues/244)) ([08c0804](https://github.com/dallay/profiletailors.com/commit/08c0804f18235a3b98d4616c7564a2fea7760243))
