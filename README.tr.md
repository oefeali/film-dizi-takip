<div align="center">

<img src="docs/img/logo.svg" alt="Seans logosu" width="88">

# Seans

**Kişisel film ve dizi günlüğü.** Neyi izlediğini, neyi izlemekte olduğunu ve sırada ne olduğunu tutar;
her dizide sıradaki bölümü, sezon haritasını, puanını ve notunu gösterir; yapımları katalogdan tek tıkla ekler.

[![CI](https://github.com/oefeali/film-dizi-takip/actions/workflows/ci.yml/badge.svg)](https://github.com/oefeali/film-dizi-takip/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6db33f)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-005f0f)
![Testler](https://img.shields.io/badge/test-111%20ge%C3%A7iyor-brightgreen)
![E2E](https://img.shields.io/badge/e2e-33%20senaryo-brightgreen)
![Kapsam](https://img.shields.io/badge/kapsam-82%25-brightgreen)
![Lisans MIT](https://img.shields.io/badge/lisans-MIT-blue)

🇬🇧 [English README](README.md)

<img src="docs/ekran-goruntuleri/ana-sayfa.jpg" alt="Seans ana sayfa" width="860">

</div>

---

## Sorun

İzleme listesi bir not uygulamasında, kaldığın bölüm aklında, "o filmin adı neydi?" anı hiç bitmiyor. **Seans** bunların hepsini kendi
bilgisayarında çalışan tek bir yerde toplar: ilgilendiğin her film ve dizi, durumu, kaldığın yer, hakkında ne düşündüğün ve dizilerde
**tam olarak sıradaki bölüm**.

| | |
|---|---|
| **Kim** | Film ve dizi takip eden, çoğunlukla akşamları dizüstü bilgisayardan ya da telefondan kullanan biri |
| **Ana iş** | Yapımı bul → durumunu tek dokunuşla güncelle → ayrıntısına bak. Dizide: *"sıradaki bölümü izledim"* |
| **Nerede çalışır** | Yerelde (`127.0.0.1`), tek kullanıcı, hesap gerekmez; tüm veri tek bir H2 dosyasında |

## Ekran görüntüleri

| Kütüphane | Dizi sayfası |
|---|---|
| ![Kütüphane](docs/ekran-goruntuleri/kutuphane.jpg) | ![Dizi sayfası](docs/ekran-goruntuleri/dizi.jpg) |

| İstatistikler | Türler |
|---|---|
| ![İstatistikler](docs/ekran-goruntuleri/istatistikler.jpg) | ![Türler](docs/ekran-goruntuleri/turler.jpg) |

<details><summary>Telefon görünümü, film sayfası, ekleme formu</summary>

| Ana sayfa (telefon) | Dizi (telefon) |
|---|---|
| <img src="docs/ekran-goruntuleri/ana-sayfa-telefon.jpg" width="260"> | <img src="docs/ekran-goruntuleri/dizi-telefon.jpg" width="260"> |

| Film sayfası | Yapım ekle |
|---|---|
| ![Film sayfası](docs/ekran-goruntuleri/film.jpg) | ![Ekleme formu](docs/ekran-goruntuleri/yapim-ekle.jpg) |

</details>

<sub>Ekran görüntülerinde film afişleri telif nedeniyle gösterilmemiştir; uygulamanın afişsiz yapımlar için çizdiği tipografik karolar görünür.
Uygulamada afişler kaynaklarından bağlantıyla yüklenir.</sub>

## Özellikler

**Kütüphane**
- Afiş ızgarası ya da yoğun tablo; biçim (film / dizi), durum (sayılarıyla), tür, platform ve favoriye göre süzme; sıralama; sayfalama
- Başlık, yönetmen ve oyuncularda büyük/küçük harf, aksan ve ı/İ farkı gözetmeyen arama (`kis uykusu` → *Kış Uykusu*)
- Her kartta tek dokunuşluk durum düğmesi: *İzlenecek* (boş halka) → *İzleniyor* (yarım) → *İzlendi* (dolu); **Geri al** (ve `Ctrl/⌘ Z`)

**Yapım sayfası**
- Sahne bandı, afiş, yıl, süre, platform, özet, yönetmen / yaratıcı ve oyuncular; aynı türden yapımlar
- **Senin kaydın** paneli: durum, 1–10 puan cetveli, izleme tarihi, favori ve yazarken kendiliğinden kaydedilen kişisel not
- Dizide **sıradaki bölüm** ("3. sezon, 4. bölüm") ve tek *İzledim* düğmesi; altında **sezon haritası**: her bölüm bir kare;
  bir kareye basmak "buraya kadar izledim" demektir, oklarla gezilir, fazla işaretlersen geri alınır

**Yapım ekleme**
- **Katalogdan doldur:** diziler [TVmaze](https://www.tvmaze.com)'den, filmler [Wikipedia](https://www.wikipedia.org) +
  [Wikidata](https://www.wikidata.org)'dan: afiş, yıl, süre, künye, özet (varsa Türkçe), sezon haritası, platform ve tür önerisi
- Yapım kütüphanede zaten varsa uyarır; canlı kart önizlemesi; odak alan hata özeti; kaydedilmemiş değişiklik uyarısı

**Her yerde**
- *Bu akşam* sahnesi ile *Devam ettiklerin*, *Sıradaki* ve *Son izlediklerin* rafları; *"Bu akşam ne izlesem?"* rastgele öneri
- Arama paleti (`Ctrl/⌘ K` ya da `/`): yapımlar ve komutlar; istatistikler (izleme saati, son 12 ay, puanlar, türler, platformlar, on yıllar)
- Geri alınabilir silme: silinen yapım 7 gün boyunca aynı adresiyle geri gelir
- JavaScript olmadan da çalışır (düz HTML formları); tam klavye desteği; iki temada ölçülmüş WCAG AA kontrastı; varsayılan koyu tema

## Mimari

```mermaid
flowchart LR
    B["Tarayıcı<br/>sunucuda işlenen HTML + küçük vanilla JS"] --> F["WebSecurityFilter<br/>CSP · çapraz site koruması"]
    F --> W["web (HTML)<br/>Thymeleaf denetleyicileri"]
    F --> A["api (JSON)<br/>RFC 9457 hataları"]
    W --> S["service<br/>işlemler · iyimser kilit"]
    A --> S
    S --> D["domain<br/>MediaRules · EpisodeMap"]
    S --> R["repository<br/>Spring Data JPA"]
    R --> DB[("H2 dosya veritabanı<br/>Flyway V1–V4")]
    A --> C["catalog<br/>TVmaze · Wikipedia/Wikidata"]
```

Tüm tutarlılık kuralları tek bir sınıftadır (`MediaRules`) ve veritabanında `CHECK` kısıtlarıyla da korunur. Her hızlı eylem **önceki ve sonraki**
durumu döner; *Geri al* eski durumu gördüğü sürümle birlikte gönderir, arada yapım değiştiyse reddedilir (`409`).
Ayrıntı: [docs/03-mimari.md](docs/03-mimari.md) ve [mimari karar kayıtları](docs/adr/README.md).

```mermaid
stateDiagram-v2
    [*] --> IZLENECEK
    IZLENECEK --> IZLENIYOR : ilk bölüm / durum düğmesi
    IZLENIYOR --> IZLENDI : son bölüm / durum düğmesi
    IZLENDI --> IZLENIYOR : yeniden izleme (ilerleme baştan)
    IZLENDI --> IZLENECEK : durum düğmesi
    note right of IZLENDI : izleme tarihi yalnızca bu durumda
```

## Teknoloji

Java 17 · Spring Boot 4.1 (Web MVC, Data JPA, Validation, Actuator) · Thymeleaf 3.1 · Hibernate 7 · H2 · Flyway · springdoc-openapi ·
JUnit 5, AssertJ, Mockito, MockMvc, MockRestServiceServer · Playwright · JaCoCo · Maven Wrapper · Docker · GitHub Actions.
**Ön yüz:** derleme adımı ve CDN olmadan vanilla JavaScript ve token tabanlı CSS (OKLCH); Fraunces ve Geist yazı tipleri kendi sunucumuzda.

## Hızlı başlangıç

**Gereksinim:** JDK 17 ya da üstü.

```bash
./mvnw spring-boot:run            # Windows: mvnw.cmd spring-boot:run
# -> http://127.0.0.1:8080
```

İlk açılışta veritabanı örnek veriyle (8 tür, 100 yapım) dolar. Windows'ta **`baslat.bat`** dosyasına çift tıklayabilirsin; Linux/macOS'ta
`./baslat.sh` (ikisi de gerekirse jar'ı derler ve tarayıcıyı açar). `make help` sık kullanılan komutları listeler.

**Docker**

```bash
docker compose up --build         # -> http://127.0.0.1:8080, veriler "seans-data" biriminde
```

| Değişken | Varsayılan | |
|---|---|---|
| `PORT` | `8080` | HTTP portu |
| `SEANS_ADDRESS` | `127.0.0.1` | Dinlenen adres: uygulamada giriş olmadığı için **varsayılan olarak yalnızca yerel** |
| `SEANS_DATA_DIR` | `./data` | H2 veritabanı klasörü |
| `seans.catalog.enabled` | `true` | Katalogdan doldurma; tamamen çevrimdışı için `false` |

Yapılandırma, izleme, yedekleme, 1.0.0'dan yükseltme ve sorun giderme: [docs/05-dagitim-ve-isletim.md](docs/05-dagitim-ve-isletim.md).

**Sürekli açık sunucu (ücretsiz):** `deploy/yayinla.sh ubuntu@SUNUCU_IP -i anahtar` uygulamayı Oracle Cloud Always Free makinesine kurar: önde HTTPS ve parola (Caddy), uyutma ve soğuk açılış yok. Adımlar: [docs/05 §6.1](docs/05-dagitim-ve-isletim.md).

## API

Etkileşimli belge: **`/swagger-ui.html`**. Değiştirici uçlar yalnızca `application/json` kabul eder.

| Alan | Uçlar |
|---|---|
| Hızlı eylemler | `POST /api/media/{id}/status` · `/cycle` · `/favorite` · `/rating` · `/progress` · `/watched-on` · `PUT /api/media/{id}/notes` |
| Geri al | `POST /api/media/{id}/restore` `{ target, expectedVersion }`: arada değiştiyse `409 STALE_STATE` |
| Çöp kutusu | `DELETE /api/media/{id}` · `POST /api/media/{id}/undelete` |
| Arama ve öneri | `GET /api/search?q=&limit=` · `GET /api/random?type=&maxMinutes=` (uyan yoksa `204`) |
| Katalog | `GET /api/catalog/search?q=&type=FILM\|DIZI` · `GET /api/catalog/details?ref=tvmaze:169` (kaynak yanıt vermezse `503`) |
| Sağlık | `GET /actuator/health` · `/actuator/health/liveness` · `/actuator/health/readiness` · `/actuator/info` |

Hatalar makine tarafından okunabilir `code` alanı taşıyan [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) gövdeleridir:
`400 VALIDATION` · `404 NOT_FOUND` · `409 STALE_STATE` · `415` yanlış içerik türü · `422 INVALID_INPUT` · `503 CATALOG_UNAVAILABLE`.

## Güvenlik

- **Varsayılan olarak yalnızca yerel** (`127.0.0.1`); dışa açmak açık bir ayardır ve uyarıyla belgelenmiştir
- Katı CSP: `script-src 'self'; style-src 'self'`; hiçbir yerde satır içi betik, stil ya da olay özniteliği yok (yüzdeler `data-p` ile)
- `Sec-Fetch-Site` (yoksa `Origin`) ile çapraz site yazma koruması; yalnızca JSON kabul eden API; oturum çerezi `HttpOnly`, `SameSite=Strict`, adreste asla görünmez
- Hata sayfalarında yığın izi ve ham mesaj yok; harici görseller `no-referrer` ile; yazı tipleri kendi sunucumuzda (sayfa açılışında üçüncü tarafa istek yok)
- Veri bütünlüğü: Flyway ile sürümlenen şema, `CHECK` kısıtları, iyimser kilit, yumuşak silme

Bir açık mı buldun? [SECURITY.md](SECURITY.md).

## Testler

```bash
./mvnw verify                              # 111 birim + entegrasyon testi, kapsam kapısı (paket başına ≥ %80)
cd e2e && npm ci && npx playwright test    # 33 tarayıcı senaryosu, masaüstü 1440 px + Pixel 7
```

**%82 satır kapsamı** (domain %99, service %93, web %92, api %88). Tutarlılık kuralları, sezon haritası, Türkçe arama katlaması, biçimlendiriciler,
güvenlik filtresi ve katalog bağdaştırıcıları için birim testleri (sahte sunucuya karşı, ağsız); gerçek Flyway göçleriyle kurulan bellek içi
veritabanında MockMvc entegrasyon testleri (her sayfa eksiksiz işlenir, form ve geri alma akışları, hata kodları, iyimser kilit); **v1.0.0
veritabanını** yükselten ve yeni kısıtları denetleyen göç testi; konsolda tek bir hata ya da CSP ihlali olursa başarısız olan Playwright akışları.
Rapor: [docs/04-test-plani-ve-raporu.md](docs/04-test-plani-ve-raporu.md).

## Belgeler

[Proje planı](docs/01-proje-plani.md) · [Gereksinimler](docs/02-gereksinimler.md) · [Mimari](docs/03-mimari.md) · [ADR'ler](docs/adr/README.md) ·
[Tasarım sistemi](design.md) · [Test planı ve raporu](docs/04-test-plani-ve-raporu.md) · [Dağıtım ve işletim](docs/05-dagitim-ve-isletim.md) ·
[Kullanıcı kılavuzu](docs/06-kullanici-kilavuzu.md) · [Bağımsız incelemeler](docs/incelemeler/durum.md) · [Değişiklik günlüğü](CHANGELOG.md) ·
[Katkı rehberi](CONTRIBUTING.md) · [Güvenlik politikası](SECURITY.md) · [Üçüncü taraf bildirimleri](THIRD_PARTY_NOTICES.md)

## Yazar

**Efe Ali Ocaklı** · [@oefeali](https://github.com/oefeali): tasarım, geliştirme, testler ve belgeler

## Lisans

[MIT](LICENSE) © 2026 Efe Ali Ocaklı
