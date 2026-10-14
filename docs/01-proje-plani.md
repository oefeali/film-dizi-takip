# 01 · Proje planı ve durum

| | |
| --- | --- |
| **Ürün** | Seans: kişisel film ve dizi günlüğü |
| **Sürüm** | 2.0.0 |
| **Belge sahibi** | Proje ekibi |
| **Son güncelleme** | 14.10.2026 |
| **Durum** | Sürüm 2.0.0 tamamlandı; bakım aşamasında |

Bu belge projenin yazılım geliştirme yaşam döngüsü (SDLC) boyunca nasıl yürütüldüğünü, hangi kararların hangi gerekçeyle alındığını ve şu anki durumu özetler. İlk planlama belgesi değiştirilmeden [arsiv/yol-haritasi-v1.md](arsiv/yol-haritasi-v1.md) altında saklanır.

---

## 1. Amaç ve kapsam

**Amaç:** Bir ders projesi olarak başlayan film/dizi takip uygulamasını; görünümü, güvenliği, veri bütünlüğü, test edilebilirliği ve belgelemesiyle bir şirket içi ürün standardına taşımak.

**Kapsam içi:** arayüzün baştan tasarımı (tasarım sistemi), veri modelinin zenginleştirilmesi (yıl, süre, künye, sezon haritası, not, izleme tarihi), şema göçleri, çöp kutusu ve geri alma, katalogdan ekleme (TVmaze ve Wikipedia/Wikidata), testler, belgeler, CI ve paketleme.

**Kapsam dışı:** kullanıcı hesapları ve kimlik doğrulama (tek kullanıcılı, yerel uygulama), sosyal özellikler, öneri algoritması, mobil uygulama. Bkz. [02-gereksinimler.md §5](02-gereksinimler.md#5-kapsam-dışı).

## 2. Yaşam döngüsü ve aşama çıktıları

| # | Aşama | Çıktı | Durum |
| --- | --- | --- | --- |
| 0 | Keşif | Mevcut sistemin denetimi (11 bulgu), yedek (`_yedek/`), taban çizgisi etiketi `v1.0.0` | ✔ |
| 1 | Gereksinim | [02-gereksinimler.md](02-gereksinimler.md): 17 kullanıcı hikâyesi, işlevsel ve işlevsel olmayan gereksinimler | ✔ |
| 2 | Planlama | Bu belge: aşamalar, riskler, "bitti" tanımı | ✔ |
| 3 | Tasarım | [design.md](../design.md) (tasarım sistemi v2.0), [03-mimari.md](03-mimari.md), [ADR'ler](adr/) | ✔ |
| 4 | Geliştirme | 4 iş paketi: altyapı, alan modeli, arayüz, katalog | ✔ |
| 5 | Test ve kalite | [04-test-plani-ve-raporu.md](04-test-plani-ve-raporu.md): 111 otomatik test + 33 E2E senaryo; 3 bağımsız inceleme | ✔ |
| 6 | Yayın | [05-dagitim-ve-isletim.md](05-dagitim-ve-isletim.md), Docker imajı, CI, `v2.0.0` etiketi | ✔ |
| 7 | Bakım | [CHANGELOG](../CHANGELOG.md), §6 yedek liste | Sürüyor |

## 3. Bağımsız incelemeler (kalite kapıları)

Geliştirmeye başlamadan önce mevcut sistem, birbirinden bağımsız üç inceleme ile değerlendirildi. Raporların tamamı [incelemeler/](incelemeler/) altındadır; bulguların kapanış durumu [incelemeler/durum.md](incelemeler/durum.md) dosyasındadır.

| İnceleme | Yöntem | Bulgu | Önemli olanlar |
| --- | --- | --- | --- |
| Arayüz kılavuz denetimi | Vercel Web Interface Guidelines | 74 (2 kritik, 14 önemli) | Hover ile görünen eylemler, okla kayıt yapan radyo grupları, odak yönetimi |
| Arka uç kod incelemesi | Kıdemli geliştirici incelemesi | 35 (1 kritik) | Uygulama tüm ağa açıktı; çapraz site istek koruması yoktu; eşzamanlılık |
| Tasarım eleştirisi | Hallmark + tasteskill rubriği | Sayfa puanları 4,9–6,1 / 10 | Krem + hardal "yapay zekâ" paleti, 4 satırlı kart, ayar paneli gibi detay sayfası |

## 4. İş paketleri

| İP | İçerik | Ana çıktılar |
| --- | --- | --- |
| İP-1 Altyapı | Spring Boot 3.3 → 4.1, Maven Wrapper, Flyway (V1–V4), JaCoCo kapısı, güvenlik filtresi | `pom.xml`, `db/migration`, `WebSecurityFilter` |
| İP-2 Alan modeli | Tutarlılık kuralları tek sınıfta, sezon haritası, çöp kutusu, iyimser kilit, "Geri al" | `MediaRules`, `EpisodeMap`, `MediaService` |
| İP-3 Arayüz | Tasarım sistemi v2.0, 9 sayfa, ilerici iyileştirme (JS'siz çalışır), katı CSP | `design.md`, `static/css`, `templates` |
| İP-4 Katalog | TVmaze (dizi), Wikipedia + Wikidata (film), tür önerisi, mükerrer uyarısı | `catalog/` paketi, `/api/catalog/*` |

## 5. Risk kaydı

| Risk | Olasılık | Etki | Önlem | Durum |
| --- | --- | --- | --- | --- |
| v1 verisinin yükseltmede bozulması | Orta | Yüksek | V1 şeması gerçek veritabanından çıkarıldı; `baseline-on-migrate`; göç testi (`SchemaUpgradeIT`) | Kapandı |
| Harici katalog servislerinin erişilemez olması | Yüksek | Düşük | 3 sn/6 sn zaman aşımı; 503 + "elle doldur" mesajı; özellik kapatılabilir | Kapandı |
| Yapay zekâ görünümlü arayüz | Yüksek | Orta | Hallmark/tasteskill denetimleri, ölçülen kontrast, ekran görüntüsüyle inceleme | Kapandı |
| Thymeleaf 3.1 kısıtlı ifade modu | Orta | Yüksek | Bean çağrıları `th:with` ile değişkene alındı; tüm sayfalar testte işleniyor | Kapandı |
| OneDrive klasöründe `target/` kilitlenmesi | Orta | Düşük | `mvn clean` başarısızsa ilgili dosyalar elle silinir (bkz. işletim belgesi) | İzleniyor |
| Tek geliştirici, tek makine | Yüksek | Orta | Git geçmişi, CI, belgeler, Docker imajı | İzleniyor |

## 6. "Bitti" tanımı

Bir iş "bitti" sayılmadan önce:

1. `./mvnw verify` yeşil: birim + entegrasyon testleri ve JaCoCo kapısı (`service`, `web`, `api`, `domain` paketlerinde satır kapsamı ≥ %80).
2. Arayüz değişikliğinde `e2e/` Playwright senaryoları masaüstü ve telefon projelerinde yeşil.
3. 1440 ve 390 px'te ekran görüntüsüyle kontrol; yatay taşma yok; konsolda hata ve CSP ihlali yok.
4. Yeni şema değişikliği yeni bir Flyway göçüyle yapılır; yayımlanmış göç dosyası değiştirilmez.
5. Kullanıcıya görünen her metin Türkçe, diakritikli ve [design.md](../design.md) "Copy voice" kurallarına uygun.
6. CHANGELOG güncellendi.

## 7. Yedek liste (sonraki sürümler)

| Öncelik | Konu | Not |
| --- | --- | --- |
| Should | JSON dışa/içe aktarma (US-16) | Yedekleme kolaylığı |
| Should | Silinenler sayfası (çöp kutusunu listeleme) | Şu an yalnızca hemen "Geri al" ve 7 günlük saklama var |
| Could | TMDB entegrasyonu | API anahtarı gerektirir; Türkçe özet ve afiş kalitesi |
| Could | Birden çok izleme (yeniden izleme günlüğü) | Veri modeli değişikliği gerektirir |
| Could | PostgreSQL profili | Çok kullanıcılı/sunucu kurulumu için |

## 8. İlerleme günlüğü

| Tarih | Olay |
| --- | --- |
| 06.10.2026 | Keşif ve denetim; `v1.0.0` taban çizgisi; ilk yol haritası |
| 13.10.2026 | Üç bağımsız inceleme; tasarım sistemi v2.0; Boot 4.1 + Flyway; çöp kutusu; katalog |
| 14.10.2026 | Arayüzün yeniden yazımı tamamlandı; V3/V4 veri göçleri; 111 otomatik test, 33 E2E senaryo; denetim düzeltmeleri; belgeler, CI, Docker; `v2.0.0` |
