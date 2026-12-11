import { defineConfig, loadEnv, type PluginOption, type UserConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import tailwind from '@tailwindcss/vite'
import { VitePWA } from 'vite-plugin-pwa'
import { sentryVitePlugin } from '@sentry/vite-plugin'
import type { InlineConfig as VitestInlineConfig } from 'vitest/node'
import { fileURLToPath, URL } from 'node:url'
import { writeFileSync } from 'node:fs'
import { resolve } from 'node:path'
import { computeBuildInfo } from '../../../scripts/compute-build-info.mjs'

const isE2eOrCi = Boolean(
  process.env.PLAYWRIGHT ||
    process.env.PLAYWRIGHT_BASE_URL ||
    process.env.CI ||
    process.env.NODE_ENV === 'test',
)

const buildInfo = process.env.VITEST
  ? {
      version: '0.3.9',
      gitSha: 'a1b2c3d',
      buildTime: '2026-09-18T16:00:00.000Z',
    }
  : computeBuildInfo(fileURLToPath(new URL('./package.json', import.meta.url)))

const environmentRoot = fileURLToPath(new URL('../../../', import.meta.url))

export default defineConfig(({ mode }) => {
  const environment = loadEnv(mode, environmentRoot, 'VITE_')
  const sentryGitSha = process.env.GIT_SHA?.trim() || buildInfo.gitSha
  const sentryRelease = `app@${buildInfo.version}+${sentryGitSha}`
  const sentryEnabled = mode === 'production' && Boolean(environment.VITE_SENTRY_DSN?.trim())
  const backendTarget = `http://localhost:${process.env.SMP_BACKEND_PORT || '7638'}`

  if (mode === 'production' && !sentryEnabled) {
    console.warn(
      'Sentry is disabled because VITE_SENTRY_DSN is not configured; source maps are off.',
    )
  }

  const sentryAuthToken = process.env.SENTRY_AUTH_TOKEN
  const sentryOrg = process.env.SENTRY_ORG
  const sentryProject = process.env.SENTRY_PROJECT
  const missingSentrySettings = [
    ...(!sentryAuthToken ? ['SENTRY_AUTH_TOKEN'] : []),
    ...(!sentryOrg ? ['SENTRY_ORG'] : []),
    ...(!sentryProject ? ['SENTRY_PROJECT'] : []),
  ]

  if (sentryEnabled && missingSentrySettings.length > 0) {
    throw new Error(`Sentry source-map upload requires ${missingSentrySettings.join(', ')}.`)
  }

  if (sentryEnabled && sentryProject !== 'profiletailors-app') {
    throw new Error('SENTRY_PROJECT must be profiletailors-app for this application.')
  }

  const pluginOptions = [
    {
      name: 'version-json',
      closeBundle() {
        const outDir = fileURLToPath(new URL('./dist', import.meta.url))
        writeFileSync(
          resolve(outDir, 'version.json'),
          `${JSON.stringify(buildInfo, null, 2)}\n`,
          'utf8',
        )
      },
    },
    vue(),
    isE2eOrCi ? false : vueDevTools(),
    tailwind(),
    VitePWA({
      registerType: 'prompt',
      injectRegister: false,
      manifest: false,
      workbox: {
        cleanupOutdatedCaches: true,
        navigateFallback: '/index.html',
        navigateFallbackDenylist: [/^\/api\//],
        globPatterns: ['**/*.{js,css,html,ico,png,svg,woff2}'],
        runtimeCaching: [
          {
            urlPattern: /^https:\/\/api\.profiletailors\.com\/api\/.*/i,
            handler: 'NetworkOnly',
          },
          {
            urlPattern: ({ url }) => url.pathname.startsWith('/api/'),
            handler: 'NetworkOnly',
          },
          {
            urlPattern: ({ request }) => request.destination === 'image',
            handler: 'CacheFirst',
            options: {
              cacheName: 'pwa-public-images',
              expiration: { maxEntries: 60, maxAgeSeconds: 7 * 24 * 3600 },
            },
          },
        ],
      },
      devOptions: { enabled: false },
    }),
    sentryEnabled
      ? sentryVitePlugin({
          authToken: sentryAuthToken,
          org: sentryOrg,
          project: sentryProject,
          release: { name: sentryRelease },
          sourcemaps: { filesToDeleteAfterUpload: ['./dist/**/*.map'] },
          telemetry: false,
        })
      : false,
  ]
  const plugins = pluginOptions.flatMap((plugin): PluginOption[] => {
    if (typeof plugin === 'boolean' || plugin === null || plugin === undefined) return []
    return [plugin]
  })

  const config = {
    envDir: '../../..',
    define: {
      __APP_VERSION__: JSON.stringify(buildInfo.version),
      __GIT_SHA__: JSON.stringify(buildInfo.gitSha),
      __BUILD_TIME__: JSON.stringify(buildInfo.buildTime),
      __SENTRY_RELEASE__: JSON.stringify(sentryRelease),
    },
    build: { sourcemap: sentryEnabled ? ('hidden' as const) : false },
    server: {
      port: parseInt(process.env.PORT || '5173', 10),
      strictPort: Boolean(process.env.WORKTREE_ID || process.env.PLAYWRIGHT),
      hmr: !isE2eOrCi,
      host: true,
      allowedHosts: ['.localhost', 'pt-app.localhost'],
      proxy: {
        '/api': {
          target: backendTarget,
          changeOrigin: true,
        },
        '/oauth2': {
          target: backendTarget,
          changeOrigin: true,
        },
        '/login/oauth2': {
          target: backendTarget,
          changeOrigin: true,
        },
      },
    },
    plugins,
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
        '@modules': fileURLToPath(new URL('./src/modules', import.meta.url)),
        '@shared/assets': fileURLToPath(new URL('../../../shared/assets', import.meta.url)),
        '@profiletailors/vue-ui': fileURLToPath(
          new URL('../../../shared/vue-ui/src', import.meta.url),
        ),

        '@shared': fileURLToPath(new URL('./src/shared', import.meta.url)),
        '@layouts': fileURLToPath(new URL('./src/layouts', import.meta.url)),
      },
    },
    test: {
      environment: 'jsdom',
      globals: true,
      include: ['src/**/*.test.ts', 'src/**/*.spec.ts'],
      setupFiles: ['./src/vitest-setup.ts'],
      coverage: {
        provider: 'v8',
        reporter: ['text', 'html', 'lcov'],
        reportsDirectory: './coverage',
        include: ['src/**/*.ts', 'src/**/*.vue'],
        exclude: ['src/**/*.test.ts', 'src/**/*.spec.ts', 'src/**/*.d.ts', 'src/components/ui/**'],
      },
    },
  } satisfies UserConfig & { test?: VitestInlineConfig }

  return config
})
