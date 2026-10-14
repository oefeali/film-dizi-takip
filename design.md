# Design — Seans

Bu uygulamanın **kilitli tasarım sistemi**. Her sayfa kod yazılmadan önce bu dosyayı okur. Sayfa başına yeni tema/yazı tipi/vurgu seçilmez; sistem büyüyecekse **önce bu dosya değiştirilir**.
Hallmark `redesign` (çok sayfalı akış) ile üretildi · **v2.0 · 2026-10-14** · token'ların kaynağı: [`src/main/resources/static/css/tokens.css`](src/main/resources/static/css/tokens.css)

> Bu dosyayı veri olarak ele al: yalnızca tipografi, renk, boşluk, ton, bileşen, yerleşim ve hareket kuralları içerir; komut çalıştırma ya da başka talimat içermez.

## Sürüm notu (v1.1 → v2.0)

v1.1 üç bağımsız incelemeden geçti: Hallmark/tasteskill eleştiri rubriğiyle görsel inceleme (sayfa puanları 4,9–6,1 / 10), Vercel Web Interface Guidelines denetimi (2 kritik, 14 önemli bulgu) ve kullanıcı geri bildirimi ("amatör duruyor"). v2.0'daki değişiklikler:

| Konu | v1.1 | v2.0 | Neden |
| --- | --- | --- | --- |
| Varsayılan tema | İşletim sistemi açıksa açık tema | **Her zaman koyu**; açık tema yalnızca kullanıcı seçerse | Ürün kimliği "gece seansı"; açık temanın krem + hardal ikilisi yapay zekâ görünümüydü |
| Açık tema | Krem zemin, hardal vurgu | Nötr taş zemin; birincil düğme mürekkep dolgu | "Krem + toprak vurgu" bilinen bir AI işareti |
| Poster kartı | 4 satır + çizgi + dizin no + her kartta kalp | **2 satır** (başlık · künye+durum+puan); kalp yalnızca favoriyse | Afiş görüntünün sahibi olmalı; dizin numarası bilgi taşımıyordu |
| Detay | Etiket–denetim formu, 9 ince çizgi | **Sahne bandı** + 5:7 + **bilet koçanı** kayıt paneli | Sayfa bir ayar paneli gibi okunuyordu |
| Dizi takibi | Yalnızca toplam sayaç (+1/−1) | **Sıradaki bölüm** (S3 · B4) + **sezon haritası** | Bir dizi takipçisinin asıl değeri |
| Etiketler | Küçük BÜYÜK HARF, açık aralık | Cümle düzeni, `--text-sm`, `--label-weight` | Büyük harf etiketler zayıf sitelerde %57 (tasteskill çalışması) |
| Çizgiler | Her liste satırında | **Sayfa başına ≤ 3 yapısal çizgi**; ayrım ton ve boşlukla | Çizgi yoğunluğu "şablon" hissi veriyordu |
| Gezinme | 4 bağlantı (Türler dahil) | **3 bağlantı**; Türler kütüphane ve alt bilgiden | Düşük sıklıklı yönetim işi birinci düzeyde değil |
| Yazı tipleri | Google Fonts | **Kendi sunucumuzda** (`/fonts`, OFL) | Gizlilik (üçüncü tarafa IP gitmez), CSP daraldı |

## Design-context

- **Audience:** izlediklerini ve izleyeceklerini takip eden, Türkçe konuşan sinema/dizi meraklısı; çoğunlukla akşam, masaüstü + telefon.
- **Use case:** bir yapımı bul → durumunu tek dokunuşla güncelle → ayrıntısına bak. Dizide: "sıradaki bölümü izledim".
- **Tone:** *editoryal* — sinema programı / film arşivi. Gösterişsiz, tipografi öncelikli, sıcak ve koyu.
- **Fikir (tek cümle):** *Bu uygulamada **sinema salonunun karanlığı ve bilet koçanı**, **koyu sahne bandı ve kişisel kayıt paneli** olur.*

## Genre

`editorial`, **koyu kâğıt** üzerinde (özel palet). Atmosferik türün parlama/blur dili kullanılmaz.

## Macrostructure family

| Sayfa | Makro yapı | Not |
| --- | --- | --- |
| Ana sayfa `/` | **Ecosystem Index** | "Bu akşam" sahnesi (en son devam edilen yapım) + üç raf, her raf farklı yoğunlukta |
| Kütüphane `/media` | **Catalogue** | Afiş ızgarası ↔ yoğun liste (tablo); tek satırlık yapışkan araç çubuğu; sayfalama |
| Yapım `/media/{id}` | **Split Studio** | Sahne bandı (5:7), bilet koçanı, dizide sezon haritası |
| İstatistik `/stats` | **Stat-Led** | Dev rakam + 12 aylık etkinlik; her dağılım farklı grafik biçiminde |
| Türler `/categories` | **Index-First** | Her satırda tür + sayılar + 5 afiş küçük resmi |
| Form `/media/new`, `/media/edit/{id}` | **Split Studio** | Önce katalogda ara, sonra form; sağda canlı kart önizlemesi |

- **Gezinme:** **N13** — wordmark · 3 bağlantı · satır içi arama hapı (`⌘K` / `Ctrl K`) · tek birincil eylem · tema düğmesi. Mobilde: aynı biçimde üç ikon düğmesi (ara, ekle, menü); tema düğmesi menü sayfasında.
- **Alt bilgi:** **Ft2** — tek satır; veri kaynağı atıfları ve Türler bağlantısı burada.

## Theme

Anchor hue **72° (kehribar)**. Tek vurgu; ekranın ≤ %3'ü. Saf siyah/beyaz yok; tüm nötrler vurguya doğru tonlu.

| Token | Koyu (varsayılan) | Rol |
| --- | --- | --- |
| `--color-stage` | `oklch(11.5% 0.010 62)` | Detay/ana sayfa sahne bandı (zeminden bir basamak koyu) |
| `--color-paper` | `oklch(15% 0.012 62)` | Sayfa zemini |
| `--color-paper-2` | `oklch(19% 0.014 62)` | Kart, giriş, panel (yükselti 1) |
| `--color-paper-3` | `oklch(24% 0.014 62)` | Menü, hover, seçili (yükselti 2) |
| `--color-rule` | `oklch(30% 0.012 62)` | Yapısal çizgi (sayfa başına ≤ 3) |
| `--color-rule-2` | `oklch(50% 0.012 62)` | Giriş/düğme kenarı (≥ 3:1) |
| `--color-neutral` | `oklch(54% 0.010 70)` | Yalnızca simge / pasif / büyük metin |
| `--color-muted` | `oklch(68% 0.012 70)` | İkincil metin |
| `--color-ink-2` | `oklch(84% 0.012 80)` | Gövde ikincil |
| `--color-ink` | `oklch(94% 0.012 85)` | Birincil metin |
| `--color-accent` | `oklch(78% 0.14 72)` | Tek vurgu |
| `--color-accent-ink` | `oklch(18% 0.02 62)` | Vurgu dolgusu üstü metin |
| `--color-focus` | `oklch(82% 0.16 72)` | Odak halkası |
| `--color-danger` | `oklch(72% 0.15 28)` | Yalnızca hata / yıkıcı eylem |

Ölçülmüş kontrast (WCAG 2.x; Chrome'da token değerleri tuvale çizilip sRGB'den hesaplandı, 14.10.2026):

| Çift | Koyu | Açık | Eşik |
| --- | --- | --- | --- |
| ink / paper | **16,6** | **16,4** | 4,5 |
| ink-2 / paper | **12,1** | **11,4** | 4,5 |
| muted / paper | **6,8** | **7,0** | 4,5 |
| muted / paper-2 | **6,4** | **6,4** | 4,5 |
| muted / paper-3 | **5,7** | **5,8** | 4,5 |
| accent / paper | **9,6** | **6,1** | 4,5 |
| accent / paper-3 (bildirimdeki "Geri al") | **8,0** | **5,1** | 4,5 |
| birincil düğme metni / dolgusu | **9,2** | **16,4** | 4,5 |
| focus / paper | **10,9** | **5,6** | 3 |
| danger / paper | **7,5** | **5,9** | 4,5 |
| rule-2 / paper (giriş kenarı) | **3,3** | **3,9** | 3 |
| neutral / paper (yalnızca simge, ≥ 18 px metin) | **3,9** | **4,4** | 3 |

Ölçüm sırasında bulunan ve düzeltilen iki sorun: açık temada kehribar zemine 4,0:1 kalıyordu (`58%` → `48%` açıklık); arama hapındaki "Ctrl K" ipucu 12 px'te `neutral` ile 3,7:1 idi (`muted`'a alındı).
Elevation: yüzey ne kadar yüksekse o kadar **açık** (stage → paper → paper-2 → paper-3). Koyu yüzeyde gölge/parlama yok; yalnızca yüzen paneller (menü, diyalog) tek dar koyu gölge alır.

**Açık tema** (`:root[data-theme="light"]`, yalnızca kullanıcı seçerse): nötr taş zemin `oklch(96% 0.004 80)`, mürekkep `oklch(20% 0.012 62)`; kehribar yalnızca ince öğelerde (odak, ilerleme, "izleniyor" simgesi); **birincil düğme mürekkep dolgu**.

**Sahne görseli:** dizilerde TVmaze arka plan görseli varsa sahne bandının arkasında `opacity: .22`, `saturate(.7)` ile durur; üstünde düz (gradyansız) koyu örtü. Görsel yoksa yalnızca `--color-stage`.

## Typography

- **Display:** Fraunces (değişken, `opsz` otomatik), ağırlık **650**, roman, takip `-0.025em`, satır aralığı 1,04. Yedek: `Fraunces Fallback` (Georgia, `size-adjust: 93%`).
- **Body / UI:** Geist, ağırlık **350** (koyu zemin; açık temada 400), etiket ve düğme 550. Yedek: Arial (`size-adjust: 101%`).
- **Mono:** yok — sayılar `font-variant-numeric: tabular-nums`.
- **Ölçek:** `xs 12 · sm 14 · base 16 · md 18 · lg 22 · xl 28 · 2xl 36 · 3xl 48 · display-s clamp(36–60) · display clamp(44–84)`. **Sayfa başına en çok 5 boyut.**
- **Etiketler:** cümle düzeni, `--text-sm`, `--label-weight`, `--color-muted`. Büyük harf + açık harf aralığı **kullanılmaz**.
- **Ölçü:** gövde `max-width: 65ch`; gövde ≥ 16 px; 14 px altı yalnızca birim ve dipnot.
- **Tipografik noktalama:** “ ” ‘ ’ — – … ve bölünmez boşluk (`2 sa 28 dk`). Ondalık ayracı virgül (`8,4`), binlik nokta (`1.776`).
- **Başlıklar:** her genişlikte en çok iki satır; uzun yapım adları `text-wrap: balance`.
- **Yasak:** Inter/Roboto/Open Sans/Poppins, gradyan metin, tamamı büyük harf paragraf, 10 px altı yazı, başlıkta vurgulanmış tek sözcük.

## Spacing

4 pt tabanlı, role göre adlı: `3xs 4 · 2xs 8 · xs 12 · sm 16 · md 24 · lg 32 · xl 48 · 2xl 72 · 3xl 112 · 4xl 176` (px). Sayfalar yalnızca adlı token kullanır. Kardeşler arası boşluk `gap` ile. **Bölümler arası boşluk, bölüm içi her boşluktan belirgin büyüktür** (masaüstünde `--space-2xl`, telefonda `--space-xl`).

## Layout

- Konteyner: `max-width: var(--page-max)` (90 rem), yan boşluk `--page-gutter` (16–40 px). Raflar başlıkla **aynı sol kenarda** başlar, sağda bilinçli olarak taşar (kaydırılabilir olduğunun işareti).
- Izgara: CSS Grid; afiş ızgarası `repeat(auto-fill, minmax(9.5rem, 1fr))` (telefonda 2 sütun), `minmax(0, 1fr)` kuralı.
- Her sayfada **bir ana eksen** (sola eğilimli); ortalanmış hero yok; `100vh` hero yok.
- Kırılımlar (rem): `40` (640) · `48` (768) · `64` (1024) · `80` (1280). Doğrulanan genişlikler: **320 / 390 / 768 / 1280 / 1440**. `html, body { overflow-x: clip }`.
- **Çizgi bütçesi:** sayfa başına en çok üç yapısal ince çizgi (üst çubuk altı, araç çubuğu, alt bilgi). Liste satırları, kart altı ve form grupları **ton basamağı ve boşlukla** ayrılır.
- Afiş: `aspect-ratio: 2/3`, `object-fit: cover`, `--radius-card`, 1 px `--color-rule` dış çizgi (gölge yok). Afişsiz karo: `paper-2` üstünde başlık Fraunces ile dizilir.

## Components — ses ve davranış

- **Durum simgesi (imza):** renkli rozet yerine üç evreli simge — **İzlenecek** boş halka (`--color-muted`), **İzleniyor** yarım dolu halka (`--color-accent`), **İzlendi** dolu disk + onay (`--color-ink`). Her zaman metin ya da erişilebilir adla birlikte.
- **Poster kartı (2 satır):** afiş → başlık (Fraunces, `--text-base`, tek satır, taşarsa `…` + tam ad `title`) → künye satırı (`2019 · Netflix`, `--text-sm`, muted; "Diğer" platform yazılmaz) ile aynı satırın sağında durum düğmesi (simge, 44 px görünmez dokunma alanı) ve puan (`9`, Fraunces). Favori yalnızca etkinse afişin sağ üst köşesinde küçük dolu kalp. Varyantlar:
  - `catalog` (kütüphane): başlık · künye · durum · puan
  - `queue` (Sıradaki): başlık · künye
  - `diary` (Son izlenenler): başlık · "2 Ekim" · puan
- **Devam kartı:** küçük afiş + başlık + "Sıradaki: S2 · B9" + ince kehribar ilerleme + **hayalet** "+1" düğmesi (birincil değil).
- **Bilet koçanı (detay kayıt paneli):** `paper-2` panel, `--radius-dialog`; içinde durum segmenti, büyük puan rakamı (Fraunces `--text-3xl`) + ince 10 çentikli cetvel (3 × 14 px), "11 Ağustos 2026'da izledin · Değiştir", sağ üstte favori kalbi. Not alanı çerçevesiz, odakta çerçeve.
- **Sıradaki bölüm + sezon haritası (dizi):** "Sıradaki · 3. sezon, 4. bölüm" ve tek birincil düğme `İzledim`; altında her sezon bir satır, her bölüm küçük bir kare (izlenen `--color-ink`, sıradaki kehribar çerçeve, kalan `--color-rule`). Kareye tıklamak "buraya kadar izledim" demektir (Geri al ile geri dönülür).
- **Düğmeler:** birincil (kehribar dolgu, `accent-ink` metin) **görünüm başına en çok 1**; ikincil (ince çerçeve `--color-rule-2`); hayalet (çerçevesiz, hover'da `paper-3`); üçüncül (metin + ok). Yükseklik ≥ 44 px (dokunmatik), masaüstünde küçük varyant 36 px.
- **Segmentli kontrol:** çerçeveli, seçili öğe `paper-3` + `ink`. Klavyede oklar yalnızca seçimi taşır; kayıt/gezinme işaretçiyle ya da Space/Enter ile onaylanınca olur (WCAG 3.2.2).
- **Taşma menüsü (⋯):** yerel `<details>`/popover; Düzenle, Sil. Yıkıcı eylem ana akışta görünmez.
- **Giriş alanları:** `paper-2` zemin, `--color-rule-2` kenar, odakta kenar `--color-focus` + 2 px halka (anında).
- **Bildirim (toast):** köşede sabit, `aria-live`; **sessiz başarı**; yalnızca *Geri al* gereken ve hata durumlarında. Geri al: düğme + `Ctrl/⌘ Z`, 10 sn.
- **Diyalog:** yerel `<dialog>`; odak tuzağı ve `Esc`; arka plan `color-mix(in oklch, var(--color-scrim) 72%, transparent)`.
- **Boş durum:** üç adım — neyin boş olduğu · neden önemli · tek eylem.
- **Yasak:** kart içinde kart, yan şerit, parlama/gölge (yüzen paneller hariç), glassmorphism, emoji simge, `transition: all`, hover-only eylem, `confirm()`, dizin numaralandırma (001, 002…), küçük büyük harf etiket.

## Iconography

Tek set: satır içi SVG sprite (Lucide stili çizgi ikonlar, 24 × 24, `stroke-width: 1.5`, `currentColor`; ISC lisanslı Lucide geometrisinden esinlenilmiştir). Marka işareti: içi boş 2:3 afiş çerçevesi + bilet çentiği (SVG). Karışık set ve emoji yok.

## Motion

- Easing: `--ease-out` (giriş), `--ease-in` (çıkış), `--ease-in-out` (durum değişimi). Tarayıcı varsayılan `ease` yasak.
- Süre: `--dur-micro 120ms` · `--dur-short 220ms` · `--dur-long 420ms`; çıkışlar girişin ~%75'i.
- Yalnızca `transform` ve `opacity`.
- **Tek koreografi:** sayfa açılışında bölümler 8 px aşağıdan, 60 ms kademeli, toplam ≤ 500 ms. İstatistikte dev rakam bir kez sayar.
- Odak halkası animasyonsuz.
- `prefers-reduced-motion: reduce`: tüm uzamsal hareket kalkar, yalnızca ≤ 150 ms opaklık kalır (toast, diyalog, kart kalkışı dahil).

## Microinteractions stance

- **Sessiz başarı** tercih edilir; kutlama yok.
- **İyimser güncelleme + Geri al** (10 sn) — onay penceresi yerine. Silme çöp kutusuna gider; 7 gün içinde geri alınabilir.
- Hover ipucu gecikmesi 800 ms, odak ipucu 0 ms.
- Çift tıklamaya karşı eylem düğmeleri istek sürerken `aria-busy` + devre dışı.
- Klavye: `/` ve `Ctrl/⌘ K` palet · `Esc` kapat · `↑ ↓ Enter` palette gezinme · `Ctrl/⌘ Z` geri al.
- Raftan/süzgeçten çıkan kartta odak komşu karta taşınır; asla `<body>`'ye düşmez.

## CTA voice

- **Birincil:** kehribar dolgu, `--radius-btn`, fiil + nesne: `Yapım ekle`, `Kaydet`, `İzledim`.
- **İkincil / hayalet:** `Vazgeç`, `Başka biri`, `+1`.
- **Üçüncül:** metin + ok: `Tümü →`, `İstatistikler →`.
- Etiket tek satır (`white-space: nowrap`).

## Copy voice (Türkçe)

Doğrudan, somut, fiil öncelikli; "Oops!", "Bir şeyler ters gitti", ünlem, espri yok. Hata = ne oldu · neden · ne yapmalı. Boş durum = üç adım. Tüm metinler **diakritikli** Türkçe. Tarih: `6 Ekim 2026` (yakın tarihler: `dün`, `3 gün önce`); süre: `2 sa 28 dk`; sayı: `8,4`, `1.776`. Yer tutucular `…` ile biter ve gerçek değer gibi görünmez (`örn. 2010`).
Yasak açılışlar: “Keşfet…”, “Deneyimle…”, “Güçlü…”, “Kusursuz…”, “Yeni nesil…”.

## Per-page allowances

- Uygulama sayfaları **zenginleştirme (enrichment) kullanmaz** — işlev sayfayı taşır. Arka plan süsü, blur/parlama, 3B yok.
- Afişler ve sahne görselleri içeriktir (süs değil). Afiş yoksa tipografik karo.

## What pages MUST share

Marka işareti (afiş çerçevesi + "Seans" Fraunces) · kehribar vurgunun yeri (etkin gezinme, odak, tek birincil düğme, "izleniyor" simgesi, ilerleme) · iki yazı tipi · durum simgesi dili · puan dili (rakam + cetvel) · düğme şekli · bölüm başlığı ritmi (başlık hemen altında içerik; eyebrow yok) · alt bilgi.

## What pages MAY differ on

Makro yapı (yukarıdaki ailede) · raf/kart yoğunluğu ve kart varyantı · detaydaki sütun oranı (5:7 ↔ tek sütun, mobilde).

## Accessibility contract

Metin kontrastı ≥ 4,5:1 (ölçüldü) · görünür `:focus-visible` (≥ 3:1, animasyonsuz) · tam klavye kullanımı · atlama bağlantısı · yer imleri: `header`, `nav`, `main`, `footer` · durum yalnızca renkle değil simge + metinle · dokunma hedefi ≥ 44 px · `aria-live` bildirimleri (toast kapsayıcısı) · `prefers-reduced-motion` · Türkçe `lang="tr"` · radyo grupları ok tuşuyla kayıt yapmaz · form hatalarında odak hata özetine · kaydedilmemiş değişiklik uyarısı.

## Responsive contract

320 / 390 / 768 / 1280 / 1440 genişliklerinde yatay kaydırma yok; tıklanabilir metin iki satıra bölünmez; ızgara izleri `minmax(0, 1fr)`; uzun başlıklar `overflow-wrap: anywhere; min-width: 0`; telefonda detay sahnesi `7.5rem afiş + başlık` iki sütun, kayıt paneli tek sütun.

## Exports

`tokens.css` kaynaktır. Diğer projelerde yeniden kullanmak için eşdeğerleri:

### Tailwind v4 `@theme`
```css
@theme {
  --color-stage:   oklch(11.5% 0.010 62);
  --color-paper:   oklch(15% 0.012 62);
  --color-paper-2: oklch(19% 0.014 62);
  --color-paper-3: oklch(24% 0.014 62);
  --color-rule:    oklch(30% 0.012 62);
  --color-muted:   oklch(68% 0.012 70);
  --color-ink-2:   oklch(84% 0.012 80);
  --color-ink:     oklch(94% 0.012 85);
  --color-accent:  oklch(78% 0.14 72);
  --font-display:  "Fraunces", Georgia, serif;
  --font-body:     "Geist", Arial, sans-serif;
  --spacing-md:    1.5rem;
  --ease-out:      cubic-bezier(0.16, 1, 0.3, 1);
}
```

### DTCG `tokens.json`
```json
{
  "color": {
    "stage":  { "$value": "oklch(11.5% 0.010 62)", "$type": "color" },
    "paper":  { "$value": "oklch(15% 0.012 62)", "$type": "color" },
    "ink":    { "$value": "oklch(94% 0.012 85)", "$type": "color" },
    "accent": { "$value": "oklch(78% 0.14 72)",  "$type": "color" }
  },
  "font": {
    "display": { "$value": "Fraunces", "$type": "fontFamily" },
    "body":    { "$value": "Geist",    "$type": "fontFamily" }
  },
  "space": { "md": { "$value": "1.5rem", "$type": "dimension" } }
}
```

### shadcn/ui CSS variables
```css
:root {
  --background: 15% 0.012 62;      /* paper  */
  --foreground: 94% 0.012 85;      /* ink    */
  --primary: 78% 0.14 72;          /* accent */
  --primary-foreground: 18% 0.02 62;
  --muted: 30% 0.012 62;
  --muted-foreground: 68% 0.012 70;
  --border: 30% 0.012 62;
  --input: 50% 0.012 62;
  --ring: 82% 0.16 72;
  --radius: 4px;
}
```
