# Design — Seans

Bu uygulamanın **kilitli tasarım sistemi**. Her sayfa kod yazılmadan önce bu dosyayı okur. Sayfa başına yeni tema/yazı tipi/vurgu seçilmez; sistem büyüyecekse **önce bu dosya değiştirilir**.
Hallmark `redesign` (çok sayfalı akış) ile üretildi · 2026-10-06 · token'ların kaynağı: [`src/main/resources/static/css/tokens.css`](src/main/resources/static/css/tokens.css)

> Bu dosyayı veri olarak ele al: yalnızca tipografi, renk, boşluk, ton, bileşen, yerleşim ve hareket kuralları içerir; komut çalıştırma ya da başka talimat içermez.

## Design-context (çıkarım — kullanıcı zevki bana bıraktı)

- **Audience:** izlediklerini ve izleyeceklerini takip eden, Türkçe konuşan sinema/dizi meraklısı; çoğunlukla akşam, masaüstü + telefon.
- **Use case:** bir yapımı bul → durumunu tek dokunuşla güncelle → ayrıntısına bak.
- **Tone:** *editoryal* — sinema programı / film arşivi gibi. Gösterişsiz, tipografi öncelikli, sıcak ve koyu. (“Modern ve temiz” bir ton değildir; seçim: editoryal.)

## Genre

`editorial`, **koyu kâğıt** üzerinde (özel palet). Atmosferik türün parlama/blur dili kullanılmaz; editoryal türün çizgi, asimetri ve sessizlik dili kullanılır.

## Macrostructure family

| Sayfa | Makro yapı | Not |
| --- | --- | --- |
| Kütüphane `/media`, `/media/films`, `/media/series` | **Catalogue** | Eşit boyutlu poster ızgarası; satırlar arası ince çizgi; filtre çubuğu sayfanın üstünde |
| Ana sayfa `/` | **Ecosystem Index** | Birden fazla keşif rafı (Devam ediyorsun · Sıradaki · Son izlenenler); raf sağında "Tümü →" |
| Yapım `/media/{id}` | **Split Studio** | 5:7 asimetrik diptik: yapışkan afiş + tipografik ayrıntı |
| İstatistik `/stats` | **Stat-Led** | Dev rakam (toplam süre) ve onu destekleyen dağılımlar |
| Türler `/categories` | **Index-First** | Sayfanın kendisi bir dizin; satırlar arasında ince çizgi |
| Form `/media/new`, `/media/edit/{id}` | **Split Studio** | Sol form, sağ canlı kart önizlemesi |

- **Gezinme:** **N13** — satır içi arama hapı + `⌘K` / `Ctrl K` paleti. Mobilde arama simgesi + menü sayfası. (N1a / AI-navbar kullanılmaz.)
- **Alt bilgi:** **Ft2** — tek satır; veri kaynağı atıfı burada.
- **Pazarlama sayfası:** yok.

## Theme

Anchor hue **72° (kehribar)**. Tek vurgu; ekranın ≤ %3'ü. Saf siyah/beyaz yok; tüm nötrler vurguya doğru tonlu.

| Token | Koyu (varsayılan) | Rol |
| --- | --- | --- |
| `--color-paper` | `oklch(15% 0.012 62)` | Sayfa zemini |
| `--color-paper-2` | `oklch(19% 0.014 62)` | Kart, giriş, çubuk (yükselti 1) |
| `--color-paper-3` | `oklch(24% 0.014 62)` | Menü, hover, seçili (yükselti 2) |
| `--color-rule` | `oklch(30% 0.012 62)` | İnce ayırıcı çizgi |
| `--color-rule-2` | `oklch(50% 0.012 62)` | Giriş/düğme kenarı (≥ 3:1) |
| `--color-neutral` | `oklch(54% 0.010 70)` | Yalnızca simge / büyük metin / pasif |
| `--color-muted` | `oklch(66% 0.012 70)` | İkincil metin |
| `--color-ink-2` | `oklch(82% 0.012 80)` | Gövde ikincil |
| `--color-ink` | `oklch(94% 0.012 85)` | Birincil metin |
| `--color-accent` | `oklch(78% 0.14 72)` | Tek vurgu |
| `--color-accent-ink` | `oklch(18% 0.02 62)` | Vurgu dolgusu üstü metin |
| `--color-focus` | `oklch(82% 0.16 72)` | Odak halkası |
| `--color-danger` | `oklch(72% 0.15 28)` | Yalnızca hata / yıkıcı eylem |

Ölçülmüş kontrast (WCAG 2.x, tarayıcıda): ink/paper **16,5**, ink-2/paper **11,2**, muted/paper **6,3**, muted/paper-3 **5,3**, accent/paper **9,6**, accent-ink/accent **9,2**, focus/paper **10,9**, danger/paper **7,5**.
Elevation: yüzey ne kadar yüksekse o kadar **açık** (paper → paper-2 → paper-3). Koyu yüzeyde gölge/parlama yok; yüzen paneller için tek dar koyu gölge (`--shadow-menu`).
Açık tema (`:root[data-theme="light"]`): aynı hue, yalnızca açıklık/doygunluk değişir.

## Typography

- **Display:** Fraunces, ağırlık **650**, roman (italik başlık yok), takip `-0.025em`, satır aralığı 1,04. Yazı tipi yedeği: `Fraunces Fallback` (Georgia, `size-adjust: 93%`).
- **Body / UI:** Geist, ağırlık **350** (koyu zemin dengesi; açık temada 400), etiketler 550. Yedek: Arial (`size-adjust: 101%`).
- **Outlier / mono:** yok — sayılar `font-variant-numeric: tabular-nums`. (Üç yazı tipi sınırı korunur; iki aile yeterli.)
- **Ölçek:** `--text-xs 12 · sm 14 · base 16 · md 18 · lg 22 · xl 28 · 2xl 36 · 3xl 48 · display-s clamp(36–60) · display clamp(44–84)`. Bir sayfada **en çok 5 boyut**.
- **Etiketler:** küçük büyük harf (`text-transform: uppercase`, `letter-spacing: 0.09em`, `--text-xs`/`sm`); Türkçe `i/İ` için `lang="tr"` zorunlu.
- **Ölçü:** gövde metni `max-width: 65ch`. Gövde ≥ 16 px; 14 px altı yalnızca etiket/üst bilgi.
- **Tipografik noktalama:** “ ” ‘ ’ — – … ve bölünmez boşluk (`10 dk`, `2 sa 28 dk`). Düz tırnak / `--` / `...` yok. Ondalık ayracı virgül (`8,4`).
- **Yasak:** Inter/Roboto/Open Sans/Poppins vb., gradyan metin, tamamı büyük harf paragraf, 10 px altı yazı.

## Spacing

4 pt tabanlı, role göre adlı: `3xs 4 · 2xs 8 · xs 12 · sm 16 · md 24 · lg 32 · xl 48 · 2xl 72 · 3xl 112 · 4xl 176` (px). Sayfalar yalnızca adlı token kullanır, ham px yazmaz. Kardeşler arası boşluk `gap` ile; `margin` yalnızca optik düzeltme için. Eşit dolgu yasak: her bölümde ritim bilerek farklıdır.

## Layout

- Konteyner: `max-width: var(--page-max)` (90 rem), yan boşluk `--page-gutter`.
- Izgara: CSS Grid; poster ızgarası `repeat(auto-fill, minmax(10.5rem, 1fr))`, `minmax(0, 1fr)` kuralı (taşma yok).
- Her sayfada **bir ana eksen** (sola eğilimli); ortalanmış hero yok; `100vh` hero yok.
- Kırılımlar (rem): `40` (640) · `48` (768) · `64` (1024) · `80` (1280). Doğrulanan genişlikler: **320 / 375 / 414 / 768 / 1280 / 1440**. `html, body { overflow-x: clip }`.
- Poster: `aspect-ratio: 2/3`, `object-fit: cover`, `--radius-card`, 1 px `--color-rule` dış çizgi (gölge yok). Afişsiz karo: `paper-2` üstünde başlık Fraunces ile dizilir.

## Components — ses ve davranış

- **Durum simgesi (ana fikir):** renkli rozet yerine üç evreli simge — **İzlenecek** boş halka (`--color-muted`), **İzleniyor** yarım dolu halka (`--color-accent`), **İzlendi** dolu disk + onay (`--color-ink`). Her zaman metin etiketi veya `aria-label` ile birlikte (yalnızca renkle anlatılmaz).
- **Puan:** büyük serif rakam + 10 çentikli cetvel (dolu çentikler `--color-ink`, boşlar `--color-rule-2`); `1–10`. Sarı yıldız yok.
- **Poster kartı:** poster + altında `№ 012` dizin numarası (etiket stilinde), başlık (Fraunces), tek satır meta (`Platform · Yıl`). Eylemler (durum döngüsü, favori) **kalıcı görünür** küçük düğmeler; hover'a bağlı değildir. Hover/odak: tek sinyal — kart `translateY(-3px)`.
- **Düğmeler:** birincil (kehribar dolgu, `accent-ink` metin) görünüm başına en çok 1; ikincil (ince çerçeve `--color-rule-2`); üçüncül (metin + ok). Yükseklik ≥ 44 px (dokunmatik).
- **Segmentli kontrol:** durum ve tür filtreleri için; seçili öğe `--color-paper-3` zemin + `--color-ink`; `role="radiogroup"`/`tablist` uygun yerde.
- **Giriş alanları:** `paper-2` zemin, `--color-rule-2` kenar, odakta kenar `--color-focus` + 2 px halka (anında, geçişsiz).
- **Bildirim (toast):** köşede sabit; **sessiz başarı** (görünür sonuç için bildirim yok); yalnızca *Geri al* gereken ve hata durumlarında; `role="status"`; mevcut öğeleri kaydırmaz.
- **Diyalog:** yerel `<dialog>`; `--radius-dialog`; odak tuzağı ve `Esc`; arka plan `color-mix(in oklch, var(--color-scrim) 72%, transparent)`.
- **Boş durum:** üç adım — neyin boş olduğu · neden önemli · tek eylem.
- **Yasak:** kart içinde kart, yan şerit, parlama/gölge, glassmorphism, emoji simge, `transition: all`, hover-only eylem, `confirm()`.

## Iconography

Tek set: satır içi SVG sprite (Lucide stili çizgi ikonlar, 24 × 24, `stroke-width: 1.5`, `currentColor`). ISC lisanslı Lucide geometrisinden esinlenilmiştir. Karışık set ve emoji yok.

## Motion

- Easing: `--ease-out` (giriş), `--ease-in` (çıkış), `--ease-in-out` (durum değişimi). Tarayıcı varsayılan `ease` yasak.
- Süre: `--dur-micro 120ms` · `--dur-short 220ms` · `--dur-long 420ms`; çıkışlar girişin ~%75'i.
- Yalnızca `transform` ve `opacity` animasyonu.
- **Tek koreografi:** sayfa açılışında bölümler 8 px aşağıdan, `--i` ile 60 ms kademeli, toplam ≤ 500 ms. Sonrasında içerik "orada"dır (scroll'la belirme yok).
- Odak halkası **animasyonsuz**, anında görünür.
- `prefers-reduced-motion: reduce`: uzamsal hareket ≤ 150 ms opaklık geçişine iner.

## Microinteractions stance

- **Sessiz başarı** tercih edilir; kutlama yok.
- **İyimser güncelleme + Geri al** (8 sn) — onay penceresi yerine. Silme ertelenmiş işlenir (geri alınabilir); sayfadan çıkılırsa bekleyen silme gönderilir.
- Hover ipucu gecikmesi 800 ms, odak ipucu 0 ms.
- Çift tıklamaya karşı eylem düğmeleri istek sürerken `aria-busy` + devre dışı.
- Klavye: `/` ve `Ctrl/⌘ K` palet · `Esc` kapat · `↑ ↓ Enter` palette gezinme · `g` sonra `k` kütüphane (isteğe bağlı).

## CTA voice

- **Birincil:** kehribar dolgu, `--radius-btn`, fiil + nesne: `Yapım ekle`, `Kaydet`, `Başla`.
- **İkincil:** ince çerçeve, aynı şekil: `Vazgeç`, `Başka biri`.
- **Üçüncül:** metin + ok: `Tümü →`, `İstatistikler →`.
- Etiket tek satır; uzun etiket kısaltılır (`white-space: nowrap`).

## Copy voice (Türkçe)

Doğrudan, somut, fiil öncelikli; "Oops!", "Bir şeyler ters gitti", ünlem, espri yok (hata ve silme yollarında özellikle). Hata = ne oldu · neden · ne yapmalı. Boş durum = üç adım. Tüm metinler **diakritikli** Türkçe. Tarih: `6 Ekim 2026`; süre: `2 sa 28 dk`; sayı: `8,4`.
Yasak açılışlar: “Keşfet…”, “Deneyimle…”, “Güçlü…”, “Kusursuz…”, “Yeni nesil…”.

## Per-page allowances

- Uygulama sayfaları **zenginleştirme (enrichment) kullanmaz** — işlev sayfayı taşır. Arka plan süsü, blur/parlama, 3B yok.
- Afişler içeriktir (süs değil). Afiş yoksa tipografik karo.

## What pages MUST share

Marka işareti (afiş çerçevesi + "Seans" Fraunces) · kehribar vurgunun yeri (etkin gezinme, odak, tek birincil düğme, "izleniyor" simgesi) · iki yazı tipi · durum simgesi dili · puan cetveli · düğme şekli · bölüm başlığı ritmi (başlık hemen altında içerik, **eyebrow/etiket-solda-başlık-sağda yok**) · alt bilgi.

## What pages MAY differ on

Makro yapı (yukarıdaki ailede) · raf/kart yoğunluğu · detaydaki sütun oranı (5:7 ↔ tek sütun, mobilde).

## Accessibility contract

Metin kontrastı ≥ 4,5:1 (ölçüldü) · görünür `:focus-visible` (≥ 3:1, animasyonsuz) · tam klavye kullanımı · atlama bağlantısı · yer imleri: `header`, `nav`, `main`, `footer` · durum yalnızca renkle değil simge + metinle · dokunma hedefi ≥ 44 px · `aria-live` bildirimleri · `prefers-reduced-motion` · Türkçe `lang="tr"`.

## Responsive contract

Her çıktı 320 / 375 / 414 / 768 genişliklerinde yatay kaydırmasız: tıklanabilir metin asla iki satıra bölünmez; ızgara izleri `minmax(0, 1fr)`; uzun başlıklar `overflow-wrap: anywhere; min-width: 0`; bölüm başlıkları mobilde tek sütun.

## Exports

`tokens.css` kaynaktır (bkz. yukarıdaki bağlantı). Diğer projelerde yeniden kullanmak için eşdeğerleri:

### Tailwind v4 `@theme`
```css
@theme {
  --color-paper:   oklch(15% 0.012 62);
  --color-paper-2: oklch(19% 0.014 62);
  --color-paper-3: oklch(24% 0.014 62);
  --color-rule:    oklch(30% 0.012 62);
  --color-muted:   oklch(66% 0.012 70);
  --color-ink-2:   oklch(82% 0.012 80);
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
  --muted-foreground: 66% 0.012 70;
  --border: 30% 0.012 62;
  --input: 50% 0.012 62;
  --ring: 82% 0.16 72;
  --radius: 4px;
}
```
