import { expect, test } from '@playwright/test'

test.describe('Public Publication Preview @frontend @preview', () => {
  test('renders read-only preview without login and handles expired links gracefully', async ({
    page,
  }) => {
    await page.route(/\/api\/public\/previews\/valid-token-abc$/, async (route) => {
      await route.fulfill({
        status: 200,
        headers: { 'content-type': 'application/vnd.api.v1+json' },
        body: JSON.stringify({
          provider: 'LINKEDIN',
          title: 'Q3 Roadmap Announcement',
          bodyText: 'Excited to share our Q3 roadmap with the community.',
          status: 'SCHEDULED',
          scheduledFor: '2026-07-08T09:00:00Z',
          expiresAt: '2026-07-15T09:00:00Z',
        }),
      })
    })

    await page.route(/\/api\/public\/previews\/expired-token-xyz$/, async (route) => {
      await route.fulfill({
        status: 404,
        headers: { 'content-type': 'application/problem+json' },
        body: JSON.stringify({ title: 'Publication not found', status: 404 }),
      })
    })

    await page.goto('/p/valid-token-abc')
    await expect(page.getByTestId('public-preview-card')).toBeVisible()
    await expect(page.getByText('Q3 Roadmap Announcement')).toBeVisible()
    await expect(
      page.getByText('Excited to share our Q3 roadmap with the community.'),
    ).toBeVisible()
    await expect(page.getByTestId('public-preview-provider')).toContainText('LINKEDIN')

    await page.goto('/p/expired-token-xyz')
    await expect(page.getByTestId('public-preview-error')).toBeVisible()
  })
})
