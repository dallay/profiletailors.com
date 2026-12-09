import { expect, test } from '@playwright/test'

test.describe('Public Single-Use OAuth Channel Connect @frontend @connect', () => {
  test('validates single-use link, initiates OAuth, and rejects expired tokens', async ({
    page,
  }) => {
    await page.route(/\/api\/public\/connect-links\/valid-connect-token$/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          provider: 'LINKEDIN',
          expiresAt: '2026-07-08T12:00:00Z',
        }),
      })
    })

    await page.route(
      /\/api\/public\/connect-links\/valid-connect-token\/initiate$/,
      async (route) => {
        await route.fulfill({
          status: 200,
          headers: { 'content-type': 'application/vnd.api.v1+json' },
          body: JSON.stringify({
            provider: 'LINKEDIN',
            authorizationUrl: 'https://www.linkedin.com/oauth/v2/authorization?state=abc',
            state: 'abc',
            expiresAt: '2026-07-08T12:15:00Z',
          }),
        })
      },
    )

    await page.route(/\/api\/public\/connect-links\/used-token$/, async (route) => {
      await route.fulfill({
        status: 404,
        headers: { 'content-type': 'application/problem+json' },
        body: JSON.stringify({ title: 'Not found', status: 404 }),
      })
    })

    await page.goto('/integrations/connect/valid-connect-token')
    await expect(page.getByTestId('public-connect-card')).toBeVisible()
    await page.getByTestId('public-connect-start-btn').click()
    await expect(page.getByTestId('public-connect-ready')).toBeVisible()

    await page.goto('/integrations/connect/used-token')
    await expect(page.getByTestId('public-connect-error')).toBeVisible()
  })
})
