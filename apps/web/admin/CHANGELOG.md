# Changelog

## [0.0.24](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.23...admin@v0.0.24) (2026-12-12)


### Bug Fixes

* **auth:** proxy local OIDC routes to SMP ([#1540](https://github.com/dallay/profiletailors.com/issues/1540)) ([cca5d36](https://github.com/dallay/profiletailors.com/commit/cca5d36a6c9c8e7ec89d3d0a3e07f42b72f54146))
* **deps:** update tailwind css to ^4.3.5 ([#1497](https://github.com/dallay/profiletailors.com/issues/1497)) ([e1bf22a](https://github.com/dallay/profiletailors.com/commit/e1bf22abc371cff21051a7a7a9113476e867d69d))

## [0.0.23](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.22...admin@v0.0.23) (2026-12-06)


### Features

* **iam:** provision pt-admin operators JIT from Keycloak and retire CLI bootstrap ([#1506](https://github.com/dallay/profiletailors.com/issues/1506)) ([3c47239](https://github.com/dallay/profiletailors.com/commit/3c47239e154eff26ad998160ccec802f1622a7ca))

## [0.0.22](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.21...admin@v0.0.22) (2026-12-05)


### Bug Fixes

* **admin:** handle missing bootstrap invitation token ([#1504](https://github.com/dallay/profiletailors.com/issues/1504)) ([2bd86f2](https://github.com/dallay/profiletailors.com/commit/2bd86f215b4f03d13446441c0040761c10d2def9))
* **admin:** preserve bootstrap invitation tokens during claim ([#1505](https://github.com/dallay/profiletailors.com/issues/1505)) ([da940f1](https://github.com/dallay/profiletailors.com/commit/da940f121983490c8864a31941bc08f1ec2ff153))
* **deps:** update dependency vue-i18n to v11.4.22 [security] ([#1500](https://github.com/dallay/profiletailors.com/issues/1500)) ([3f186d6](https://github.com/dallay/profiletailors.com/commit/3f186d6070d42469039d7a93fafd9bcb5ec0f693))

## [0.0.21](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.20...admin@v0.0.21) (2026-11-30)


### Bug Fixes

* **identity:** close onboarding claim review gaps ([#1482](https://github.com/dallay/profiletailors.com/issues/1482)) ([a02de97](https://github.com/dallay/profiletailors.com/commit/a02de97ba38b189c53320aa3222bcd43dbef3696))

## [0.0.20](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.19...admin@v0.0.20) (2026-11-30)


### Features

* **identity:** implement Keycloak claim-by-token onboarding for bootstrap and invitations ([#1477](https://github.com/dallay/profiletailors.com/issues/1477)) ([7dc4083](https://github.com/dallay/profiletailors.com/commit/7dc408300c44acbdebd88b9881359dd371f68d08))

## [0.0.19](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.18...admin@v0.0.19) (2026-11-29)


### Bug Fixes

* **auth:** fail closed on unknown app routes and redirect BFF OIDC failures to app/admin login ([#1473](https://github.com/dallay/profiletailors.com/issues/1473)) ([064e5fb](https://github.com/dallay/profiletailors.com/commit/064e5fb22177c7552a452052476a545c6650a189))

## [0.0.18](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.17...admin@v0.0.18) (2026-11-27)


### Features

* **identity:** implement Keycloak BFF human authentication and restricted identity links ([#1462](https://github.com/dallay/profiletailors.com/issues/1462)) ([246f2ac](https://github.com/dallay/profiletailors.com/commit/246f2ac8294b8bc34293b244038bbd6a27b30d66))
* **identity:** migrate internal identifiers to native UUIDs ([#1421](https://github.com/dallay/profiletailors.com/issues/1421)) ([089f399](https://github.com/dallay/profiletailors.com/commit/089f399bd3c48e343bf3a398dc48529324b8f7db))
* **platform-admin:** bootstrap initial platform owner ([#1441](https://github.com/dallay/profiletailors.com/issues/1441)) ([fd97978](https://github.com/dallay/profiletailors.com/commit/fd97978833dcf82715805b89de890d750192e101))


### Bug Fixes

* **deps:** update vue core ([#1411](https://github.com/dallay/profiletailors.com/issues/1411)) ([04848f3](https://github.com/dallay/profiletailors.com/commit/04848f31e338269490fb300bb0ca60bf2485dc5d))
* **deps:** update vue ui ([#1412](https://github.com/dallay/profiletailors.com/issues/1412)) ([e840809](https://github.com/dallay/profiletailors.com/commit/e8408095b7f8213e594249c81a05bb45f6da2c91))
* **quality:** remediate open sonarcloud findings on main ([#1448](https://github.com/dallay/profiletailors.com/issues/1448)) ([40fcd49](https://github.com/dallay/profiletailors.com/commit/40fcd498c9abfff7dc0841f4e72a91457aa37cef))
* **sonar:** remediate 34 reliability bugs for quality gate ([#1465](https://github.com/dallay/profiletailors.com/issues/1465)) ([c625f09](https://github.com/dallay/profiletailors.com/commit/c625f09a47a16c76f2104629709f58a7c6e1c5e6))

## [0.0.17](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.16...admin@v0.0.17) (2026-10-23)


### Bug Fixes

* **deps:** update dependency zod to v4.6.7 ([#1380](https://github.com/dallay/profiletailors.com/issues/1380)) ([b46ecb0](https://github.com/dallay/profiletailors.com/commit/b46ecb0bee0164504fe23e445ee5467baf8e24e9))
* Update OAuth endpoints and Node.js version in configuration ([#1386](https://github.com/dallay/profiletailors.com/issues/1386)) ([e2628c9](https://github.com/dallay/profiletailors.com/commit/e2628c9ab32810906aabf79983a915378768914c))

## [0.0.16](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.15...admin@v0.0.16) (2026-10-21)


### Features

* **agpl:** document strategy and source offers ([#1260](https://github.com/dallay/profiletailors.com/issues/1260)) ([ae26f8f](https://github.com/dallay/profiletailors.com/commit/ae26f8f8ea772a273fa7c4b7321535154a74bead))
* **shared-web:** add privacy-safe Sentry sanitizer ([#1286](https://github.com/dallay/profiletailors.com/issues/1286)) ([5c7fef0](https://github.com/dallay/profiletailors.com/commit/5c7fef0b4de416312954de56e71a3be6176fbce2))
* Show backend build information in the admin console ([#1258](https://github.com/dallay/profiletailors.com/issues/1258)) ([b0ccdd5](https://github.com/dallay/profiletailors.com/commit/b0ccdd51a152331f669ebb0c2a5921c9ebe3d04b))


### Bug Fixes

* **deps:** update vue core ([#1337](https://github.com/dallay/profiletailors.com/issues/1337)) ([a37f58b](https://github.com/dallay/profiletailors.com/commit/a37f58bb6fa5477b89b042054cb80df77af60a6d))
* **deps:** update vue ui ([#1340](https://github.com/dallay/profiletailors.com/issues/1340)) ([825a54e](https://github.com/dallay/profiletailors.com/commit/825a54e4eec9f6dc8460ca7a0c76e6fb0c601818))
* **quality:** remediate SonarCloud findings ([#1267](https://github.com/dallay/profiletailors.com/issues/1267)) ([6669547](https://github.com/dallay/profiletailors.com/commit/66695476839383ff90193fc12def5f87553ae98a))


### Refactoring

* Improve the admin dashboard and navigation experience ([#1257](https://github.com/dallay/profiletailors.com/issues/1257)) ([d93c9a1](https://github.com/dallay/profiletailors.com/commit/d93c9a1d02035bef4711924f9dc79e80b8c716e0))


### Documentation

* **specs:** reconcile business contracts with implementation ([#1296](https://github.com/dallay/profiletailors.com/issues/1296)) ([70fc7ca](https://github.com/dallay/profiletailors.com/commit/70fc7ca9fca32d4cc1ca9aee699d7704adb3747d))

## [0.0.15](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.14...admin@v0.0.15) (2026-09-29)


### Bug Fixes

* **deps:** update vue core ([#1219](https://github.com/dallay/profiletailors.com/issues/1219)) ([9be2443](https://github.com/dallay/profiletailors.com/commit/9be24438f9c94dc1443ff8956a56e871d236474a))

## [0.0.14](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.13...admin@v0.0.14) (2026-09-28)


### Bug Fixes

* **docs:** correct README badges and deployed-version validation ([#1193](https://github.com/dallay/profiletailors.com/issues/1193)) ([df5de9d](https://github.com/dallay/profiletailors.com/commit/df5de9df4f74789e925ae6d599abec7905f3cb4e))
* **marketing:** bypass Cloudflare email obfuscation for Ahrefs Site Audit ([#1166](https://github.com/dallay/profiletailors.com/issues/1166)) ([e74270b](https://github.com/dallay/profiletailors.com/commit/e74270bfa893ef5cb95a5a64fc98db6e4577cab1))


### Documentation

* standardize technology, release, and deployed-version badges across READMEs ([#1188](https://github.com/dallay/profiletailors.com/issues/1188)) ([cf5120e](https://github.com/dallay/profiletailors.com/commit/cf5120e82c87bdb7f6af5c56e43ae0229a4169de))

## [0.0.13](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.12...admin@v0.0.13) (2026-09-24)


### Features

* **admin:** add bulk invite BDD coverage, admin UI selection, and specs ([#1063](https://github.com/dallay/profiletailors.com/issues/1063)) ([980ad04](https://github.com/dallay/profiletailors.com/commit/980ad04699b85dfc61abf2c35ba97efe35ae56dc))
* **admin:** notifications list and retry UI after [#670](https://github.com/dallay/profiletailors.com/issues/670) archive ([#1124](https://github.com/dallay/profiletailors.com/issues/1124)) ([7aa0d3f](https://github.com/dallay/profiletailors.com/commit/7aa0d3fd0e96a8b35f2a23bc139da4aacc71c8f4))
* Connect admin authentication to the backend and align product styling ([#899](https://github.com/dallay/profiletailors.com/issues/899)) ([46935f4](https://github.com/dallay/profiletailors.com/commit/46935f424cd60f274340353f78fefa294a16d7fa))
* **ddd:** annotate Kotlin domain across contexts and add architecture governance skills ([#680](https://github.com/dallay/profiletailors.com/issues/680)) ([2d279fa](https://github.com/dallay/profiletailors.com/commit/2d279fa2bda598f82e88a1402baa2934e0cc9a73))
* **frontend:** release-driven deployment to Cloudflare Pages ([#1103](https://github.com/dallay/profiletailors.com/issues/1103)) ([ddd70b5](https://github.com/dallay/profiletailors.com/commit/ddd70b5f672c741e979276df941dee2f894c6d97))
* **invitation:** add registration preflight contract ([#1114](https://github.com/dallay/profiletailors.com/issues/1114)) ([41b893d](https://github.com/dallay/profiletailors.com/commit/41b893dc4e1375e4fd53e0a577845413ec00583b))
* isolate worktree runtimes and development services ([ee0c376](https://github.com/dallay/profiletailors.com/commit/ee0c37649c5bc3af829563c389f79cadd75310de))
* **platform-admin:** add waitlist invitation management with transactional boundary fix ([#544](https://github.com/dallay/profiletailors.com/issues/544)) ([841c65c](https://github.com/dallay/profiletailors.com/commit/841c65c4b25de08d856efeb85248b2303e40014f))
* **platform-admin:** user administration — disable/enable accounts, revoke sessions ([#1077](https://github.com/dallay/profiletailors.com/issues/1077)) ([35afaf6](https://github.com/dallay/profiletailors.com/commit/35afaf62ffa37c4160a64c27833f242a50685d3c))
* **platformadmin:** Back Office takedown governance ([#671](https://github.com/dallay/profiletailors.com/issues/671)) ([#1130](https://github.com/dallay/profiletailors.com/issues/1130)) ([a3e2386](https://github.com/dallay/profiletailors.com/commit/a3e2386ec8f6f680bb0436d0d260d47fa398ac69))
* **platformadmin:** direct invitation admin commands (DALLAY-568) ([#988](https://github.com/dallay/profiletailors.com/issues/988)) ([68cc405](https://github.com/dallay/profiletailors.com/commit/68cc40598797a71054f19bcffd8ed3bfc0bad4c9))
* **platformadmin:** notification admin queries and safe retry operations ([#670](https://github.com/dallay/profiletailors.com/issues/670)) ([#1119](https://github.com/dallay/profiletailors.com/issues/1119)) ([0e9107f](https://github.com/dallay/profiletailors.com/commit/0e9107f53c835ab7ba350d6ad466176d89249d78))
* **platformadmin:** registration-mode configuration API, permissions, and audit ([#1105](https://github.com/dallay/profiletailors.com/issues/1105)) ([72d474e](https://github.com/dallay/profiletailors.com/commit/72d474e87f1c9ba6c28cda633ef3bc09651bcbc9))
* **platform:** integrate app capabilities and security hardening ([#577](https://github.com/dallay/profiletailors.com/issues/577)) ([c194f7d](https://github.com/dallay/profiletailors.com/commit/c194f7d7e0a2a60311e0ab3613b3f383ec14d365))
* **version-badge:** add version badge to app, admin, and marketing ([#1089](https://github.com/dallay/profiletailors.com/issues/1089)) ([94f4435](https://github.com/dallay/profiletailors.com/commit/94f443508f1f2ff469bd4ced602c476e2bbb3819))


### Bug Fixes

* **admin:** address Back Office QA review ([#1137](https://github.com/dallay/profiletailors.com/issues/1137)) ([96993b1](https://github.com/dallay/profiletailors.com/commit/96993b1acedd586b45f0ceb99be7918881398834))
* **admin:** resolve backoffice review findings for users, waitlist and invitations ([#1057](https://github.com/dallay/profiletailors.com/issues/1057)) ([27825c5](https://github.com/dallay/profiletailors.com/commit/27825c5cb799712111df34870fd3bd8af7789cb5))
* **deps:** update dependency @tanstack/vue-table to v9 ([#758](https://github.com/dallay/profiletailors.com/issues/758)) ([cabfa38](https://github.com/dallay/profiletailors.com/commit/cabfa380d71e0b660dc91393ae019fc271374602))
* **deps:** update tailwind css to ^4.3.3 ([#604](https://github.com/dallay/profiletailors.com/issues/604)) ([d123cc2](https://github.com/dallay/profiletailors.com/commit/d123cc25af557ac2a652617e51594cfc16ec251d))
* **deps:** update vue core ([#718](https://github.com/dallay/profiletailors.com/issues/718)) ([899e686](https://github.com/dallay/profiletailors.com/commit/899e68665bfd5379a6fcbe00360e8f0f8e3880c9))


### Refactoring

* **web:** share app and admin UI primitives ([#1109](https://github.com/dallay/profiletailors.com/issues/1109)) ([73f2117](https://github.com/dallay/profiletailors.com/commit/73f21179c1d1a95e7e87c78beb3734ca3ecadee2))


### Documentation

* fix documentation drift and add SLA rollback runbooks ([52c0701](https://github.com/dallay/profiletailors.com/commit/52c0701efb057ad321046685cc816ae77d6e2b94))
* **maintenance:** reconcile Node.js and pnpm version requirements across documentation ([#892](https://github.com/dallay/profiletailors.com/issues/892)) ([b62048b](https://github.com/dallay/profiletailors.com/commit/b62048b6ede9f2a1a99763c1864abe653bbd2e3f))
* **readme:** generate professional README for every subproject ([#847](https://github.com/dallay/profiletailors.com/issues/847)) ([0824ad7](https://github.com/dallay/profiletailors.com/commit/0824ad7daef98bf3bcc5d146663c750281a71856))

## [0.0.11](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.10...admin@v0.0.11) (2026-09-23)


### Features

* **platformadmin:** Back Office takedown governance ([#671](https://github.com/dallay/profiletailors.com/issues/671)) ([#1130](https://github.com/dallay/profiletailors.com/issues/1130)) ([a3e2386](https://github.com/dallay/profiletailors.com/commit/a3e2386ec8f6f680bb0436d0d260d47fa398ac69))


### Bug Fixes

* **admin:** address Back Office QA review ([#1137](https://github.com/dallay/profiletailors.com/issues/1137)) ([96993b1](https://github.com/dallay/profiletailors.com/commit/96993b1acedd586b45f0ceb99be7918881398834))

## [0.0.10](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.9...admin@v0.0.10) (2026-09-22)


### Features

* **admin:** notifications list and retry UI after [#670](https://github.com/dallay/profiletailors.com/issues/670) archive ([#1124](https://github.com/dallay/profiletailors.com/issues/1124)) ([7aa0d3f](https://github.com/dallay/profiletailors.com/commit/7aa0d3fd0e96a8b35f2a23bc139da4aacc71c8f4))
* **invitation:** add registration preflight contract ([#1114](https://github.com/dallay/profiletailors.com/issues/1114)) ([41b893d](https://github.com/dallay/profiletailors.com/commit/41b893dc4e1375e4fd53e0a577845413ec00583b))
* **platformadmin:** notification admin queries and safe retry operations ([#670](https://github.com/dallay/profiletailors.com/issues/670)) ([#1119](https://github.com/dallay/profiletailors.com/issues/1119)) ([0e9107f](https://github.com/dallay/profiletailors.com/commit/0e9107f53c835ab7ba350d6ad466176d89249d78))

## [0.0.9](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.8...admin@v0.0.9) (2026-09-20)


### Features

* **admin:** add bulk invite BDD coverage, admin UI selection, and specs ([#1063](https://github.com/dallay/profiletailors.com/issues/1063)) ([980ad04](https://github.com/dallay/profiletailors.com/commit/980ad04699b85dfc61abf2c35ba97efe35ae56dc))
* **frontend:** release-driven deployment to Cloudflare Pages ([#1103](https://github.com/dallay/profiletailors.com/issues/1103)) ([ddd70b5](https://github.com/dallay/profiletailors.com/commit/ddd70b5f672c741e979276df941dee2f894c6d97))
* **platform-admin:** user administration — disable/enable accounts, revoke sessions ([#1077](https://github.com/dallay/profiletailors.com/issues/1077)) ([35afaf6](https://github.com/dallay/profiletailors.com/commit/35afaf62ffa37c4160a64c27833f242a50685d3c))
* **platformadmin:** registration-mode configuration API, permissions, and audit ([#1105](https://github.com/dallay/profiletailors.com/issues/1105)) ([72d474e](https://github.com/dallay/profiletailors.com/commit/72d474e87f1c9ba6c28cda633ef3bc09651bcbc9))
* **version-badge:** add version badge to app, admin, and marketing ([#1089](https://github.com/dallay/profiletailors.com/issues/1089)) ([94f4435](https://github.com/dallay/profiletailors.com/commit/94f443508f1f2ff469bd4ced602c476e2bbb3819))


### Refactoring

* **web:** share app and admin UI primitives ([#1109](https://github.com/dallay/profiletailors.com/issues/1109)) ([73f2117](https://github.com/dallay/profiletailors.com/commit/73f21179c1d1a95e7e87c78beb3734ca3ecadee2))

## [0.0.8](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.7...admin@v0.0.8) (2026-09-15)


### Bug Fixes

* **admin:** resolve backoffice review findings for users, waitlist and invitations ([#1057](https://github.com/dallay/profiletailors.com/issues/1057)) ([27825c5](https://github.com/dallay/profiletailors.com/commit/27825c5cb799712111df34870fd3bd8af7789cb5))

## [0.0.7](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.6...admin@v0.0.7) (2026-09-10)


### Features

* **platformadmin:** direct invitation admin commands (DALLAY-568) ([#988](https://github.com/dallay/profiletailors.com/issues/988)) ([68cc405](https://github.com/dallay/profiletailors.com/commit/68cc40598797a71054f19bcffd8ed3bfc0bad4c9))

## [0.0.6](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.5...admin@v0.0.6) (2026-08-31)


### Documentation

* fix documentation drift and add SLA rollback runbooks ([52c0701](https://github.com/dallay/profiletailors.com/commit/52c0701efb057ad321046685cc816ae77d6e2b94))

## [0.0.5](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.4...admin@v0.0.5) (2026-08-30)


### Features

* Connect admin authentication to the backend and align product styling ([#899](https://github.com/dallay/profiletailors.com/issues/899)) ([46935f4](https://github.com/dallay/profiletailors.com/commit/46935f424cd60f274340353f78fefa294a16d7fa))


### Documentation

* **maintenance:** reconcile Node.js and pnpm version requirements across documentation ([#892](https://github.com/dallay/profiletailors.com/issues/892)) ([b62048b](https://github.com/dallay/profiletailors.com/commit/b62048b6ede9f2a1a99763c1864abe653bbd2e3f))

## [0.0.4](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.3...admin@v0.0.4) (2026-08-26)


### Documentation

* **readme:** generate professional README for every subproject ([#847](https://github.com/dallay/profiletailors.com/issues/847)) ([0824ad7](https://github.com/dallay/profiletailors.com/commit/0824ad7daef98bf3bcc5d146663c750281a71856))

## [0.0.3](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.2...admin@v0.0.3) (2026-08-24)


### Features

* isolate worktree runtimes and development services ([ee0c376](https://github.com/dallay/profiletailors.com/commit/ee0c37649c5bc3af829563c389f79cadd75310de))

## [0.0.2](https://github.com/dallay/profiletailors.com/compare/admin@v0.0.1...admin@v0.0.2) (2026-08-14)


### Features

* **ddd:** annotate Kotlin domain across contexts and add architecture governance skills ([#680](https://github.com/dallay/profiletailors.com/issues/680)) ([2d279fa](https://github.com/dallay/profiletailors.com/commit/2d279fa2bda598f82e88a1402baa2934e0cc9a73))
* **platform-admin:** add waitlist invitation management with transactional boundary fix ([#544](https://github.com/dallay/profiletailors.com/issues/544)) ([841c65c](https://github.com/dallay/profiletailors.com/commit/841c65c4b25de08d856efeb85248b2303e40014f))
* **platform:** integrate app capabilities and security hardening ([#577](https://github.com/dallay/profiletailors.com/issues/577)) ([c194f7d](https://github.com/dallay/profiletailors.com/commit/c194f7d7e0a2a60311e0ab3613b3f383ec14d365))


### Bug Fixes

* **deps:** update dependency @tanstack/vue-table to v9 ([#758](https://github.com/dallay/profiletailors.com/issues/758)) ([cabfa38](https://github.com/dallay/profiletailors.com/commit/cabfa380d71e0b660dc91393ae019fc271374602))
* **deps:** update tailwind css to ^4.3.3 ([#604](https://github.com/dallay/profiletailors.com/issues/604)) ([d123cc2](https://github.com/dallay/profiletailors.com/commit/d123cc25af557ac2a652617e51594cfc16ec251d))
* **deps:** update vue core ([#718](https://github.com/dallay/profiletailors.com/issues/718)) ([899e686](https://github.com/dallay/profiletailors.com/commit/899e68665bfd5379a6fcbe00360e8f0f8e3880c9))
