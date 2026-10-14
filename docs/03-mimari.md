# 03 · Mimari

| | |
| --- | --- |
| **Sürüm** | 2.0.0 |
| **Son güncelleme** | 14.10.2026 |
| **Kararların gerekçeleri** | [adr/](adr/) |

## 1. Bağlam

Seans, kullanıcının kendi bilgisayarında çalışan tek kullanıcılı bir web uygulamasıdır. Dışarıya yalnızca iki açık veri kaynağına, kullanıcı "katalogdan doldur" dediğinde istek gönderir.

```mermaid
flowchart LR
    user(["Kullanıcı<br/>tarayıcı: masaüstü / telefon"])
    seans["Seans<br/>Spring Boot uygulaması<br/>127.0.0.1:8080"]
    db[("H2 dosya veritabanı<br/>./data/filmdb")]
    tvmaze["TVmaze API<br/>diziler · CC BY-SA"]
    wiki["Wikipedia + Wikidata<br/>filmler"]
    posters["Afiş sunucuları<br/>static.tvmaze.com, upload.wikimedia.org"]

    user -- "HTML sayfalar + JSON API" --> seans
    seans -- JDBC --> db
    seans -- "HTTPS, yalnızca katalog araması" --> tvmaze
    seans -- "HTTPS, yalnızca katalog araması" --> wiki
    user -. "afiş görselleri, no-referrer" .-> posters
```

## 2. Teknoloji yığını

| Katman | Seçim | Sürüm |
| --- | --- | --- |
| Çalışma ortamı | Java (LTS) | 17+ |
| Çatı | Spring Boot (Web MVC, Data JPA, Validation, Actuator) | 4.1.1 |
| Görünüm | Thymeleaf, sunucu tarafında işlenen HTML | 3.1.5 |
| Kalıcılık | Hibernate ORM + H2 (dosya modu) | 7.4 · 2.4 |
| Şema göçü | Flyway (SQL + Java göçleri) | 12.4 |
| API belgesi | springdoc-openapi (Swagger UI) | 3.1.1 |
| İstemci | Derleme adımı olmayan vanilla JS, CSS özel özellikleri (OKLCH token'lar) | — |
| Yazı tipleri | Fraunces + Geist, kendi sunucumuzda (OFL 1.1) | — |
| Test | JUnit 5, AssertJ, Mockito, MockMvc, MockRestServiceServer, Playwright | — |
| Derleme | Maven Wrapper (Maven 3.10), JaCoCo, Enforcer | — |

## 3. Bileşenler

```mermaid
flowchart TB
    subgraph web["web (HTML)"]
        DashboardController
        MediaController
        CategoryController
        StatsController
        WebExceptionHandler
        ViewFormatter["ViewFormatter (@fmt)"]
    end
    subgraph api["api (JSON)"]
        MediaApiController
        CatalogApiController
        ApiExceptionHandler["ApiExceptionHandler<br/>RFC 9457"]
    end
    subgraph service["service"]
        MediaService
        CategoryService
        StatsService
        TrashPurger["TrashPurger<br/>@Scheduled"]
    end
    subgraph domain["domain (saf Java, yan etkisiz)"]
        MediaRules
        EpisodeMap
    end
    subgraph catalog["catalog"]
        CatalogService
        TvmazeProvider
        WikipediaFilmProvider
    end
    subgraph data["repository + entity"]
        MediaRepository
        CategoryRepository
        AppMetaStore
    end
    filter["WebSecurityFilter<br/>CSP · çapraz site koruması"]

    filter --> web & api
    web --> service
    api --> service
    CatalogApiController --> CatalogService
    CatalogService --> TvmazeProvider & WikipediaFilmProvider
    CatalogService --> CategoryService
    service --> domain
    service --> data
```

| Paket | Sorumluluk | Kural |
| --- | --- | --- |
| `web` | Sayfa denetleyicileri, görünüm biçimlendiricisi, sayfa hata yöneticisi | Yalnızca HTML döner; kendi `@ControllerAdvice`'ı yalnızca bu pakete bakar |
| `api` | JSON uçları ve Problem Details hata yöneticisi | Değiştirici uçlar yalnızca `application/json` kabul eder |
| `service` | İşlemler (transaction), sorgular, iyimser kilit denetimi | Kurallar için `domain`'i çağırır, kendi kuralı yoktur |
| `domain` | Tutarlılık kuralları (`MediaRules`), sezon haritası (`EpisodeMap`) | Spring'e ve veritabanına bağımlı değildir; birim testleriyle %99 kapsanır |
| `catalog` | Harici kaynak bağdaştırıcıları (port: `CatalogProvider`) | `seans.catalog.enabled=false` ile tamamen kapatılır |
| `repository` | Spring Data depoları, `Specification` süzgeçleri, yerel çöp kutusu sorguları | — |
| `config` | Saat (Europe/Istanbul), özellikler, örnek veri, güvenlik filtresi | — |

## 4. Veri modeli

```mermaid
erDiagram
    CATEGORIES ||--o{ MEDIA : "içerir"
    CATEGORIES {
        bigint id PK
        varchar(50) name "benzersiz (büyük/küçük harf duyarsız)"
        varchar(500) description
    }
    MEDIA {
        bigint id PK
        varchar(150) title
        varchar(10) media_type "FILM | DIZI"
        varchar(12) watch_status "IZLENECEK | IZLENIYOR | IZLENDI"
        varchar(20) platform
        int rating "1–10"
        int release_year "1888–2100"
        int runtime_minutes "filmde süre, dizide bölüm süresi"
        varchar director
        varchar cast_members
        int seasons "yalnızca dizi"
        int episodes_total "yalnızca dizi"
        int episodes_watched "0..episodes_total"
        varchar season_episodes "10,10,8"
        date watched_on "yalnızca IZLENDI"
        boolean favorite
        varchar notes
        varchar poster_url "https://"
        varchar backdrop_url "https://"
        varchar external_id "tvmaze:169 | wikidata:Q25188"
        varchar search_text "katlanmış arama metni"
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at "dolu ise çöp kutusunda"
        bigint version "iyimser kilit"
        bigint category_id FK
    }
    APP_META {
        varchar(50) meta_key PK "seed.done, seed.enrich.version"
        varchar(200) meta_value
    }
```

**Şema göçleri** (`src/main/resources/db/migration`, `src/main/java/db/migration`):

| Sürüm | İçerik |
| --- | --- |
| V1 | v1.0.0 şeması (gerçek bir v1 veritabanından çıkarıldı; yükseltmede taban çizgisi) |
| V2 | ENUM → metin, platform adları (Prime Video, HBO Max), yeni sütunlar, veri temizliği, CHECK kısıtları, `app_meta`, dizinler |
| V3 (Java) | Mevcut kayıtlar için Türkçe-duyarlı arama metni |
| V4 (Java) | Çift kodlanmış Türkçe metinlerin onarımı ("mÃ¼ziÄŸi" → "müziği") |

## 5. Önemli akışlar

### 5.1 Hızlı eylem ve "Geri al"

```mermaid
sequenceDiagram
    actor K as Kullanıcı
    participant B as Tarayıcı (actions.js)
    participant A as MediaApiController
    participant S as MediaService
    participant R as MediaRules

    K->>B: Durum düğmesine basar
    B->>B: İyimser boyama (hemen)
    B->>A: POST /api/media/42/cycle {}
    A->>S: cycleStatus(42)
    S->>R: changeStatus(media, İZLENDİ, bugün)
    R-->>S: bağlı alanlar düzenlendi (bölümler, tarih)
    S-->>A: StateChange{before, after(version=8)}
    A-->>B: 200 JSON
    B->>B: Sunucu durumuyla boya; raftan çıktıysa gizle, odağı komşuya taşı
    B-->>K: Bildirim "… → İzlendi · Geri al" (10 sn, Ctrl/⌘+Z)
    K->>B: Geri al
    B->>A: POST /api/media/42/restore {target: before, expectedVersion: 8}
    A->>S: restore(42, before, 8)
    alt sürüm hâlâ 8
        S-->>B: 200, önceki durum
    else arada değişti
        S-->>B: 409 STALE_STATE
    end
```

### 5.2 Katalogdan ekleme

1. Form sayfasında kullanıcı biçimi (Film/Dizi) seçip yazar; 300 ms bekleme sonrası `GET /api/catalog/search?q=&type=`.
2. `CatalogService` biçime göre sağlayıcıyı seçer (DIZI → TVmaze, FILM → Wikipedia); ağ hatası `CatalogUnavailableException` → 503.
3. Seçilen sonuç için `GET /api/catalog/details?ref=tvmaze:44933`: TVmaze'de yalnızca **yayınlanmış normal** bölümlerden sezon haritası çıkarılır; Wikidata'dan yönetmen, oyuncular, süre; Türkçe Wikipedia özeti varsa o.
4. Kaynak türleri kütüphanedeki türlerle eşleştirilir (ör. "Science-Fiction" → "Bilim Kurgu").
5. Form doldurulur, önizleme güncellenir; aynı ad + yıl kütüphanede varsa uyarı ve bağlantı gösterilir. Kayıt normal form akışıyla yapılır.

## 6. Güvenlik mimarisi

| Tehdit | Önlem |
| --- | --- |
| Uygulamaya ağdaki başka cihazlardan erişim | `server.address=127.0.0.1` varsayılanı; dışa açmak bilinçli bir ayardır (`SEANS_ADDRESS`) |
| Başka bir sitenin kullanıcı adına istek göndermesi (CSRF) | Değiştirici isteklerde `Sec-Fetch-Site` (yoksa `Origin`) denetimi; JSON uçlarında `consumes=application/json`; oturum çerezi `SameSite=Strict` |
| XSS | Thymeleaf otomatik kaçış; katı CSP: satır içi betik ve stil yok (yüzdeler `data-p` + `percent.css` ile); `th:utext` kullanılmaz |
| Tıklama korsanlığı | `frame-ancestors 'none'`, `X-Frame-Options: DENY` |
| Bilgi sızıntısı | Hata sayfalarında yığın izi ve ham mesaj yok; harici görsellerde `referrerpolicy="no-referrer"`; `Referrer-Policy: same-origin`; yazı tipleri kendi sunucumuzda |
| Thymeleaf ifade enjeksiyonu | 3.1 kısıtlı ifade modu açık; şablonlarda adres/öznitelik ifadelerinde bean çağrısı yok |
| Veri tutarsızlığı | Alan kuralları + veritabanı CHECK kısıtları + iyimser kilit |

## 7. Ön yüz mimarisi

- **İlerici iyileştirme:** her sayfa önce JavaScript'siz çalışacak biçimde HTML formlarıyla yazıldı; betikler (`core`, `shell`, `actions` her sayfada; sayfaya özgü `library`, `detail`, `form`, `stats`) davranışı zenginleştirir.
- **Tek ad alanı:** `window.Seans` (`S.api`, `S.toast`, `S.change`, `S.onCommit` …), derleme adımı yok.
- **Kayıt modeli (`S.onCommit`):** işaretçiyle seçim hemen uygulanır; klavyede ok tuşları yalnızca seçimi taşır, Space/Enter ya da gruptan çıkış uygular (WCAG 3.2.2).
- **CSS katmanları:** `tokens.css` (tek doğruluk kaynağı) → `base.css` → `components.css` → `pages.css` → `percent.css` (üretilmiş, `data-p="0…100"`).
- **Önbellek:** üretimde statik dosyalar içerik özetli adresle (`/css/pages-<md5>.css`) 365 gün önbelleklenir; sürüm değişince adres değişir.
