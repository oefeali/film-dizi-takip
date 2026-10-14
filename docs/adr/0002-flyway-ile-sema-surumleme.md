# ADR-0002: Şema yönetimi Flyway ile, `ddl-auto=validate`

- **Durum:** Kabul edildi
- **Tarih:** 2026-10-13

## Bağlam

v1.0.0 şemayı Hibernate `ddl-auto=update` ile üretiyordu: değişiklikler izlenemiyor, ENUM sütunları yeni değer eklemeyi zorlaştırıyor, veri dönüşümü yapılamıyordu. Kullanıcıların v1 veritabanı korunmalıydı.

## Karar

Şema Flyway ile sürümlenir. V1, gerçek bir v1 veritabanından `SCRIPT NODATA` ile çıkarılan birebir şemadır; mevcut veritabanlarında `baseline-on-migrate` ile taban çizgisi sayılır. Hibernate yalnızca doğrular (`validate`). Türkçe katlama gibi SQL ile yapılamayan veri dönüşümleri Java göçleriyle (V3, V4) yapılır. Yayımlanmış göç dosyası değiştirilmez.

## Sonuçlar

- (+) v1'den yükseltme kayıpsız ve test edilebilir (`SchemaUpgradeIT`).
- (+) Tutarlılık kuralları CHECK kısıtlarıyla veritabanında da korunur.
- (−) Her şema değişikliği yeni bir göç dosyası ister.
