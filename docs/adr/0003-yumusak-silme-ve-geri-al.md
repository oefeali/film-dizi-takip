# ADR-0003: Onay penceresi yerine yumuşak silme ve "Geri al"

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

v1 silmeyi GET isteği ve `confirm()` penceresiyle yapıyordu; bir türü silmek içindeki tüm yapımları sessizce siliyordu.

## Karar

Yapım silme yumuşaktır: `deleted_at` dolar, Hibernate `@SQLRestriction` ile tüm sorgulardan gizlenir; aynı kimlikle geri getirilir; 7 gün sonra zamanlanmış görev kalıcı siler. Arayüzde onay penceresi yoktur; silmeden sonra "Geri al" sunulur (JavaScript'siz de çalışan POST formu). İçinde yapım olan tür silinemez.

## Sonuçlar

- (+) Yanlış tıklama veri kaybı değildir; akış kesilmez.
- (+) Geri gelen yapımın adresi ve kimliği değişmez.
- (−) Çöp kutusundaki kayıtlar 7 gün boyunca veritabanında yer kaplar.
