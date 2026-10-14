import { test as base, expect, type Page } from '@playwright/test';

/**
 * Ortak düzenek: her testte tarayıcı konsolundaki hatalar ve CSP ihlalleri toplanır; test sonunda
 * hiç hata olmadığı doğrulanır. Böylece "sayfa açılıyor ama betik kırık" durumu gözden kaçmaz.
 */
export const test = base.extend<{ consoleErrors: string[] }>({
  consoleErrors: [async ({ page }, use) => {
    const errors: string[] = [];
    page.on('console', (msg) => {
      if (msg.type() === 'error') errors.push(msg.text());
    });
    page.on('pageerror', (err) => errors.push(err.message));
    await use(errors);
    expect(errors, 'Tarayıcı konsolunda hata olmamalı').toEqual([]);
  }, { auto: true }],
});

export { expect };

/** Sayfa açılış animasyonu bitsin, ağ sakinleşsin. */
export async function settle(page: Page) {
  await page.waitForLoadState('networkidle');
}

/** Yatay taşma yok mu? (design.md: 320–1440 px arası yatay kaydırma olmaz) */
export async function horizontalOverflow(page: Page): Promise<number> {
  return page.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
}

export const isMobile = (page: Page) => (page.viewportSize()?.width ?? 1440) < 768;
