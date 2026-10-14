# 04 · Test planı ve raporu

| | |
| --- | --- |
| **Sürüm** | 2.0.0 |
| **Test tarihi** | 14.10.2026 |
| **Ortam** | Windows 11, Java 17, Maven 3.10 (wrapper), Chrome (Playwright `channel: chrome`) |
| **Sonuç** | ✔ Tüm otomatik testler geçti; kapsam kapısı geçti |

## 1. Strateji

Test piramidi: alan kuralları ve biçimlendiriciler hızlı birim testleriyle, katmanlar arası davranış gerçek uygulama bağlamında MockMvc ile, kullanıcı akışları gerçek tarayıcıda doğrulanır. Harici servislere hiçbir test bağlanmaz.

| Düzey | Araç | Kapsam | Çalıştırma |
| --- | --- | --- | --- |
| Birim (`*Test`) | JUnit 5, AssertJ, Mockito, MockRestServiceServer | `domain`, `util`, `ViewFormatter`, `WebSecurityFilter`, katalog sağlayıcı ve servisi, V4 onarımı | `./mvnw test` |
| Entegrasyon (`*IT`) | `@SpringBootTest` + MockMvc, bellek içi H2 (Flyway V1→V4 + örnek veri) | Tüm sayfalar, form akışları, API, hata kodları, türler, çöp kutusu, katalog API'si | `./mvnw verify` |
| Göç (`SchemaUpgradeIT`) | Flyway API, H2 | v1 verisinin yükseltilmesi ve veritabanı kısıtları | `./mvnw verify` |
| Uçtan uca | Playwright (masaüstü 1440 px + Pixel 7) | Kullanıcı akışları, konsol/CSP hatası, yatay taşma, klavye | `cd e2e && npx playwright test` |
| Görsel ve erişilebilirlik | tasteskill `lint`/`inspect`, Web Interface Guidelines, tarayıcıda kontrast ölçümü | Tasarım kuralları, kontrast, duyarlılık | El ile, her arayüz değişikliğinde |

**Kalıcı kalite kapısı:** JaCoCo, birim + entegrasyon kapsamını birleştirir; `service`, `web`, `api`, `domain` paketlerinin her birinde satır kapsamı %80'in altına düşerse `verify` başarısız olur.

**Yalıtım:** entegrasyon testleri işlem içinde çalışır ve geri alınır. Gerçek kullanımdaki gibi ayrı işlemler gerektiren silme/geri getirme testleri işlemsiz çalışır ve benzersiz başlıklar kullanır.

## 2. Sonuçlar

### 2.1 Birim ve entegrasyon (`./mvnw verify`)

| Grup | Test | Sonuç |
| --- | --- | --- |
| `EpisodeMapTest` | 12 | ✔ |
| `MediaRulesTest` (durum, ilerleme, uzlaştırma) | 15 | ✔ |
| `TextFoldingTest` | 10 | ✔ |
| `ViewFormatterTest` | 18 | ✔ |
| `WebSecurityFilterTest` | 4 | ✔ |
| `TvmazeProviderTest` | 4 | ✔ |
| `CatalogServiceTest` | 4 | ✔ |
| `MojibakeRepairTest` | 2 | ✔ |
| **Birim toplamı** | **69** | **✔** |
| `PagesIT` (14 sayfa + akışlar) | 24 | ✔ |
| `MediaApiIT` | 13 | ✔ |
| `CatalogApiIT` | 3 | ✔ |
| `SchemaUpgradeIT` | 2 | ✔ |
| **Entegrasyon toplamı** | **42** | **✔** |

### 2.2 Kapsam (JaCoCo, satır)

| Paket | Kapsam |
| --- | --- |
| `domain` | %99,1 |
| `repository` | %100 |
| `util` | %96,8 |
| `dto` | %94,4 |
| `service` | %93,4 |
| `web` | %92,4 |
| `entity` | %91,0 |
| `api` | %87,9 (katalog API'si eklendikten sonra; kapı ilk çalıştırmada %74 ile **başarısız** olmuş, eksik test yazılmıştır) |
| `catalog` | %57,9 (Wikipedia sağlayıcısı yalnızca canlı olarak doğrulandı; bkz. §4) |
| `config` | %64,3 |
| **Toplam** | **%82,3** |

### 2.3 Uçtan uca (Playwright)

| Proje | Geçti | Atlandı | Başarısız |
| --- | --- | --- | --- |
| masaüstü (1440 × 900) | 17 | 0 | 0 |
| telefon (Pixel 7) | 16 | 1 (Ctrl+K kısayolu; telefonda klavye yok) | 0 |

Senaryolar: 8 sayfanın sorunsuz açılması (tek h1, yatay taşma yok, konsol hatası yok), 404 sayfası, atlama bağlantısı; elle yapım ekleme (hata özetine odak, canlı önizleme), dizide "İzledim" + sezon haritası + Geri al + yeniden yüklemede kalıcılık, kütüphanede durum döngüsü ve süzgeçten çıkış, arama paleti, silme ve geri getirme, tema seçiminin kalıcılığı.

## 3. Bulunan ve düzeltilen hatalar

Test ve denetim sırasında bulunan, düzeltilen ve gerekirse teste bağlanan hatalar:

| # | Hata | Bulan | Düzeltme |
| --- | --- | --- | --- |
| 1 | Kart, ilerleme ve istatistik şablonları yarıda kesiliyordu (`ERR_INCOMPLETE_CHUNKED_ENCODING`): Thymeleaf 3.1 kısıtlı modu, adres/`data-*`/`aria-*` özniteliklerinde bean çağrısını yasaklıyor | Tarayıcı | Çağrılar `th:with` değişkenlerine alındı; `PagesIT.rendersPage` her sayfanın `</html>` ile bittiğini doğruluyor |
| 2 | Form betiği hiç çalışmıyordu: formdaki `name="id"` gizli alanı `form.id` özelliğini gölgeliyordu | Tarayıcı | `form.matches('#media-form')`; E2E önizleme denetimi |
| 3 | Yönlendirme adreslerine `;jsessionid=` ekleniyordu | Tarayıcı | Oturum takibi yalnızca çerez; `HttpOnly`, `SameSite=Strict` |
| 4 | v1'den gelen kayıtlar arama paletinde bulunamıyordu (`search_text` boş) | Tarayıcı | V3 Java göçü; `SchemaUpgradeIT` |
| 5 | Örnek notlarda bozuk Türkçe karakter ("mÃ¼ziÄŸi") | Ekran görüntüsü | Örnek veri onarıldı; mevcut veritabanları için V4 göçü; `MojibakeRepairTest` |
| 6 | Yükseltilmiş veritabanında 34 yapım "Diğer" platformda görünüyordu | İstatistik sayfası | Zenginleştirme sürüm 2: belirsiz platform örnek veriden tamamlanır (yalnızca boş alanlar) |
| 7 | Telefonda menüdeki "ekle" simgesi görünmüyordu (`.btn` dolgusu kazanıyordu) | Ekran görüntüsü | Seçici özgüllüğü artırıldı |
| 8 | Telefonda uzun başlık sözcük ortasından bölünüyordu ("Mandaloria‑n") | tasteskill `inspect` | Başlık menü sütununa da uzanıyor; heceleme kaldırıldı |
| 9 | Açık temada kehribar zemine 4,0:1; "Ctrl K" ipucu 3,7:1 | Tarayıcıda kontrast ölçümü | Token düzeltildi (6,1:1 ve muted) |
| 10 | H2 2.4, CHECK kısıtlarını oluşturan oturuma bağlı tutuyor; havuzsuz bağlantıda "database closed" | `SchemaUpgradeIT` | Uygulama havuz kullandığı için üretimi etkilemez; test tek bağlantıyla yazıldı ve açıklandı |

## 4. Bilinen sınırlamalar ve kabul edilen riskler

- `WikipediaFilmProvider` için ağsız birim testi yoktur; canlı olarak (Inception → Türkçe özet, yönetmen, oyuncular) doğrulanmıştır. Sonraki sürümde sahte sunucu testi yazılacaktır.
- E2E testleri Windows + Chrome üzerinde koşturuldu; CI'da Linux + Playwright Chromium kullanılır.
- tasteskill `inspect` çıktısındaki "video yok", "hareket katmanı" ve "en az dört fotoğraf" bulguları pazarlama sitelerine yöneliktir; bir uygulama arayüzü için **bilinçli olarak uygulanmadı**. Gerekçeler [incelemeler/durum.md](incelemeler/durum.md) dosyasındadır.

## 5. Yeniden çalıştırma

```bash
./mvnw verify                      # birim + entegrasyon + kapsam kapısı; rapor: target/site/jacoco/index.html
cd e2e && npm ci && npx playwright test   # sunucuyu "e2e" profiliyle kendisi başlatır
```
