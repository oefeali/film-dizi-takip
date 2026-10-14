# Seans — tasarım eleştirisi ve yeniden tasarım yönergesi

Hazırlayan: kıdemli ürün tasarımcısı / tasarım eleştirmeni · 14 Ekim 2026
Kaynaklar: `design.md`, `design-taste-frontend/references/critique.md` + `tells.md`, `hallmark/references/slop-test.md`, `shots/` altındaki 18 ekran görüntüsü, `templates/` ve `static/css/`.

---

## 0. Okumadan önce: yöntem, sınırlar ve ekran görüntüsü sorunları

**Yöntem.** Her sayfa `critique.md` §4 biçiminde puanlandı (tasarım %40 · kullanılabilirlik %30 · yaratıcılık %20 · içerik %10). Puanları yapan kişi bu arayüzü yapmadı; jüri kalibrasyonu: Günün Sitesi ≈ 7,5–8,0, Letterboxd/Mubi düzeyi bir uygulama ekranı ≈ 7,5+.

**Uygulanmayan kurallar (pazarlama sayfasına özgü, uygulama ekranına uymaz):**
- "En az 4 gerçek fotoğraf yoksa tasarım ≤ 6,5" sınırı: uygulanmadı. Afişler zaten gerçek görsel; bir takip uygulamasından fotoğraf beklenmez.
- "Az hareket eden sayfa / tek tip fade" sınırı (`still-page`): uygulanmadı. Uygulama ekranında hareket az olmalı; `design.md` tek koreografiyi zaten tanımlıyor.
- "Birincil eylem ilk ekranda gerçek bir düğme olmalı" sınırı: yalnızca form ve boş durumlar için anlamlı. Diğer sayfalarda üst çubuktaki `Yapım ekle` bunu karşılıyor.
- "Kahraman alanı ekrana sığmalı" (slop-test 44): kahraman alanı olmayan sayfalara uygulanmadı.
- **Uygulanan sınırlar:** ince çizgi sınırı (≤ 6,5), başlığın üstüne binen öğe (kullanılabilirlik ≤ 6), kenardan taşan/kırpılmış içerik ve rakip testi (yaratıcılık ≤ 7).

**Ekran görüntüsü sorunları (dürüstlük notu):**
1. `d-detail-series.png` ve `m-detail-series.png` **dizi detay sayfasını değil**, `/media/new` formunu gösteriyor. Üst çubuktaki `Yapım ekle` düğmesinde odak halkası var; çekim betiği büyük olasılıkla yanlışlıkla o düğmeye tıkladı. Bu yüzden dizi detayı **görüntüye değil `detail.html` koduna** dayanarak eleştirildi ve görsel puan verilmedi. Görüntünün yeniden çekilmesi gerekiyor.
2. Bütün görüntüler **açık temada**. `theme.js` (satır 9–12) işletim sistemi açık temadaysa `data-theme="light"` uyguluyor; başsız Chrome da açık tema bildiriyor. Yani ürünün "varsayılan koyu" iddiası şu an **gerçek bir kullanıcı için de** çoğu durumda geçerli değil (Windows/macOS'ta açık tema yaygın). Bu bir eleştiri maddesi (bkz. Öncelik 1).
3. Kütüphanedeki boş gri afiş kutuları lazy-load kaynaklı, form ortasındaki `Yapımı ekle / Vazgeç` çubuğu sticky alt çubuğun tam sayfa görüntüdeki izi: ikisi de **hata sayılmadı**.

---

## 1. Ürünün tamamı: neden "amatör" duruyor (teşhis)

Kullanıcının hissi doğru, ama sebep "kötü renk" ya da "kötü font" değil. Fraunces + Geist + kehribar iyi bir temel. Amatörlük şu yedi şeyden geliyor:

1. **Yanlış tema.** Açık temada krem zemin (`oklch(96% 0.012 85)`) ve hardal-kahve vurgu (`oklch(52% 0.12 72)`) bir araya geliyor. `tells.md` §3'teki "krem zemin + toprak/pas vurgu" üçüncü dalga yapay zekâ görünümü tam olarak bu. Sinema hissi koyu zeminde yaşıyor. Açık temada afişler de "kâğıda yapışmış küçük resimler" gibi duruyor.
2. **Kırık hizalama.** Ana sayfadaki ve detaydaki bütün yatay raflar sayfa kenarına (x = 0) yapışık başlıyor, başlıklar ise 40 px içeride (`d-home`, `d-detail-film`, `m-home`, `m-detail-film`). Göz bunu hemen "bozuk" olarak okur. Kod nedeni bulundu: `base.css:83` `ol[role="list"] { padding: 0 }` (özgüllük 0,1,1), `.rail { padding: … var(--page-gutter) }` kuralını (0,1,0) eziyor. Negatif margin çalışıyor, onu dengeleyen padding çalışmıyor.
3. **Üst üste binen bölümler.** İstatistik sayfasında "Yıllara göre" başlığı histogramın 1–10 etiketlerine, "En yüksek puanlılar" 2020'ler çubuğuna, "Platformlara göre" Fantastik çubuğuna, "Biçime göre" Exxen çubuğuna yapışık (`d-stats`, `m-stats`). Nedeni: `.stats__col` için hiçbir CSS kuralı yok, yani bloklar arasında `gap` yok.
4. **Kart başına çok fazla satır.** Her poster kartının altında **4 satır** var: dizin numarası + kalp, başlık, platform·yıl, durum + puan. Bunların üstüne bir de ince çizgi geliyor (`lib-top`). 7 sütunlu bir ızgarada bu 100 yapımı **6.959 px** yüksekliğe çıkarıyor. Afişler görüntünün sahibi olması gerekirken metin gürültüsüne gömülüyor. Letterboxd/Mubi'de afiş altı en fazla 1–2 satırdır.
5. **Vurgu enflasyonu.** `design.md` "vurgu ≤ %3, görünüm başına en çok 1 birincil düğme" diyor. Ana sayfanın ilk ekranında **7 kehribar dolgu** var (üst çubuktaki `Yapım ekle` + altı `+ 1 bölüm`). Mobilde bu altı düğme alt alta diziliyor ve ilk iki ekranı kehribar bloklar kaplıyor (`m-home`). Türler ve 404 sayfalarında da aynı anda iki birincil düğme görünüyor.
6. **Veri kalitesi.** Seed verisinde 100 yapımın **34'ünün platformu "Diğer"** (`seed/media.json`). Kartlarda "Diğer · 2011" yazısı onlarca kez tekrarlanıyor, istatistikte "Diğer" en büyük platform olarak ilk sırada. Üstelik `Platform` enum'unda `APPLE_TV` olduğu hâlde Ted Lasso ve For All Mankind "Diğer"de. HBO yapımları (Succession, Chernobyl, The Last of Us, GoT, The Wire, The Sopranos, Westworld) için bir platform değeri hiç yok. Türkiye'de BluTV 2024'te HBO Max'e dönüştüğü için "HBO Max" eklenmeli. Boş/belirsiz veri, tasarımdan önce güveni bitirir.
7. **Detay sayfası bir ayar formu.** "Durum / Puan / İzleme tarihi / Favori / Notun" satırları solda etiket, sağda kontrol düzeninde ve hepsi ince çizgilerle ayrılmış (`d-detail-film`). Bu bir yönetim paneli dili. Filmin kendisi (afiş, ad, yıl, süre) sayfanın ilk yarısında küçük kalıyor.

**Rakip testi (pass 14):** Logo kapatıldığında ana sayfa Trakt'ın "Up Next"i ile Letterboxd'ın raflarının sıradan bir karışımı. Kendine ait tek imza **durum simgesi** (boş halka / yarım halka / dolu disk); bu iyi ve korunmalı. Puan cetveli ikinci imza adayı, ama şu anki hâli (10 kalın siyah çubuk) barkod ya da yükleme göstergesi gibi okunuyor.

---

## 2. Sayfa sayfa eleştiri

### 2.1 Ana sayfa `/` — `d-home`, `m-home`

```
ROUND 1
Seen in one second: "Çarşamba, 14 Ekim" yazısı ve altı kehribar "+1 bölüm" düğmesi. Afişler değil.
Idea (one sentence): "Bugün ne izliyorsun" günlüğü. Fikir doğru ama ilk ekranda tarihten başka taşıyıcısı yok.
Live thing: "+1 bölüm", durum döngüsü, "Bu akşam ne izlesem?" (gerçek ve iyi).
Layout words by section: head=statement / devam=list(2 sütun) / sıradaki=rail / son izlenenler=rail / strip=stat row
Scores: design 5,5 · usability 6,5 · creativity 5,5 · content 6 → overall 5,9
Caps applied: ince çizgi (≤ 6,5): kart üstü çizgiler, satır çizgileri, strip çizgileri.
```

**Amatör görünmesinin sebepleri (görüntüde gözlenen):**
1. **Raflar sayfa kenarına yapışık.** "Sıradaki" ve "Son izlenenler" raflarında ilk afiş x = 0'da, başlıklar x = 40'ta. Sağ uçta da afişler kırpılıyor ("How I Met Your Mother", "Goodfellas" yarım). Sol tarafta kaydırma ipucu olmadan kırpma "taşma hatası" gibi okunuyor.
2. **"Devam ediyorsun" altı eşdeğer satırdan oluşuyor.** Afiş 88 px, her satırın düğmesi aynı kehribar dolgu. Hiyerarşi yok: en son izlediğin dizi ile 2 ay önce bıraktığın dizi aynı ağırlıkta. İlerleme metni "16/24 bölüm" **hangi bölümün sırada olduğunu söylemiyor** (S2 · B8 gibi). Bir dizi takip uygulamasının en önemli bilgisi bu.
3. **Raf kartlarında gereksiz tekrar.** "Sıradaki" rafındaki her kartta "○ İzlenecek", "Son izlenenler"de her kartta "● İzlendi" yazıyor: raf başlığı bunu zaten söylüyor. "Sıradaki" kartlarında dizin numarası olmadığı için afişin altında **tek başına bir kalp simgesi ve bir ince çizgi** kalıyor. Bu, boşta bırakılmış bir satır gibi görünüyor.
4. **Başlık uzunluğu satırları kaydırıyor.** "The Haunting of Hill House", "Arrested Development", "Money Heist (La Casa de Papel)" iki satıra düştüğünde durum/puan satırı komşu kartlardan 18 px aşağı kayıyor. Raf boyunca taban çizgisi dalgalanıyor.
5. **Platform verisi.** "Devam ediyorsun"daki 6 dizinin 4'ü "Dizi · Diğer". Ted Lasso aslında Apple TV+'ta, The Last of Us ve Succession HBO'da.
6. **Alt şerit (100 · 53 · 1.776 · 8,4) ile altbilgi arasında yaklaşık 120 px amaçsız boşluk var.** Şerit, istatistik sayfasının küçük bir kopyası olarak kalıyor.
7. **İki raf ard arda aynı yerleşimde** (rail + rail). Pass 9'daki aynılık testi sınırda.
8. Mobilde (`m-home`): ilk 1.400 px'te 6 kehribar düğme alt alta duruyor. Alt şeritteki "8,4 ortalama puan" ikinci satıra tek başına düşüyor ve 3+1 dengesiz bir ızgara oluşuyor.

**Yeniden tasarım:**
- **Baş bölüm → "Bu akşam" sahnesi.** Tarih başlığını küçült (`--text-lg`, `--color-muted`, tek satır: "Çarşamba, 14 Ekim · 17 devam ediyor · 30 sırada"). Yerine en son etkileşimde bulunulan dizinin **büyük bir sahne kartı** gelsin:
  - Masaüstü: `grid-template-columns: minmax(0, 14rem) minmax(0, 1fr)`, gap `--space-xl`. Afiş 14rem (224 px) genişliğinde, 2:3.
  - Sağ tarafta: dizi adı `--text-display-s` (Fraunces 650); altında **"Sıradaki: 2. sezon, 9. bölüm"** `--text-lg`. İlerleme çubuğu 4 px, `--color-accent`. **Tek birincil düğme:** `İzledim · S2 B9`. Yanında üçüncül `Ayrıntı →`.
  - Bu tek kart sayfanın odak noktası olur (pass 1'in cevabı "bir afiş ve bir sonraki bölüm").
- **"Devam ediyorsun" (kalan 5+ dizi):** 2 sütunlu liste yerine **yatay "devam" rafı** kullan. Kart genişliği 15rem, afiş 5rem + metin. Düğmeler **kehribar değil**: `btn--ghost btn--sm`, etiket `+1`, `aria-label="1 bölüm izlendi olarak işaretle: {ad}"`. Kehribar yalnızca ilerleme çubuğunda kalsın (o da `meter--accent`). Böylece ekrandaki kehribar dolgu 7'den 2'ye iner.
- **Raf hizası:** `.rail` kuralını `ol.rail` / `.shelf .rail` ile güçlendir ya da `base.css`teki sıfırlamayı `:where(ul, ol)[role="list"]` yap (özgüllük 0). Sonuç: ilk afiş başlıkla aynı x'te başlar, sağda bilinçli olarak taşar. Sağ kenara 48 px'lik bir solma (`mask-image: linear-gradient(to right, #000 calc(100% - 3rem), transparent)`) ekle; bu süs değil, "kaydırılabilir" işaretidir.
- **Raf kartlarını bağlama göre sadeleştir** (bkz. §3 poster kartı): "Sıradaki" kartında yalnızca başlık + "Netflix · 2019"; "Son izlenenler" kartında başlık + "2 Ekim · 9/10". Durum etiketi ve kalp bu raflarda gösterilmesin.
- **Rafları birbirinden ayır:** "Son izlenenler" rafı afiş genişliği 8,5rem ile daha küçük ve yoğun olsun (günlük şeridi). "Sıradaki" 10,5rem kalsın. Aynı yerleşim aynı ölçüyle iki kez tekrar etmesin.
- **Alt şerit:** ya kaldır ya da tek cümleye indir: "Bu yıl 42 yapım bitirdin · 1.776 saat · İstatistikler →". Aynı rakamlar istatistik sayfasında dev boyutta zaten var.

### 2.2 Kütüphane `/media` · Filmler · Diziler — `d-library`, `d-series`, `m-library`, `m-series`

```
ROUND 1
Seen in one second: iki gri kutu dizisi (segmentli kontroller), dört büyük harf etiket, sonra afiş ızgarası.
Idea: arşiv katalogu. Afiş ızgarası bunu taşıyor, ama kart altı gürültüsü fikri boğuyor.
Live thing: durum döngüsü, favori, süzgeçler.
Layout words: head=title+count / toolbar=form / grid=grid (tek bölüm, sorun yok)
Scores: design 5,5 · usability 6 · creativity 5 · content 5 → overall 5,5
Caps applied: ince çizgi (≤ 6,5); rakip testi (yaratıcılık ≤ 7).
```

**Amatör görünmesinin sebepleri:**
1. **İki "Tümü" yan yana.** `Tümü 100 | Filmler 50 | Diziler 50` ve hemen yanında `Tümü 100 | İzlenecek 30 | İzleniyor 17 | İzlendi 53`. Diziler sayfasında bu `Tümü 100` ve `Tümü 50` olarak yan yana duruyor (`series-top`). Kullanıcı hangisinin neyi süzdüğünü okumak zorunda kalıyor.
2. **Büyük harfli, harf aralığı açık etiketler** ("TÜR", "PLATFORM", "SIRALA", "ARA"). `tells.md` §4'e göre küçük büyük harfli etiketler zayıf sitelerde %57, iyi sitelerde %16 oranında görülüyor. Seçim kutusu zaten "Tüm türler" diyor, yani etiket bilgi taşımıyor.
3. **İki arama kutusu.** Üst çubukta `Ara Ctrl K`, araç çubuğunda "Başlık, yönetmen, oyuncu". Aynı ekranda iki arama gereksiz.
4. **`001 … 100` dizin numarası.** Sıralamaya göre değişen, hiçbir şey ifade etmeyen bir sayı. Kart başına bir satır harcıyor. `tells.md` §4'te yasaklı ("Index numbering"). `design.md` bunu bir bileşen kuralı olarak istiyor; `design.md`nin güncellenmesi gerekiyor.
5. **Her kartta boş kalp.** 100 kartta 100 boş kalp simgesi görsel kumlanma yaratıyor. Favori nadir bir durumdur; işaret de nadir görünmeli.
6. **Taban çizgisi dalgalanıyor.** İki satıra düşen başlıklar ("Money Heist (La Casa de Papel)", "American Horror Story", "The Haunting of Hill House") durum satırını 19 px aşağı itiyor (`lib-top`, 1. ve 2. satırın sağ kolonu).
7. **Afiş ile metin arasında ince çizgi** (`.poster__row { border-top }`). Afişin alt kenarına paralel ikinci bir çizgi, "kutu içinde kutu" hissi veriyor.
8. **"Diğer" platformu** kartların üçte birinde görünüyor.
9. Mobilde (`mlib-1`): ikinci segmentli kontrol sağ kenarda **kırpılmış** ("Tümü" yarım kalıyor). `critique.md` pass 13 bunu "kesilmiş" olarak okur. `Süzgeçler` düğmesi ayrı bir satırda duruyor; araç çubuğu üç satır yer kaplıyor.

**Yeniden tasarım:**
- **Araç çubuğu tek satıra insin** (masaüstü), sticky kalsın:
  - Sol: biçim segmenti `Tümü · Filmler · Diziler` (sayılar kaldırılsın, toplam sayı başlığın yanında zaten yazıyor). Üst menüde Filmler/Diziler rotaları olduğu için bu segment aslında **bağlantı** olmalı (`/media/films`).
  - Orta: durum segmenti **simgelerle**: `○ İzlenecek 30 · ◐ İzleniyor 17 · ● İzlendi 53`. "Tümü" yerine seçili olmayan durum = tümü (seçiliye tekrar tıklayınca kaldırılır, ya da `Tümü` yalnızca bu segmentte kalır).
  - Sağ: `Tür ▾` `Platform ▾` `Sırala: Yeni eklenen ▾` — etiketsiz, `btn--ghost btn--sm` görünümünde, 36 px yüksekliğinde (dokunmatikte 44 px) menü düğmeleri. `♥ Favoriler` bir aç/kapa çipi olsun.
  - Araç çubuğundaki arama alanı kaldırılsın. Üst çubuktaki arama kütüphane sayfasında **sayfayı süzsün** (aynı `q` parametresi).
  - Büyük harfli etiketler tamamen kalksın.
- **Yoğunluk seçici:** başlığın sağına `Afiş | Liste` aç/kapa ekle. Liste görünümü: `<table>` (40 px afiş küçük resmi · başlık · yıl · tür · platform · durum simgesi · puan · izleme tarihi), satır yüksekliği 56 px, sütun başlığına tıklayınca sıralama. Bu, Trakt/Serializd düzeyindeki kullanıcının asıl istediği şey: 100+ kayıtlık bir arşivde tarama.
- **Afiş ızgarası:** `minmax(10.5rem, 1fr)` → `minmax(9rem, 1fr)`; satır aralığı `--space-lg` (32) → `--space-md` (24), sütun aralığı `--space-md`. 1440 px'te 8–9 sütun olur, kart altı da kısalınca sayfa yüksekliği yaklaşık %45 azalır.
- **Kart:** §3'teki yeni poster kartını kullan.
- **Mobil:** iki segment tek satırda sığmıyor. Öneri: üstte yalnızca durum segmenti (3 simge + sayı, metin `--text-sm`; 390 px'e sığar), biçim seçimi menü sayfasında/başlıkta (`Kütüphane ▾` → Filmler/Diziler). `Süzgeçler` düğmesi segmentin sağında aynı satırda dursun ve bir `<dialog>` alt sayfası açsın. Izgara 2 sütun kalsın, aralık `--space-sm`.

### 2.3 Yapım detayı — Film `/media/{id}` — `d-detail-film`, `m-detail-film`

```
ROUND 1
Seen in one second: sol üstte orta boy bir afiş ve sağda bir ayar formu.
Idea: "Split Studio: yapışkan afiş + tipografik ayrıntı". Uygulamada ayrıntı yerine form görünüyor.
Live thing: durum segmenti, puan cetveli, not alanı (kendiliğinden kayıt). İyi işlev, kötü sahneleme.
Layout words: head=title+facts / credits=definition table / record=form table / actions=buttons / similar=rail
Scores: design 5 · usability 6,5 · creativity 4,5 · content 6,5 → overall 5,5
Caps applied: ince çizgi (≤ 6,5): 9 yatay çizgi; rakip testi (yaratıcılık ≤ 7).
```

**Amatör görünmesinin sebepleri:**
1. **Sağ sütunda 9 ince yatay çizgi** (künye 3 + kayıt 6). Sayfa bir tablo/ayar paneli gibi okunuyor.
2. **Etiket-solda kontrol-sağda formu** ("Durum", "Puan", "İzleme tarihi", "Favori", "Notun"): bu bir "Hesap ayarları" sayfasının dili. Sinemaya ait hiçbir şey yok.
3. **Afiş 354 px genişliğinde ve altında 400+ px boşluk var.** Sticky olduğu için tam sayfa görüntüde boş kalıyor; gerçek kaydırmada da sağ sütun bittiğinde afişin altı boş.
4. **Puan cetveli:** 10 adet 6 × 24 px koyu çubuk barkod gibi duruyor. "8 / 10" rakamı (`--text-lg`, 22 px) bilgiyi taşıyor ama cetvelin yanında küçük kalıyor. Seçili olmayan 2 çubuk gri; aradaki fark zayıf.
5. **Tarih yerel biçimde:** `11.08.2026` + takvim simgesi. `design.md` "6 Ekim 2026" biçimini şart koşuyor. Yardım metni ("Gelecek bir tarih seçilemez.") sürekli görünüyor ve bilgi değeri taşımıyor.
6. **"Sil" kırmızı metin olarak "Düzenle"nin hemen yanında.** Yıkıcı eylem ana akışta, birincil eylem kadar görünür.
7. **"Aynı türden" rafı x = 0'dan başlıyor** (aynı `.rail` hatası). Sağda 270 px boşluk kalıyor çünkü yalnızca 6 öğe var.
8. **Metadata satırı:** "Aksiyon · 2014 · 1 sa 41 dk · Film · Netflix". Her öğe aynı ağırlıkta; "Film" bilgisi gereksiz (kırıntıda "Filmler" yazıyor). Yalnızca tür altı çizili; neden onun bağlantı olduğu görsel olarak belirsiz.
9. **Künyede büyük harfli etiketler** ("YÖNETMEN", "OYUNCULAR").
10. Mobilde (`mdet-1`): 176 px'lik afiş sola yaslı, sağında 180 px boşluk var (pass 5'teki "delik"). Başlık afişin altında, yani ilk ekranda yalnızca afiş ve başlık görünüyor.

**Yeniden tasarım: "sinema programı" detay sayfası**

Hedef: ilk ekranda bir **film afişi/sinema programı** hissi; "senin kaydın" ise bir form değil, filmin üzerine iliştirilmiş **bilet koçanı**.

*A. Sahne (ilk ekran, masaüstü)*
- Kapsayıcı: `display: grid; grid-template-columns: minmax(0, 5fr) minmax(0, 7fr); gap: var(--space-2xl); align-items: end; padding-block: var(--space-xl) var(--space-2xl)`.
- Sahne zemini: koyu temada `--color-paper` yerine bir basamak daha koyu bir **tam genişlik bant** (yeni token `--color-stage: oklch(11% 0.01 62)`; `design.md`ye eklenir). Bant, afişin alt kenarının ~%30'unu aşmadan biter. Afiş bandın altından taşar: `margin-bottom: calc(-1 * var(--space-2xl))`. Blur, gradyan ve parlama yok; yalnızca tonal basamak. Bu, `design.md`deki "zenginleştirme yok" kuralını bozmadan sinema perdesi hissini verir.
- Afiş: `width: min(100%, 20rem)` (320 px), `--radius-card`, 1 px `--color-rule` dış çizgi. Afiş sayfanın en büyük nesnesi olur.
- Sağ: üstte kırıntı `Filmler`, sonra başlık `font-size: var(--text-display)` (84 px'e kadar), `line-height: 1.0`, `max-width: 14ch`, `text-wrap: balance`. Altında künye satırı **tek satır, iki ton**: `2014` ve `1 sa 41 dk` `--color-ink` + tabular; `Aksiyon · Netflix` `--color-muted`. "Film" kelimesi kaldırılsın.
- Künye: "Yönetmen Chad Stahelski" tek satır, büyük harf yok. Etiket `--color-muted`, değer `--color-ink`. Oyuncular bir alt satırda. Çizgi yok.
- Özet: `--text-md`, `max-width: 60ch`, `--color-ink-2`, künyenin üstünde, başlığın hemen altında (film sitelerinde hiyerarşi: ad → özet → künye).

*B. Senin kaydın (bilet koçanı)*
- Sahne bandının hemen altında, afişin sağındaki sütunda **tek bir yatay panel**: `background: var(--color-paper-2); border-radius: var(--radius-dialog); padding: var(--space-md); display: grid; grid-template-columns: auto auto 1fr; gap: var(--space-xl); align-items: center`.
  1. **Durum:** mevcut segment (simge + etiket) kalır. Bu ürünün imzası.
  2. **Puan:** büyük rakam `8` Fraunces `--text-3xl` (48 px) + `/10` `--text-sm` muted; altında cetvel. Cetvel çentikleri **3 × 14 px**, aralık 5 px, dolu = `--color-ink`, boş = `--color-rule`. Böylece barkod görüntüsü kaybolur, rakam öne çıkar. Hover'da önizleme kalsın.
  3. **İzleme tarihi:** metin olarak "11 Ağustos 2026'da izledin" + küçük `Değiştir` düğmesi (tıklanınca yerel `input[type=date]` açılır). Yardım metni yalnızca hata olduğunda çıksın.
- **Favori:** panelin sağ üst köşesinde 44 px'lik kalp düğmesi (`aria-pressed`). Kendi satırına ihtiyacı yok.
- **Not:** panelin altında, etiket olmadan, Fraunces italik değil Geist 18 px, `placeholder="Bu film hakkında bir not…"`. Odak dışında çerçevesiz görünsün (`border-color: transparent`, `background: transparent`); odakta `paper-2` + kenar. Kaydedildi bilgisi yalnızca yazarken: "Kaydedildi · 21.04".
- **Düzenle / Sil:** sayfa başlığının sağına `⋯` taşma menüsü (Düzenle, Sil). `Sil` kırmızı ve ana akışta görünmesin; mevcut "Geri al" bildirimi korunur.

*C. Alt kısım*
- "Aynı türden" rafı hizalı başlasın. 6'dan az öğe varsa ızgara olarak dizilsin (`repeat(auto-fill, minmax(9rem, 1fr))`), rafa gerek yok.
- Kart: yalnızca afiş + başlık + yıl (bkz. §3, "bağlam kartı").

*D. Mobil (390 px)*
- Sahne: `grid-template-columns: 7.5rem minmax(0, 1fr); gap: var(--space-sm); align-items: end`. Afiş solda 120 px, başlık sağda `--text-2xl` (36 px), altında "2014 · 1 sa 41 dk". Böylece ilk ekranda afiş + başlık + künye + kayıt paneli birlikte görünür ve sağdaki boşluk kalkar.
- Kayıt paneli tek sütun: durum segmenti tam genişlik, puan satırı, tarih satırı.

### 2.4 Yapım detayı — Dizi (görüntü yok, koda göre)

`detail.html` satır 75–96: dizide fazladan bir "Bölümler" satırı var: "14/26 bölüm", "%54", kehribar `<meter>`, `− 1 bölüm` (ghost) ve `+ 1 bölüm` (primary). Künyede "1 sa / bölüm" ve "3 sezon" yazıyor.

**Sorunlar (koddan doğrulanabilir):**
1. Veri modeli yalnızca `seasons`, `episodesTotal`, `episodesWatched` içeriyor (`Media.java:82–88`). **Sezon başına bölüm sayısı yok.** Bu yüzden "sıradaki bölüm S2 · B9" hesaplanamıyor ve sayfa yalnızca toplam sayaç gösterebiliyor. Bir dizi takip uygulaması için bu en büyük ürün eksiği. Trakt, Serializd ve TV Time'ın tamamı sezon/bölüm ızgarası üzerine kurulu.
2. `+1 / −1` sayaç modeli, bir bölümü atladığında ya da tekrar izlediğinde hiçbir şey ifade etmiyor.
3. "%54" ve "14/26 bölüm" aynı bilgiyi iki kez veriyor.

**Yeniden tasarım:**
- **Veri:** `Media`ya `seasonEpisodes` alanı eklenmeli (ör. `List<Integer>` ya da `"10,10,10,8"` gibi bir metin). İzleme konumu iki tamsayı olarak tutulmalı: `currentSeason`, `currentEpisode` (ya da izlenen bölümleri tutan bir bit kümesi). TVmaze `/shows/{id}/seasons` uç noktası anahtar gerektirmez ve seed zaten TVmaze afişlerini kullanıyor.
- **Sahne (film ile aynı) + "Sıradaki bölüm" bloğu:** kayıt panelinin yerine, dizi için panelin ilk öğesi:
  - "Sıradaki" `--text-sm` muted; altında **"2. sezon · 9. bölüm"** Fraunces `--text-xl`.
  - Birincil düğme `İzledim` (görünümdeki tek kehribar dolgu). İkincil `Geri al` ancak az önce işaretlendiyse görünsün.
  - Toplam ilerleme ince çubuk: "86 / 145 bölüm".
- **Sezon şeridi (asıl imza):** panelin altında her sezon bir satır: solda `S1` (tabular, `--text-sm`), sağda o sezonun bölümleri için **eşit genişlikte küçük kareler** (`inline-size: 0.875rem; block-size: 0.875rem; gap: 3px; border-radius: 2px`). İzlenen kare `--color-ink`, sıradaki kare `--color-accent` çerçeveli, kalanlar `--color-rule`. Kareye tıklamak "buraya kadar izledim" anlamına gelir (Shift ile tek bölüm). 13 sezonluk American Horror Story bile 13 satırda okunur. Bu, durum simgesinin "halka → disk" dilinin devamıdır ve rakipten farklıdır: onlar bölüm listesi gösterir, Seans **izleme haritası** gösterir.
- Sezon başına bölüm verisi yoksa (eski kayıtlar) yalnızca toplam çubuk ve `+1` gösterilir; boş kareler uydurulmaz.

### 2.5 Yapım ekle / düzenle `/media/new` — `d-new`, `m-new` (ve yanlış etiketli `*-detail-series`)

```
ROUND 1
Seen in one second: çok uzun bir form ve sağda soru işaretli gri bir kutu.
Idea: "Sol form, sağ canlı kart önizlemesi" (Split Studio). Önizleme işini yapmıyor.
Live thing: canlı önizleme (zayıf).
Layout words: head=title / temel=form / künye=form / takip=form (aynı yerleşim 3 kez)
Scores: design 5 · usability 5 · creativity 4 · content 5,5 → overall 4,9
Caps applied: ince çizgi (≤ 6,5); aynı yerleşim 3 kez.
```

**Amatör görünmesinin sebepleri:**
1. **Her şey elle giriliyor:** 15 alan, afiş için çıplak bir URL kutusu dahil. Footer'da "Dizi verileri ve afişleri TVmaze" yazıyor ama formda bir arama/otomatik doldurma yok. Kullanıcı açısından "neden bunu ben yazıyorum?" sorusu.
2. **Yer tutucular gerçek değer gibi görünüyor:** Yıl "2010", Süre "148", Oyuncular "Leonardo DiCaprio, Elliot Page". Gri ton zayıf; alanlar dolu sanılıyor.
3. **Önizleme kartı kırık görünüyor:** soluk bir "?" ve "Başlık" yazısı, altında "Yeni yapım · Diğer · ○ İzlenecek". Ayrıca büyük harfli "ÖNİZLEME" üst etiketi var.
4. **Segmentli kontroller tutarsız:** formdaki `Film | Dizi` ve `İzlenecek | İzleniyor | İzlendi` **çerçevesiz**, detay ve kütüphanedeki aynı bileşen **çerçeveli**.
5. **Yardım metinleri 12 px ve sürekli görünür** ("Film ya da dizinin adı." gibi bilgi taşımayanlar dahil). Altı yerde küçük gri metin var.
6. **Önemli alanlar en altta:** kullanıcının en çok önemsediği şeyler (durum, puan) "Takip" grubunda, sayfanın sonunda.
7. Mobilde (`m-new`): 2.610 px uzunluğunda tek sütun form; alt çubuk "Künye" başlığının üstüne biniyor (bu tam sayfa görüntü izidir, ama gerçek kaydırmada da sticky çubuk 72 px yer kaplıyor).

**Yeniden tasarım:**
- **1. adım: Ara.** Sayfa tek bir büyük arama alanıyla açılsın: "Film ya da dizi adı yaz", Fraunces `--text-xl` girişi, 64 px yükseklik. Diziler için TVmaze arama sonuçları (afiş küçük resmi + ad + yıl + ağ) gösterilsin. Seçince künye, afiş, sezon/bölüm sayıları otomatik dolar. Filmler için anahtarsız bir kaynak yoksa "Elle ekle" bağlantısı mevcut forma götürür. *(Bu bir ürün kararı; ekip onaylamazsa aşağıdaki form düzenlemeleri tek başına da uygulanabilir.)*
- **Form sırası:** (1) Biçim: Film/Dizi çerçeveli segment, 44 px. (2) Başlık: büyük giriş (Fraunces `--text-lg`). (3) **Durum + Puan + Tarih** tek satırda. (4) Tür + Platform + Yıl. (5) `<details>` "Künye ve özet (isteğe bağlı)" kapalı başlasın: yönetmen, oyuncular, süre, özet, afiş bağlantısı. (6) Not.
- **Yer tutucular:** örnek değerler kaldırılsın ("Yıl" boş kalsın); gerekiyorsa yardım metnine "ör. 2010" yazılsın. Yer tutucu rengi `--color-neutral`.
- **Yardım metinleri:** yalnızca gerçek bir kural anlatıyorsa kalsın (karakter sınırı, tarih kuralı). "Film ya da dizinin adı." gibi açıklamalar silinsin.
- **Önizleme:** afiş URL'si girilince gerçek görsel yüklensin; yoksa `poster__fallback` başlığı büyük serif ile göstersin (soru işareti olmasın). "ÖNİZLEME" etiketi yerine kartın altında küçük muted bir cümle: "Kütüphanede böyle görünecek." Önizleme genişliği `16rem` → `14rem`.
- Segment bileşeni her yerde aynı olsun: `.seg` çerçeveli varyant.

### 2.6 İstatistikler `/stats` — `d-stats`, `m-stats`

```
ROUND 1
Seen in one second: "1.776 saat". Doğru odak.
Idea: Stat-Led, dev rakam + dağılımlar. Fikir doğru; alt kısım dağınık.
Live thing: yok (salt okunur); sayı sayma animasyonu var.
Layout words: hero=stat / puan=histogram / yıllar=bars / top=list / türler=bars / platform=bars / biçim=bars
Scores: design 5 · usability 6 · creativity 6 · content 6 → overall 5,6
Caps applied: başlığa binen öğe (kullanılabilirlik ≤ 6); ince çizgi (≤ 6,5).
```

**Amatör görünmesinin sebepleri:**
1. **Çakışan bölümler:** 4 başlık bir önceki bloğun son öğesine yapışık (bkz. §1-3). Bu en görünür hata.
2. **Çubuklar yanlış şeyi gösteriyor.** Açıklama "Rakamlar: izlenen / toplam" diyor, ama çubuk **toplam sayının en büyük toplama oranını** gösteriyor (`stats.html:94`, `th:value="${b.count()}"`, `max=maxCount`). Bilim Kurgu "9/22" tam dolu, Suç "8/9" %40 dolu. Kullanıcı Suç'un neredeyse bittiğini çubuktan okuyamıyor; çubuk ile sayı çelişiyor.
3. **Aynı yerleşim 5 kez** (etiket + sayı + 4 px çubuk). Pass 9 başarısız: şablon görünüyor.
4. **Histogramda 1–6 boş**: genişliğin %60'ı boş zemin. Değerler (9, 28, 27, 6) çubukların üstünde değil, ayrı bir satırda; 1–6 için değer boş kalınca satır kopuk görünüyor.
5. **"En yüksek puanlılar" afişsiz bir metin listesi.** Bu sayfadaki tek görsel fırsatı (afiş) kullanılmamış.
6. **Platformlarda "Diğer 17/34" ilk sırada.** Veri sorunu tasarıma yansıyor.
7. Sayfa başlığı "İstatistikler" `--text-xl` ile küçük; dev rakamın üstünde bir etiket gibi duruyor. Kabul edilebilir, ama dev rakamın anlamı "saat" kelimesinde kalıyor. "toplam izleme süresi" ifadesi yok.

**Yeniden tasarım:**
- **Hata düzeltmesi:** `.stats__col { display: grid; gap: var(--space-2xl); align-content: start; }`.
- **Çubuk anlamı:** iki katmanlı çubuk. İz uzunluğu = toplam / en büyük toplam (`--color-rule`), dolu kısım = izlenen / en büyük toplam (`--color-ink`). Uygulama: `<meter>` yerine `<div class="bar" style="--total: .. ; --done: ..">` ve iki `::before/::after` katmanı (oranlar şablonda hesaplanıp CSS değişkeni olarak yazılır; satır içi renk yok). Sayı biçimi "9 / 22 izlendi".
- **Kahraman:** "1.776 saat" kalsın; altına tek satır "≈ 74 gün · 53 yapım · bu yıl 42". Sağ tarafa (masaüstü) **12 aylık izleme şeridi** eklensin: `watchedOn` verisinden son 12 ay, ay başına bir sütun, en yüksek ay kehribar. Bu, sayfanın "canlı" öğesi olur ve dev rakamla aynı satırda bir çift oluşturur.
- **Puan dağılımı:** yalnızca puan verilen aralık + bir komşu gösterilsin (burada 6–10), ya da 10 sütun kalsın ama yükseklik `9rem` → `6rem` olsun ve değerler çubuğun **üstüne** yazılsın (`<text>` SVG içinde).
- **En yüksek puanlılar:** 5 afişlik bir sıra (afiş 7rem, altında başlık + `10`). Sayfanın görsel çapası olur. 1–5 sıra rakamları kaldırılsın; sıra, konumdan zaten okunuyor.
- **Türler / Yıllar / Platformlar:** üç blok aynı görünmesin.
  - Türler: iki katmanlı yatay çubuklar.
  - Yıllar: **dikey sütun grafiği** (onyıllar x ekseninde). Dağılım bir zaman serisi, öyle görünmeli.
  - Platformlar: **tek bir yığılmış yatay şerit** (%100 genişlik, her platform bir parça, `--color-ink` ile `--color-rule-2` arasında 4–5 tonal adım, etiketler altta). "Diğer" her zaman en sonda ve en açık tonda olsun.
  - Biçim (50/50): ayrı blok olarak kaldırılsın; kahramandaki cümleye girsin ("50 film, 50 dizi").

### 2.7 Türler `/categories` — `d-categories`, `m-categories`

```
ROUND 1
Seen in one second: alt alta 8 serif başlık ve sağda tekrar eden küçük gri yazılar.
Idea: Index-First. Temiz ama anonim.
Live thing: düzenle.
Layout words: head=title+button / index=list
Scores: design 6 · usability 6,5 · creativity 5 · content 5 → overall 5,9
Caps applied: ince çizgi (≤ 6,5).
```

**Sorunlar:**
1. **"Silmek için önce yapımlarını taşı." 8 kez tekrarlanıyor.** 12 px, satırın üstüne hizalı; "Düzenle" ise ortaya hizalı (`d-categories`'de dikey kayma açıkça görülüyor).
2. **Açıklamalar jenerik** ("Duygusal ve karakter odaklı yapımlar", "Eğlenceli ve mizahi yapımlar"). Bilgi yok; görsel yük var.
3. **Görüntü yok.** Her tür bir afiş koleksiyonu; sayfada hiçbiri görünmüyor.
4. **İki birincil düğme** (`Yapım ekle` + `Yeni tür`).
5. Tür yönetimi düşük sıklıklı bir iş ama **üst menüde birinci düzey bağlantı.**

**Yeniden tasarım:**
- Her satır: solda tür adı (Fraunces `--text-xl`) + "16 yapım · 9 izlendi" (tek satır, muted); ortada **o türden 5 afiş küçük resmi** (48 × 72 px, üst üste binmeden, 4 px aralık; en yüksek puanlılar); sağda `⋯` menüsü (Düzenle, Sil). Sil devre dışıysa menüde gri görünsün ve ipucunda nedeni yazsın. Açıklama metni kaldırılsın ya da yalnızca kullanıcı yazdıysa gösterilsin.
- `Yeni tür` → `btn--ghost`.
- Navigasyon: "Türler" üst menüden çıkarılsın. Kütüphanedeki `Tür ▾` menüsünün en altına "Türleri yönet →" eklensin. Üst menü: `Ana sayfa · Kütüphane · İstatistik` (üç öğe).

### 2.8 404 — `d-notfound`, `m-notfound`

```
Scores: design 6 · usability 7 · creativity 4,5 · content 6,5 → overall 6,1
```
- İki display boyutu üst üste ("404" 112 px, "Sayfa bulunamadı" 60 px). Biri yeter: "404" `--text-sm` muted bir üst bilgiye insin ya da tamamen kalksın.
- İki birincil (üst çubuk + `Ana sayfaya dön`). `Ana sayfaya dön` ikincil olsun.
- Fırsat: yapım bulunamadıysa üst çubuktaki aramayı sayfanın ortasında açık göster ("Aradığın yapımı bul").
- Ekranın %65'i boş; bunu düzeltmek için içerik eklemek gerekmez, ama dikey konum `padding-block: var(--space-3xl)` ile daha ortalı olabilir.

### 2.9 Gezinme, marka, altbilgi (tüm sayfalar)

- **Marka işareti:** 12 × 18 px düz kehribar dikdörtgen + "Seans". Yer tutucu madde imi gibi duruyor. `design.md` "afiş çerçevesi" diyor: 2:3 oranında, **içi boş**, 1,5 px kehribar çerçeveli bir dikdörtgen + içinde ince bir yatay çizgi (bilet/afiş) SVG'si yapılsın. Wordmark Fraunces 650 `--text-lg`.
- **Masaüstü üst çubuk:** arama hapı 256 px, `Ctrl` `K` kutuları ayrı kenarlıklı ve görsel gürültü yaratıyor. Tek bir `⌘K`/`Ctrl K` metni yeter (`--text-xs`, `--color-neutral`, çerçevesiz).
- **Mobil üst çubuk:** üç düğme üç farklı şekilde: yuvarlak çerçeveli arama, kare kehribar `+`, çıplak hamburger (`mhome-1`). Hepsi aynı olsun: 44 × 44 px, `--radius-btn`, çerçevesiz `icon-btn`. Kehribar `+` kalabilir ama aynı köşe yarıçapında.
- **Altbilgi:** kabul edilebilir (Ft2). Değişiklik gerekmez.

---

## 3. Poster kartı — yeni şartname (en çok tekrar eden bileşen)

**Şu an** (`cards.html:33–63`): afiş → çizgi → [dizin no | kalp] → başlık (2 satır) → platform · yıl → [durum simgesi + etiket | puan]. Toplam 4 metin satırı, 1 çizgi, 3 etkileşimli öğe.

**Yeni: üç bağlama göre üç varyant, tek temel**

```
.poster
  .poster__thumb (2:3)                  ← afiş; köşede yalnızca favoriyse küçük dolu kalp
  .poster__title (1 satır, ellipsis)    ← Fraunces 650, 15px/1.25 (--text-sm + 1px yerine --text-base 16, line-clamp 1)
  .poster__meta (1 satır)               ← sol: "2019 · Netflix" | sağ: durum simgesi (düğme) + puan "9"
```

- **Satır sayısı: 2** (başlık + meta). Başlık `-webkit-line-clamp: 1` + `title` niteliğiyle tam ad. Taban çizgisi bütün ızgarada sabitlenir.
- **Kaldırılanlar:** dizin numarası, afiş altı çizgi (`.poster__row` border), her kartta boş kalp, "İzlendi/İzlenecek" metin etiketi (simge kalır, `aria-label` tam metni taşır, `title` ipucu 800 ms).
- **Durum düğmesi:** simge 18 px, tıklama alanı 44 × 44 px (`padding` ile görünmez büyütme; `margin` ile hizayı koru). `design.md` "eylemler kalıcı görünür" kuralı korunur.
- **Puan:** yalnızca rakam, Fraunces 650 `--text-sm`, `/10` gösterilmez (bağlam belli). Puan yoksa boş.
- **Favori:** yalnızca favoriyse afişin sağ üst köşesinde 16 px dolu kehribar kalp, afiş üstünde `--color-paper` 70 % opak 24 px'lik bir kare zemin üstünde. Favori değiştirmek detay sayfasından ya da kartın `⋯`/uzun basma menüsünden yapılır. *(`design.md`deki "favori kalıcı görünür düğme" kuralı bu öneriyle değişir; önce `design.md` güncellenmeli.)*
- **Meta:** platform "Diğer" ise **yazılmaz** (yalnızca yıl). Belirsiz veri gösterilmez.
- **Varyantlar:**
  - `catalog` (kütüphane): başlık + yıl·platform + durum + puan.
  - `queue` (Sıradaki): başlık + yıl·platform. Durum yok.
  - `diary` (Son izlenenler): başlık + "2 Ekim" + puan. Durum yok.
- **Ölçüler:** başlık–afiş arası `--space-2xs` (8), başlık–meta arası `--space-3xs` (4), meta `--text-xs` (12) yerine `--text-sm` (14) muted. Hover: mevcut `translateY(-3px)` kalsın.
- Kart yüksekliği yaklaşık 52 px kısalır (≈ 100 → 48 px metin bloğu).

---

## 4. Tema ve renk

- **Varsayılan koyu, gerçekten.** `theme.js`: `localStorage` seçimi yoksa `prefers-color-scheme`'e bakmasın, koyu kalsın. Açık tema yalnızca kullanıcı açıkça seçerse. Bu, ürün kimliğinin (“gece gösterimi, kehribar projektör lambası”) ön koşulu.
- **Açık temadaki vurgu** `oklch(52% 0.12 72)` hardal-kahveye düşüyor. Krem zeminle birlikte `tells.md` §3'teki yasaklı ikiliyi oluşturuyor. Açık tema kalacaksa zemini krem yerine nötre yakın taş tonuna çek (`oklch(95% 0.004 80)`) ve vurguyu yalnızca ince öğelerde kullan (dolgulu birincil düğme açık temada `--color-ink` zemin + `--color-paper` metin olsun, kehribar yalnızca odak/ilerleme/simgede).
- **Koyu temada afiş çerçevesi:** `--color-rule` (30 %) dış çizgi koyu afişlerin kenarını kaybetmemesi için doğru. Korunsun.
- **İnce çizgi bütçesi:** sayfa başına en fazla 3 yapısal çizgi (üst çubuk alt kenarı, araç çubuğu, altbilgi). Liste satırları, kart altı, form grupları ve künye çizgileri **boşluk ve ton basamağıyla** ayrılsın (`gap`, `paper-2` zemin).

## 5. Tipografi

- Sayfa başına en çok 5 boyut (şu an ana sayfada 7: 60 · 28 · 22 · 36 · 16 · 14 · 12). Öneri: `display-s` (sayfa başlığı) · `xl` (bölüm başlığı) · `base` (kart başlığı/gövde) · `sm` (meta) · `xs` (yalnızca sayı birimleri).
- Bölüm başlıkları (`.shelf__head h2`) `--text-xl` 28 px kalsın. Raf başlığı ile ilk afiş arasında `--space-sm` (16); şu an "Devam ediyorsun" ile ilk satır arasında çizgi + 16 px var.
- Büyük harfli etiketlerin tamamı (`.toolbar__field > label`, `.credits dt`, `.preview__label`) cümle düzenine çevrilsin.
- Sayı biçimleri: tarih girişleri hariç her yerde "11 Ağustos 2026" (copy voice). Yerel `input[type=date]` gösterimi yalnızca düzenleme anında.

---

## 6. Öncelikli 15 değişiklik (etki / çaba sırasıyla)

Etki: ★★★ = "amatör" algısını doğrudan kaldırır. Çaba: S = < 1 saat, M = yarım gün, L = 1–3 gün.

| # | Değişiklik | Etki | Çaba | Nerede |
|---|---|---|---|---|
| 1 | **Rafların sol kenar hatası:** `base.css:83` sıfırlamasını `:where(ul, ol)[role="list"]` yap. Raf ilk afişi başlıkla hizalansın; sağa 3rem'lik maske solması eklensin. | ★★★ | S | `base.css`, `pages.css .rail` |
| 2 | **İstatistik çakışmaları:** `.stats__col { display:grid; gap: var(--space-2xl); align-content:start }`. | ★★★ | S | `pages.css` |
| 3 | **Koyu tema varsayılan:** `theme.js` işletim sistemi açık temasını otomatik uygulamasın. | ★★★ | S | `static/js/theme.js` |
| 4 | **Vurgu disiplini:** "Devam ediyorsun"daki `+1 bölüm` → `btn--ghost` (`+1`); `Yeni tür` ve 404 `Ana sayfaya dön` → ikincil. Görünüm başına 1 kehribar dolgu. | ★★★ | S | `cards.html`, `categories.html`, `error.html` |
| 5 | **Platform verisi:** `HBO_MAX("HBO Max")` ekle; seed'de Apple TV+ ve HBO yapımlarını düzelt; kartta "Diğer" yazılmasın; istatistikte "Diğer" en sonda. | ★★★ | S–M | `Platform.java`, `seed/media.json`, `cards.html`, `LibraryStats` |
| 6 | **Poster kartı diyeti** (§3): dizin no, kart altı çizgi, boş kalpler, durum metni kalksın; 2 satır; başlık 1 satır; bağlam varyantları. `design.md` önce güncellensin. | ★★★ | M | `cards.html`, `components.css`, `design.md` |
| 7 | **İstatistik çubuk anlamı:** iki katmanlı çubuk (toplam izi + izlenen dolgu); platformlar yığılmış şerit; yıllar dikey sütun; en yüksek puanlılar afiş sırası. | ★★☆ | M | `stats.html`, `pages.css` |
| 8 | **Detay sahnesi:** 5:7 sahne bandı, 20rem afiş, `--text-display` başlık, özet → künye sırası, künye çizgisiz/büyük harfsiz. | ★★★ | M | `detail.html`, `pages.css`, `tokens.css` (`--color-stage`) |
| 9 | **"Senin kaydın" → bilet koçanı paneli:** durum + büyük puan rakamı + ince cetvel + "… tarihinde izledin" tek panelde; favori köşede; Düzenle/Sil `⋯` menüsünde; not çerçevesiz. | ★★★ | M | `detail.html`, `detail.js`, `components.css` |
| 10 | **Kütüphane araç çubuğu tek satır:** iki "Tümü" çakışması giderilsin, büyük harf etiketler kalksın, ikinci arama kaldırılsın, menü düğmeli süzgeçler; mobilde kırpılan segment düzeltilsin. | ★★☆ | M | `library.html`, `pages.css`, `library.js` |
| 11 | **Ana sayfa "Bu akşam" sahne kartı:** en son dizinin büyük kartı + "Sıradaki: S2 · B9" + tek `İzledim`; kalan devam edenler yatay devam rafı; rafların ölçüsü farklılaşsın; alt şerit tek cümle. | ★★★ | M | `index.html`, `pages.css` |
| 12 | **Dizi sezon/bölüm modeli:** `seasonEpisodes` + `currentSeason/currentEpisode`; detayda "Sıradaki bölüm" + **sezon şeridi** (bölüm kareleri). TVmaze sezon verisiyle seed. | ★★★ | L | `Media.java`, `MediaForm`, servis, `detail.html`, seed |
| 13 | **Liste görünümü:** kütüphanede `Afiş | Liste` aç/kapa; 56 px satırlı sıralanabilir tablo. | ★★☆ | M | `library.html`, `pages.css`, `library.js` |
| 14 | **Form:** önce ara (TVmaze diziler için), sonra form; alan sırası durum/puan üste; künye `<details>` içinde; örnek değer yer tutucuları ve bilgi taşımayan yardım metinleri kalksın; önizleme "?" yerine tipografik karo; segment bileşeni çerçeveli. | ★★☆ | M (arama ile L) | `media-form.html`, `form.js` |
| 15 | **Marka ve gezinme:** afiş çerçevesi SVG işareti; mobil üst çubukta tek tip ikon düğmeleri; "Türler" üst menüden kütüphane menüsüne; Türler satırına 5 afiş küçük resmi ve `⋯` menüsü (tekrarlanan "Silmek için…" metni kalksın). | ★★☆ | S–M | `nav.html`, `icons.html`, `categories.html` |

**Sıralama mantığı:** 1–5 birkaç saatte biter ve "kırık/amatör" izlenimini en çok kaldıranlar bunlar (hizalama, çakışma, tema, vurgu, veri). 6–11 ürünün görsel kimliğini kurar. 12 dizi takip uygulamasının asıl değer önerisi; en pahalısı ama rakiplerle arasındaki farkı yaratacak tek iş. 13–15 parlatma ve ölçeklenme.

---

## 7. `design.md` için değişiklik önerileri (kod değişmeden önce)

`design.md` "sistem büyüyecekse önce bu dosya değiştirilir" diyor. Yukarıdaki önerilerden bazıları kilitli kurallarla çelişiyor; uygulamadan önce şunlar güncellenmeli:
1. **Poster kartı:** "`№ 012` dizin numarası" kuralı kaldırılsın (`tells.md` §4: dizin numaralandırma yasak; ayrıca bilgi taşımıyor). "Eylemler (durum döngüsü, favori) kalıcı görünür" kuralı → "durum döngüsü kalıcı görünür; favori yalnızca etkinse görünür, değiştirme detayda/menüde".
2. **Tema:** "Koyu (varsayılan)" ifadesine "işletim sistemi tercihi varsayılanı değiştirmez" eklensin.
3. **Yeni token:** `--color-stage` (detay sahne bandı), açık tema için nötr taş zemin.
4. **Çizgi bütçesi:** "sayfa başına en çok 3 yapısal ince çizgi; liste ayrımı boşluk ve tonla".
5. **Etiketler:** "küçük büyük harf etiketler" kuralı → "etiketler cümle düzeninde `--text-sm` `--label-weight`; büyük harf yalnızca tek kelimelik durum rozetlerinde (yoksa hiç)".
6. **Dizi takibi:** bileşenler listesine "Sezon şeridi" ve "Sıradaki bölüm" eklensin.
7. **Gezinme:** üst menü 3 öğe; Türler kütüphane altında.
