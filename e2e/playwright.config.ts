import { defineConfig, devices } from '@playwright/test';

/**
 * Seans E2E yapılandırması.
 *
 * Uygulama, testler için "e2e" profiliyle (bellek içi H2 + örnek veri) kendiliğinden başlatılır;
 * her çalıştırma temiz veriyle başlar. Zaten çalışan bir sunucuya karşı koşturmak için:
 *   SEANS_BASE_URL=http://localhost:8080 npx playwright test
 *
 * Tarayıcı: makinede kurulu Chrome (channel: 'chrome'); CI'da Playwright'ın Chromium'u kullanılır.
 */
const PORT = Number(process.env.SEANS_PORT ?? 8181);
// 127.0.0.1: sunucu varsayılan olarak yalnızca IPv4 geri döngüde dinler (localhost bazı sistemlerde ::1'e çözülür)
const baseURL = process.env.SEANS_BASE_URL ?? `http://127.0.0.1:${PORT}`;
const isWindows = process.platform === 'win32';
const channel = process.env.CI ? undefined : 'chrome';

export default defineConfig({
  testDir: './tests',
  fullyParallel: false,          // tek bir veritabanı paylaşılır: senaryolar sırayla koşar
  workers: 1,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  reporter: process.env.CI ? [['github'], ['html', { open: 'never' }]] : [['list'], ['html', { open: 'never' }]],
  timeout: 30_000,
  expect: { timeout: 5_000 },

  use: {
    baseURL,
    locale: 'tr-TR',
    timezoneId: 'Europe/Istanbul',
    colorScheme: 'dark',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
  },

  projects: [
    { name: 'masaustu', use: { ...devices['Desktop Chrome'], channel, viewport: { width: 1440, height: 900 } } },
    { name: 'telefon', use: { ...devices['Pixel 7'], channel } },
  ],

  webServer: process.env.SEANS_BASE_URL ? undefined : {
    command: `${isWindows ? '.\\mvnw.cmd' : './mvnw'} -B -ntp -q spring-boot:run -Dspring-boot.run.profiles=e2e -Dspring-boot.run.arguments=--server.port=${PORT}`,
    cwd: '..',
    url: `${baseURL}/actuator/health`,
    timeout: 180_000,
    reuseExistingServer: !process.env.CI,
    stdout: 'ignore',
    stderr: 'pipe',
  },
});
