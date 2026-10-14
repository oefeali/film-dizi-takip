# Seans — Yol Haritası

> **Film & Dizi Takip** uygulamasını, izlediğin ve izleyeceğin yapımları takip edebildiğin, ayrıntılarına bakabildiğin, estetik ve profesyonel bir ürüne dönüştürme planı.
>
> **Sürüm:** 1.0 · **Tarih:** 2026-10-06 · **Durum:** yaşayan belge — her adım bitince aşağıdaki kutular işaretlenir ve "İlerleme Günlüğü" güncellenir.

---

## 0. Tek bakışta

| Faz | Yazılım geliştirme adımı | Çıktı | Durum |
| --- | --- | --- | --- |
| 0 | Keşif ve hazırlık | Denetim raporu, yedek, tasarım skill'i kurulumu, taban çizgisi | Tamamlandı |
| 1 | Gereksinim analizi | Vizyon, kullanıcı hikâyeleri, MoSCoW, işlevsel olmayan gereksinimler | Tamamlandı (bu belge) |
| 2 | Planlama | Sprint planı, risk kaydı, "bitti" ölçütü, dosya planı | Tamamlandı (bu belge) |
| 3 | Tasarım | Bilgi mimarisi, veri modeli, mimari, `design.md` + `tokens.css`, ekran tasarımları | Sırada |
| 4 | Geliştirme | 6 sprint: temel → kütüphane → detay → ana sayfa/istatistik → formlar/türler → cila | Bekliyor |
| 5 | Test ve kalite | Birim/entegrasyon testleri, tarayıcı testi, erişilebilirlik, Hallmark denetimi | Bekliyor |
| 6 | Yayın / dağıtım | Paketleme, README, çalıştırma yönergesi, sürüm 2.0.0 | Bekliyor |
| 7 | Bakım ve gelecek | Yedek liste (backlog), yükseltme planı | Bekliyor |

**Yaklaşım (tek paragraf):** Mevcut Spring Boot + Thymeleaf mimarisi korunur (Java dersi projesi, Node gerektirmez). Görsel katman baştan tasarlanır: Bootstrap bırakılır, yerine kendi **tasarım sistemi** (OKLCH renk token'ları, Fraunces + Geist tipografisi, tek vurgu rengi) gelir. Tasarımı "klasik yapay zekâ görünümünden" uzak tutmak için internetten bulunan **Hallmark** tasarım skill'i kullanılır. Veri modeli yıl, süre, yönetmen, oyuncular, dizi bölüm ilerlemesi, kişisel not ve izleme tarihi ile zenginleşir; yapımların kendi sayfası olur.

---

## 1. Başlangıç durumu — denetim bulguları (Faz 0)

Mevcut proje okundu, derlendi ve çalıştırıldı (derleme: başarılı; açılış: 2,9 sn; 8 tür, 50 film, 50 dizi tohum verisi).

| # | Bulgu | Etki | Çözüm fazı |
| --- | --- | --- | --- |
| B1 | Netflix kopyası görünüm: kırmızı/siyah, Bootstrap bileşenleri, ortalanmış hero, 3 eş istatistik kartı | "Klasik yapay zekâ" izlenimi; ürüne özgü kimlik yok | Faz 3–4 |
| B2 | Kritik eylemler (favori, düzenle, sil, durum) yalnızca **üzerine gelince** görünüyor | Telefonda ve klavyede erişilemez | Faz 4 (S2) |
| B3 | Durum değiştirme ve silme **GET** ile yapılıyor; silmede `confirm()` penceresi | Tarayıcı ön-yüklemesi/tarayıcı eklentisi ile istemeden tetiklenebilir | Faz 4 (S1–S2) |
| B4 | Bir türü silmek, o türdeki **tüm yapımları sessizce siler** (`cascade = ALL`) | Veri kaybı riski | Faz 4 (S5) |
| B5 | Ayrıntılar bir modalda; yapımın kendi sayfası/adresi yok; yıl, süre, yönetmen, oyuncu, not, izleme tarihi, dizi ilerlemesi yok | Uygulamanın asıl amacı ("ayrıntılarına bakabildiğin") zayıf | Faz 3–4 (S3) |
| B6 | Dizi afişlerinin çoğu logo/başlık kartı ya da boş; film afişleri sabit koda gömülü | Estetik zayıf, bakım zor | Faz 4 (S1) |
| B7 | Türkçe karakter tutarsız ("Izlendi", "Kesfet" ↔ "FİLTRE İSTASYONU") | Profesyonel görünmüyor | Faz 4 |
| B8 | "IMDb Skoru" etiketi aslında kullanıcının kendi puanı | Yanıltıcı metin | Faz 4 |
| B9 | `show-sql=true` konsolu doldurur, `open-in-view=true`, H2 konsolu her zaman açık | Gürültü, gizli sorgular, güvenlik | Faz 4 (S1) |
| B10 | Filtreleme bellekte, JS satır içi ve kopyalanmış; test, README ve sürüm kontrolü yok | Bakımı zor | Faz 4–6 |
| B11 | Erişilebilirlik: atlama bağlantısı yok, durum yalnızca renkle anlatılıyor, odak halkası varsayılan | WCAG ihlali | Faz 4–5 |

---

## 2. Araçlar ve kararlar

### 2.1 Tasarım skill'i — **Hallmark** (seçildi ve kuruldu)

- **Kaynak:** [github.com/Nutlope/hallmark](https://github.com/Nutlope/hallmark) — Together AI, MIT lisansı, ~30 bin yıldız, son güncelleme 2026-08-06 (commit `13ac0ec`).
- **Neden bu?** "AI gibi görünmeyen" arayüz için tasarlanmış: 58 kalite kapısı ("slop test"), kilitli tasarım token'ları, her proje için yapısal çeşitlilik, `audit` ve `redesign` komutları. Saf HTML+CSS ile uyumlu (React/Tailwind gerekmez). Karşılaştırdığım diğer adaylar: Impeccable (otomatik çalışan hook + indirilen ikili dosya içerdiği için kurmadım), Taste Skill (ağırlıklı React/GSAP odaklı), Anthropic `frontend-design` (taban seviye, tek dosya).
- **Güvenlik incelemesi:** 107 dosyanın tamamı `.md`; çalıştırılabilir dosya yok. Komut çalıştırma/ağ çağrısı/gizli talimat taraması temiz. Kopya, kaynakla birebir doğrulandı (0 hash farkı).
- **Konum:** `.claude/skills/hallmark/` (proje kapsamı). Claude Code yeniden başlatılınca `/hallmark` komutu da görünür; bu oturumda talimatlar doğrudan okunarak uygulanıyor.

### 2.2 Teknik kararlar (karar kaydı)

| Karar | Seçim | Gerekçe | Alternatif |
| --- | --- | --- | --- |
| Çatı | Spring Boot 3.3.5 + Thymeleaf + JPA/H2 (korunur) | Dersin gereği, çalışan altyapı, Node yok | React/Next (reddedildi) |
| CSS | Bootstrap kaldırılır; token tabanlı özel CSS | Bootstrap varsayılanları ayırt edici kimliği engelliyor | Bootstrap'i özelleştirmek |
| JS | Vanilla ES modülleri, derleme adımı yok | Basit, bağımlılıksız; ilerici iyileştirme (JS'siz de temel işler çalışır) | Alpine/HTMX |
| İkonlar | Tek set, satır içi SVG sprite (Lucide stili çizgi ikonlar) | İkon seti karışıklığı ve CDN bağımlılığı yok | Bootstrap Icons |
| Yazı tipleri | Fraunces (başlık) + Geist (metin), Google Fonts; metrik uyumlu yedekler | İkisi de Türkçe karakterleri (Ğ ğ İ ı Ş ş) kapsayan `latin-ext` ile doğrulandı | Kendi sunucundan barındırma (Faz 7) |
| Tohum verisi | Koddan çıkarılıp `seed/media.json`'a taşınır | Veri ile kod ayrılır; zengin alanlar | `DataSeeder` içinde sabit kod |
| Afiş/veri kaynakları | Dizi: TVmaze (anahtarsız); film: Wikipedia + Wikidata; hepsi doğrulanır | Anahtar gerektirmez; TMDB entegrasyonu Faz 7'de (API anahtarı gerekir) | TMDB (şimdilik yok) |
| Değiştiren işlemler | GET yerine **POST/DELETE**; silmede "Geri al" | Güvenlik + modern UX | `confirm()` |
| JPA | `open-in-view=false`, `show-sql=false`; sorgular `join fetch` ile | Gizli lazy sorgularını önler | Mevcut ayar |
| Silinen tür | İçinde yapım olan tür **silinemez** (açık mesajla) | Veri kaybını önler | `cascade=ALL` |

---

## 3. Faz 1 — Gereksinim analizi

### 3.1 Vizyon ve kullanıcı

**Seans**, tek bir kişinin sinema ve dizi geçmişini düzenli tuttuğu kişisel bir günlüktür: *"Ne izledim, ne izliyorum, sırada ne var — ve bu yapım hakkında ne biliyorum?"*

- **Kullanıcı:** izlediklerini ve izlemek istediklerini takip etmek isteyen, Türkçe konuşan sinema/dizi meraklısı; çoğunlukla akşamları, masaüstü ve telefon.
- **Ana iş:** bir yapımı bulmak, durumunu tek dokunuşla güncellemek ve ayrıntısına bakmak.
- **Ton (Hallmark "tone" seçimi):** *editoryal* — bir sinema programı/film arşivi gibi; gösterişsiz, tipografi öncelikli, sıcak ve koyu.

### 3.2 Kullanıcı hikâyeleri ve kabul ölçütleri

| Kod | Hikâye | Öncelik | Kabul ölçütü (özet) |
| --- | --- | --- | --- |
| US-01 | Film/dizi ekleyebilirim (başlık, tür, yıl, süre, yönetmen, oyuncular, özet, afiş, platform) | Must | Form doğrulaması Türkçe hata verir; kayıt sonrası detay sayfasına gider |
| US-02 | Kütüphaneyi tür(film/dizi), durum, tür(kategori), platform, favori ile filtreler, arar ve sıralarım | Must | Filtreler adres çubuğunda saklanır; sonuç sayısı görünür; boş durum yönlendirir |
| US-03 | Bir yapımın durumunu tek dokunuşla değiştirir, yanlışsa **geri alırım** | Must | Sayfa yenilenmez; 8 sn "Geri al"; klavye ve dokunmatikle çalışır |
| US-04 | Bir yapımın ayrıntılarını **kendi sayfasında** görürüm (paylaşılabilir adres) | Must | `/media/{id}`; yıl, süre, yönetmen, oyuncular, özet, platform, tür |
| US-05 | Puan (1–10), izleme tarihi ve kişisel not kaydederim | Must | Not otomatik kaydedilir; puan klavye ile seçilebilir |
| US-06 | Dizide izlediğim bölüm sayısını takip eder, "+1 bölüm" ile ilerletirim | Must | Son bölümde durum otomatik "İzlendi" olur |
| US-07 | Ana sayfada kaldığım yerden devam eder, sıradakileri görürüm | Must | "Devam ediyorsun", "Sıradaki", "Son izlenenler" rafları |
| US-08 | Hızlı arama paletiyle (Ctrl/⌘+K veya `/`) bir yapıma saniyeler içinde giderim | Should | Klavye ile gezilir, Esc kapatır, odak tuzağı doğru |
| US-09 | "Bu akşam ne izlesem?" ile listemden rastgele öneri alırım | Should | Tür ve azami süre filtresi; "Başka biri" |
| US-10 | İstatistiklerimi görürüm (toplam süre, tür/platform/puan dağılımı, en iyiler) | Should | Gerçek veriden hesaplanır; uydurma sayı yok |
| US-11 | Türleri yönetirim; içinde yapım olan türü yanlışlıkla silemem | Must | Silme engellenir ve nedeni açıklanır |
| US-12 | Telefonda rahat kullanırım | Must | 320–414 px'te yatay kaydırma yok, dokunma hedefi ≥ 44 px |
| US-13 | Klavye ve ekran okuyucuyla kullanırım | Must | Atlama bağlantısı, görünür odak halkası, etiketler, `aria-live` |
| US-14 | Veriler kalıcıdır; ilk açılışta örnek veri dolu gelir | Must | H2 dosya veritabanı; tohum yalnızca boşsa çalışır |
| US-15 | Hata ve boş durumlarda ne yapacağımı bilirim | Must | 404/500 sayfaları, boş kütüphane, afiş bulunamadı yedeği |
| US-16 | Verilerimi JSON olarak dışa aktarırım | Could | `/export.json` |
| US-17 | Açık tema seçebilirim | Could | Aynı token'larla ışıklı palet; sistem tercihine uyar |

### 3.3 Kapsam dışı (bu sürümde yok)

Kullanıcı hesapları/giriş (tek kullanıcılı yerel uygulama), sosyal özellikler, öneri algoritması, yayın platformu müsaitlik bilgisi, mobil uygulama, TMDB canlı arama (anahtar gerekir → Faz 7).

### 3.4 İşlevsel olmayan gereksinimler

| Alan | Hedef |
| --- | --- |
| Performans | Yerelde ilk içerik < 1 sn; afişler hariç sayfa < 400 KB; afişler `lazy`; düzen kayması ≈ 0 (sabit en-boy oranı) |
| Erişilebilirlik | WCAG 2.2 AA: metin kontrastı ≥ 4,5:1; görünür odak; tam klavye kullanımı; `prefers-reduced-motion`; durum renkle **birlikte** simge/metinle anlatılır |
| Duyarlılık | 320 / 375 / 414 / 768 / 1280 / 1440 px doğrulanır; yatay kaydırma yok |
| Tarayıcı | Son 2 sürüm Chrome, Edge, Firefox, Safari (OKLCH, `:has()`, `<dialog>`) |
| Güvenlik | Tüm değişiklikler POST/DELETE; Bean Validation; Thymeleaf kaçışı (XSS); CSP ve güvenlik başlıkları; H2 konsolu yalnızca `dev` profilinde |
| Taşınabilirlik | Java 17 + Maven Wrapper; `./mvnw spring-boot:run` veya `java -jar` |
| Bakım | Katmanlı mimari; ham renk/yazı tipi yok (yalnızca token); testler; Türkçe yorumlar (mevcut stile uygun) |
| Yerelleştirme | Türkçe arayüz, UTF-8, Türkçe tarih/sayı biçimi (ondalık virgülü) |

### 3.5 Başarı ölçütleri

- [ ] US-01…US-15 (Must/Should) kabul ölçütlerini geçer
- [ ] Hallmark `audit`: **0 critical · 0 major** bulgu; 58 kapının hepsi geçer
- [ ] Tüm otomatik testler yeşil
- [ ] Konsolda hata yok; 6 genişlikte yatay kaydırma yok
- [ ] Soğuk başlangıç: temiz klasörde `./mvnw spring-boot:run` ile ilk sayfa açılır

---

## 4. Faz 2 — Planlama

### 4.1 Sprint planı

| Sprint | Odak | Ana çıktılar |
| --- | --- | --- |
| **S1 — Temel** | Altyapı + veri + tasarım sistemi + kabuk | `pom/properties` temizliği, genişletilmiş varlıklar, JSON tohum verisi (doğrulanmış afişler), `tokens.css`/`base.css`, ortak yerleşim (gezinme + alt bilgi + ikonlar + bildirimler), güvenlik başlıkları |
| **S2 — Kütüphane** | Poster ızgarası (Catalogue) | Birleşik kütüphane sayfası, filtre çubuğu, kalıcı hızlı eylemler (durum, favori), iyimser güncelleme + Geri al, arama paleti |
| **S3 — Detay** | Yapım sayfası (Split Studio) | `/media/{id}`: tüm alanlar, durum/puan/not/ilerleme kontrolleri, benzer yapımlar |
| **S4 — Ana sayfa + İstatistik** | Raflar ve veri sayfası | Ana sayfa (Ecosystem Index), istatistikler (Stat-Led), "Bu akşam ne izlesem?" |
| **S5 — Formlar + Türler** | Ekle/düzenle, tür yönetimi | Canlı önizlemeli form, türler (Index-First), güvenli silme, 404/500/boş durumlar |
| **S6 — Cila** | Hareket, erişilebilirlik, performans | Tek koreografi (açılış), açık tema (Could), dışa aktarma (Could), son denetimler |

### 4.2 Çalışma düzeni

Her sprint: **uygula → derle → çalıştır → tarayıcıda doğrula (ekran görüntüsü + konsol) → test yaz/çalıştır → bu belgeyi güncelle.** Sürüm kontrolü şu an yok; geri dönüş için `_yedek/orijinal-proje-2026-10-06.zip` var. `git init` + `v1.0.0` (orijinal) ve `v2.0.0` etiketleri önerilir (commit için onayın gerekir).

### 4.3 "Bitti" ölçütü (Definition of Done)

Bir iş ancak şunlar doğruysa bitmiştir: çalışıyor ✔ · testi var ✔ · klavye ile kullanılabiliyor ✔ · 320 px'te taşma yok ✔ · yalnızca token kullanıyor (ham renk/yazı tipi yok) ✔ · konsolda hata yok ✔ · Türkçe metin doğru ve diakritikli ✔ · belgeye işlendi ✔.

---

## 5. Faz 3 — Tasarım

### 5.1 Bilgi mimarisi ve akışlar

```
Seans
├─ Ana sayfa (/)               Devam ediyorsun · Sıradaki · Son izlenenler · özet şeridi
├─ Kütüphane (/media)          Tümü | Filmler (/media/films) | Diziler (/media/series)
│   └─ Yapım (/media/{id})     Ayrıntı · kişisel kayıt · benzerler
├─ İstatistikler (/stats)
├─ Türler (/categories)        Ekle / düzenle / sil
└─ Ekle (/media/new) · Düzenle (/media/edit/{id})
Her sayfada: arama paleti (Ctrl/⌘+K, "/") · "Bu akşam ne izlesem?"
```

Ana akış: **Bul** (palet/filtre) → **Gör** (detay) → **Güncelle** (durum, puan, not, bölüm) → **Geri bak** (ana sayfa, istatistik).

### 5.2 Veri modeli

```
Category 1 ───< Media
Category: id, name, description
Media:    id, title, type(FILM|DIZI), releaseYear, runtimeMinutes*, director, castMembers,
          seasons, episodesTotal, episodesWatched,           (dizi)
          platform, watchStatus(IZLENECEK|IZLENIYOR|IZLENDI), rating(1–10), favorite,
          watchedOn, notes, description, posterUrl, createdAt, category_id
          * film: toplam süre · dizi: bölüm başına ortalama süre
```

- **Göç:** yeni sütunlar boş bırakılabilir (`ddl-auto=update`); mevcut veri bozulmaz. `Category.colorClass/icon` UI'dan kalkar (tek vurgu rengi kuralı).
- **Kurallar (serviste, test edilir):** bölüm artışı sınırlıdır; son bölüm → "İzlendi" + `watchedOn=bugün`; durum "İzlendi" → dizide tüm bölümler izlenmiş sayılır; durum "İzlenecek" → ilerleme sıfırlanır (Geri al ile kurtarılabilir).

### 5.3 Mimari ve sözleşmeler

Katmanlar: `controller` (MVC + `api`) → `service` → `repository` → `entity`; `dto` (kayıtlar), `stats`, `config` (tohum, güvenlik başlıkları), `exception`.

| Yöntem + yol | Amaç |
| --- | --- |
| `GET /`, `/media`, `/media/films`, `/media/series`, `/media/{id}`, `/stats`, `/categories` | Sayfalar |
| `GET /media/new`, `/media/edit/{id}`; `POST /media/save`; `POST /media/{id}/delete` | Form akışı (JS'siz de çalışır) |
| `POST /api/media/{id}/status`, `/favorite`, `/progress`, `/rating`; `PUT /api/media/{id}/notes`; `DELETE /api/media/{id}` | Hızlı eylemler (JSON) |
| `GET /api/search?q=`, `GET /api/random?type=&maxMinutes=` | Palet ve rastgele öneri |
| `GET /export.json` | Dışa aktarma (Could) |

### 5.4 Arayüz sistemi — Hallmark kararları

*Skill'in "design-context gate" adımı: kullanıcı "kendi beğeneceğin" diyerek tasarımı bana bıraktığı için çıkarım yapıldı.*

- **Marka:** **Seans** (sinemada gösterim oturumu). Slogan: *film ve dizi günlüğün*. Mark: küçük dikey **afiş çerçevesi** (2:3) + Fraunces yazı. Java paket/artifact adları değişmez.
- **Tür (genre):** editoryal; **koyu kâğıt** üzerinde (özel palet).
- **Makro yapı ailesi (uygulama sayfaları için tutarlılık, çeşitlilik değil):**
  - Kütüphane → **Catalogue** (eşit poster ızgarası, ince çizgiler, tür bantları)
  - Ana sayfa → **Ecosystem Index** (birden fazla keşif rafı)
  - Detay → **Split Studio** (sol afiş, sağ tipografik ayrıntı; 5:7 asimetri)
  - İstatistik → **Stat-Led** (dev rakam)
  - Türler → **Index-First** (sayfa bir dizindir)
- **Gezinme:** **N13** (satır içi arama hapı + ⌘K paleti); mobilde arama simgesi + menü sayfası. **Alt bilgi:** **Ft2** (tek satır) — veri kaynağı atıfı burada.
- **Tema (özel, ayarlı):** *"gece seansı, kehribar projektör lambası, bilet arşivi"* — kâğıt `oklch(15% 0.012 62)`, mürekkep `oklch(94% 0.012 85)` (kemik beyazı), tek vurgu **kehribar** `oklch(78% 0.14 72)` (ekranın ≤ %3'ü). Saf siyah/beyaz yok, nötrler vurguya doğru tonlu.
- **Tipografi:** Fraunces (başlık, 300–700, roman) + Geist (metin/arayüz, 350–600), sayılar `tabular-nums`. Eğik başlık yok.
- **Duruma özgü ana fikir (Hallmark: "central move"):** durum renkli rozet yerine **üç evreli simge** — boş halka *(izlenecek)*, yarım dolu kehribar halka *(izleniyor)*, dolu disk *(izlendi)*. Puan sarı yıldız yerine büyük serif rakam + 10 çentikli cetvel. Afişsiz kartlar bozuk görünmez: başlığı serif ile dizilmiş tipografik karo.
- **Bilinçli yasaklar (mevcut tasarımdan kurtulmak için):** gradyan arka planlar, parlama/gölge, yan şerit, `hover:scale`, yalnızca üzerine gelince görünen eylemler, `confirm()`, emoji simge, kart içinde kart, ortalanmış tam ekran hero, üç eş kart.
- **Hareket:** tek sıralı açılış (opaklık + 8 px), `transform/opacity` dışında animasyon yok, üç isimli easing, `prefers-reduced-motion` desteği; başarıda sessiz geri bildirim (kutlama bildirimi yok).
- **Çıktılar:** `design.md` (tek doğruluk kaynağı), `tokens.css`, CSS dosyalarının ilk satırında Hallmark damgası, `.hallmark/log.json`.

### 5.5 Ekran taslakları (metin)

```
KABUK   ▮ Seans   Ana sayfa  Kütüphane  İstatistik  Türler        [⌕ Ara…  ⌘K]  [+ Ekle]
        ─────────────────────────────────────────────────────────────────────────────

ANA SAYFA   Salı, 6 Ekim                                          [Bu akşam ne izlesem?]
            2 dizi devam ediyor, 14 yapım sırada bekliyor.
            Devam ediyorsun ───────────────  Dark · S2 · 14/26 bölüm  ▓▓▓▓░░  [+1 bölüm]
            Sıradaki ──────────────────────  ▯ ▯ ▯ ▯ ▯ ▯ ▯  (yatay raf)
            Son izlenenler ────────────────  ▯ ▯ ▯ ▯  (tarih + puan)
            101 yapım │ 52 izlendi │ 412 saat │ ort. 8,4                İstatistikler →

KÜTÜPHANE   101 yapım · 52 izlendi · 8 izleniyor · 41 sırada
            [Tümü|Filmler|Diziler] [İzlenecek|İzleniyor|İzlendi] [Tür ▾][Platform ▾][Sırala ▾][♥]
            ▯ ▯ ▯ ▯ ▯ ▯      № 012  Inception        ● Netflix · 2010        9 ▮▮▮▮▮▮▮▮▮▯

DETAY       ┌ afiş (yapışkan) ┐  Gerilim · Bilim Kurgu
            │                  │  INCEPTION            2010 · 2 sa 28 dk · Film · Netflix
            └──────────────────┘  Yönetmen · Oyuncular · Özet (65ch)
                                  Senin kaydın: Durum ○ ◐ ● · Puan ▮▮▮▮▮▮▮▮▮▯ · Tarih · Not
                                  Benzer yapımlar ▯ ▯ ▯ ▯

İSTATİSTİK  412 saat   (dev rakam)   ≈ 17 gün 4 saat · 52 yapım
            Puan dağılımı │ Türlere göre │ Platformlara göre │ Yıllara göre │ En yüksek puanlılar

TÜRLER      Aksiyon   Tempolu, dövüş ve macera…   11 yapım   ▓▓▓░ 7 izlendi   [düzenle] [sil]

FORM        ┌ alanlar (gruplu) ┐  ┌ canlı önizleme: kart ┐
```

---

## 6. Faz 4 — Geliştirme (sprint görevleri)

### S1 — Temel
- [ ] `application.properties` temizliği; `application-dev.properties` (H2 konsolu, şablonları kaynaktan oku → yeniden derlemeden önizleme)
- [ ] `pom.xml`: ad/açıklama; Maven Wrapper (`mvnw`) eklenir
- [ ] Varlıklar: `Media` genişletilir, `Category` sadeleşir; `WatchStatus/Platform/MediaType` etiketleri diakritikli; `Platform` genişler
- [ ] `seed/media.json`: 100 yapım, doğrulanmış afiş + zengin alanlar; `DataSeeder` JSON okur (yalnızca boşsa)
- [ ] `tokens.css`, `base.css`; `design.md`; yazı tipleri; satır içi SVG sprite
- [ ] Ortak yerleşim (N13 gezinme, Ft2 alt bilgi, atlama bağlantısı, bildirim alanı); güvenlik başlıkları filtresi
- [ ] `GlobalExceptionHandler` → MVC ve API için ayrı

### S2 — Kütüphane
- [ ] `LibraryController` + `MediaService` filtreleri (Specification)
- [ ] Filtre çubuğu (adres çubuğunda durum), sonuç sayısı, boş durum
- [ ] Poster kartı: sabit en-boy, durum simgesi, puan çetveli, kalıcı favori ve durum düğmeleri
- [ ] `fetch` ile iyimser güncelleme + Geri al bildirimi; ertelenmiş silme
- [ ] Arama paleti (⌘K, `/`), `GET /api/search`

### S3 — Detay
- [ ] `/media/{id}` şablonu (Split Studio), yapışkan afiş
- [ ] Durum parçalı denetimi, puan çetveli (klavye), izleme tarihi, not (otomatik kayıt), dizi ilerlemesi (+1)
- [ ] Benzer yapımlar (aynı tür)

### S4 — Ana sayfa + İstatistik
- [ ] Raflar: Devam ediyorsun, Sıradaki, Son izlenenler; özet şeridi
- [ ] `StatsService` + `/stats` (dev rakam, dağılımlar; CSS/SVG, grafik kütüphanesi yok)
- [ ] "Bu akşam ne izlesem?" (`<dialog>` + `GET /api/random`)

### S5 — Formlar + Türler
- [ ] Ekle/düzenle formu: gruplu alanlar, canlı kart önizlemesi, afiş yedek durumu, Türkçe doğrulama
- [ ] Türler (Index-First) + güvenli silme
- [ ] 404/500/boş durum sayfaları

### S6 — Cila
- [ ] Tek koreografi açılışı, `prefers-reduced-motion`
- [ ] Açık tema (Could), `/export.json` (Could)
- [ ] Performans: `loading="lazy"`, `fetchpriority`, `preconnect`; son erişilebilirlik turu

---

## 7. Faz 5 — Test ve kalite güvencesi

| Katman | Kapsam | Araç |
| --- | --- | --- |
| Birim | Durum geçişleri, bölüm ilerlemesi, istatistik hesapları | JUnit 5 + Mockito |
| Repository | Filtre/sıralama sorguları, tür sayacı | `@DataJpaTest` (bellek-içi H2) |
| Web | Görünüm adları, model alanları, JSON sözleşmeleri, doğrulama hataları | `@WebMvcTest` + MockMvc |
| Tohum veri | Benzersiz başlık, 1–10 puan, yıl aralığı, geçerli tür, https afiş, dizilerde bölüm sayısı | Birim test |
| Entegrasyon | Tüm sayfalar 200 döner; kaydet/sil akışı | `@SpringBootTest` |
| Tarayıcı | 6 genişlikte ekran görüntüsü, konsol hatası, klavye turu, odak sırası, kontrast | Yerleşik tarayıcı paneli |
| Tasarım denetimi | Hallmark `audit` + 58 kapı + ön-yayın öz-eleştirisi | Skill |
| Uç durumlar | Boş kütüphane, afiş 404, çok uzun başlık, geçersiz form, aynı anda çift tıklama | Elle |

---

## 8. Faz 6 — Yayın / dağıtım

- [ ] `mvn clean verify` yeşil; `java -jar target/film-dizi-takip-2.0.0.jar` ile soğuk başlangıç denemesi
- [ ] `README.md`: özellikler, ekran görüntüleri, çalıştırma (Windows/macOS/Linux), mimari özet, kısayollar, veri kaynakları ve atıflar
- [ ] `docs/MIMARI.md` (ERD, katmanlar, sözleşmeler), `docs/TEST-RAPORU.md`
- [ ] Sürüm 2.0.0, değişiklik günlüğü; (isteğe bağlı) `Dockerfile`; `git init` + etiketler (onayınla)

---

## 9. Faz 7 — Bakım ve gelecek (yedek liste)

1. **TMDB entegrasyonu:** başlık arayıp tek tıkla ekleme, gerçek afiş/oyuncu/özet (ücretsiz API anahtarı gerekir)
2. Spring Boot 3.3.5 destek dışı → 3.5.x/4.x yükseltmesi
3. Çok kullanıcı + giriş (Spring Security, CSRF)
4. Flyway ile şema göçleri; üretim için PostgreSQL
5. Yazı tiplerini kendi sunucundan barındırma; afişleri yerel önbelleğe alma
6. İçe aktarma (CSV/Letterboxd), PWA/çevrimdışı, İngilizce arayüz
7. Yayın platformu müsaitlik bilgisi, "yeni bölüm" bildirimleri

---

## 10. Risk kaydı

| Risk | Olasılık | Etki | Önlem |
| --- | --- | --- | --- |
| Harici afiş bağlantıları kırılır | Orta | Orta | Başlangıçta toplu doğrulama; tipografik yedek karo; Faz 7'de yerel önbellek/TMDB |
| Google Fonts erişilemez | Düşük | Düşük | Metrik uyumlu yedek yığın (`size-adjust`), `font-display: swap` |
| Kapsam büyür | Yüksek | Orta | Sprint dilimleri, MoSCoW, "Could" maddeleri en sona |
| Veri doğruluğu (yıl/süre/oyuncu) | Orta | Düşük | TVmaze ve Wikidata ile çapraz kontrol; uyuşmazlıklar belgelenir |
| Mevcut kullanıcı veritabanı (`./data`) eski şemada | Düşük | Orta | `ddl-auto=update` yeni sütunlar ekler; tohum yalnızca boşsa çalışır; yedek var |
| Skill bu oturumda canlı yüklenmedi | Gerçekleşti | Düşük | Talimatlar dosyadan doğrudan okunup uygulanıyor |
| Sürüm kontrolü yok | Gerçekleşti | Orta | Zip yedek; `git init` önerisi |

---

## 11. Dosya planı

**Oluşturulur:** `docs/*`, `design.md`, `src/main/resources/static/css/{tokens,base,components,pages}.css`, `static/js/*`, `static/img/favicon.svg`, `seed/media.json`, `templates/{library,detail,stats}.html`, `templates/fragments/{icons,cards}.html`, ilgili `dto/`, `api/`, `stats/`, `config/` sınıfları, `src/test/**`, `README.md`, `mvnw*`, `.gitignore`, `.hallmark/log.json`.

**Değiştirilir:** `pom.xml`, `application.properties`, tüm varlık/enum/servis/controller sınıfları, `DataSeeder`, `GlobalExceptionHandler`, `index.html`, `media-form.html`, `categories.html`, `category-form.html`, `error.html`, `fragments/layout.html`.

**Kaldırılır (zip yedekte durur):** `templates/films.html`, `series.html`, `media.html` (hepsi `library.html` içinde birleşir), eski `static/css/style.css`. `target/` derleme çıktısıdır, `mvn clean` ile yenilenir.

---

## 12. İlerleme günlüğü

| Tarih | Olay |
| --- | --- |
| 2026-10-06 | Mevcut proje okundu, derlendi, çalıştırıldı; yedek alındı. Hallmark (Together AI, MIT) seçildi, güvenlik taramasından geçirilip `.claude/skills/hallmark/` altına kuruldu. Bu yol haritası yazıldı. |
| 2026-10-06 | Faz 3 tamam: `design.md`, `tokens.css` (kontrastlar tarayıcıda ölçüldü), `.hallmark/`. Faz 4 / S1–S5 **kodlandı ama henüz çalıştırılıp doğrulanmadı**: `seed/media.json` (100 yapım, afişler doğrulandı), Java katmanı (derleniyor), tüm şablonlar, CSS (base/components/pages), JS (core, shell, actions, library, detail, form, stats). |
| — | **Sırada:** (1) `mvn compile` + uygulamayı çalıştırıp her sayfayı tarayıcıda doğrula, konsol/CSP hatalarını düzelt; (2) testler (servis, kategori silme, tohum, MockMvc); (3) 320/375/414/768/1280 duyarlılık turu; (4) Hallmark `audit` + slop test; (5) README, Maven Wrapper, `docs/MIMARI.md`, `docs/TEST-RAPORU.md`; (6) `.claude/launch.json` içindeki `baseline-original` girdisini yeni bir `seans-dev` girdisiyle değiştir. |
