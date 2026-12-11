import { afterEach, expect, it, vi } from 'vitest'
import { loadConfigFromFile } from 'vite'
import { resolve } from 'node:path'

afterEach(() => vi.unstubAllEnvs())

function loadDevelopmentConfig() {
  return loadConfigFromFile(
    { mode: 'development', command: 'serve', isSsrBuild: false, isPreview: false },
    resolve(process.cwd(), 'vite.config.ts'),
  )
}

it('proxies API and OAuth routes to the configured SMP backend port', async () => {
  vi.stubEnv('SMP_BACKEND_PORT', '17638')

  const loadedConfig = await loadDevelopmentConfig()

  expect(loadedConfig?.config.server?.proxy).toMatchObject({
    '/api': { target: 'http://localhost:17638', changeOrigin: true },
    '/oauth2': { target: 'http://localhost:17638', changeOrigin: true },
    '/login/oauth2': { target: 'http://localhost:17638', changeOrigin: true },
  })
})

it('uses the default SMP backend port for API and OAuth proxies', async () => {
  vi.stubEnv('SMP_BACKEND_PORT', undefined)

  const loadedConfig = await loadDevelopmentConfig()

  expect(loadedConfig?.config.server?.proxy).toMatchObject({
    '/api': { target: 'http://localhost:7638', changeOrigin: true },
    '/oauth2': { target: 'http://localhost:7638', changeOrigin: true },
    '/login/oauth2': { target: 'http://localhost:7638', changeOrigin: true },
  })
})
