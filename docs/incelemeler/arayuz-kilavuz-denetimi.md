# Seans: Web Interface Guidelines denetimi

Kaynak: vercel-labs/web-interface-guidelines `command.md` (2026-10-14'te alındı). Kod değiştirilmedi.
Kapsam: `templates/**/*.html`, `static/css/*.css`, `static/js/*.js`; bağlam: `design.md`, `WebSecurityFilter.java`, `ViewFormatter.java`.
Biçim: `dosya:satır — sorun — öneri [önem]`. Önem: critical / major / minor. "doğrulanmalı" = tarayıcıda / ekran okuyucuyla teyit edilmeli.
Not: Kılavuzun "Title Case" ve "Chicago style" kuralları Türkçe arayüze uygulanmadı.

Toplam: **2 critical · 14 major · 58 minor** (74 bulgu; [✓]/[—] satırları sayılmadı)

---

## src/main/resources/templates/fragments/nav.html

nav.html:23-27 — Mobilde (<60rem) arama hapı yalnızca simgeden oluşuyor. `.searchpill__text` `display:none` ile gizlendiği için (components.css:259-262) düğmenin erişilebilir adı kalmıyor; svg ve kbd `aria-hidden`. — `aria-label="Ara"` ekle ya da metni `.visually-hidden` ile gizle (`.nav__add span` gibi). [critical]
nav.html:43-51 — Tema anahtarı 60rem'in altında gizli (components.css:284-286), mobil menüde de yok, bu yüzden telefon ve tablet kullanıcıları tema seçemiyor. — Anahtarı `.nav__sheet` içine ekle ya da mobilde görünür bırak. [major]
nav.html:33-36 — Tema düğmesi mevcut durumu bildirmiyor: etiket hep "Temayı değiştir", `aria-pressed` yok. — `aria-pressed` ekle ya da etiketi duruma göre değiştir ("Açık temaya geç"). [minor]
nav.html:13, 60-61 — Marka adlarında ("Seans", "TVmaze", "Wikipedia") `translate="no"` yok. — Ekle (platform adları için de). [minor]

## src/main/resources/templates/fragments/overlays.html

overlays.html:64 — Bildirim kapsayıcısı yalnızca `role="region"`. `aria-live` yok, core.js:61-108 de toast'a `role="status"`/`role="alert"` vermiyor. Hata ve "Geri al" bildirimleri ekran okuyucuya hiç ulaşmıyor; iyimser güncelleme geri alındığında kullanıcının haberi olmuyor. design.md:88 `role="status"` istiyor. — Kapsayıcıya `aria-live="polite"` ekle; hata toast'ına `role="alert"` ver. [critical]
overlays.html:14 — Combobox'ta `aria-expanded="true"` sabit. — Liste boşken ya da gizliyken `false` yap (shell.js `render()` içinde). [minor]
overlays.html:16 — Kapat düğmesinin görünen metni "Esc", erişilebilir adı "Paleti kapat"; ad görünen metni içermiyor (WCAG 2.5.3). Dokunmatik cihazda "Esc" anlamsız. Hedef 32px (components.css:1182-1189). — `aria-label="Paleti kapat (Esc)"` kullan; coarse işaretçide ✕ simgesi göster ve hedefi 44px yap. [minor]
overlays.html:25 — `role="status"` ile `aria-live="polite"` birlikte kullanılmış (fazla aria; status zaten polite). — `aria-live`'ı kaldır. [minor]
overlays.html:13 — Placeholder "…" ile bitmiyor ve örnek göstermiyor. — "Yapım, yönetmen ya da oyuncu ara…" yap. [minor]

## src/main/resources/templates/fragments/cards.html

cards.html:12 — Her afişte `loading="lazy"` var. Detay sayfasının ana afişi (detail.html:20, LCP adayı) ve ilk satırdaki kartlar da tembel yükleniyor. — Fragment'a parametre ekle; detayda `loading="eager" fetchpriority="high"` kullan, ızgaranın ilk ~6 kartını eager yap. [major]
cards.html:11 — `srcset` x-tanımlayıcılı (ViewFormatter.java:121): 2x ekranda ~170px'lik karta `original_untouched` (tam çözünürlük) iniyor. Detaydaki 22rem afişe ise 1x'te 210px'lik `medium_portrait` gidiyor, bu yüzden bulanık görünüyor. — w-tanımlayıcı ile `sizes` kullan ya da detay için ayrı kaynak seç. [minor]
cards.html:44-45 — `aria-pressed` ile birlikte etiket de değişiyor ("Favorilere ekle" / "Favorilerden çıkar"). Ekran okuyucu "Favorilerden çıkar, basılı" diyor, bu çelişkili. actions.js:44-45 aynı deseni koruyor. — Sabit etiket kullan ("Favori: {başlık}") ve durumu yalnızca `aria-pressed` taşısın. [minor]
cards.html:61 — Rolü olmayan `<span>` üzerinde `aria-label` var; generic öğede yasak ve çoğu ekran okuyucu yok sayıyor. — `role="img"` ekle ya da görünür metnin yanına `.visually-hidden` "Puan:" yaz. [minor]
cards.html:86-88 — "Devam ediyorsun" listesindeki her satırda düğme adı yalnızca "1 bölüm": fiil yok, artı simgesi `aria-hidden`, yapım adı yok. Listede birden çok aynı adlı düğme oluşuyor. — `aria-label="{başlık}: 1 bölüm ilerlet"` ya da görünür "+1 bölüm" kullan. [major]
cards.html:37, 71 — `tabindex="-1"` + `aria-hidden` ile verilmiş yinelenen afiş bağlantısı kabul edilebilir. [✓ bilgi]

## src/main/resources/templates/fragments/layout.html

layout.html:16 — `theme-color` tek ve sabit (#0f0a06). Açık tema rengi ancak ertelenmiş shell.js çalışınca geliyor (shell.js:41-44); JS kapalıysa ya da ilk boyamada uyumsuz. — `media="(prefers-color-scheme: light)"` ve `media="(prefers-color-scheme: dark)"` olan iki meta kullan. [minor]
layout.html:40-43 — Sunucunun yazdığı flash mesajı yükleme anında DOM'da hazır olan bir `role="status"`/`role="alert"`. Canlı bölge içeriği yüklemede genelde okunmaz. — Doğrulanmalı. Gerekirse mesajı yüklemeden sonra canlı bölgeye yaz ya da `tabindex="-1"` ile odak ver. [minor]
layout.html:14-15 — viewport (zoom engeli yok), `color-scheme`, `viewport-fit=cover` + safe-area (base.css:41, components.css:383, 1021-1023) uygun. [✓]

## src/main/resources/templates/index.html

index.html:14-15 — Sayılar ham basılıyor (`stats.watching`, `stats.toWatch`), oysa aynı sayfada şerit `@fmt.number` kullanıyor (83-91). — Tutarlılık için `@fmt.number`. Ayrıntı için aşağıdaki "Sayı biçimi" grubuna bak. [minor]

## src/main/resources/templates/library.html

library.html:24-41 + library.js:17-20 — Radyo ya da select değişince form hemen gönderiliyor. Klavyeyle radyo grubunda ok tuşları her basışta sayfayı yeniden yüklüyor ve odak sayfa başına düşüyor (WCAG 3.2.2). Select'te ↑/↓ da aynı sonucu veriyor. — Radyolarda yalnızca işaretçi ile yapılan değişiklikte gönder (`pointerdown` bayrağı) ya da segmentleri `<a href="?status=…">` bağlantılarına çevir. Yeniden yüklemeden sonra odağı son denetime geri ver. [major]
library.html:12 — `aria-live` `<p>` üzerinde ama `aria-atomic` yok: yalnızca "12" okunuyor ("yapım" okunmuyor). Anlık aramada her tuşta anons oluyor (library.js:58). — `aria-atomic="true"` ekle; anonsu ~500ms debounce et. [minor]
library.html:89-94 — Başlık hiyerarşisi atlıyor: h1'den sonra kart başlıkları doğrudan h3 (cards.html:50), arada h2 yok. — Izgaraya görsel olarak gizli bir h2 ("Sonuçlar") ekle. [minor]
library.html:115 — "Enter'a" düz kesme işaretiyle yazılmış; library.js:63 ise "Enter’a" kullanıyor. — "Enter’a" yap. [minor]
library.html:84 + pages.css:287-289 — JS açıkken submit düğmesi `display:none`. Enter ile örtük gönderim tarayıcıya bağlı; boş durum metni buna güveniyor. — Doğrulanmalı (Safari/Chrome). Gerekirse düğmeyi `.visually-hidden` ile gizle. [minor]
library.html:89 + pages.css:291 — Tüm kütüphane tek listede render ediliyor; sayfalama ya da `content-visibility` yok. — Liste 50+ öğeyi geçiyorsa `.grid > .poster { content-visibility: auto; contain-intrinsic-size: … }` ekle (doğrulanmalı: gerçek boyut). [minor]
library.html:77 — Placeholder "…" ile bitmiyor. — "Başlık, yönetmen, oyuncu…" yap. [minor]
library.html:19 — Süzgeçlerin GET formu ile URL'de tutulması kılavuza uygun. [✓]

## src/main/resources/templates/detail.html

detail.html:62-71 + detail.js:79-90 — Durum radyoları her `change`'de API'ye yazıyor. Ok tuşlarıyla gezinmek ara durumları kaydediyor: "İzlendi"den geçmek tarih ya da ilerleme yazıp silebiliyor (actions.js `lostData`). İstek sürerken gelen ikinci değişiklik `busy` korumasıyla geri sarılıyor, bu yüzden seçim kullanıcının elinin altından kayıyor. — Değişikliği ~400ms debounce et ve yalnızca son değeri gönder, ya da tıklama/Space ile onaylanınca gönder. [major]
detail.html:101-109 + detail.js:107-122 — Puan cetvelinde de her ok tuşu kayıt yapıyor. Daha ciddisi: `readout` ve "Puanı kaldır" iyimser güncelleniyor (detail.js:110-111, 118-119), ama `rollback` yalnızca radyoları geri alıyor (101-103). Hata ya da busy reddi sonrası gösterge yanlış puanı gösteriyor. — rollback içinde readout ile clearRating.hidden'ı da geri yükle; gönderimi debounce et. [major]
detail.html:87-92 — "-1" ve "+1" düğmelerinin ikisinin de erişilebilir adı "1 bölüm" (simgeler `aria-hidden`). — `aria-label="1 bölüm geri al"` / `"1 bölüm ilerlet"` ya da görünür "−1 bölüm" / "+1 bölüm". [major]
detail.html:18 — `aside aria-label="Afiş"` içinde yalnızca `alt=""` görsel var, landmark boş kalıyor. — Ya `alt="{başlık} afişi"` ver ya da aside/aria-label'ı kaldır. [minor]
detail.html:62 — fieldset hem `<legend>` hem `aria-labelledby` ile adlandırılmış (fazla aria). — Birini kaldır; legend yeterli. [minor]
detail.html:78 — Rolü olmayan `div` üzerinde `aria-labelledby`, yok sayılıyor. — `role="group"` ekle. [minor]
detail.html:83-85 — Toplam bilinmiyorsa `max = izlenen+1` olduğu için çubuk neredeyse dolu görünüyor ve yanıltıyor. — Toplam yoksa meter'ı gizle. [minor]
detail.html:128-131 — `aria-pressed` ile birlikte metin de değişiyor ("Favorilerde" / "Favorilere ekle"); cards.html:44 ile aynı çift durum sorunu. — Sabit metin + aria-pressed. [minor]
detail.html:139-142 + detail.js:149-152 — `role="status"` + `aria-live` birlikte (fazla). Ayrıca her 900ms duraklamada "Kaydediliyor…" ve "Kaydedildi." okunuyor, gürültülü. — `aria-live`'ı kaldır; "Kaydediliyor…" metnini canlı bölge dışında göster, yalnızca hata/kaydedildi anons edilsin. [minor]
detail.html:140 — Placeholder "…" ile bitmiyor. [minor]
detail.html:153-157 — JS kapalıyken silme formu doğrudan POST ediyor: onay da yok, geri alma da. — Sunucu tarafında onay sayfası ya da yumuşak silme. [minor]

## src/main/resources/templates/media-form.html

media-form.html:26-33 — Sunucu hata özeti yüklemede `role="alert"` ile geliyor ama hiçbir yerde odaklanılmıyor (form.js'te de yok). Kılavuz: "focus first error on submit". — Özete `tabindex="-1"` ver ve form.js'de yüklemede `.form-errors` varsa `focus()` çağır. [major]
media-form.html:24 + form.js (tümü) — Uzun formda kaydedilmemiş değişiklik uyarısı (`beforeunload`) yok; "Vazgeç", gezinme ve ⌘K paleti veriyi sessizce kaybettiriyor. category-form.html:20 için de aynısı geçerli. — `dirty` bayrağı + `beforeunload`; submit'te temizle. [major]
media-form.html:30 — Özet bağlantıları `#{fieldName}`'e gidiyor; `type`, `watchStatus`, `rating`, `favorite` hatalarında hedef id yok (radyolar `th:field` kullanmıyor, id'ler `rate-n`). — Doğrulanmalı. Alan → id eşlemesi ekle (ör. type → ilk radyo). [minor]
media-form.html:19 — Metin "Yıldızlı olmayan alanlar isteğe bağlıdır" diyor ama formda yıldız yok; zorunlu alanlar "(zorunlu)" ile işaretli. — "Zorunlu olmayan alanlar…" yap. [minor]
media-form.html:53, 173 — fieldset hem legend hem `aria-labelledby` ile adlandırılmış, ayrıca görünür bir span etiketi var (fazla aria). — Görünür span'ı legend yap, aria-labelledby'ı kaldır. [minor]
media-form.html:80, 105, 114 — Placeholder'lar ("2010", "148", "Leonardo DiCaprio, Elliot Page") "…" ile bitmiyor. — "örn. 2010…" yap. [minor]
media-form.html:237-239 + form.js:109-114 — Gönderimde yalnızca `aria-busy` ve opaklık değişiyor; "Kaydediliyor…" metni ya da spinner yok. — Etiketi "Kaydediliyor…" yap. [minor]
media-form.html:245-263 — Önizleme kartında h3 kullanılmış ve önünde h2 yok (h1'den h3'e atlıyor). Önizleme form içeriğini ekran okuyucuya yineliyor. — Önizlemeye `aria-hidden="true"` ver ya da başlığı `<p>` yap. [minor]

## src/main/resources/templates/categories.html

categories.html:40-44 — Tür silme anında POST ediliyor; onay da yok, geri alma da (sayfada betik yok, satır 58). — Detaydaki gibi "Geri al" toast'ı ya da yumuşak silme. Veri kaybı küçük (yalnızca boş türler), ama kılavuz "never immediate" diyor. [major]
categories.html:15, 31 — Sayılar ham basılıyor. — `@fmt.number`. [minor]

## src/main/resources/templates/stats.html

stats.html:14 — `<p>` üzerinde `aria-label` (paragraph rolünde yasak, güvenilmez). — Görünür metne `.visually-hidden` "Toplam izleme süresi:" ekle, aria-label'ı kaldır. [minor]
stats.html:20-22, 42, 66, 93, 116, 120 — Sayılar ham basılıyor (`@fmt.number` yok). [minor]

## src/main/resources/templates/category-form.html · error.html · fragments/icons.html

✓ geçti (category-form: kaydedilmemiş değişiklik uyarısı yukarıda media-form.html:24 maddesinde.)

---

## src/main/resources/static/css/base.css

base.css:15 — `scroll-padding-top` yalnızca nav yüksekliğini hesaba katıyor. Masaüstü kütüphanede yapışkan araç çubuğu (pages.css:328-332, 2 satır) geri Tab'da odaklanan kartı örtüyor. Formdaki yapışkan alt eylem çubuğu da (pages.css:835-845) alttaki odaklı alanı örtüyor, çünkü `scroll-padding-bottom` yok. — Doğrulanmalı (yükseklikler). `.library` sayfasında `scroll-padding-top`'a araç çubuğu yüksekliğini ekle; `html:has(.form-actions){scroll-padding-bottom: …}` ekle. [major]
base.css:223-242 — Azaltılmış harekette yalnızca `.reveal` opaklığa iniyor. toast-in/out (components.css:1090-1098), dialog-in scale (1146-1149), poster kalkışı (871-876), ok kayması (1419-1421) ve `.btn:active` translate 150ms'ye kısalıyor ama hareket hâlâ var; design.md:104 "uzamsal hareket → opaklık" diyor. — Bu keyframe'lere reduce varyantı ekle (yalnız opacity); hover transform'larını `no-preference` sorgusuna al. [minor]
base.css (genel) — Hiçbir yerde `touch-action: manipulation` ya da `-webkit-tap-highlight-color` yok. — Düğme, bağlantı ve label'lara `touch-action: manipulation` ekle; tap-highlight'ı bilinçli ayarla. [minor]
base.css:138-145 — `:focus{outline:none}` + `:focus-visible` halkası doğru. [✓]

## src/main/resources/static/css/components.css

components.css:1018-1029 — Toast'lar top layer'da değil. Modal açıkken (pick diyaloğu, shell.js:150 `errorToast`) toast `::backdrop`'un altında kalıyor ve inert oluyor: hata toast'ı kendiliğinden kapanmıyor ve tıklanamıyor. — Doğrulanmalı. Toast host'unu `popover="manual"` yap ya da açık dialog içine taşı; dialog içindeki hatayı satır içinde göster. [major]
components.css:1164-1171 — Palet girişinde `outline:none` var ama yerine odak göstergesi yok. — `.palette__field:focus-within { box-shadow/border }` ekle. [minor]
components.css:665-673 — Puan çentiği dokunma hedefi 24px genişliğinde (design.md:141 ≥44px istiyor); `pointer: coarse` için büyütme yok. — Coarse işaretçide genişliği ≥2.75rem yap ya da cetveli iki satıra böl. [minor]
components.css:1303-1308 — `.pick__result` kaydırılabilir ama `overscroll-behavior: contain` yok. [minor]
components.css:237-240 — `aria-current` göstergesi odak halkasıyla aynı (2px outline), "şu anki sayfa" ile "odak" ayırt edilemiyor. — Farklı bir işaret kullan (alt çizgi, dolgu). [minor]
components.css:748, pages.css:677 — `.score b` ve `.toplist__rank` hizalı sayı sütunlarında `tabular-nums` yok. [minor]
components.css:55-58, 132, 212, 446 — `transition: all` yok, özellikler tek tek listelenmiş; z-index token ölçeğinden geliyor. [✓]
components.css:434-447 — select/input için açık `background` + `color` (Windows koyu mod) var. [✓]

## src/main/resources/static/css/pages.css

pages.css:135-146, 231-238 — Yatay raflarda ve süzgeç şeridinde `overscroll-behavior-x: contain` yok (iOS/Android'de geri kaydırma hareketini tetikleyebilir). — Ekle. [minor]
pages.css:236-242 — Mobilde süzgeç şeridinin kaydırma çubuğu tamamen gizli; taşan seçeneklerin varlığına dair ipucu yok. — Kenar solma maskesi ya da ince kaydırma çubuğu ekle. [minor]

---

## src/main/resources/static/js/core.js

core.js:61-108 — Toast öğesine `role` verilmiyor (bkz. overlays.html:64 [critical]). [—]
core.js:70, 168 + actions.js:104 — "Geri al" süresi 8s. Toast DOM'un sonunda (footer'dan sonra) olduğu için klavye kullanıcısı 8s içinde ulaşamıyor; Ctrl/⌘+Z kısayolu (123-128) hiçbir yerde duyurulmuyor (WCAG 2.2.1). — Toast'ı canlı bölgeyle duyur ("Geri almak için Ctrl+Z"); klavye/ekran okuyucu için süreyi uzat ya da toast görünürken F6 / kısayolla odak taşı. [major]
core.js:156-177 — Silinen yapım geri alındığında yeni kayıt oluşuyor (MediaService.restoreDeleted: `new Media()`), id ve URL değişiyor; eski yer imleri 404 veriyor. design.md:109 "ertelenmiş silme" diyor. — Doğrulanmalı (tasarım niyeti). Yumuşak silme ya da aynı id ile geri yükleme. [minor]

## src/main/resources/static/js/actions.js

actions.js:90-94 — Raftan ya da süzgeçten çıkan kart, odak hâlâ onun "durum" düğmesindeyken `hidden` yapılıyor; klavye odağı `<body>`'ye düşüyor. — Gizlemeden önce odağı sonraki kartın aynı düğmesine (yoksa listenin başlığına ya da toast'ın "Geri al" düğmesine) taşı. [major]
actions.js:103 — Toast metnindeki "→" ekran okuyucuda "sağ ok" diye okunuyor. — "“X” artık İzleniyor." gibi bir cümle kur. [minor]
actions.js:58 — İstemcide oluşturulan "x/y bölüm" sunucunun NBSP'li biçimiyle (ViewFormatter.java:99) tutarsız. — `' bölüm'`. [minor]

## src/main/resources/static/js/library.js

library.js:47-75 — Anlık arama URL'ye yansımıyor; `q` ancak Enter ile giriyor. Yenileme ya da paylaşım yazılanı kaybediyor. — `history.replaceState` ile `q` parametresini senkronla (debounce). [minor]
library.js:84 — Sekme sayaçları `parseInt` ile okunuyor; sayılar ileride `@fmt.number` ile "1.234" biçimine geçerse bozulur. — Sayıyı `data-count` özniteliğinde tut. [minor]

## src/main/resources/static/js/shell.js

shell.js:303-305 — Arama isteği başarısız olunca (ağ ya da sunucu) "eşleşen yapım ya da komut yok" gösteriliyor; hata, sonuç yokmuş gibi görünüyor. — Ayrı bir hata metni göster: "Arama yapılamadı. Bağlantını kontrol et." [minor]
shell.js:215-219 — Grup başlıkları listbox içinde `li role="presentation"` olarak duruyor; başlık metni seçenek olmayan bir düğüm olarak açıkta kalıyor. — `role="group"` + `aria-labelledby` ile seçenekleri sar. [minor]
shell.js:246-250 — Sonuçlardaki izleme durumu yalnızca `title` ile veriliyor (svg `aria-hidden`), seçeneğin adında yok. — Seçeneğe `.visually-hidden` durum metni ekle. [minor]
shell.js:207-213, 268 — Sonuçlar `<li>` tıklaması + `location.href` ile açılıyor; Ctrl/⌘+tık ve orta tık ile yeni sekme desteklenmiyor. — Seçenek içinde `<a href>` kullan ya da `metaKey`/`ctrlKey`/`auxclick` ile `window.open` yap. [minor]
shell.js:137-152 — "Başka biri": yükleniyor durumu yok ve yarış koruması yok (hızlı tıklamalarda yanıtlar sırası karışık gelebilir). — `requestId` deseni (palette'teki gibi) ve sonuç alanına "Yükleniyor…" ekle. [minor]
shell.js:308-315 — Diyalog açılınca odağın girişe verilmesi tek birincil girişte haklı; kapanışta odak yerel `<dialog>` ile geri dönüyor. [✓]

## src/main/resources/static/js/detail.js

detail.js:79-90, 107-122 — Bkz. detail.html:62 ve :101 [major]. [—]
detail.js:184-196 — Silme düğmesi yalnızca `aria-busy` alıyor; "Siliniyor…" metni yok ve düğme `disabled` değil. [minor]

## src/main/resources/static/js/form.js

form.js:83 — Hata metni "Bu alan boş bırakılamaz." sorunu söylüyor ama çözümü söylemiyor. — "Başlığı yaz." / "Bir tür seç." gibi alana özgü yönlendirme. [minor]
form.js:56-62 — Afiş önizlemesi her tuşta yarım URL'lere görsel isteği atıyor ("https://a", "https://am"…). — 400ms debounce ekle ya da `change`/`blur` ile yükle. [minor]

## src/main/resources/static/js/stats.js · theme.js

✓ geçti (sayaç `prefers-reduced-motion`'a uyuyor ve `Intl.NumberFormat('tr-TR')` kullanıyor; tema ilk boyamadan önce uygulanıyor.)

## Sayı biçimi (birden çok dosya)

index.html:14-15, library.html:13/25/29/37/41, categories.html:15/31, stats.html:20-22/42/66/93/116/120, library.js:58/87 — Sayaçlar ham `toString`. Sunucu `@fmt.number` (tr-TR, binlik nokta) ve istemci `Intl.NumberFormat('tr-TR')` hazır ama tutarsız kullanılıyor. — Tümünü `@fmt.number` / `Intl.NumberFormat('tr-TR')` ile biçimle. [minor]

## src/main/java/.../config/WebSecurityFilter.java

✓ CSP katı (`script-src 'self'`, `style-src 'self' fonts.googleapis.com`). Şablonlarda satır içi `style`/`on*` bulunmadı. shell.js:239'daki `thumb.style.visibility` CSSOM ile atandığı için CSP'ye takılmıyor. `img-src https:` harici afişleri kapsıyor.

---

## En önemli 10 düzeltme

1. **[critical]** Mobil arama düğmesinin adı yok. nav.html:23 düğmesine `aria-label="Ara"` ekle (components.css:259 metni `display:none` ile gizliyor).
2. **[critical]** Toast'lar canlı bölge değil. `#toasts` kapsayıcısına `aria-live="polite"` ekle, hata toast'ına `role="alert"` ver (overlays.html:64, core.js:61).
3. **[major]** Radyo gruplarında ok tuşu = kayıt / sayfa yenileme. Kütüphane süzgeçleri (library.js:17), detay durumu (detail.js:79) ve puan cetveli (detail.js:108) her ok basışında commit ediyor. Debounce et ya da açık onayla gönder.
4. **[major]** Puan göstergesi rollback'te geri alınmıyor (detail.js:110/118 ile 101-103 uyumsuz). Hata ya da busy reddinde yanlış puan görünüyor.
5. **[major]** Kart gizlenince odak kayboluyor (actions.js:90-94). Odağı komşu karta ya da "Geri al"a taşı.
6. **[major]** "Geri al" penceresine klavye ve ekran okuyucuyla ulaşılamıyor (8s, DOM sonu, Ctrl+Z duyurulmuyor). core.js:70/123.
7. **[major]** Form hatalarında odak yönetimi yok (media-form.html:26). Özete ya da ilk hatalı alana `focus()`; ayrıca kaydedilmemiş değişiklik uyarısı ekle (`beforeunload`).
8. **[major]** "1 bölüm" düğmeleri ayırt edilemiyor (detail.html:87-92, cards.html:86). Fiil ve başlık içeren aria-label ver.
9. **[major]** Detay afişi `loading="lazy"` (cards.html:12 → detail.html:20). Detayda eager + `fetchpriority="high"` kullan.
10. **[major]** Yapışkan araç çubuğu ve form eylem çubuğu odaklı öğeyi örtüyor (pages.css:328, 835; base.css:15). `scroll-padding` değerlerini düzelt. Ayrıca mobilde tema anahtarı yok (components.css:284) ve modal açıkken toast backdrop altında kalıyor (components.css:1018).
