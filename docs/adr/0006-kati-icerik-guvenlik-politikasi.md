# ADR-0006: Katı içerik güvenlik politikası (CSP), satır içi kod yok

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

İlerleme çubukları ve grafikler yüzdeye bağlı genişlik ister; bunun kolay yolu satır içi `style` özniteliğidir. Bu ise `style-src 'unsafe-inline'` gerektirir.

## Karar

CSP: `default-src 'self'; script-src 'self'; style-src 'self'; font-src 'self'; img-src 'self' data: https:`. Satır içi betik, stil ya da olay özniteliği kullanılmaz. Yüzdeler `data-p="0…100"` özniteliğiyle verilir; üretilmiş `percent.css` bunu `--p` özel özelliğine çevirir. Yazı tipleri kendi sunucumuzdan sunulur (Google Fonts yok).

## Sonuçlar

- (+) XSS'e karşı derinlemesine savunma; üçüncü taraflara IP sızmaz.
- (+) `PagesIT.noInlineCode` testi kuralı korur.
- (−) Yüzdeler tam sayıya yuvarlanır (görsel olarak fark edilmez).
