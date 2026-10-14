# İnceleme bulgularının kapanış durumu

Üç bağımsız inceleme, yeniden tasarımın **ilk taslağı** (`576af56`) üzerinde yapıldı. Raporlar olduğu gibi saklanır; bu belge her raporun öncelikli bulgularının sürüm 2.0.0'daki durumunu gösterir. Satır numaraları taslağa aittir.

- [Arka uç kod incelemesi](arka-uc-kod-incelemesi.md): 35 bulgu
- [Arayüz kılavuz denetimi](arayuz-kilavuz-denetimi.md) (Vercel Web Interface Guidelines): 74 bulgu
- [Tasarım eleştirisi](tasarim-elestirisi.md) (Hallmark + tasteskill rubriği): sayfa puanları 4,9–6,1 / 10

**Durum anahtarı:** ✔ kapandı · ◐ kısmen · ✖ bilinçli olarak uygulanmadı (gerekçeli) · ⧗ yedek listede

## 1. Arka uç (kritik ve önemli bulguların tamamı)

| Kod | Bulgu | Durum | Nasıl |
| --- | --- | --- | --- |
| B-01 | Uygulama tüm ağ arayüzlerinde dinliyor | ✔ | Varsayılan `127.0.0.1`; ağa açmak açık ayar (`SEANS_ADDRESS`) |
| B-02 | API doğrulama hataları 500 | ✔ | `ApiExceptionHandler` (`ResponseEntityExceptionHandler`) → 400 `VALIDATION`; `MediaApiIT.Errors` |
| B-03 | HTML hata yöneticisi REST'e de uygulanıyor | ✔ | İki yönetici paketle sınırlı (`basePackageClasses`) |
| B-04 | `restore-deleted` doğrulamasız, idempotent değil | ✔ | Yerine yumuşak silme + `undelete` (aynı kimlik, tekrar çağrısı zararsız) |
| B-05 | "Geri al" körlemesine üzerine yazıyor | ✔ | Sürüm denetimli `restore`; 409 `STALE_STATE`; `MediaApiIT.Undo` |
| B-06 | İyimser kilit yok | ✔ | `@Version`; form da sürüm denetimli; `PagesIT.rejectsStaleForm` |
| B-07 | `Sec-Fetch-Site` koruması delikli | ✔ | Başlık yoksa `Origin` denetimi; JSON uçlarında `consumes`; `WebSecurityFilterTest` |
| B-08 | Değişmezler üç yerde farklı | ✔ | Tek sınıf: `MediaRules`; `MediaRulesTest` (15 senaryo) |
| B-09 | Örnek veri kullanıcı afişini eziyor | ✔ | Zenginleştirme yalnızca boş alanlara, sürümlü ve tek seferlik |
| B-10 | Kütüphane boşaltılınca örnek veri geri geliyor | ✔ | `app_meta.seed.done` |
| B-11 | H2 ENUM sütunları | ✔ | Flyway V2: metin sütunu + CHECK kısıtı |
| B-12 | Boot 4.1 yükseltme noktaları | ✔ | Yükseltildi (Jackson 3, Hibernate 7, Spring 7) |
| B-13 | Hiç test yok | ✔ | 111 otomatik test + 33 E2E; kapsam kapısı |
| B-14…B-35 | Küçük bulgular | ✔ (çoğu) | Ör. B-28 bozuk karakterler → V4 göçü; B-32 yalnız noktalama araması; B-33 vekil çiftleri → `ViewFormatterTest.initial` |

## 2. Arayüz kılavuz denetimi ("en önemli 10")

| # | Bulgu | Durum | Nasıl |
| --- | --- | --- | --- |
| 1 | Mobil arama düğmesinin adı yok | ✔ | `aria-label="Ara"` + `aria-keyshortcuts` |
| 2 | Bildirimler canlı bölge değil | ✔ | `#toasts` `aria-live="polite"`; hata bildirimi `role="alert"` |
| 3 | Radyo gruplarında ok tuşu kayıt yapıyor | ✔ | `S.onCommit`: işaretçiyle anında, klavyede Space/Enter ya da gruptan çıkışta |
| 4 | Puan hatada geri alınmıyor | ✔ | `detail.js` `sendRating` geri dönüşü |
| 5 | Kart gizlenince odak kayboluyor | ✔ | `moveFocusFrom`: komşu karta, yoksa bölüm başlığına |
| 6 | "Geri al"a klavyeyle ulaşılamıyor | ✔ | 10 sn, üzerine gelince/odakta durur, Ctrl/⌘+Z; odak geri döner |
| 7 | Form hatalarında odak yönetimi yok | ✔ | Hata özeti odak alır; bağlantılar alanı (gerekirse açılır bölümü açarak) odaklar; kaydedilmemiş değişiklik uyarısı |
| 8 | "1 bölüm" düğmeleri ayırt edilemiyor | ✔ | Yapım adı ve fiil içeren `aria-label` |
| 9 | Detay afişi tembel yükleniyor | ✔ | `frame(m, true)`: `eager` + `fetchpriority="high"` |
| 10 | Yapışkan çubuklar odaklı öğeyi örtüyor; mobilde tema yok | ✔ | `scroll-padding-top/bottom`; tema anahtarı mobil menüde |

## 3. Tasarım eleştirisi ("öncelikli 15")

| # | Değişiklik | Durum |
| --- | --- | --- |
| 1 | Raf sol kenar hizası | ✔ |
| 2 | İstatistik çakışmaları | ✔ (sayfa baştan yazıldı) |
| 3 | Varsayılan koyu tema | ✔ ([ADR-0007](../adr/0007-varsayilan-koyu-tema-ve-tasarim-sistemi.md)) |
| 4 | Görünüm başına tek kehribar dolgu | ✔ |
| 5 | Platform verisi (HBO Max, "Diğer" yazılmaz, en sonda) | ✔ |
| 6 | Poster kartı 2 satır | ✔ |
| 7 | İstatistikte her dağılım farklı biçim | ✔ (iki katmanlı çubuk, yığılmış şerit, sütunlar, afiş rafı, 12 ay) |
| 8 | Detay sahne bandı | ✔ |
| 9 | Bilet koçanı kayıt paneli | ✔ |
| 10 | Kütüphane araç çubuğu | ✔ (geniş ekranda iki satıra iner; bkz. §4) |
| 11 | Ana sayfa "Bu akşam" sahnesi | ✔ |
| 12 | Sezon haritası ve sıradaki bölüm | ✔ |
| 13 | Liste görünümü | ✔ |
| 14 | Önce katalogda ara, sonra form | ✔ (diziler TVmaze, filmler Wikipedia/Wikidata) |
| 15 | Marka işareti, mobil ikon düğmeleri, Türler satırında afişler ve ⋯ menüsü | ✔ |

## 4. Sürüm 2.0.0 son denetimi (14.10.2026)

| Araç | Sonuç | Karar |
| --- | --- | --- |
| tasteskill `lint` (kaynak) | 0 FAIL, 1 WARN | WARN: şablonlarda 16 uzun tire; çoğu yorum satırında ve boş değer göstergesi ("—"), kabul edildi |
| tasteskill `inspect` (4 sayfa, 1440 + 390 px) | Kontrast ve başlık kırılması bulguları **düzeltildi** | Aşağıdakiler bilinçli olarak uygulanmadı |
| Tarayıcıda kontrast ölçümü | İki temada tüm metin çiftleri ≥ 4,5:1 | [design.md](../../design.md) tablosu |

Uygulanmayan `inspect` bulguları ve gerekçeleri (araç pazarlama/tanıtım sitelerine göre ayarlıdır; Seans bir uygulama arayüzüdür):

| Bulgu | Gerekçe |
| --- | --- |
| "no-footage", "few-pictures" (video ve en az 4 fotoğraf) | İçerik kullanıcının afişleridir; süs görseli eklemek design.md "Per-page allowances" ilkesine aykırı |
| "still-page" (hareket katmanı) | design.md tek koreografi ilkesi: açılışta kademeli giriş, istatistikte sayı sayımı; uygulamada sürekli hareket dikkat dağıtır |
| "hairline" (üst çubuk ve alt bilgi çizgisi) | Çizgi bütçesi (sayfa başına ≤ 3 yapısal çizgi) bilinçli tasarım kararı |
| "eyebrow" (künye satırı / alan etiketi) | Yanlış pozitif: kart künyesi ve form etiketleri başlık üstü süs değil, bilgi |
| "covered-text" (istatistik başlığı) | Yanlış pozitif: kaydırırken yapışkan üst çubuğun altından geçiş |
| "side-scroll" (raflar) | Raflar bilinçli yatay kaydırmalıdır; sağdaki kesik afiş kaydırılabilirliğin işaretidir (design.md "Layout") |
| "body-size 14 px" (form) | Formdaki metnin çoğu 14 px alan etiketi ve yardım metni; girişler ve gövde 16 px |
