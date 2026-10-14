# ADR-0004: İyimser kilit ve sürüm denetimli "Geri al"

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

Hızlı eylemler sayfa yenilenmeden yapılır ve geri alınabilir. Aynı yapım iki sekmede açık olabilir; geri alma, arada yapılmış başka bir değişikliği ezmemelidir.

## Karar

`Media` varlığı `@Version` taşır. Her hızlı eylem `{before, after}` döner; istemci "Geri al" için `before` durumunu ve `after.version` değerini gönderir. Sürüm değiştiyse 409 `STALE_STATE`. Form kaydı da gizli `version` alanıyla aynı denetimden geçer.

## Sonuçlar

- (+) Sessiz veri ezilmesi olmaz; kullanıcı ne olduğunu Türkçe bir mesajla öğrenir.
- (−) Nadiren "sayfayı yenile" demek gerekir.
