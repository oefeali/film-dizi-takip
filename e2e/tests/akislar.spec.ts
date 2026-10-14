import { test, expect, settle, isMobile } from './fixtures';

/**
 * Kullanıcı akışları (gerçek tarayıcı, gerçek sunucu, "e2e" profili: her çalıştırmada temiz bellek içi veritabanı).
 * Başlıklar çalıştırmaya özgüdür; iki proje (masaüstü/telefon) aynı veritabanını paylaşsa da çakışmaz.
 */
const unique = (prefix: string) => `${prefix} ${Date.now().toString(36)}`;

test.describe('Yapım ekleme', () => {
  test('Elle film eklenir, sayfası açılır ve kütüphanede aranır', async ({ page }) => {
    const title = unique('Ahlat Ağacı');
    await page.goto('/media/new');

    // Boş gönderim: hata özeti odak alır, alanlar işaretlenir
    await page.getByRole('button', { name: 'Kütüphaneye ekle' }).click();
    const summary = page.getByRole('alert').filter({ hasText: 'Kaydetmeden önce düzeltilmesi gerekenler' });
    await expect(summary).toBeVisible();
    await expect(summary).toBeFocused();
    await expect(page.getByLabel('Başlık')).toHaveAttribute('aria-invalid', 'true');

    await page.getByLabel('Başlık').fill(title);
    await page.getByLabel('Tür', { exact: true }).selectOption({ label: 'Drama' });
    await page.getByLabel('Yıl').fill('2018');
    await page.getByLabel('Platform').selectOption({ label: 'MUBI' });
    await page.locator('.seg__item', { hasText: 'İzlendi' }).first().click();
    await page.getByRole('radio', { name: '9 puan' }).check({ force: true });

    // Canlı önizleme formla birlikte değişir (masaüstünde görünür)
    if (!isMobile(page)) {
      await expect(page.locator('#preview-title')).toHaveText(title);
      await expect(page.locator('#preview-meta')).toHaveText('2018 · MUBI');
    }

    await page.getByRole('button', { name: 'Kütüphaneye ekle' }).click();
    await expect(page).toHaveURL(/\/media\/\d+$/);
    await expect(page.getByRole('heading', { level: 1 })).toHaveText(title);
    await expect(page.getByRole('status').filter({ hasText: 'kütüphaneye eklendi' })).toBeVisible();
    await expect(page.locator('#rating-value')).toHaveText('9');

    await page.goto('/media?q=' + encodeURIComponent(title.toLocaleLowerCase('tr-TR')));
    await expect(page.locator('.card__title', { hasText: title })).toBeVisible();
  });
});

test.describe('Hızlı eylemler', () => {
  test('Dizide "İzledim" sıradaki bölümü ilerletir; sezon haritası ve Geri al çalışır', async ({ page }) => {
    const title = unique('Harita');
    await page.goto('/media/new?type=DIZI');
    await page.getByLabel('Başlık').fill(title);
    await page.getByLabel('Tür', { exact: true }).selectOption({ label: 'Drama' });
    await page.getByText('Künye ve görseller').click();
    await page.getByLabel('Sezon başına bölüm').fill('3,2');
    await page.getByRole('button', { name: 'Kütüphaneye ekle' }).click();
    await expect(page).toHaveURL(/\/media\/\d+$/);

    const next = page.locator('.episodes [data-next-label]');
    await expect(next).toHaveText('1. sezon, 1. bölüm');

    await page.locator('.episodes').getByRole('button', { name: /İzledim/ }).click();
    await expect(next).toHaveText('1. sezon, 2. bölüm');
    await expect(page.getByRole('radio', { name: 'İzleniyor' })).toBeChecked();

    // Sezon haritası: 2. sezonun 1. bölümüne kadar izledim → Geri al bildirimi
    await page.getByRole('button', { name: '2. sezon, 1. bölüm' }).click();
    await expect(next).toHaveText('2. sezon, 2. bölüm');
    const undo = page.getByRole('button', { name: 'Geri al', exact: true });
    await expect(undo).toBeVisible();
    await undo.click();
    await expect(next).toHaveText('1. sezon, 2. bölüm');

    // Sayfa yenilenince sunucudaki durum aynı
    await page.reload();
    await expect(next).toHaveText('1. sezon, 2. bölüm');
  });

  test('Kütüphane kartında durum düğmesi döngüsel ilerler ve kalıcıdır', async ({ page }) => {
    await page.goto('/media?status=IZLENECEK');
    await settle(page);
    const card = page.locator('#library-grid .card').first();
    const title = (await card.getAttribute('data-title'))!;
    await card.getByRole('button', { name: /durumu değiştir/ }).click();

    // "İzlenecek" süzgecinden çıkan kart gizlenir ve Geri al sunulur
    await expect(page.locator(`#library-grid .card[data-title="${title}"]`)).toBeHidden();
    await expect(page.getByRole('button', { name: 'Geri al', exact: true })).toBeVisible();

    await page.goto('/media?status=IZLENIYOR&q=' + encodeURIComponent(title));
    await expect(page.locator(`.card[data-title="${title}"]`)).toBeVisible();
  });
});

test.describe('Arama paleti', () => {
  test('Ctrl+K ile açılır, yazınca bulur, Enter ile yapıma gider', async ({ page }) => {
    test.skip(isMobile(page), 'Klavye kısayolu masaüstü için');
    await page.goto('/');
    await page.keyboard.press('Control+k');
    const input = page.getByRole('combobox', { name: /ara/i });
    await expect(input).toBeFocused();
    await input.fill('interstel');
    await expect(page.getByRole('option', { name: /Interstellar/ })).toBeVisible();
    await page.keyboard.press('Enter');
    await expect(page.getByRole('heading', { level: 1 })).toHaveText('Interstellar');
  });

  test('Türkçe karakter duyarsızdır ve komutları da listeler', async ({ page }) => {
    await page.goto('/');
    await page.locator('[data-open-palette]').first().click();
    await page.getByRole('combobox', { name: /ara/i }).fill('istatistik');
    await expect(page.getByRole('option', { name: /İstatistikler/ })).toBeVisible();
    await page.keyboard.press('Escape');
    await page.keyboard.press('Escape');
    await expect(page.getByRole('dialog', { name: 'Arama ve komutlar' })).toBeHidden();
  });
});

test.describe('Silme', () => {
  test('Silinen yapım kütüphaneden "Geri al" ile aynı haliyle döner', async ({ page }) => {
    const title = unique('Silinecek');
    await page.goto('/media/new');
    await page.getByLabel('Başlık').fill(title);
    await page.getByLabel('Tür', { exact: true }).selectOption({ label: 'Komedi' });
    await page.getByRole('button', { name: 'Kütüphaneye ekle' }).click();
    await expect(page).toHaveURL(/\/media\/\d+$/);
    const url = page.url();

    await page.locator('.detail__menu > summary').click();   // <summary>: rolü tarayıcıya göre değişir
    await page.getByRole('button', { name: 'Sil' }).click();
    await expect(page).toHaveURL(/\/media$/);
    await expect(page.getByRole('status').filter({ hasText: `“${title}” silindi.` })).toBeVisible();

    await page.getByRole('button', { name: 'Geri al', exact: true }).click();
    await expect(page).toHaveURL(url);
    await expect(page.getByRole('heading', { level: 1 })).toHaveText(title);
  });
});

test.describe('Tema', () => {
  test('Varsayılan koyu; açık tema seçimi sayfalar arasında korunur', async ({ page }) => {
    await page.goto('/');
    await expect(page.locator('html')).not.toHaveAttribute('data-theme', 'light');
    if (isMobile(page)) {
      await page.getByRole('button', { name: 'Menüyü aç' }).click();
      await page.locator('#nav-sheet [data-theme-toggle]').click();
    } else {
      await page.locator('.nav__theme').click();
    }
    await expect(page.locator('html')).toHaveAttribute('data-theme', 'light');
    await page.goto('/stats');
    await expect(page.locator('html')).toHaveAttribute('data-theme', 'light');
  });
});
