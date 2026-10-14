# ADR-0007: Varsayılan koyu tema ve token tabanlı tasarım sistemi

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

v1 Bootstrap ile kırmızı/siyah bir "Netflix kopyası" görünümündeydi. İlk yeniden tasarım taslağı bağımsız tasarım eleştirisinde 10 üzerinden 4,9–6,1 aldı; açık temanın krem zemin + hardal vurgu ikilisi bilinen bir "yapay zekâ işi" işaretiydi.

## Karar

Bootstrap kaldırıldı. Tüm renk, yazı, boşluk ve hareket değerleri `tokens.css` içinde OKLCH token'ları olarak tanımlanır; diğer CSS yalnızca `var(--…)` kullanır. Ürün kimliği "gece seansı": varsayılan tema her zaman koyu, tek vurgu kehribar; açık tema yalnızca kullanıcı seçerse ve nötr taş zeminle. Kontrast değerleri tarayıcıda ölçülüp [design.md](../../design.md) içine yazılır.

## Sonuçlar

- (+) Tutarlı, ayırt edici bir görünüm; tek yerden tema değişikliği.
- (+) Kontrast iki temada da WCAG AA'yı geçer (ölçüldü).
- (−) İşletim sistemi açık temadaysa uygulama yine koyu açılır (bilinçli ürün kararı).
