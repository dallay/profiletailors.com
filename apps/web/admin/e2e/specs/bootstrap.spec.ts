import { expect, test } from '../fixtures/base-test'

test.describe('platform bootstrap recipient flow', () => {
  test('claims the invitation with verified Keycloak identity and current Terms acceptance', async ({
    page,
  }) => {
    let submittedBody: unknown
    let submittedCsrf: string | undefined
    let onboardingClient: string | null = null
    let loginReturnTo: string | null = null
    let onboardingActive = false

    await page.route('**/api/bootstrap/requirements', (route) =>
      route.fulfill({ json: { currentTermsVersion: 'terms-v1.0.0' } }),
    )
    await page.route('**/api/auth/onboarding-session*', async (route) => {
      onboardingClient = new URL(route.request().url()).searchParams.get('client')
      await route.fulfill({
        json: {
          active: onboardingActive,
          registrationId: onboardingActive ? 'pt-admin' : null,
          email: onboardingActive ? 'owner@profiletailors.com' : null,
        },
      })
    })
    await page.route('**/oauth2/authorization/pt-admin**', async (route) => {
      loginReturnTo = new URL(route.request().url()).searchParams.get('returnTo')
      onboardingActive = true
      await route.fulfill({
        status: 302,
        headers: { location: new URL('/bootstrap', page.url()).toString() },
      })
    })
    await page.route('**/api/auth/csrf', (route) =>
      route.fulfill({ json: { token: 'e2e-csrf-token' } }),
    )
    await page.route('**/api/bootstrap/complete', async (route) => {
      submittedBody = route.request().postDataJSON()
      submittedCsrf = route.request().headers()['x-csrf-token']
      await route.fulfill({ status: 202 })
    })

    await page.goto('/bootstrap#one-use-token')

    await expect(page.getByTestId('bootstrap-keycloak-login')).toBeVisible()
    await expect(page).not.toHaveURL(/#one-use-token/)
    await page.getByRole('button', { name: 'Continue with Keycloak' }).click()

    await expect(page.getByTestId('bootstrap-verified-email')).toContainText(
      'owner@profiletailors.com',
    )
    await expect(page.getByTestId('bootstrap-terms-version')).toContainText('terms-v1.0.0')
    await page.getByLabel('I have reviewed and accept the current Terms of Service.').check()
    await page.getByRole('button', { name: 'Complete Platform Setup' }).click()

    await expect(page.getByTestId('bootstrap-complete')).toContainText(
      'Platform owner access is configured',
    )
    await expect(page.getByRole('link', { name: 'Open Admin Dashboard' })).toHaveAttribute(
      'href',
      '/',
    )
    expect(onboardingClient).toBe('pt-admin')
    expect(loginReturnTo).toBe('/bootstrap')
    expect(new URL(page.url()).hash).toBe('')
    expect(submittedCsrf).toBe('e2e-csrf-token')
    expect(submittedBody).toEqual({
      invitationToken: 'one-use-token',
      acceptedTermsVersion: 'terms-v1.0.0',
    })
  })

  test('explains that an invitation link is required when opening /bootstrap without a token', async ({
    page,
  }) => {
    await page.goto('/bootstrap')

    await expect(page.getByRole('alert')).toContainText('one-use bootstrap invitation link')
    await expect(page.getByRole('link', { name: 'Go to Admin Sign In' })).toHaveAttribute(
      'href',
      '/login',
    )
    await expect(page.getByRole('button', { name: 'Complete Platform Setup' })).toHaveCount(0)
    await expect(page.getByRole('button', { name: 'Continue with Keycloak' })).toHaveCount(0)
  })

  test('recovers when the invitation fragment is pasted into the same tab', async ({ page }) => {
    let requirementsRequested = false
    await page.route('**/api/bootstrap/requirements', async (route) => {
      requirementsRequested = true
      await route.fulfill({ json: { currentTermsVersion: 'terms-v1.0.0' } })
    })
    await page.route('**/api/auth/onboarding-session*', (route) =>
      route.fulfill({ json: { active: false, registrationId: null, email: null } }),
    )

    await page.goto('/bootstrap')
    await expect(page.getByRole('alert')).toContainText('one-use bootstrap invitation link')

    await page.evaluate(() => {
      window.location.hash = 'same-tab-token'
    })

    await expect(page.getByRole('button', { name: 'Continue with Keycloak' })).toBeVisible()
    await expect(page).not.toHaveURL(/#same-tab-token/)
    expect(requirementsRequested).toBe(true)
  })
})
