import type { Route } from '@playwright/test'
import { ensureChannelsLoaded } from '../fixtures/scheduler-mocks'
import { test, expect } from '../fixtures/scheduler-base-test'
import { mockAuthenticatedSession } from '../fixtures/auth-helpers'
import { ComposeModalPage } from '../pages/compose-modal-page'
import { SchedulerPage } from '../pages/scheduler-page'

type ContentTemplateInput = {
  name: string
  bodyText: string
  callToAction: string
  signature: string
}

type MockContentTemplate = ContentTemplateInput & {
  id: string
  workspaceId: string
  createdAt: string
  updatedAt: string
}

const WORKSPACE_ID = '6325c45c-5fdd-5be5-84c2-54f866dfd70e'
const TEMPLATE_ID = 'content-template-e2e'
const CSRF_TOKEN = 'e2e-csrf-token'
const TEMPLATE_PATH = '/api/publishing/content-templates'

function isContentTemplateInput(value: unknown): value is ContentTemplateInput {
  return (
    typeof value === 'object' &&
    value !== null &&
    'name' in value &&
    typeof value.name === 'string' &&
    'bodyText' in value &&
    typeof value.bodyText === 'string' &&
    'callToAction' in value &&
    typeof value.callToAction === 'string' &&
    'signature' in value &&
    typeof value.signature === 'string'
  )
}

function parseContentTemplateInput(body: string | null): ContentTemplateInput | null {
  if (!body) return null
  try {
    const parsed: unknown = JSON.parse(body)
    return isContentTemplateInput(parsed) ? parsed : null
  } catch {
    return null
  }
}

function createTemplate(input: ContentTemplateInput): MockContentTemplate {
  const timestamp = '2026-12-08T00:00:00Z'
  return {
    ...input,
    id: TEMPLATE_ID,
    workspaceId: WORKSPACE_ID,
    createdAt: timestamp,
    updatedAt: timestamp,
  }
}

async function fulfillJson(route: Route, status: number, body: unknown): Promise<void> {
  await route.fulfill({
    status,
    contentType: 'application/vnd.api.v1+json',
    body: JSON.stringify(body),
  })
}

test('create, update, apply, and delete a reusable content template @integration @fast', async ({
  page,
}) => {
  let templates: MockContentTemplate[] = []
  let createdInput: ContentTemplateInput | null = null
  let updatedInput: ContentTemplateInput | null = null
  let createWasCsrfProtected = false
  const templateMethods: string[] = []

  await page.route('**/api/publishing/content-templates**', async (route) => {
    const { pathname } = new URL(route.request().url())
    const method = route.request().method()
    templateMethods.push(method)

    if (method !== 'GET' && (await route.request().headerValue('x-csrf-token')) !== CSRF_TOKEN) {
      await fulfillJson(route, 403, { detail: 'A valid CSRF token is required.' })
      return
    }

    if (method === 'GET' && pathname === TEMPLATE_PATH) {
      await fulfillJson(route, 200, { templates })
      return
    }

    if (method === 'POST' && pathname === TEMPLATE_PATH) {
      const input = parseContentTemplateInput(route.request().postData())
      if (!input) {
        await fulfillJson(route, 400, { detail: 'Invalid content template input.' })
        return
      }
      createdInput = input
      createWasCsrfProtected = (await route.request().headerValue('x-csrf-token')) === CSRF_TOKEN
      const template = createTemplate(input)
      templates = [...templates, template]
      await fulfillJson(route, 201, template)
      return
    }

    const templateId = decodeURIComponent(pathname.split('/').at(-1) ?? '')
    const templateIndex = templates.findIndex((template) => template.id === templateId)

    if (method === 'PATCH' && templateIndex >= 0) {
      const input = parseContentTemplateInput(route.request().postData())
      if (!input) {
        await fulfillJson(route, 400, { detail: 'Invalid content template input.' })
        return
      }
      updatedInput = input
      const existing = templates[templateIndex]
      const updated = { ...existing, ...input, updatedAt: '2026-12-08T00:01:00Z' }
      templates = templates.map((template, index) => (index === templateIndex ? updated : template))
      await fulfillJson(route, 200, updated)
      return
    }

    if (method === 'DELETE' && templateIndex >= 0) {
      templates = templates.filter((template) => template.id !== templateId)
      await route.fulfill({ status: 204 })
      return
    }

    await fulfillJson(route, 404, { detail: 'Content template not found.' })
  })

  await mockAuthenticatedSession(page, { emailStatus: 'VERIFIED' })
  const scheduler = new SchedulerPage(page)
  await scheduler.goto()
  await scheduler.expectVisible()
  await ensureChannelsLoaded(page)
  await scheduler.clickNewPost()

  const composer = new ComposeModalPage(page)
  await composer.expectVisible()
  // Fill the draft before opening the template manager: while its modal
  // dialog is open, the overlay blocks typing into the composer behind it.
  await composer.textarea.fill('Existing composer draft')
  await expect(composer.textarea).toHaveValue('Existing composer draft')
  await page.getByTestId('content-template-open').click()
  const manager = page.getByTestId('content-template-manager')
  await expect(manager).toBeVisible()
  await page.getByTestId('content-template-create').click()

  const initialTemplate = {
    name: 'Weekly LinkedIn post',
    bodyText: 'An insight from this week',
    callToAction: 'Read the full article',
    signature: '— Profile Tailors',
  }
  await page.getByTestId('content-template-name').fill(initialTemplate.name)
  await page.getByTestId('content-template-body').fill(initialTemplate.bodyText)
  await page.getByTestId('content-template-cta').fill(initialTemplate.callToAction)
  await page.getByTestId('content-template-signature').fill(initialTemplate.signature)
  await page.getByTestId('content-template-save').click()

  await expect.poll(() => templateMethods).toContain('POST')
  await expect.poll(() => createdInput).toEqual(initialTemplate)
  expect(createWasCsrfProtected).toBe(true)
  const templateItem = page.getByTestId(`content-template-item-${TEMPLATE_ID}`)
  await expect(templateItem).toBeVisible()

  const updatedTemplate = {
    ...initialTemplate,
    bodyText: 'A revised insight from this week',
  }
  await page.getByTestId(`content-template-edit-${TEMPLATE_ID}`).click()
  await page.getByTestId('content-template-name').fill(updatedTemplate.name)
  await page.getByTestId('content-template-body').fill(updatedTemplate.bodyText)
  await page.getByTestId('content-template-cta').fill(updatedTemplate.callToAction)
  await page.getByTestId('content-template-signature').fill(updatedTemplate.signature)
  await page.getByTestId('content-template-save').click()
  await expect(manager.locator('form')).toHaveCount(0)
  expect(updatedInput).toEqual(updatedTemplate)

  const confirmationKey = 'content-template-confirmation'
  await page.evaluate((key) => {
    window.confirm = (message) => {
      window.sessionStorage.setItem(key, message ?? '')
      return true
    }
  }, confirmationKey)
  // The manager is still open after saving, so apply directly: clicking
  // the toolbar button again would be blocked by the modal overlay.
  await page.getByTestId(`content-template-use-${TEMPLATE_ID}`).click()
  expect(
    await page.evaluate((key) => window.sessionStorage.getItem(key), confirmationKey),
  ).toContain('Replace the existing base content')
  await expect(composer.textarea).toHaveValue(
    'A revised insight from this week\n\nRead the full article\n\n— Profile Tailors',
  )

  await page.getByTestId('content-template-open').click()
  await expect(templateItem).toBeVisible()
  await page.getByTestId(`content-template-delete-${TEMPLATE_ID}`).click()
  await page.getByTestId('content-template-delete-confirm').click()
  await expect(templateItem).toHaveCount(0)
  expect(templates).toHaveLength(0)
})
