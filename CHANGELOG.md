# Değişiklik günlüğü

Biçim [Keep a Changelog](https://keepachangelog.com/tr/1.1.0/), sürümleme [Anlamsal Sürümleme](https://semver.org/lang/tr/) kurallarına uyar.

## [2.0.0] — 2026-10-14

Ürünün yeniden tasarımı: "Film & Dizi Takip" → **Seans**.

### Eklendi
- Tasarım sistemi v2.0 ([design.md](design.md)): OKLCH token'ları, Fraunces + Geist (kendi sunucumuzda), varsayılan koyu tema, açık tema seçeneği.
- Her yapımın kendi sayfası: sahne bandı, künye, "Senin kaydın" paneli (durum, puan, izleme tarihi, favori, otomatik kaydedilen not).
- Dizilerde **sıradaki bölüm** ve **sezon haritası**; "İzledim" ile bölüm ilerletme.
- **Katalogdan doldur:** diziler TVmaze, filmler Wikipedia/Wikidata; tür önerisi; mükerrer kayıt uyarısı.
- Ana sayfa: "Bu akşam" sahnesi, devam/sıradaki/son izlenenler rafları; "Bu akşam ne izlesem?" önerisi.
- Kütüphane: tek araç çubuğunda süzgeçler, Türkçe karakter duyarsız arama, afiş/liste görünümü, sayfalama.
- Arama paleti (Ctrl/⌘+K, `/`): yapımlar ve komutlar.
- İstatistikler: toplam süre, son 12 ay, puan dağılımı, türler, platformlar, on yıllar, en sevdiklerin.
- Yumuşak silme (7 gün çöp kutusu) ve "Geri al" (Ctrl/⌘+Z dahil); JavaScript olmadan da çalışır.
- JSON API (OpenAPI belgesi `/swagger-ui.html`), RFC 9457 hata gövdeleri.
- Sağlık uçları (`/actuator/health`, liveness/readiness), derleme bilgisi.
- 111 otomatik test (birim, entegrasyon, göç), 33 Playwright E2E senaryosu, JaCoCo kapsam kapısı (%80).
- Belgeler (`docs/`), ADR'ler, CI (GitHub Actions), Dockerfile, Dependabot.

### Değişti
- Spring Boot 3.3.5 → **4.1.1** (Spring 7, Hibernate 7, Jackson 3, Thymeleaf 3.1); Maven Wrapper (3.10).
- Şema yönetimi Flyway'e geçti (V1–V4); Hibernate yalnızca doğrular.
- Platformlar: Amazon Prime → Prime Video, BluTV → HBO Max; Apple TV+, MUBI, tabii, Sinema eklendi.
- Değiştiren tüm işlemler POST/PUT/DELETE; hızlı eylemler sürüm denetimli.
- Örnek veri koddan `seed/media.json`'a taşındı ve zenginleştirildi (künye, sezon haritaları, sahne görselleri).

### Düzeltildi
- İçinde yapım olan tür silinince yapımların sessizce silinmesi (artık engelleniyor).
- Örnek notlardaki bozuk Türkçe karakterler (mevcut veritabanlarında V4 göçüyle).
- v1 kayıtlarının aramada bulunamaması (V3 göçü).

### Güvenlik
- Uygulama varsayılan olarak yalnızca `127.0.0.1` adresinde dinler.
- Katı CSP (satır içi betik/stil yok), çapraz site istek koruması, güvenlik başlıkları.
- Oturum kimliği yalnızca çerezde (`HttpOnly`, `SameSite=Strict`); hata sayfalarında yığın izi yok.

### Kaldırıldı
- Bootstrap ve CDN bağımlılıkları; Google Fonts.
- Depodan telifli görsel içeren eski ekran görüntüleri ve geliştirici araç dosyaları (`.claude/`).

### Lisans
- MIT Lisansı eklendi.

## [1.0.0] — 2026-10-06

Ders projesinin ilk sürümü (taban çizgisi): Spring Boot 3.3.5, Thymeleaf, Bootstrap, H2; film/dizi ve tür yönetimi.

[2.0.0]: https://github.com/oefeali/film-dizi-takip/compare/v1.0.0...v2.0.0
[1.0.0]: https://github.com/oefeali/film-dizi-takip/releases/tag/v1.0.0
