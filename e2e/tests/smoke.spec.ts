import { test, expect, settle, horizontalOverflow } from './fixtures';

/** Her sayfa: açılır, tek h1 vardır, yatay taşma yoktur, konsolda hata yoktur (fixtures). */
const pages: Array<[string, string, RegExp]> = [
  ['Ana sayfa', '/', /, \d{1,2} /],
  ['Kütüphane', '/media', /Kütüphane/],
  ['Liste görünümü', '/media?view=LIST&status=IZLENDI', /Kütüphane/],
  ['Diziler', '/media/series', /Diziler/],
  ['Yapım ekle', '/media/new', /Yapım ekle/],
  ['Türler', '/categories', /Türler/],
  ['Yeni tür', '/categories/new', /Yeni tür/],
  ['İstatistikler', '/stats', /İstatistikler/],
];

for (const [name, url, heading] of pages) {
  test(`${name} sayfası sorunsuz açılır`, async ({ page }) => {
    const response = await page.goto(url);
    expect(response?.status()).toBe(200);
    await settle(page);
    await expect(page.getByRole('heading', { level: 1 })).toHaveCount(1);
    await expect(page.getByRole('heading', { level: 1 })).toHaveText(heading);
    expect(await horizontalOverflow(page)).toBeLessThanOrEqual(0);
  });
}

test('Olmayan sayfa anlaşılır bir 404 gösterir', async ({ page, consoleErrors }) => {
  const response = await page.goto('/media/999999');
  expect(response?.status()).toBe(404);
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Sayfa bulunamadı');
  await expect(page.getByRole('link', { name: 'Ana sayfaya dön' })).toBeVisible();
  consoleErrors.length = 0;   // 404 yanıtının kendisi konsola "failed to load resource" yazar: beklenen
});

test('İlk Tab "İçeriğe geç" bağlantısına gider', async ({ page }) => {
  await page.goto('/');
  await page.keyboard.press('Tab');
  await expect(page.getByRole('link', { name: 'İçeriğe geç' })).toBeFocused();
});
