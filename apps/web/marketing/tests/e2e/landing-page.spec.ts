import { test, expect } from '@bgotink/playwright-coverage';
import type { Page } from '@playwright/test';

/**
 * Helper: Pre-load valid consent receipt to dismiss banner.
 * Call before page.goto() in tests that don't need the consent banner.
 */
async function dismissConsentBanner(page: Page): Promise<void> {
  await page.addInitScript(() => {
    localStorage.setItem(
      'pt-consent',
      JSON.stringify({
        consentVersion: 1,
        policyVersion: '2026-07-23',
        timestamp: new Date().toISOString(),
        region: 'EU',
        categories: { necessary: true, analytics: true },
        dnt: false,
        source: 'banner',
      })
    );
  });
}

/**
 * Speculation rules shape with type validation.
 */
interface SpeculationRules {
  prerender?: Array<{
    eagerness?: string;
    [key: string]: unknown;
  }>;
  [key: string]: unknown;
}

/**
 * Parse and validate speculation rules JSON.
 * @param value - Unknown value to parse
 * @returns Validated SpeculationRules object
 * @throws Error if validation fails
 */
function parseSpeculationRules(value: unknown): SpeculationRules {
  if (typeof value !== 'object' || value === null) {
    throw new Error('Invalid speculation rules: expected an object');
  }

  const rules = value as Record<string, unknown>;

  if ('prerender' in rules) {
    if (!Array.isArray(rules.prerender)) {
      throw new Error('Invalid speculation rules: prerender must be an array');
    }
  }

  return rules as SpeculationRules;
}

test.describe('Landing Page - Hero Section', () => {
  test('should display hero section with value proposition', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    // Verify hero section is visible
    const hero = page.locator('section').first();
    await expect(hero).toBeVisible();

    // Verify main heading exists
    const heading = page.locator('h1').first();
    await expect(heading).toBeVisible();
    await expect(heading).not.toBeEmpty();
  });

  test('should display hero with early access messaging', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    // Verify hero sections contain the new messaging (platform integrations were removed)
    const label = page.locator('[data-hero-label]');
    await expect(label).toBeVisible();
    await expect(label).not.toBeEmpty();

    const headline = page.locator('[data-hero-headline]');
    await expect(headline).toBeVisible();
    await expect(headline).not.toBeEmpty();

    const sub = page.locator('[data-hero-sub]');
    await expect(sub).toBeVisible();
    await expect(sub).not.toBeEmpty();
  });
});

test.describe('AGPL source offer', () => {
  test('shows the source for the deployed revision in English and Spanish', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    const englishFooter = page.getByRole('contentinfo');
    const englishSourceLink = englishFooter.getByRole('link', { name: 'Source code' });
    await expect(englishSourceLink).toHaveAttribute(
      'href',
      /https:\/\/github\.com\/dallay\/profiletailors\.com\/commit\/[0-9a-f]{7}/,
    );
    await expect(englishFooter.getByRole('link', { name: 'Terms of Service' })).toHaveAttribute(
      'href',
      '/terms/',
    );

    await page.goto('/es/');

    const spanishFooter = page.getByRole('contentinfo');
    const spanishSourceLink = spanishFooter.getByRole('link', { name: 'Código fuente' });
    await expect(spanishSourceLink).toHaveAttribute(
      'href',
      /https:\/\/github\.com\/dallay\/profiletailors\.com\/commit\/[0-9a-f]{7}/,
    );
    await expect(spanishFooter.getByRole('link', { name: 'Términos del Servicio' })).toHaveAttribute(
      'href',
      '/es/terms/',
    );
  });
});

test.describe('Bilingual Support', () => {
  test('should switch between English and Spanish', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    // The language switcher is an <a> link with an aria-label that contains the visible locale code
    const langSwitcher = page.getByRole('link', { name: /switch to spanish|cambiar a inglés/i });

    // Assert switcher is present
    await expect(langSwitcher.first()).toBeVisible({ timeout: 10_000 });

    await langSwitcher.first().click();

    // Wait for navigation or content change
    await page.waitForLoadState('domcontentloaded');
    const url = page.url();
    expect(url).toBeTruthy();
  });

  test('should load Spanish version directly', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/es');

    // Verify page loaded
    await expect(page.locator('body')).toBeVisible();

    // Check lang attribute
    const htmlLang = await page.getAttribute('html', 'lang');
    expect(htmlLang).toContain('es');
  });

  test('should load English version directly', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    // Verify page loaded
    await expect(page.locator('body')).toBeVisible();

    // Check lang attribute
    const htmlLang = await page.getAttribute('html', 'lang');
    expect(htmlLang).toContain('en');
  });
});

test.describe('Waitlist Form — Hero Container (enabled)', () => {
  test('renders the active waitlist form when WAITLIST_ENABLED=true', async ({ page }: { page: Page }): Promise<void> => {
    await dismissConsentBanner(page);
    await page.goto('/');

    const formContainer = page.locator('[data-hero-form]');
    await expect(formContainer).toBeVisible();

    const form = formContainer.locator('[data-waitlist-form]').first();
    await expect(form).toBeVisible();

    const successMessage = formContainer.locator('[data-waitlist-success]');
    await expect(successMessage).toHaveCount(1);
    await expect(successMessage).toBeHidden();
  });

  test('renders the API base URL as a data attribute', async ({ page }: { page: Page }): Promise<void> => {
    await dismissConsentBanner(page);
    await page.goto('/');

    const form = page.getByRole('form', { name: /early access waitlist form/i }).first();
    await expect(form).toBeVisible();

    const apiBase = await form.getAttribute('data-waitlist-api-base');
    expect(apiBase).toBe(`http://localhost:${process.env.SMP_BACKEND_PORT || '7638'}`);
  });
});

test.describe('Responsive Design', () => {
  test('should be mobile-friendly', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 667 }); // iPhone SE
    await dismissConsentBanner(page);
    await page.goto('/');

    // Verify page is visible and scrollable
    await expect(page.locator('body')).toBeVisible();

    // Check no horizontal overflow
    const bodyWidth = await page.evaluate(() => document.body.scrollWidth);
    const viewportWidth = await page.evaluate(() => window.innerWidth);
    expect(bodyWidth).toBeLessThanOrEqual(viewportWidth);
  });

  test('should adapt to tablet size', async ({ page }) => {
    await page.setViewportSize({ width: 768, height: 1024 }); // iPad
    await dismissConsentBanner(page);
    await page.goto('/');

    await expect(page.locator('body')).toBeVisible();
  });

  test('should work on desktop', async ({ page }) => {
    await page.setViewportSize({ width: 1920, height: 1080 });
    await dismissConsentBanner(page);
    await page.goto('/');

    await expect(page.locator('body')).toBeVisible();
  });
});

test.describe('Accessibility', () => {
  test('should have proper document structure', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    // Check for main landmark
    const main = page.locator('main');
    if (await main.count() > 0) {
      await expect(main).toBeVisible();
    }

    // Check for heading hierarchy
    const h1 = page.locator('h1');
    await expect(h1.first()).toBeVisible();
  });

  test('should have alt text for images', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    const images = page.locator('img');
    const count = await images.count();

    for (let i = 0; i < count; i++) {
      const img = images.nth(i);
      const alt = await img.getAttribute('alt');
      expect(alt).not.toBeNull();
      expect(typeof alt).toBe('string');
    }
  });

  test('should be keyboard navigable', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    // Tab through interactive elements
    await page.keyboard.press('Tab');

    // Check if focus is visible
    const focusedElement = await page.evaluate(() => document.activeElement?.tagName);
    expect(focusedElement).toBeTruthy();
  });
});

test.describe('Demo Workspace', () => {
  test('shows the sample workspace and opens drafts in English', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/');

    await page.locator('a[href="#demo"]').first().click();
    await expect(page).toHaveURL(/#demo$/);

    const demo = page.locator('#demo');
    await expect(demo).toBeVisible();
    await expect(demo.getByText('Sample data — nothing here is published.')).toBeVisible();
    await expect(demo.locator('article')).toHaveCount(3);

    const firstCard = demo.locator('article').first();
    const firstSummary = firstCard.locator('summary');
    const firstBody = firstCard.locator('details p').first();

    await expect(firstBody).toBeHidden();
    await firstSummary.click();
    await expect(firstBody).toBeVisible();
    await expect(firstSummary.getByText('Hide draft')).toBeVisible();
    await firstSummary.click();
    await expect(firstBody).toBeHidden();
    await expect(firstSummary.getByText('View draft')).toBeVisible();
  });

  test('shows the sample workspace and opens drafts in Spanish', async ({ page }) => {
    await dismissConsentBanner(page);
    await page.goto('/es/');

    await page.locator('a[href="#demo"]').first().click();
    await expect(page).toHaveURL(/#demo$/);

    const demo = page.locator('#demo');
    await expect(demo).toBeVisible();
    await expect(demo.getByText('Datos de ejemplo — aquí no se publica nada.')).toBeVisible();
    await expect(demo.locator('article')).toHaveCount(3);

    const firstCard = demo.locator('article').first();
    const firstSummary = firstCard.locator('summary');
    const firstBody = firstCard.locator('details p').first();

    await expect(firstBody).toBeHidden();
    await firstSummary.click();
    await expect(firstBody).toBeVisible();
    await expect(firstSummary.getByText('Ocultar borrador')).toBeVisible();
    await firstSummary.click();
    await expect(firstBody).toBeHidden();
    await expect(firstSummary.getByText('Ver borrador')).toBeVisible();
  });
});

test.describe('Performance', () => {
  test('should load within reasonable time', async ({ page }) => {
    await dismissConsentBanner(page);
    const startTime = Date.now();
    await page.goto('/');
    const loadTime = Date.now() - startTime;

    // Should load in less than 3 seconds
    expect(loadTime).toBeLessThan(3000);
  });

  test('should have no console errors', async ({ page }) => {
    const errors: string[] = [];

    page.on('console', (msg) => {
      if (msg.type() === 'error') {
        errors.push(msg.text());
      }
    });

    await dismissConsentBanner(page);
    await page.goto('/');
    await page.waitForLoadState('networkidle');

    expect(errors).toHaveLength(0);
  });

  test('should include speculationrules script with moderate eagerness', async ({ page }: { page: Page }): Promise<void> => {
    await dismissConsentBanner(page);
    await page.goto('/');

    const script = page.locator('script[type="speculationrules"]');
    await expect(script).toHaveCount(1);

    const content = await script.textContent();
    expect(content).not.toBeNull();
    const rules = parseSpeculationRules(JSON.parse(content || '{}') as unknown);
    expect(rules.prerender).toBeDefined();
    expect(rules.prerender?.[0]?.eagerness).toBe('moderate');

    // Also verify on the Spanish locale page
    await page.goto('/es');
    const esScript = page.locator('script[type="speculationrules"]');
    await expect(esScript).toHaveCount(1);

    const esContent = await esScript.textContent();
    expect(esContent).not.toBeNull();
    const esRules = parseSpeculationRules(JSON.parse(esContent || '{}') as unknown);
    expect(esRules.prerender).toBeDefined();
    expect(esRules.prerender?.[0]?.eagerness).toBe('moderate');
  });
});
