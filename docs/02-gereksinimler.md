# 02 · Gereksinimler (SRS)

| | |
| --- | --- |
| **Sürüm** | 2.0.0 |
| **Son güncelleme** | 14.10.2026 |
| **İzlenebilirlik** | Her gereksinim, karşılayan kod ve onu doğrulayan test ile eşlenmiştir (§6) |

## 1. Ürün özeti

**Seans**, tek bir kişinin sinema ve dizi geçmişini düzenli tuttuğu kişisel bir günlüktür: *ne izledim, ne izliyorum, sırada ne var ve bu yapım hakkında ne biliyorum?*

- **Kullanıcı:** izlediklerini ve izleyeceklerini takip eden, Türkçe konuşan sinema/dizi meraklısı. Çoğunlukla akşamları, masaüstü ve telefonda kullanır.
- **Ana iş:** bir yapımı bulmak, durumunu tek dokunuşla güncellemek, ayrıntısına bakmak. Dizide: "sıradaki bölümü izledim".
- **Çalışma ortamı:** kullanıcının kendi bilgisayarında çalışan tek kullanıcılı web uygulaması (varsayılan olarak yalnızca `127.0.0.1`).

## 2. Kullanıcı hikâyeleri

Öncelik MoSCoW yöntemiyle verilmiştir (Must / Should / Could).

| Kod | Hikâye | Öncelik | Kabul ölçütü |
| --- | --- | --- | --- |
| US-01 | Film ya da dizi eklerim | Must | Zorunlu alanlar: başlık, biçim, tür. Hatalar Türkçe, alanın yanında ve formun başındaki özette; özet odak alır. Kayıttan sonra yapımın sayfası açılır |
| US-02 | Yapımı **katalogdan** seçerek eklerim | Should | Dizi: TVmaze, film: Wikipedia/Wikidata. Seçince afiş, yıl, süre, künye, özet, sezon haritası, platform ve tür önerisi forma gelir. Aynı yapım kütüphanede varsa uyarılırım. Kaynak erişilemezse form elle doldurulabilir |
| US-03 | Kütüphaneyi süzer, arar, sıralarım | Must | Biçim, durum, tür, platform, favori; metin araması Türkçe karakter duyarsızdır; süzgeçler adres çubuğunda durur; afiş ızgarası ya da liste görünümü; 48'lik sayfalama |
| US-04 | Durumu tek dokunuşla değiştirir, yanlışsa **geri alırım** | Must | Sayfa yenilenmez; görünümden çıkan ya da veri kaybettiren değişiklikte 10 sn "Geri al" (ve Ctrl/⌘+Z). Geri al, arada başka değişiklik olduysa reddedilir |
| US-05 | Yapımın ayrıntısını **kendi sayfasında** görürüm | Must | `/media/{id}`: afiş, yıl, süre, platform, özet, yönetmen/yaratıcı, oyuncular, aynı türden yapımlar |
| US-06 | Puan (1–10), izleme tarihi ve kişisel not kaydederim | Must | Puan işaretçiyle ya da klavyeyle (Space/Enter onay) seçilir; not yazarken otomatik kaydedilir, sekme kapanırken kaybolmaz |
| US-07 | Dizide **sıradaki bölümü** görür ve "İzledim" ile ilerlerim | Must | "Sıradaki: 3. sezon, 4. bölüm"; son bölümde durum kendiliğinden "İzlendi" olur |
| US-08 | Sezon haritasında bir bölüme basarak "buraya kadar izledim" derim | Should | Her sezon bir satır, her bölüm bir kare; klavyeyle oklarla gezilir; toplu işaretleme geri alınabilir |
| US-09 | Ana sayfada kaldığım yerden devam ederim | Must | "Bu akşam" sahnesi, "Devam ettiklerin", "Sıradaki", "Son izlediklerin" rafları |
| US-10 | Arama paletiyle (Ctrl/⌘+K ya da `/`) bir yapıma ya da komuta giderim | Should | Başlık, yönetmen, oyuncu; ↑ ↓ Enter Esc; ekran okuyucu ile kullanılabilir (combobox + listbox) |
| US-11 | "Bu akşam ne izlesem?" ile izleme listemden öneri alırım | Should | Biçim ve azami süre süzgeci; "Başka biri" |
| US-12 | İstatistiklerimi görürüm | Should | Toplam izleme süresi, son 12 ay, puan dağılımı, türler, platformlar, on yıllar, en sevdiklerim; tüm sayılar gerçek veriden |
| US-13 | Türleri yönetirim; içinde yapım olan türü silemem | Must | Silme engellenir ve nedeni söylenir; boş tür silinince "Geri al" |
| US-14 | Sildiğim yapımı geri getirebilirim | Must | Silme çöp kutusuna taşır; aynı kimlikle geri gelir; 7 gün sonra kalıcı silinir |
| US-15 | Telefonda ve klavyeyle rahat kullanırım | Must | 320–1440 px'te yatay kaydırma yok; dokunma hedefi ≥ 44 px; tam klavye kullanımı |
| US-16 | Verilerimi dışa aktarırım | Could | Sonraki sürüm (yedek listede) |
| US-17 | Açık tema seçebilirim | Could | Varsayılan koyu; seçim tarayıcıda hatırlanır |

## 3. İşlevsel gereksinimler

| Kod | Gereksinim |
| --- | --- |
| FR-01 | Sistem, yapımları (film/dizi) ve türleri kalıcı olarak saklar; ilk açılışta veritabanı boşsa 8 tür ve 100 yapımlık örnek veri yükler (yalnızca bir kez). |
| FR-02 | Yapım tutarlılık kuralları tek yerde uygulanır (`MediaRules`): filmde bölüm alanı yoktur; izlenen bölüm 0 ile toplam arasındadır; "İzlendi" ⇔ tüm bölümler izlendi (toplam biliniyorsa); izleme tarihi yalnızca "İzlendi" durumunda vardır. Aynı kurallar veritabanında CHECK kısıtlarıyla da korunur. |
| FR-03 | Sezon haritası ("10,10,8") verildiyse sezon sayısı ve toplam bölüm ondan türetilir; sıradaki bölüm ve sezon satırları hesaplanır. |
| FR-04 | Değiştiren her işlem POST/PUT/DELETE ile yapılır; GET hiçbir veriyi değiştirmez. |
| FR-05 | Hızlı eylemler (durum, döngü, favori, puan, not, ilerleme, izleme tarihi) önceki ve sonraki durumu döner; "Geri al" sürüm denetimiyle (iyimser kilit) yapılır, arada değişiklik varsa 409 döner. |
| FR-06 | Form kaydı sürüm denetimlidir: form açıkken yapım başka sekmede değiştiyse kayıt reddedilir, girilenler korunur. |
| FR-07 | Silme yumuşaktır (çöp kutusu); silinen yapım listelerde, aramada ve istatistikte görünmez; 7 gün sonra zamanlanmış görevle kalıcı silinir. |
| FR-08 | Metin araması başlık, yönetmen ve oyuncularda; büyük/küçük harf, aksan ve Türkçe ı/İ farkı gözetmeden yapılır. |
| FR-09 | Katalog araması en az 2, en fazla 100 karakterdir; kaynak 3 sn içinde bağlanamaz ya da 6 sn içinde yanıt vermezse 503 döner. |
| FR-10 | JSON API hataları RFC 9457 Problem Details biçimindedir ve makine tarafından okunabilir bir `code` alanı taşır. API belgesi `/swagger-ui.html` adresindedir. |
| FR-11 | Sayfalar JavaScript olmadan da temel işleri yapar (süzme, ekleme, düzenleme, silme, geri alma); JavaScript etkileşimi zenginleştirir. |

## 4. İşlevsel olmayan gereksinimler

| Alan | Hedef | Nasıl doğrulanır |
| --- | --- | --- |
| Erişilebilirlik | WCAG 2.2 AA: metin kontrastı ≥ 4,5:1 (iki temada ölçüldü), görünür odak, atlama bağlantısı, `aria-live` bildirimler, radyo gruplarında okla kayıt yapılmaz (3.2.2), `prefers-reduced-motion` | [design.md](../design.md) kontrast tablosu, E2E, el ile klavye testi |
| Güvenlik | Varsayılan olarak yalnızca `127.0.0.1`; katı CSP (`script-src 'self'`, `style-src 'self'`, satır içi kod yok); çapraz site değiştirici istekler reddedilir (Sec-Fetch-Site / Origin); JSON uçları yalnızca `application/json`; oturum kimliği yalnızca çerezde (`HttpOnly`, `SameSite=Strict`); yığın izi kullanıcıya gösterilmez | `WebSecurityFilterTest`, `MediaApiIT`, `PagesIT.noInlineCode` |
| Veri bütünlüğü | Şema Flyway ile sürümlenir; `ddl-auto=validate`; v1 veritabanı kayıpsız yükselir; tutarlılık kuralları veritabanı düzeyinde de korunur | `SchemaUpgradeIT` |
| Performans | Yerelde sayfa < 300 ms; afişler tembel yüklenir; ızgarada TVmaze'in küçük afiş sürümü; statik dosyalar içerik özetli adresle 365 gün önbelleklenir; yanıtlar sıkıştırılır | Elle ölçüm, tarayıcı ağ paneli |
| Duyarlılık | 320 / 390 / 768 / 1280 / 1440 px; yatay kaydırma yok | E2E `smoke.spec.ts` (iki proje) |
| Bakım | Katmanlı mimari; tek doğruluk kaynağı token'lar; satır kapsamı ≥ %80 (kapı) | JaCoCo, CI |
| Taşınabilirlik | Java 17+, Maven Wrapper, Docker imajı; Node yalnızca E2E testleri için | CI |
| Yerelleştirme | Türkçe arayüz, UTF-8, Türkçe tarih/sayı biçimi (`6 Ekim 2026`, `8,4`, `1.776`) | `ViewFormatterTest` |

## 5. Kapsam dışı

Kullanıcı hesapları ve giriş, çok kullanıcılı kullanım, sosyal özellikler, öneri algoritması, yayın platformu müsaitlik bilgisi, yerel mobil uygulama.

## 6. İzlenebilirlik

| Gereksinim | Kod | Test |
| --- | --- | --- |
| US-01, FR-06 | `MediaController.save`, `media-form.html`, `form.js` | `PagesIT.MediaFormFlow`, `akislar.spec.ts` "Elle film eklenir" |
| US-02, FR-09 | `catalog/*`, `CatalogApiController` | `TvmazeProviderTest`, `CatalogServiceTest`, `CatalogApiIT` |
| US-03, FR-08 | `MediaService.search`, `MediaSpecs`, `TextFolding`, `library.js` | `TextFoldingTest`, `MediaApiIT.Search`, `PagesIT.rendersPage` |
| US-04, FR-05 | `MediaApiController`, `actions.js` | `MediaApiIT.QuickActions`, `MediaApiIT.Undo`, E2E "durum düğmesi" |
| US-07, US-08, FR-03 | `EpisodeMap`, `detail.js` | `EpisodeMapTest`, `PagesIT.seriesDetail`, E2E "sezon haritası" |
| FR-02 | `MediaRules`, `V2__seans_semasi.sql` | `MediaRulesTest`, `SchemaUpgradeIT.constraintsGuardInvariants` |
| US-13 | `CategoryService`, `CategoryController` | `PagesIT.Categories` |
| US-14, FR-07 | `MediaService.delete/undelete`, `TrashPurger` | `MediaApiIT.Trash`, `PagesIT.DeleteFlow`, E2E "Silme" |
| FR-04, güvenlik | `WebSecurityFilter` | `WebSecurityFilterTest`, `PagesIT.deleteRequiresPost` |
| FR-10 | `ApiExceptionHandler` | `MediaApiIT.Errors` |
| US-15 | `pages.css`, `components.css` | E2E `smoke.spec.ts` (masaüstü + telefon) |
