import assert from 'node:assert/strict'
import test from 'node:test'
import { mkdtempSync, rmSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'

import {
  findAvailablePort,
  getComposeEnvironment,
  getRuntimeEnvironment,
  getWorktreeContext,
  releaseEphemeralPort,
  reserveEphemeralPort,
} from './worktree-context.mjs'
import { removeProcessRecord, writeProcessRecord } from './process-supervisor.mjs'

test('derives a valid isolated worktree identity', () => {
  const context = getWorktreeContext()

  assert.match(context.worktreeId, /^pt-[a-z0-9-]+$/)
  assert.ok(context.worktreeId.length <= 63)
  assert.equal(context.composeProjectName, process.env.COMPOSE_PROJECT_NAME || context.worktreeId)
  assert.equal(context.runtimeDir, `${context.root}/.worktree`)
  assert.match(context.appUrl, /^https:\/\/.+\.localhost(?::\d+)?$/)
  assert.match(context.adminUrl, /^https:\/\/.+\.localhost(?::\d+)?$/)
})

test('uses Portless-resolved origins for local OIDC and CORS defaults', () => {
  const keys = ['SMP_PUBLIC_APP_URL', 'SMP_ADMIN_PUBLIC_ORIGIN']
  const previous = new Map(keys.map((key) => [key, process.env[key]]))
  for (const key of keys) delete process.env[key]

  try {
    const context = getWorktreeContext((_root, name, fallback) =>
      name.endsWith('pt-app') || name.endsWith('pt-admin') ? `${fallback}:1355` : fallback,
    )
    const runtime = getRuntimeEnvironment(context)

    assert.equal(context.appUrl, `https://${context.portlessNames.app}.localhost:1355`)
    assert.equal(context.adminUrl, `https://${context.portlessNames.admin}.localhost:1355`)
    assert.equal(runtime.SMP_PUBLIC_APP_URL, context.appUrl)
    assert.equal(runtime.SMP_ADMIN_PUBLIC_ORIGIN, context.adminUrl)
    assert.ok(context.corsOrigins.includes(context.appUrl))
    assert.ok(context.corsOrigins.includes(context.adminUrl))
  } finally {
    for (const [key, value] of previous) {
      if (value === undefined) delete process.env[key]
      else process.env[key] = value
    }
  }
})

test('exports worktree runtime and dynamic Compose defaults', () => {
  const linkedinBaseUrlKeys = [
    'SMP_LINKEDIN_API_BASE_URL',
    'SMP_LINKEDIN_PUBLISHING_API_BASE_URL',
    'SMP_LINKEDIN_AUTHORIZATION_BASE_URL',
    'SMP_LINKEDIN_TOKEN_BASE_URL',
    'SMP_THREADS_API_BASE_URL',
  ]
  const previousLinkedinBaseUrls = new Map(
    linkedinBaseUrlKeys.map((key) => [key, process.env[key]]),
  )
  let root
  try {
    for (const key of linkedinBaseUrlKeys) delete process.env[key]
    root = mkdtempSync(join(tmpdir(), 'profiletailors-worktree-'))
    const originalContext = getWorktreeContext()
    const context = {
      ...originalContext,
      root,
      runtimeDir: join(root, '.worktree'),
      runDir: join(root, '.worktree', 'run'),
      logDir: join(root, '.worktree', 'logs'),
      storageDir: join(root, '.worktree', 'storage'),
    }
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
    assert.equal(runtime.SMP_LINKEDIN_API_BASE_URL, `http://localhost:${context.wiremockHostPort}`)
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
  } finally {
    for (const [key, value] of previousLinkedinBaseUrls) {
      if (value === undefined) delete process.env[key]
      else process.env[key] = value
    }
    if (root) rmSync(root, { recursive: true, force: true })
  }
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
  const runtimeDir = mkdtempSync(join(tmpdir(), 'profiletailors-worktree-test-'))
  const baseContext = getWorktreeContext()
  const context = {
    ...baseContext,
    runtimeDir,
    runDir: join(runtimeDir, 'run'),
    logDir: join(runtimeDir, 'logs'),
    storageDir: join(runtimeDir, 'storage'),
  }

  try {
    writeProcessRecord('backend', [{ pid: process.pid, detached: false }], context, {
      environment: { SMP_BACKEND_PORT: '17638', MANAGEMENT_PORT: '19091' },
    })

    const runtime = getRuntimeEnvironment(context)

    assert.equal(runtime.SMP_BACKEND_PORT, '17638')
    assert.equal(runtime.MANAGEMENT_PORT, '19091')
  } finally {
    removeProcessRecord('backend', context)
    rmSync(runtimeDir, { recursive: true, force: true })
  }
})
