import assert from 'node:assert/strict'
import { execFileSync } from 'node:child_process'
import test from 'node:test'
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'

import {
  findAvailablePort,
  getComposeEnvironment,
  getRuntimeEnvironment,
  getWorktreeContext,
  portlessUrl,
  releaseEphemeralPort,
  reserveEphemeralPort,
} from './worktree-context.mjs'
import { removeProcessRecord, writeProcessRecord } from './process-supervisor.mjs'

function withEnvironmentCleared(keys, callback) {
  const previous = new Map(keys.map((key) => [key, process.env[key]]))
  for (const key of keys) delete process.env[key]

  try {
    return callback()
  } finally {
    for (const [key, value] of previous) {
      if (value === undefined) delete process.env[key]
      else process.env[key] = value
    }
  }
}

function withIsolatedWorktree(callback) {
  const root = mkdtempSync(join(tmpdir(), 'profiletailors-worktree-'))
  const originalRoot = process.cwd()

  try {
    execFileSync('git', ['init', '--quiet'], { cwd: root, stdio: 'ignore' })
    process.chdir(root)
    return callback(root)
  } finally {
    process.chdir(originalRoot)
    rmSync(root, { recursive: true, force: true })
  }
}

test('derives a valid isolated worktree identity', () => {
  const keys = ['SMP_PUBLIC_APP_URL', 'SMP_ADMIN_PUBLIC_ORIGIN']
  withEnvironmentCleared(keys, () =>
    withIsolatedWorktree(() => {
      const context = getWorktreeContext((_root, _name, fallback) => fallback)

      assert.match(context.worktreeId, /^pt-[a-z0-9-]+$/)
      assert.ok(context.worktreeId.length <= 63)
      assert.equal(
        context.composeProjectName,
        process.env.COMPOSE_PROJECT_NAME || context.worktreeId,
      )
      assert.equal(context.runtimeDir, `${context.root}/.worktree`)
      assert.match(context.appUrl, /^https:\/\/.+\.localhost(?::\d+)?$/)
      assert.match(context.adminUrl, /^https:\/\/.+\.localhost(?::\d+)?$/)
    }),
  )
})

test('uses Portless-resolved origins for local OIDC and CORS defaults', () => {
  const keys = ['SMP_PUBLIC_APP_URL', 'SMP_ADMIN_PUBLIC_ORIGIN']
  withEnvironmentCleared(keys, () =>
    withIsolatedWorktree(() => {
      const context = getWorktreeContext((_root, name, fallback) =>
        name.endsWith('pt-app') || name.endsWith('pt-admin') ? `${fallback}:1355` : fallback,
      )
      const runtime = getRuntimeEnvironment(context)

      assert.equal(context.appUrl, `https://${context.portlessNames.app}.localhost:1355`)
      assert.equal(context.adminUrl, `https://${context.portlessNames.admin}.localhost:1355`)
      assert.equal(runtime.SMP_PUBLIC_APP_URL, context.appUrl)
      assert.equal(runtime.SMP_ADMIN_PUBLIC_ORIGIN, context.adminUrl)
      assert.ok(context.corsOrigins.some((origin) => origin === context.appUrl))
      assert.ok(context.corsOrigins.some((origin) => origin === context.adminUrl))
    }),
  )
})

test('normalizes trailing slashes from configured local OAuth origins', () => {
  const keys = ['SMP_PUBLIC_APP_URL', 'SMP_ADMIN_PUBLIC_ORIGIN']
  withEnvironmentCleared(keys, () =>
    withIsolatedWorktree((root) => {
      const backendEnvDirectory = join(root, 'server', 'smp')
      mkdirSync(backendEnvDirectory, { recursive: true })
      writeFileSync(
        join(backendEnvDirectory, '.env'),
        [
          'SMP_PUBLIC_APP_URL=https://pt-app.localhost:1355/',
          'SMP_ADMIN_PUBLIC_ORIGIN=https://pt-admin.localhost:1355/',
        ].join('\n'),
      )

      const context = getWorktreeContext()
      const runtime = getRuntimeEnvironment(context)

      assert.equal(context.appUrl, 'https://pt-app.localhost:1355')
      assert.equal(context.adminUrl, 'https://pt-admin.localhost:1355')
      assert.equal(runtime.SMP_PUBLIC_APP_URL, context.appUrl)
      assert.equal(runtime.SMP_ADMIN_PUBLIC_ORIGIN, context.adminUrl)
      assert.ok(context.corsOrigins.some((origin) => origin === context.appUrl))
      assert.ok(context.corsOrigins.some((origin) => origin === context.adminUrl))

      process.env.SMP_PUBLIC_APP_URL = 'http://localhost:5173/'
      process.env.SMP_ADMIN_PUBLIC_ORIGIN = 'https://pt-admin.localhost:1455/'

      const processContext = getWorktreeContext()
      const processRuntime = getRuntimeEnvironment(processContext)

      assert.equal(processContext.appUrl, 'http://localhost:5173')
      assert.equal(processContext.adminUrl, 'https://pt-admin.localhost:1455')
      assert.equal(processRuntime.SMP_PUBLIC_APP_URL, processContext.appUrl)
      assert.equal(processRuntime.SMP_ADMIN_PUBLIC_ORIGIN, processContext.adminUrl)
    }),
  )
})

test('uses the quoted Windows Portless shim and returns the fallback on failure', () => {
  const root = join(tmpdir(), 'profile tailors worktree')
  const fallback = 'https://pt-app.localhost'
  let invocation
  const url = portlessUrl(root, 'pt-app', fallback, 'win32', (command, args, options) => {
    invocation = { command, args, options }
    return 'https://pt-app.localhost:1355\n'
  })

  assert.equal(url, 'https://pt-app.localhost:1355')
  assert.equal(invocation.command, `"${join(root, 'node_modules', '.bin', 'portless.cmd')}"`)
  assert.deepEqual(invocation.args, ['get', 'pt-app'])
  assert.equal(invocation.options.shell, true)
  assert.equal(
    portlessUrl(root, 'pt-app', fallback, 'win32', () => {
      throw new Error('Portless is unavailable')
    }),
    fallback,
  )
})

test('keeps fallback origins in CORS when Portless lookup fails without overrides', () => {
  const keys = ['SMP_PUBLIC_APP_URL', 'SMP_ADMIN_PUBLIC_ORIGIN']

  withEnvironmentCleared(keys, () =>
    withIsolatedWorktree(() => {
      const context = getWorktreeContext((worktreeRoot, name, fallback) =>
        portlessUrl(worktreeRoot, name, fallback, 'darwin', () => {
          throw new Error('Portless is unavailable')
        }),
      )

      assert.equal(context.appUrl, `https://${context.portlessNames.app}.localhost`)
      assert.equal(context.adminUrl, `https://${context.portlessNames.admin}.localhost`)
      assert.ok(context.corsOrigins.some((origin) => origin === context.appUrl))
      assert.ok(context.corsOrigins.some((origin) => origin === context.adminUrl))
      assert.ok(!context.corsOrigins.includes(`${context.appUrl}:1355`))
    }),
  )
})

test('keeps configured local origins in CORS when Portless lookup fails', () => {
  const keys = ['SMP_PUBLIC_APP_URL', 'SMP_ADMIN_PUBLIC_ORIGIN']
  const appUrl = 'https://pt-app.localhost:1355'
  const adminUrl = 'https://pt-admin.localhost:1355'
  withEnvironmentCleared(keys, () =>
    withIsolatedWorktree(() => {
      process.env.SMP_PUBLIC_APP_URL = appUrl
      process.env.SMP_ADMIN_PUBLIC_ORIGIN = adminUrl

      const context = getWorktreeContext((root, name, fallback) =>
        portlessUrl(root, name, fallback, 'darwin', () => {
          throw new Error('Portless is unavailable')
        }),
      )

      assert.equal(context.appUrl, appUrl)
      assert.equal(context.adminUrl, adminUrl)
      assert.ok(context.corsOrigins.some((origin) => origin === appUrl))
      assert.ok(context.corsOrigins.some((origin) => origin === adminUrl))
    }),
  )
})

test('exports worktree runtime and dynamic Compose defaults', () => {
  const linkedinBaseUrlKeys = [
    'SMP_LINKEDIN_API_BASE_URL',
    'SMP_LINKEDIN_PUBLISHING_API_BASE_URL',
    'SMP_LINKEDIN_AUTHORIZATION_BASE_URL',
    'SMP_LINKEDIN_TOKEN_BASE_URL',
    'SMP_THREADS_API_BASE_URL',
  ]
  withEnvironmentCleared(linkedinBaseUrlKeys, () =>
    withIsolatedWorktree(() => {
      const context = getWorktreeContext((_root, _name, fallback) => fallback)
      const runtime = getRuntimeEnvironment(context)
      const compose = getComposeEnvironment(context)

      assert.equal(runtime.WORKTREE_ROOT, context.root)
      assert.equal(runtime.WORKTREE_ID, context.worktreeId)
      assert.equal(runtime.COMPOSE_PROJECT_NAME, context.composeProjectName)
      assert.equal(compose.COMPOSE_PROJECT_NAME, context.composeProjectName)
      assert.equal(compose.SMP_POSTGRES_PORT, process.env.SMP_POSTGRES_PORT || '0')
      assert.equal(compose.WIREMOCK_HOST_PORT, context.wiremockHostPort)
      assert.equal(context.wiremockHostPort, process.env.WIREMOCK_HOST_PORT || '8089')
      assert.equal(runtime.WIREMOCK_HOST_PORT, context.wiremockHostPort)
      assert.equal(runtime.SMP_THREADS_API_BASE_URL, `http://localhost:${context.wiremockHostPort}`)
      assert.equal(
        runtime.SMP_LINKEDIN_API_BASE_URL,
        `http://localhost:${context.wiremockHostPort}`,
      )
      assert.equal(
        runtime.SMP_LINKEDIN_PUBLISHING_API_BASE_URL,
        `http://localhost:${context.wiremockHostPort}`,
      )
      assert.equal(
        runtime.SMP_LINKEDIN_AUTHORIZATION_BASE_URL,
        `http://localhost:${context.wiremockHostPort}/oauth/v2/authorization`,
      )
      assert.equal(
        runtime.SMP_LINKEDIN_TOKEN_BASE_URL,
        `http://localhost:${context.wiremockHostPort}/oauth/v2/accessToken`,
      )
    }),
  )
})

test('uses root env defaults without overriding process environment values', () => {
  const root = mkdtempSync(join(tmpdir(), 'profiletailors-env-'))
  const context = {
    root,
    runtimeDir: join(root, '.worktree'),
    runDir: join(root, '.worktree', 'run'),
    logDir: join(root, '.worktree', 'logs'),
    storageDir: join(root, '.worktree', 'storage'),
    worktreeId: 'pt-test-env',
    composeProjectName: 'pt-test-env',
    corsOrigins: ['https://pt-app.localhost'],
    wiremockHostPort: '8089',
  }
  const previous = process.env.SMP_THREADS_API_BASE_URL
  writeFileSync(join(root, '.env'), 'SMP_THREADS_API_BASE_URL=http://env-file.test\n')

  try {
    process.env.SMP_THREADS_API_BASE_URL = 'http://process-env.test'
    assert.equal(getRuntimeEnvironment(context).SMP_THREADS_API_BASE_URL, 'http://process-env.test')
    delete process.env.SMP_THREADS_API_BASE_URL
    assert.equal(getRuntimeEnvironment(context).SMP_THREADS_API_BASE_URL, 'http://env-file.test')
  } finally {
    if (previous === undefined) delete process.env.SMP_THREADS_API_BASE_URL
    else process.env.SMP_THREADS_API_BASE_URL = previous
    rmSync(root, { recursive: true, force: true })
  }
})

test('uses the backend env file for public origins without overriding process values', () => {
  const root = mkdtempSync(join(tmpdir(), 'profiletailors-backend-env-'))
  const backendEnvDir = join(root, 'server', 'smp')
  const runtimeDir = join(root, '.worktree')
  const envFileValue = 'https://pt-admin.localhost:7443'
  const processValue = 'https://pt-admin.override.localhost'
  const previous = process.env.SMP_ADMIN_PUBLIC_ORIGIN
  mkdirSync(backendEnvDir, { recursive: true })
  writeFileSync(join(backendEnvDir, '.env'), `SMP_ADMIN_PUBLIC_ORIGIN=${envFileValue}\n`)
  delete process.env.SMP_ADMIN_PUBLIC_ORIGIN

  const context = {
    root,
    runtimeDir,
    runDir: join(runtimeDir, 'run'),
    logDir: join(runtimeDir, 'logs'),
    storageDir: join(runtimeDir, 'storage'),
    worktreeId: 'pt-backend-env',
    composeProjectName: 'pt-backend-env',
    adminUrl: 'https://pt-admin.localhost',
    corsOrigins: ['https://pt-admin.localhost'],
  }

  try {
    assert.equal(getRuntimeEnvironment(context).SMP_ADMIN_PUBLIC_ORIGIN, envFileValue)
    process.env.SMP_ADMIN_PUBLIC_ORIGIN = processValue
    assert.equal(getRuntimeEnvironment(context).SMP_ADMIN_PUBLIC_ORIGIN, processValue)
  } finally {
    if (previous === undefined) delete process.env.SMP_ADMIN_PUBLIC_ORIGIN
    else process.env.SMP_ADMIN_PUBLIC_ORIGIN = previous
    rmSync(root, { recursive: true, force: true })
  }
})

test('uses the root env CORS allow-list when the process environment is absent or blank', () => {
  const root = mkdtempSync(join(tmpdir(), 'profiletailors-cors-'))
  const runtimeDir = join(root, '.worktree')
  const context = {
    root,
    runtimeDir,
    runDir: join(runtimeDir, 'run'),
    logDir: join(runtimeDir, 'logs'),
    storageDir: join(runtimeDir, 'storage'),
    worktreeId: 'pt-test-cors',
    composeProjectName: 'pt-test-cors',
    corsOrigins: ['https://pt-app.localhost'],
  }

  writeFileSync(
    join(root, '.env'),
    'SMP_CORS_ALLOWED_ORIGINS=https://pt-app.localhost:1355,https://pt-admin.localhost:1355\n',
  )

  const previous = process.env.SMP_CORS_ALLOWED_ORIGINS
  delete process.env.SMP_CORS_ALLOWED_ORIGINS

  try {
    assert.equal(
      getRuntimeEnvironment(context).SMP_CORS_ALLOWED_ORIGINS,
      'https://pt-app.localhost:1355,https://pt-admin.localhost:1355',
    )
    process.env.SMP_CORS_ALLOWED_ORIGINS = 'https://override.example'
    assert.equal(
      getRuntimeEnvironment(context).SMP_CORS_ALLOWED_ORIGINS,
      'https://override.example',
    )
    process.env.SMP_CORS_ALLOWED_ORIGINS = ''
    assert.equal(
      getRuntimeEnvironment(context).SMP_CORS_ALLOWED_ORIGINS,
      'https://pt-app.localhost:1355,https://pt-admin.localhost:1355',
    )
  } finally {
    if (previous === undefined) delete process.env.SMP_CORS_ALLOWED_ORIGINS
    else process.env.SMP_CORS_ALLOWED_ORIGINS = previous
    rmSync(root, { recursive: true, force: true })
  }
})

test('exposes the runtime port allocator', () => {
  assert.equal(typeof findAvailablePort, 'function')
  assert.equal(typeof reserveEphemeralPort, 'function')
  assert.equal(typeof releaseEphemeralPort, 'function')
})

test('reuses the active backend port for separately launched frontend tools', () => {
  const keys = ['SMP_BACKEND_PORT', 'MANAGEMENT_PORT']

  withEnvironmentCleared(keys, () =>
    withIsolatedWorktree(() => {
      const context = getWorktreeContext((_root, _name, fallback) => fallback)

      try {
        writeProcessRecord('backend', [{ pid: process.pid, detached: false }], context, {
          environment: { SMP_BACKEND_PORT: '17638', MANAGEMENT_PORT: '19091' },
        })

        const runtime = getRuntimeEnvironment(context)

        assert.equal(runtime.SMP_BACKEND_PORT, '17638')
        assert.equal(runtime.MANAGEMENT_PORT, '19091')
      } finally {
        removeProcessRecord('backend', context)
      }
    }),
  )
})
