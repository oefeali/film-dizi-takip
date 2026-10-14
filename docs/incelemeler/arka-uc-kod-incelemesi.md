# Backend Kod İncelemesi — film-dizi-takip (Seans)

**Kapsam:** `src/main/java/**` altındaki 37 sınıfın tamamı, `application.properties`, `application-dev.properties`, `seed/media.json` (yapı + tutarlılık taraması), `pom.xml`. Bağlam için şablonlar ve JS dosyalarına yalnızca grep ile bakıldı.
**Ek doğrulamalar (kod değiştirilmedi):**
- `data/filmdb.mv.db` dosyasının **kopyası** scratchpad'e alınıp H2 2.2.224 ile şeması dökümlendi (Hibernate'in ürettiği gerçek şema; bkz. B-11).
- Bölüm 2'deki Flyway V1 betiği H2 2.2.224 üzerinde hem **boş** veritabanında hem **mevcut veritabanının kopyasında** çalıştırıldı; iki kez üst üste çalıştırıldığında da hatasız (idempotent).
- `seed/media.json` 100 kayıt (50 film / 50 dizi, 8 tür) iş kuralları açısından tarandı: durum ↔ bölüm ↔ izleme tarihi tutarlı; yalnızca kodlama bozukluğu var (B-28).

**Özet:** 35 bulgu — **1 critical, 12 major, 22 minor**.

Olumlu noktalar (kısaca): `open-in-view=false` + görünümde kullanılan her sorguda `@EntityGraph` tutarlı uygulanmış (şu an LazyInitializationException yolu bulunamadı); form için ayrı DTO (`MediaForm`) var; `Clock` bean'i servislerde kullanılıyor; şablonlarda `th:utext` yok; CSP katı ve satır içi betik yok; API hataları ProblemDetail; içinde yapım olan tür silinemiyor; actuator yalnızca `health,info` açık (ayrıntılar varsayılan olarak gizli).

---

## 1) Bulgular

### B-01 · critical · Uygulama tüm ağ arayüzlerinde dinliyor, kimlik doğrulama yok
- **Konum:** `src/main/resources/application.properties:3` (`server.port=8080`, `server.address` tanımsız)
- **Sorun:** Spring Boot varsayılanı `0.0.0.0`'a bağlanır. Giriş sistemi bilinçli olarak yok; bu durumda tek güvenlik sınırı "yalnızca bu bilgisayar erişebilir" olmalı. Şu an aynı ağdaki (kafe/yurt Wi-Fi) herhangi bir cihaz `GET /media`, `DELETE /api/media/{id}`, `POST /media/save` ile kütüphaneyi okuyabilir, değiştirebilir ve silebilir; `/actuator/health` da dışarı açık.
- **Öneri:** Varsayılanı loopback yapın; LAN'a açmak isteyen kullanıcı bunu açıkça seçsin.
  ```properties
  server.address=${SEANS_ADDRESS:127.0.0.1}
  ```
  README'ye "LAN'a açarsanız kimlik doğrulama yoktur" uyarısı ekleyin.

### B-02 · major · API'de doğrulama hataları 400 yerine **500** dönüyor
- **Konum:** `exception/ApiExceptionHandler.java:31-40`; tetikleyiciler `controller/MediaApiController.java:49,56,62` (`@NotNull`, `@Min/@Max`) ve `:69,85,95` (`@Valid @RequestBody`)
- **Sorun:** `MethodArgumentNotValidException` için handler yok; `@ExceptionHandler(Exception.class)` onu yakalıyor → `500 "Beklenmeyen hata"` + `log.error` ile yığın izi. Örn. `POST /api/media/1/rating {"rating":11}` veya `{"delta":500}` ya da `{"status":null}` → 500. Aynı şekilde `HttpMediaTypeNotSupportedException` (text/plain gövde → 415 olmalı), `HttpRequestMethodNotSupportedException`, `MissingServletRequestParameterException`, `HandlerMethodValidationException` da 500 olur. Servis katmanındaki aynı kural (`MediaService.java:328-330`) ise 409 döndürür → aynı hata için iki farklı kod.
- **Öneri:** `ResponseEntityExceptionHandler`'ı genişletin (Spring MVC'nin standart istisnalarını doğru koda ve ProblemDetail'e eşler), alan hatalarını gövdeye ekleyin:
  ```java
  @RestControllerAdvice(assignableTypes = MediaApiController.class)
  @Order(Ordered.HIGHEST_PRECEDENCE)
  public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
      @Override
      protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
              HttpHeaders headers, HttpStatusCode status, WebRequest request) {
          ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Gönderilen değerler kurallara uymuyor.");
          pd.setTitle("Geçersiz istek");
          pd.setProperty("errors", ex.getBindingResult().getFieldErrors().stream()
                  .collect(Collectors.toMap(FieldError::getField,
                          fe -> String.valueOf(fe.getDefaultMessage()), (a, b) -> a)));
          return ResponseEntity.badRequest().body(pd);
      }
      // ResourceNotFound → 404, BusinessRule → 409, InvalidInput → 422, Exception → 500 (mevcutlar korunur)
  }
  ```

### B-03 · major · HTML hata yöneticisi REST denetleyicilerine de uygulanıyor; doğru yanıt bean sırasına bağlı
- **Konum:** `exception/GlobalExceptionHandler.java:20`, `exception/ApiExceptionHandler.java:16`, ayrıca `config/AppConfig.java:23`
- **Sorun:** `@ControllerAdvice(annotations = Controller.class)` meta-anotasyonları da eşler (`HandlerTypePredicate` → `AnnotationUtils.findAnnotation`); `@RestController` `@Controller` ile meta-işaretli olduğu için `GlobalExceptionHandler` **`MediaApiController` için de geçerli**. İki advice de `@Order`'sız; `ExceptionHandlerExceptionResolver` uygulanabilir ilk advice'ı seçer. Bugün `ApiExceptionHandler` dosya adı sırası (A < G) nedeniyle önce taranıyor ve "tesadüfen" doğru çalışıyor; paketleme/sınıf yeniden adlandırma sırayı değiştirirse API istemcisi JSON yerine HTML `error` sayfası (404/409/500) alır ve `S.api` hata gövdesini çözemez.
- **Öneri:** Kapsamı ve sırayı açık yapın:
  ```java
  @ControllerAdvice(assignableTypes = {DashboardController.class, MediaController.class,
                                       CategoryController.class, StatsController.class})
  @Order(Ordered.LOWEST_PRECEDENCE)
  public class GlobalExceptionHandler { … }
  ```
  `ApiExceptionHandler` için B-02'deki `assignableTypes` + `@Order(HIGHEST_PRECEDENCE)`. Bir `@WebMvcTest` ile "API istisnası JSON döner" regresyon testi ekleyin.

### B-04 · major · `restore-deleted` doğrulamasız ve idempotent değil (veri bütünlüğü + kalıcı sayfa çökmesi)
- **Konum:** `controller/MediaApiController.java:118-122`, `service/MediaService.java:221-246`, `dto/MediaSnapshot.java:15-33`
- **Sorun:** İstemciden gelen `MediaSnapshot` hiçbir doğrulamadan geçmeden kalıcılaştırılıyor; `MediaForm`'daki tüm kurallar ve `normalize()` atlanıyor:
  - `title` null / 150+ karakter → DB kısıtı → 500.
  - `rating: 99` kaydedilir → `StatsService.java:53` `histogram[98]` → `ArrayIndexOutOfBoundsException` → **ana sayfa ve İstatistik sayfası kalıcı olarak 500** (ana sayfa da `statsService.compute()` çağırıyor, `DashboardController.java:35`).
  - `watchStatus`/`type` null → `MediaService.java:99-104` `EnumMap.merge(null, …)` NPE → **Kütüphane sayfası 500**; `cycleStatus` `null.next()` NPE; şablonda `m.watchStatus.name()` (`templates/fragments/cards.html:58`) hata.
  - `posterUrl: "http://…"` veya `"javascript:…"` → formdaki `^https://` kuralı atlanır.
  - `episodesWatched > episodesTotal`, film için bölüm alanları, gelecekteki `watchedOn`, keyfi `createdAt`.
  - Aynı anlık görüntüyle iki çağrı (çift tık, Ctrl+Z + tık) iki kopya oluşturur.
- **Öneri:** (1) Anlık görüntüyü `MediaForm`'a çevirip aynı `Validator` + `save()`/`normalize()` yolundan geçirin, ihlalde 400/422:
  ```java
  @Transactional
  public Media restoreDeleted(MediaSnapshot s) {
      MediaForm form = MediaForm.fromSnapshot(s);           // id = null
      var violations = validator.validate(form);
      if (!violations.isEmpty()) throw new InvalidInputException(violations);
      Media m = save(form);                                   // normalize() dahil
      m.setCreatedAt(clampToPast(s.createdAt()));             // geleceği reddet
      return m;
  }
  ```
  (2) Daha sağlam alternatif: **soft delete** (`deleted_at` sütunu + `@SQLRestriction("deleted_at is null")`), geri alma = `deleted_at = null` (idempotent, istemciye veri güvenmez), süresi geçenleri zamanlanmış görevle temizleyin. (3) Bunlar yapılana kadar `StatsService`'i savunmacı yapın (B-17).

### B-05 · major · `restore` (Geri al) eksik doğruluyor ve körlemesine üzerine yazıyor
- **Konum:** `controller/MediaApiController.java:100-103` (`@Valid` yok), `service/MediaService.java:368-384`, `dto/MediaState.java:12-20`
- **Sorun:** Yalnızca puan aralığı ve "izlenen ≤ toplam" kontrol ediliyor. `status: null` (→ B-04'teki NPE zinciri), negatif `episodesWatched`, filme bölüm sayısı, gelecekteki `watchedOn`, "İzlenecek" durumunda `watchedOn` kabul ediliyor. Gövdedeki `id` yol değişkeniyle karşılaştırılmıyor. En önemlisi: "önceki durum" arada başka bir değişiklik olmuş olsa bile **koşulsuz** yazılıyor (lost update) — örn. A sekmesinde puan değişti, B sekmesinde eski bir "Geri al" tıklandı → A'daki puan sessizce geri döner. `MediaState.notes` istemciye dönüyor ama `restore` notu geri yüklemiyor (sözleşme belirsiz).
- **Öneri:** `MediaState`'e bean validation ekleyip `@Valid` kullanın; servis "compare-and-set" yapsın:
  ```java
  public record RestoreRequest(@NotNull @Valid MediaState target, @NotNull Long expectedVersion) {}
  …
  if (!Objects.equals(target.id(), id)) throw new InvalidInputException("Kimlik uyuşmuyor.");
  if (m.getVersion() != req.expectedVersion())
      throw new BusinessRuleException("Yapım bu arada değişti; geri alma uygulanmadı.");   // 409
  ```
  `watchedOn`'un yalnızca `IZLENDI`'de dolu olabileceği kuralını burada da uygulayın; `notes`'u ya `MediaState`'ten çıkarın ya da geri yükleyin.

### B-06 · major · İyimser kilit (`@Version`) yok — sekmeler arası kayıp güncelleme
- **Konum:** `entity/Media.java:39-118` (sürüm alanı yok), `dto/MediaForm.java:23-87`, `service/MediaService.java:195-201`
- **Sorun:** Düzenleme formu açıkken detay sayfasında (ya da başka sekmede) puan/bölüm/not hızlı eylemle değiştirilirse, form gönderildiğinde `applyTo` tüm alanları formdaki eski değerlerle ezer. `detail.js:164-172`'deki `keepalive` not yazımı da aynı yarışa girer.
- **Öneri:** `@Version private long version;` ekleyin (V1 şemasında `version` sütunu var), `MediaForm`'a gizli `version` alanı koyun, `save()` içinde karşılaştırın; `ObjectOptimisticLockingFailureException` → formda "Bu yapım başka bir sekmede değişti" mesajı / API'de 409.

### B-07 · major · `Sec-Fetch-Site` tabanlı CSRF koruması delikli
- **Konum:** `config/WebSecurityFilter.java:47-55`, `:60`
- **Sorun:**
  1. Yalnızca `cross-site` reddediliyor; **`same-site` kabul**. "Site" tanımı portu yok sayar: `http://localhost:3000` (herhangi bir yerel geliştirme sunucusu, kötü niyetli bir npm paketinin açtığı sayfa vb.) → `http://localhost:8080` isteği `same-site`'tır ve geçer.
  2. Başlık **yoksa** istek geçer: `Sec-Fetch-*` desteklemeyen tarayıcılar (ör. Safari < 16.4, eski gömülü WebView'lar) için koruma sıfır.
  3. Bu iki durumda "basit istek" olan uçlar savunmasız: `POST /media/save` (urlencoded; `id` vererek herhangi bir kaydı ezebilir), `POST /media/{id}/delete`, `POST /categories/save`, `POST /categories/{id}/delete` ve gövdesiz `POST /api/media/{id}/cycle`. (JSON gövdeli API uçları preflight gerektirdiği için bu senaryoda korunuyor; ama `MediaApiController.java:35`'teki "yalnızca application/json kabul edilir" iddiası `consumes` ile zorlanmıyor ve `/cycle`'da gövde yok.)
  4. Origin'e dayalı bir yedek kontrol eklenirse dikkat: `Referrer-Policy: no-referrer` (`:60`) nedeniyle tarayıcılar aynı kökenli form POST'larında ve `fetch` isteklerinde `Origin: null` gönderir — bu politika değişmeden Origin kontrolü meşru istekleri de kırar.
- **Öneri:**
  ```java
  private static final Set<String> TRUSTED_SITES = Set.of("same-origin", "none");

  private static boolean isTrustedWrite(HttpServletRequest req) {
      String site = req.getHeader("Sec-Fetch-Site");
      if (site != null) return TRUSTED_SITES.contains(site.toLowerCase(Locale.ROOT));
      String origin = req.getHeader("Origin");
      if (origin == null) return true;                       // tarayıcı dışı istemci (curl vb.)
      int port = req.getServerPort();
      String self = req.getScheme() + "://" + req.getServerName()
              + ((port == 80 || port == 443) ? "" : ":" + port);
      return origin.equalsIgnoreCase(self);
  }
  ```
  ve `Referrer-Policy: same-origin` (aynı kökende gerçek Origin gönderilir, dışarıya referer sızmaz). Değiştirici API uçlarına `consumes = MediaType.APPLICATION_JSON_VALUE` ekleyin; `/cycle` için boş `{}` gövde zorunlu olsun. Daha güçlü seçenek: Spring Security'nin CSRF token'ı (oturum gerekmez, çerez tabanlı `CookieCsrfTokenRepository`).

### B-08 · major · "İzlendi → İzleniyor" geçişi dizide değişmezi bozuyor; değişmezler üç yerde farklı uygulanıyor
- **Konum:** `service/MediaService.java:271-276` (`setStatus` IZLENIYOR), karşılaştırın `:426-429` (`reconcileSeries`) ve `:300-304` (`advanceEpisode`)
- **Sorun:** IZLENDI bir dizide `episodesWatched == episodesTotal`'dır. `setStatus(IZLENIYOR)` ilerlemeyi korur → "İzleniyor ama %100". `normalize`/`advanceEpisode` bu durumu "İzlendi" sayar: bir sonraki form kaydında ya da +1 bölümde durum kendiliğinden İzlendi'ye döner ve `watchedOn` bugünün tarihi olur (orijinal tarih `setStatus` tarafından zaten silinmişti). "Yeniden izliyorum" senaryosu yapılamıyor; ayrıca aynı kurallar `setStatus`, `advanceEpisode`, `normalize/reconcileSeries` ve `restore` içinde ayrı ayrı (ve farklı) kodlanmış.
- **Öneri:** Tek bir değişmez uygulayıcı (`MediaRules.reconcile(Media, Trigger)`) çıkarıp tüm yollar onu çağırsın; ürün kararıyla netleştirin, örn.:
  ```java
  case IZLENIYOR -> {
      if (before.status() == WatchStatus.IZLENDI) {
          m.setWatchedOn(null);
          if (m.isSeries() && m.getEpisodesTotal() != null
                  && m.getWatchedEpisodeCount() >= m.getEpisodesTotal()) {
              m.setEpisodesWatched(0);          // yeniden izleme başlar (Geri al ile geri dönülebilir)
          }
      }
  }
  ```

### B-09 · major · `DataSeeder` her açılışta kullanıcının özel dizi afişini eziyor
- **Konum:** `config/DataSeeder.java:153-156`, `:171-181`; sınıf belgesi `:32-34` ("kullanıcının verisi silinmez ve değiştirilmez")
- **Sorun:** `shouldReplacePoster` başlık+tür eşleşen bir dizide mevcut afiş TVmaze değilse onu örnek verideki TVmaze afişiyle değiştirir. Kullanıcı "Dark" için bilinçli olarak farklı bir afiş adresi girerse **her yeniden başlatmada** geri alınır; `save` → `@PreUpdate` `updatedAt`'i de günceller, "Devam ediyorsun" sırası bozulur.
- **Öneri:** Bu tek seferlik bir veri düzeltmesidir; bir Flyway migration'ına (`V2__fix_series_posters.sql`, yalnızca bilinen eski logo URL'lerini hedefleyen `UPDATE … WHERE poster_url IN (…)`) taşıyın ve `enrichExisting`'i kaldırın ya da bir kez çalıştığını `app_meta` bayrağıyla işaretleyin.

### B-10 · major · Kullanıcı kütüphaneyi boşaltırsa örnek veri yeniden yükleniyor
- **Konum:** `config/DataSeeder.java:63-67`
- **Sorun:** Karar `categoryRepository.count() == 0` ile veriliyor. Tür yalnızca içi boşken silinebildiğinden, tüm yapımları ve tüm türleri silen kullanıcı bir sonraki açılışta 100 örnek yapımı geri bulur. (Mevcut veritabanında `categories` IDENTITY sayacı 33'te, `media` 129'da — yani tohumlama birden çok kez tekrarlanmış.)
- **Öneri:** "Bir kez yüklendi" bilgisini veride tutun: V1'deki `app_meta('seed.loaded')` satırı; ya da örnek veriyi `V2__seed.sql`/Java migration'a taşıyın (Flyway bir kez çalıştırır). `seans.seed.enabled` yalnızca ilk kurulumu etkilesin.

### B-11 · major · H2'de enum sütunları native `ENUM` olarak üretilmiş; `ddl-auto=update` yeni sabitleri eklemez
- **Konum:** `entity/Media.java:48-58`, `application.properties:22`
- **Sorun (doğrulandı):** Mevcut veritabanının dökümü: `PLATFORM ENUM('AMAZON_PRIME', …, 'SINEMA')`, `MEDIA_TYPE ENUM('DIZI','FILM')`, `WATCH_STATUS ENUM(…)`. `Platform`'a yeni bir sabit (ör. `TABII`) eklendiğinde `update` mevcut sütun tipini değiştirmez → o platformla her INSERT/UPDATE hata verir (500). Ayrıca `update` sütun silmez, kısıt eklemez/değiştirmez, `NOT NULL` daraltmaz; `Category` belgesindeki "eski sütunlar zararsızdır" varsayımı eski sütunlar `NOT NULL` ise yanlış olur. `media_type/platform/watch_status/created_at/category_id` şu an DB'de nullable.
- **Öneri:** Flyway'e geçin (Bölüm 2), `ddl-auto=validate`; enum alanlarını VARCHAR'a sabitleyin ve geçerli değerleri migration'daki `CHECK` ile yönetin:
  ```java
  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "platform", length = 20, nullable = false)
  private Platform platform;
  ```

### B-12 · major · Spring Boot 4.1 yükseltmesinde kırılacak noktalar
- **Konum:** `config/DataSeeder.java:11,48` (`com.fasterxml.jackson.databind.ObjectMapper` enjeksiyonu), `service/MediaService.java:84,137,438` (`Specification.where`), `pom.xml:56-61` (H2 konsolu), Flyway eklenirken bağımlılık
- **Sorun / öneri (yükseltme sırasında doğrulayın):**
  - Boot 4 varsayılan olarak **Jackson 3** (`tools.jackson.*`) `JsonMapper` yapılandırır; Jackson 2 `ObjectMapper` bean'i yalnızca uyumluluk modülüyle gelir → `DataSeeder` başlatılamaz. `tools.jackson.databind.json.JsonMapper` enjekte edin (`@JsonIgnoreProperties` paketi Jackson 3'te de `com.fasterxml.jackson.annotation`).
  - `Specification.where(...)` Spring Data JPA 3.5'te kullanımdan kaldırıldı (for removal); `Specification.allOf(...)` / `Specification.unrestricted()` kullanın.
  - Boot 4 modülerleşmesiyle H2 konsolu ve Flyway otomatik yapılandırması ayrı modüllerde: `spring-boot-h2console` ve `spring-boot-starter-flyway` bağımlılıkları gerekir (yalnız `flyway-core` yetmez).
  - Hibernate 7 / Jakarta Validation 3.1 geçişinde `@Transient` getter'lar ve `count(case when … then m.id end)` JPQL'i için B-13'teki repository testleri güvence sağlar.

### B-13 · major · Hiç test yok
- **Konum:** `src/test/**` mevcut değil; `pom.xml:64-68` `spring-boot-starter-test` tanımlı ama kullanılmıyor.
- **Sorun:** Durum makinesi (B-08), geri alma (B-04/B-05), Türkçe arama, hata eşlemesi (B-02/B-03) ve yaklaşan Boot 4 yükseltmesi için hiçbir regresyon ağı yok. `StatsService.compute(List)` (`:41`) gibi test için açılmış kapılar kullanılmıyor.
- **Öneri:** Bölüm 3'teki liste; ilk etapta `MediaServiceTest`, `ApiExceptionHandler`/`MediaApiController` `@WebMvcTest`'i, `WebSecurityFilterTest` ve seed bütünlük testi.

### B-14 · minor · İzleme tarihi kuralı form yolunda farklı
- **Konum:** `service/MediaService.java:400-406` (`normalize`) vs `:272-275`, `:306-308`, `:342-344`
- **Sorun:** Hızlı eylemler "izleme tarihi yalnızca İzlendi'de" kuralını uygular (`setWatchedOn` diğer durumlarda reddeder), ama form kaydı `IZLENIYOR` + `watchedOn` kombinasyonunu korur.
- **Öneri:** `normalize` içinde `else { m.setWatchedOn(null); }` (yalnız IZLENDI'de tarih kalsın) ve form tarafında `@AssertTrue` ile kullanıcıya açıklayın; B-08'deki tek kural sınıfına taşıyın.

### B-15 · minor · `advanceEpisode(delta=0)` durumu değiştirebiliyor; toplam bilinmeyen dizide "İzlendi" kaybolur
- **Konum:** `controller/MediaApiController.java:62` (`@Min(-100) @Max(100) int delta`, eksik alan → 0), `service/MediaService.java:300-313`
- **Sorun:** `episodesTotal == null` ve durum IZLENDI iken `delta=0` (ya da gövdesiz istek) → `watched > 0` dalı → durum IZLENIYOR, `watchedOn` silinir. İzleniyor + 0 bölüm iken `delta=0` → İzlenecek'e düşer. "Hiçbir şey yapma" isteği veriyi değiştiriyor.
- **Öneri:** `delta == 0` → 400 (`@AssertTrue boolean isNonZero()` ya da servis kontrolü); `total == null` iken IZLENDI'de ilerleme artışı durumu düşürmesin (ürün kararı).

### B-16 · minor · Girdi doğrulama hataları 409 Conflict olarak dönüyor
- **Konum:** `service/MediaService.java:328-330, 345-347, 357-359, 371-377`, `exception/ApiExceptionHandler.java:26-29`, `exception/BusinessRuleException.java:5` (belgede "409/422" yazıyor, kod hep 409)
- **Öneri:** `InvalidInputException` (→ 422/400) ile gerçek iş kuralı çatışmalarını (`BusinessRuleException` → 409, ör. "içinde yapım olan tür") ayırın; ProblemDetail'e makine-okunur `code` özelliği ekleyin (`pd.setProperty("code", "RATING_OUT_OF_RANGE")`).

### B-17 · minor · İstatistik hesabı geçersiz puanda çöküyor
- **Konum:** `service/StatsService.java:52-53`
- **Sorun:** `histogram[m.getRating() - 1]` aralık dışı puanda `ArrayIndexOutOfBoundsException`; B-04 yoluyla tetiklenebilir ve ana sayfayı da düşürür.
- **Öneri:** `rated` filtresine `r >= 1 && r <= 10` ekleyin; kalıcı çözüm DB `CHECK` (Bölüm 2) + B-04.

### B-18 · minor · Null enum değerlerine karşı savunmasız sayım/şablon kodu
- **Konum:** `service/MediaService.java:98-104` (`EnumMap.merge` null anahtarı kabul etmez), `templates/fragments/cards.html:58`, `templates/detail.html:13`
- **Sorun:** DB'de `watch_status`/`media_type` nullable (B-11); eski sürümden kalan ya da B-04/B-05 yoluyla oluşan tek bir null satır Kütüphane sayfasını tümden düşürür.
- **Öneri:** Kalıcı çözüm: sütunlar `NOT NULL` (V1 bunu yapıyor) + entity'de `nullable = false`. Kısa vadede sayımda `m.getWatchStatus() != null` filtresi.

### B-19 · minor · Saat kaynağı tutarsız
- **Konum:** `entity/Media.java:123-137` (`Instant.now()`), `dto/MediaForm.java:70-72` (`@PastOrPresent` doğrulayıcının kendi saatini kullanır), `config/AppConfig.java:17-20` (`Clock.systemDefaultZone()`)
- **Sorun:** Sabit `Clock` ile yazılan testlerde `createdAt/updatedAt` ve form tarihi doğrulaması gerçek saate göre çalışır; sunucu saat dilimi UTC ise "bugün" Türkiye'de gece yarısına yakın saatlerde bir gün kayar (`watchedOn = today()`, "bu yıl izlenen").
- **Öneri:**
  ```java
  @Bean Clock clock(@Value("${seans.zone:Europe/Istanbul}") ZoneId zone) { return Clock.system(zone); }
  @Bean ValidationConfigurationCustomizer clockForValidation(Clock clock) {
      return cfg -> cfg.clockProvider(() -> clock);
  }
  ```
  Zaman damgaları için Spring Data auditing (`@CreatedDate/@LastModifiedDate` + `@EnableJpaAuditing(dateTimeProviderRef = …)`, sağlayıcı `Clock`'tan beslenir).

### B-20 · minor · Bellekte filtreleme/sıralama ve sayfalama yokluğu (ölçek)
- **Konum:** `service/MediaService.java:83-113` (`search`), `:116-129` (`quickSearch`, her tuşta tüm tablo + her kayıtta 3 alan için `TextFolding.fold`), `:148-168` (raflar), `controller/DashboardController.java:32-35` (ana sayfa: 3 durum sorgusu + `StatsService.compute()` ile **tüm tablo** — aynı satırlar iki kez yükleniyor), `service/StatsService.java:37`
- **Değerlendirme:** Birkaç bin kayda kadar sorun değil (tek kullanıcı). Ölçek riski: Kütüphane sayfası sayfalamasız tüm kartları (afişlerle) render eder; arama paleti O(n·metin) çalışır.
- **Öneri:** (1) `search_text` sütununu (`TextFolding.fold(title + director + cast)`, `@PrePersist/@PreUpdate`'te doldurulur; V1'de var) kalıcılaştırıp `cb.like(root.get("searchText"), "%" + needle + "%")` ile aramayı DB'ye taşıyın — katlanmış metinde `%`/`_` kalmadığı için kaçış gerekmez. (2) Raflar için `findTop12ByWatchStatusOrderByCreatedAtDesc` + `@EntityGraph` (V1'deki bileşik indekslerle). (3) Kütüphanede `Pageable` (ya da en azından "daha fazla yükle"); Türkçe sıralama DB'de istenirse H2'de `SET COLLATION TURKISH STRENGTH SECONDARY` yalnızca boş veritabanında ayarlanabilir — aksi halde sıralama bellekte kalsın, filtreleme DB'ye geçsin.

### B-21 · minor · Türkçe sıralama sayfalar arasında tutarsız
- **Konum:** `repository/CategoryRepository.java:28` (`order by c.name` — H2 ikili/Unicode sıra), karşılaştırın `service/CategoryService.java:36-42` (Türkçe `Collator`); `service/StatsService.java:65` (`String.CASE_INSENSITIVE_ORDER`), `:93` (`thenComparing(Bucket::label)`)
- **Sorun:** "Çizgi Film", "Şiddet", "Ünlü" gibi türler Türler sayfasında Z'den sonra, açılır listelerde doğru yerde görünür.
- **Öneri:** `summaries()` sonucunu servis içinde aynı `Collator` ile sıralayın; tek bir `TurkishOrdering.TITLE` comparator'ı paylaşın (her çağrıda yeni `Collator` oluşturmak yerine sabit örnek + `clone()`).

### B-22 · minor · Tür adı tekilliği yalnızca uygulamada; entity form nesnesi olarak kullanılıyor
- **Konum:** `service/CategoryService.java:64-70` (tüm türleri bellekte tarar, yarış koşuluna açık), `entity/Category.java:26-33` (doğrulama anotasyonları entity'de), `controller/CategoryController.java:54` (`@ModelAttribute Category`)
- **Öneri:** DB'de tekillik (V1: `name_lower` üretilmiş sütun + `UNIQUE`; `DataIntegrityViolationException` → alan hatası), `CategoryForm` DTO'su ile entity'yi web katmanından ayırın.

### B-23 · minor · Silme akışlarında çift arama ve iki ayrı transaction
- **Konum:** `controller/MediaController.java:133-139` (`get` + `delete`; iki transaction), `service/MediaService.java:203-208` (`existsById` + `deleteById`), `controller/CategoryController.java:69-79` (`findById` + `delete` içinde yine `findById`)
- **Öneri:** Tek transaction'da silip başlığı döndüren servis metodu (`deleteWithSnapshot` zaten var) kullanın; `MediaService.delete` kaldırılabilir.

### B-24 · minor · Entity'ler görünüme ve sonuç DTO'larına sızıyor
- **Konum:** `dto/LibraryResult.java:15`, `dto/LibraryStats.java:26`, `controller/MediaController.java:85-86`, `controller/DashboardController.java:32-34`
- **Sorun:** Şu an güvenli (`@EntityGraph` + yalnız `category` ilişkisi). Ancak `Media`'ya yeni bir LAZY ilişki eklendiğinde OSIV kapalı olduğu için şablon render'ında `LazyInitializationException` alınır; şablon da entity yapısına bağımlı.
- **Öneri:** Görünüm için `MediaCard`/`MediaDetail` record'ları (gerekirse JPQL constructor projection); en azından ArchUnit kuralı: "controller → entity yalnızca servis üzerinden".

### B-25 · minor · API semantiği
- **Konum:** `controller/MediaApiController.java:68-109, 118-122`
- **Sorun/öneri:** Değer **ayarlayan** uçlar (`status`, `favorite`, `rating`, `watched-on`) idempotent olduğu hâlde POST; `PUT`/`PATCH /api/media/{id}` (kısmi gövde) daha doğru. `cycle` ve `episode` (göreli `delta`) idempotent değil — ağ tekrarı/çift tık iki adım ilerletir; mutlak değer (`{"episodesWatched": 17}`) ya da `If-Match: <version>` kullanın. `restore-deleted` 201 dönüyor ama `Location` başlığı yok (`ResponseEntity.created(URI.create(hit.url()))`). `consumes = APPLICATION_JSON` beyan edilmemiş (B-07).

### B-26 · minor · Güvenlik başlıkları ayrıntıları
- **Konum:** `config/WebSecurityFilter.java:47-62`
- **Sorun/öneri:** (1) 403 yanıtı başlıklar eklenmeden gönderiliyor — başlıkları kontrolden önce yazın. (2) `/h2-console` için CSRF kontrolü de atlanıyor; yalnız CSP muaf olmalı (H2 konsolu tarihsel olarak CSRF ile kod çalıştırma açıklarına sahip — CVE-2022-23221, kullanılan 2.2.224'te giderilmiş olsa da savunma katmanını kaldırmayın). (3) `style-src/font-src https://fonts.googleapis.com|gstatic.com` her sayfa açılışında üçüncü tarafa IP sızdırır; fontları `static/` altına alın. (4) `img-src https:` herhangi bir alan adına izin verir; `posterUrl` ile izleme pikseli eklenebilir (tek kullanıcıda düşük risk; bilinçli karar olarak belgelendirin).

### B-27 · minor · H2 `AUTO_SERVER=TRUE` ve boş `sa` parolası
- **Konum:** `application.properties:12-15`
- **Sorun:** `AUTO_SERVER` ikinci bir süreç bağlandığında H2'nin bir TCP sunucusu açmasına yol açar (uzak bağlantı, kilit dosyasındaki rastgele anahtarla sınırlı). Parola boş.
- **Öneri:** Gerekmiyorsa `AUTO_SERVER`'ı kaldırın (konsol aynı JVM'de çalışır); parolayı ortam değişkeninden okuyun: `spring.datasource.password=${SEANS_DB_PASSWORD:}`.

### B-28 · minor · Örnek veride bozuk Türkçe karakterler (mojibake)
- **Konum:** `src/main/resources/seed/media.json:26, 59, 68, 101` (`notes` alanları: "mÃ¼ziÄŸi", "hÃ¢lÃ¢ tartÄ±ÅŸmalÄ±", "aÄŸacÄ±nÄ±" …)
- **Sorun:** UTF-8 metin iki kez kodlanmış; kullanıcıya bu hâliyle görünür.
- **Öneri:** Dört notu düzeltin; seed bütünlük testine `Ã|Ä|Å` desen kontrolü ekleyin (Bölüm 3).

### B-29 · minor · Ölü kod ve gereksiz tekrarlar
- **Konum:** `service/MediaService.java:71-77` (`findAll`, `count` — çağıran yok), `service/CategoryService.java:54-56` (`count`), `repository/CategoryRepository.java:15` (`findFirstByNameIgnoreCase`), `repository/MediaSpecs.java:19-21` (`ofType`), `enums/WatchStatus.java:34-43` ve `enums/Platform.java:30-39` (`parse` — kullanılmıyor), `service/MediaService.java:203-208` (B-23), `exception/ResourceNotFoundException.java:10` (`@ResponseStatus` her iki advice tarafından zaten eşleniyor), `FilmTakipApplication.java`/`ResourceNotFoundException.java` yorumları ASCII'leştirilmiş Türkçe (diğer dosyalarla tutarsız).
- **Öneri:** Kaldırın ya da kullanın (ör. `MediaSpecs.ofType`'ı tür filtresini DB'ye taşırken).

### B-30 · minor · Sihirli sayılar ve kopyalanmış kurallar
- **Konum:** Puan aralığı 1–10: `MediaForm.java:66-68`, `MediaApiController.java:56`, `MediaService.java:328, 371`, `StatsService.java:52` (`new int[10]`); not uzunluğu 2000: `MediaService.java:51`, `MediaForm.java:83`, `Media.java:95`; raf limitleri `DashboardController.java:32-34` (6/12/12), `MediaController.java:86` (6), `MediaApiController.java:129` (8/20), `MediaApiController.java:62` (±100).
- **Öneri:** `MediaRules` sabit sınıfı (`RATING_MIN/MAX`, `NOTES_MAX`, `TITLE_MAX` …) ve anotasyonlarda bu sabitleri kullanın; limitleri `@ConfigurationProperties("seans.ui")`'a taşıyın.

### B-31 · minor · Loglama eksik/dengesiz
- **Konum:** `service/MediaService.java:211-246` (silme/geri yükleme izsiz), `config/WebSecurityFilter.java:53` (reddedilen istek loglanmıyor), `exception/ApiExceptionHandler.java:31-34` (400 nedeni hiç loglanmıyor)
- **Öneri:** Silme/geri yükleme/kategori silme için `INFO` (id + başlık), CSRF reddi için `WARN` (method, URI, `Sec-Fetch-Site`, `Origin`), 4xx için `DEBUG` ile istisna mesajı.

### B-32 · minor · Süzgeç bağlama hataları sessizce yutuluyor; yalnız noktalama içeren arama her şeyi döndürür
- **Konum:** `controller/MediaController.java:54-68` (`BindingResult ignored`), `dto/LibraryFilter.java:38`, `util/TextFolding.java:20-50` + `service/MediaService.java:90-93`
- **Sorun:** `?status=izleniyor` (küçük harf) dönüştürülemez ve süzgeç yok sayılır; `?q=!!!` → `fold` = `""` → her başlık `contains("")` → tüm kütüphane, ama arayüz "arama etkin" gösterir.
- **Öneri:** Enum'lar için büyük/küçük harf duyarsız `Converter<String, WatchStatus>` (mevcut `parse` metotlarını kullanır → B-29 da çözülür); `LibraryFilter.setQ` katlanmış metin boşsa `q = null`.

### B-33 · minor · `ViewFormatter.initial` vekil çiftleri bölüyor
- **Konum:** `config/ViewFormatter.java:142`
- **Öneri:** `title.strip().codePoints().limit(1)…` ya da `new String(Character.toChars(title.strip().codePointAt(0))).toUpperCase(TR)`.

### B-34 · minor · Formda olmayan tür id'si 404 hata sayfasına düşüyor
- **Konum:** `service/MediaService.java:198`, `controller/MediaController.java:113-121`
- **Sorun:** Tür başka sekmede silinmişse form gönderimi `ResourceNotFoundException` → genel 404 sayfası; kullanıcı girdisi kaybolur.
- **Öneri:** Controller'da yakalayıp `result.rejectValue("categoryId", "notFound", …)` ile formu yeniden gösterin.

### B-35 · minor · `DataSeeder.enrichExisting` null durumda çöker ve her açılışta 100 sorgu atar
- **Konum:** `config/DataSeeder.java:124` (döngü içinde `findFirstByTitleIgnoreCaseAndType`), `:139` (`switch (m.getWatchStatus())` — null'da NPE → **uygulama açılmaz**)
- **Öneri:** B-09/B-10 kapsamında bu metodu migration'a taşıyın; kalacaksa `m.getWatchStatus() == null` ise atlayın ve eşleşmeleri tek sorguda (`findAll` → `Map<key, Media>`) yapın.

---

## 2) Önerilen Flyway V1 şeması (H2 uyumlu)

**Yapılandırma:**
```xml
<!-- Boot 3.3.x -->
<dependency><groupId>org.flywaydb</groupId><artifactId>flyway-core</artifactId></dependency>
<!-- Boot 4.x: spring-boot-starter-flyway -->
```
```properties
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
# Mevcut (ddl-auto=update ile oluşmuş) veritabanları: geçmiş tablosu yoksa 0 sürümüyle temel alınır, V1 ardından çalışır
spring.flyway.baseline-on-migrate=true
spring.flyway.baseline-version=0
```
**Entity tarafında gereken değişiklikler:** enum alanlarına `@JdbcTypeCode(SqlTypes.VARCHAR)` + `nullable = false` (B-11); `@Version private long version;` (B-06); `@Column(name = "search_text", length = 700) private String searchText;` (B-20); `@Table(indexes=…)` kaldırılabilir (indeksler artık migration'da). `categories.name_lower` üretilmiş sütundur, entity'ye eşlenmez (validate eşlenmemiş sütunları sorun etmez).

**Doğrulama:** Aşağıdaki betik H2 2.2.224'te (a) boş veritabanında, (b) mevcut `filmdb.mv.db`'nin kopyasında çalıştırıldı ve (c) ikinci kez çalıştırıldı — üçü de hatasız; mevcut şemadaki ENUM sütunları VARCHAR(20)'ye çevrildi, Hibernate'in adlandırdığı FK açık adlı FK ile değiştirildi.

`src/main/resources/db/migration/V1__baseline.sql`:
```sql
-- =====================================================================
-- V1__baseline.sql  —  Seans (film-dizi-takip) hedef şeması, H2 2.2.x
-- (a) Boş veritabanı: tabloları sıfırdan kurar.
-- (b) ddl-auto=update ile oluşmuş mevcut veritabanı (baseline-version=0):
--     CREATE ... IF NOT EXISTS atlanır, ALTER/UPDATE adımları şemayı hedefe yakınsatır.
-- =====================================================================

-- ---------- 1) Tablolar ----------
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT GENERATED BY DEFAULT AS IDENTITY,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(500),
    CONSTRAINT pk_categories PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS media (
    id               BIGINT GENERATED BY DEFAULT AS IDENTITY,
    title            VARCHAR(150) NOT NULL,
    media_type       VARCHAR(20)  NOT NULL,
    platform         VARCHAR(20)  NOT NULL,
    watch_status     VARCHAR(20)  NOT NULL,
    rating           INTEGER,
    release_year     INTEGER,
    runtime_minutes  INTEGER,
    director         VARCHAR(150),
    cast_members     VARCHAR(300),
    seasons          INTEGER,
    episodes_total   INTEGER,
    episodes_watched INTEGER,
    watched_on       DATE,
    notes            VARCHAR(2000),
    favorite         BOOLEAN      DEFAULT FALSE NOT NULL,
    poster_url       VARCHAR(500),
    description      VARCHAR(1000),
    created_at       TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    updated_at       TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    category_id      BIGINT       NOT NULL,
    CONSTRAINT pk_media PRIMARY KEY (id)
);

-- Uygulama meta verisi (ör. örnek veri bir kez yüklendi mi?) — B-10
CREATE TABLE IF NOT EXISTS app_meta (
    meta_key   VARCHAR(50)  NOT NULL,
    meta_value VARCHAR(200),
    CONSTRAINT pk_app_meta PRIMARY KEY (meta_key)
);

-- ---------- 2) Mevcut (Hibernate üretimi) şemayı hedefe yakınsatma ----------
-- Native ENUM → VARCHAR (yeni enum sabiti eklemek artık yalnızca CHECK güncellemesi gerektirir) — B-11
ALTER TABLE media ALTER COLUMN media_type   SET DATA TYPE VARCHAR(20);
ALTER TABLE media ALTER COLUMN platform     SET DATA TYPE VARCHAR(20);
ALTER TABLE media ALTER COLUMN watch_status SET DATA TYPE VARCHAR(20);

ALTER TABLE media ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0 NOT NULL;      -- @Version (B-06)
ALTER TABLE media ADD COLUMN IF NOT EXISTS search_text VARCHAR(700);               -- TextFolding(title+director+cast) (B-20)
ALTER TABLE categories ADD COLUMN IF NOT EXISTS name_lower VARCHAR(50) GENERATED ALWAYS AS (LOWER(name)); -- B-22

-- Veri temizliği (kısıtlardan ÖNCE; aksi halde migration ihlal eden satırda durur)
UPDATE media SET platform = 'DIGER' WHERE platform IS NULL;
UPDATE media SET media_type = CASE WHEN episodes_total IS NOT NULL OR seasons IS NOT NULL THEN 'DIZI' ELSE 'FILM' END
 WHERE media_type IS NULL;
UPDATE media SET watch_status = 'IZLENECEK' WHERE watch_status IS NULL;
UPDATE media SET rating = NULL WHERE rating IS NOT NULL AND (rating < 1 OR rating > 10);
UPDATE media SET episodes_watched = 0 WHERE episodes_watched < 0;
UPDATE media SET episodes_watched = episodes_total
 WHERE episodes_total IS NOT NULL AND episodes_watched > episodes_total;
UPDATE media SET seasons = NULL, episodes_total = NULL, episodes_watched = NULL WHERE media_type = 'FILM';
UPDATE media SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
UPDATE media SET updated_at = created_at WHERE updated_at IS NULL;

-- Türü olmayan eski kayıtlar için yedek tür (yalnızca gerekiyorsa)
INSERT INTO categories (name, description)
SELECT 'Türsüz', 'Taşıma sırasında türü olmayan yapımlar'
 WHERE EXISTS (SELECT 1 FROM media WHERE category_id IS NULL)
   AND NOT EXISTS (SELECT 1 FROM categories WHERE LOWER(name) = 'türsüz');
UPDATE media SET category_id = (SELECT MIN(id) FROM categories WHERE LOWER(name) = 'türsüz')
 WHERE category_id IS NULL;

ALTER TABLE media ALTER COLUMN media_type   SET NOT NULL;
ALTER TABLE media ALTER COLUMN platform     SET NOT NULL;
ALTER TABLE media ALTER COLUMN watch_status SET NOT NULL;
ALTER TABLE media ALTER COLUMN created_at   SET NOT NULL;
ALTER TABLE media ALTER COLUMN updated_at   SET NOT NULL;
ALTER TABLE media ALTER COLUMN category_id  SET NOT NULL;

-- Hibernate'in adlandırdığı FK (eşleme aynı kaldıkça her veritabanında aynı ad) → açık adlı FK
ALTER TABLE media DROP CONSTRAINT IF EXISTS FKRARB04KSIRXUSQK0JLLGUEDCU;

-- Mevcut veritabanında tür varsa örnek veri "zaten yüklendi" sayılır (B-10)
INSERT INTO app_meta (meta_key, meta_value)
SELECT 'seed.loaded', 'true'
 WHERE EXISTS (SELECT 1 FROM categories)
   AND NOT EXISTS (SELECT 1 FROM app_meta WHERE meta_key = 'seed.loaded');

-- ---------- 3) Kısıtlar ----------
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS fk_media_category
    FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT;

ALTER TABLE categories ADD CONSTRAINT IF NOT EXISTS uq_categories_name_lower UNIQUE (name_lower);

ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_type
    CHECK (media_type IN ('FILM', 'DIZI'));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_status
    CHECK (watch_status IN ('IZLENECEK', 'IZLENIYOR', 'IZLENDI'));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_platform
    CHECK (platform IN ('NETFLIX', 'AMAZON_PRIME', 'DISNEY_PLUS', 'BLUTV', 'EXXEN', 'GAIN',
                        'APPLE_TV', 'MUBI', 'SINEMA', 'DIGER'));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_rating
    CHECK (rating IS NULL OR rating BETWEEN 1 AND 10);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_year
    CHECK (release_year IS NULL OR release_year BETWEEN 1888 AND 2100);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_runtime
    CHECK (runtime_minutes IS NULL OR runtime_minutes BETWEEN 1 AND 1500);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_seasons
    CHECK (seasons IS NULL OR seasons BETWEEN 1 AND 200);
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_episodes
    CHECK ((episodes_total IS NULL OR episodes_total BETWEEN 1 AND 10000)
       AND (episodes_watched IS NULL OR episodes_watched >= 0)
       AND (episodes_total IS NULL OR episodes_watched IS NULL OR episodes_watched <= episodes_total));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_film_no_episodes
    CHECK (media_type = 'DIZI' OR (seasons IS NULL AND episodes_total IS NULL AND episodes_watched IS NULL));
ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_poster_https
    CHECK (poster_url IS NULL OR poster_url LIKE 'https://%');
-- İş kuralı netleşince (B-14) etkinleştirin:
-- ALTER TABLE media ADD CONSTRAINT IF NOT EXISTS ck_media_watched_on
--     CHECK (watched_on IS NULL OR watch_status = 'IZLENDI');

-- ---------- 4) İndeksler ----------
CREATE INDEX IF NOT EXISTS idx_media_category        ON media (category_id);
CREATE INDEX IF NOT EXISTS idx_media_type            ON media (media_type);
CREATE INDEX IF NOT EXISTS idx_media_status          ON media (watch_status);
-- Ana sayfa rafları: WHERE watch_status = ? ORDER BY <zaman> DESC LIMIT n
CREATE INDEX IF NOT EXISTS idx_media_status_updated  ON media (watch_status, updated_at);
CREATE INDEX IF NOT EXISTS idx_media_status_created  ON media (watch_status, created_at);
CREATE INDEX IF NOT EXISTS idx_media_status_watched  ON media (watch_status, watched_on);
-- Seeder eşleştirmesi (title + type) ve başlık araması
CREATE INDEX IF NOT EXISTS idx_media_title_type      ON media (title, media_type);
```

**Notlar:**
- `name_lower` (H2 `LOWER`) uygulamadaki `TextFolding` kontrolünden daha gevşektir (aksan/noktalama farkını görmez); DB son savunma hattıdır, asıl kural uygulamada kalır. DB'nin eşit saydığı her çift uygulamada da eşittir, yani mevcut veri bu kısıtı ihlal edemez.
- Sonraki adaylar: `V2__seed.sql` (örnek veri, B-10), `V3__fix_series_posters.sql` (B-09), soft delete için `ALTER TABLE media ADD COLUMN deleted_at TIMESTAMP(6) WITH TIME ZONE` (B-04).
- Yeni bir `Platform` sabiti = yeni migration'da `ALTER TABLE media DROP CONSTRAINT ck_media_platform; ALTER TABLE media ADD CONSTRAINT ck_media_platform CHECK (...)`.

---

## 3) Test senaryoları listesi (sınıf → senaryolar)

Önerilen altyapı: JUnit 5 + AssertJ; sabit saat için `Clock.fixed(Instant.parse("2026-10-14T09:00:00Z"), ZoneId.of("Europe/Istanbul"))` (`@TestConfiguration` ile `@Primary`); repository ve servis için `@DataJpaTest` + `@Import({MediaService.class, CategoryService.class, FixedClockConfig.class})`; web için `@WebMvcTest`; uçtan uca `@SpringBootTest @AutoConfigureMockMvc` (H2 bellek: `jdbc:h2:mem:test`, Flyway açık, `ddl-auto=validate`).

### `MediaService` (birim/slice — en kritik)
- **setStatus** geçiş matrisi (film/dizi × 3 başlangıç × 3 hedef):
  - dizi → IZLENDI: `episodesWatched = episodesTotal`; `watchedOn` boşsa `today(clock)`, doluysa korunur; `episodesTotal == null` iken ilerleme değişmez.
  - → IZLENECEK: dizide ilerleme 0, `watchedOn` null; filmde bölüm alanları null kalır.
  - IZLENDI → IZLENIYOR: `watchedOn` silinir; dizide ilerleme kuralı (B-08 düzeltmesi) — regresyon testi.
  - aynı duruma geçiş (no-op) `before == after` döner.
  - `StateChange.before` gerçekten değişiklik öncesini yansıtır (ilerleme yüzdesi dahil).
- **cycleStatus:** IZLENECEK → IZLENIYOR → IZLENDI → IZLENECEK; dizide tam tur sonunda ilerleme 0.
- **advanceEpisode:** +1 / −1 sınırları (0'ın altına inmez, toplamı aşmaz); son bölümde otomatik IZLENDI + tarih; IZLENDI'den −1 → IZLENIYOR + tarih silinir; 0'a inince IZLENECEK; `episodesTotal == null`; `delta=0` reddedilir (B-15); film için `BusinessRuleException`; olmayan id → `ResourceNotFoundException`.
- **setWatchedOn:** IZLENDI dışı durumda reddedilir; bugün kabul, yarın reddedilir (saat dilimi: 2026-10-14T21:30Z İstanbul'da 15 Ekim'dir); `null` temizler.
- **setRating:** 1 ve 10 kabul; 0, 11 reddedilir; `null` temizler.
- **setNotes:** boş/blank → null; baş-son boşluk kırpılır; 2000 kabul, 2001 reddedilir (kırpılmış uzunluk).
- **restore:** önceki durum birebir geri gelir; `status=null`, negatif bölüm, toplamı aşan bölüm, gelecek tarih, id uyuşmazlığı, sürüm çakışması (B-05) → hata; notların davranışı belgelenen sözleşmeye uygun.
- **deleteWithSnapshot / restoreDeleted:** silinen kaydın tüm alanları (createdAt dahil) geri gelir, yeni id; türü silinmişse 404; geçersiz anlık görüntü (rating 99, title null, `http://` afiş, status null) reddedilir (B-04); aynı anlık görüntü iki kez → tek kayıt (idempotency düzeltmesi sonrası).
- **save / normalize:** film kaydında sezon/bölüm alanları null'lanır; dizi IZLENECEK + ilerleme>0 → IZLENIYOR; IZLENIYOR + ilerleme=toplam → IZLENDI + bugünün tarihi; IZLENDI + toplam → ilerleme=toplam; yeni kayıt `createdAt/updatedAt` dolu; güncellemede `createdAt` değişmez; olmayan `categoryId` davranışı (B-34).
- **search:** her süzgeç tek tek ve birlikte (tür, platform, favori, kategori, durum, metin); sekme sayıları "kendi süzgeci hariç" (durum seçiliyken tür sayıları, tür seçiliyken durum sayıları); `scopeTotal`; her `LibrarySort` için sıra ve null'ların sonda olması; eşit değerlerde başlık ikincil sıralaması.
- **Türkçe arama (search + quickSearch):** "kis uykusu" ↔ "Kış Uykusu", "ISIK"/"ışık"/"isik" eşleşir, "İstanbul" ↔ "istanbul", "schindlers" ↔ "Schindler's List", yönetmen/oyuncu eşleşmesi; quickSearch sıralaması (başlıkla başlayan < içeren < yalnız kişi), `limit` 1–20 sınırı, boş/yalnız-noktalama sorgu (B-32).
- **Türkçe sıralama:** "Çağan", "Cem", "Şule", "Sema", "Ömer", "Zeynep", "İpek", "Irmak" → Türk alfabesi sırası; büyük/küçük harf farkı sırayı etkilemez.
- **pickRandom:** yalnız IZLENECEK havuzu; tür filtresi; `maxMinutes` sınırında (eşit kabul) ve süresi null olanların dışlanması; `excludeId` tek aday varsa yine döner; boş havuz → `Optional.empty()`.
- **similarTo:** kendisi hariç; aynı biçim önce; puan (null sonda) sonra yıl; `limit`; türsüz yapım → boş liste.
- **Raflar:** `continueWatching` updatedAt azalan; `upNext` createdAt azalan + id eşitlik bozucu; `recentlyWatched` watchedOn azalan, null'lar sonda; limitler.

### `StatsService` (birim — `compute(List)` paket-özel)
- Boş liste → `isEmpty()`, ortalama `null`, histogram sıfır.
- Ortalama ve `ratedCount`; histogram indeks eşlemesi (puan 1 → indeks 0, 10 → 9); aralık dışı puan çökmez (B-17).
- `watchedMinutes`: izlenen film süresi; izlenmemiş film 0; dizi = izlenen bölüm × bölüm süresi (durumdan bağımsız); süre null/0 → 0.
- `watchedThisYear`: sabit saatle 31 Aralık 23:30 İstanbul / 1 Ocak sınırı; IZLENDI dışı sayılmaz.
- `topRated`: IZLENECEK hariç, puan azalan → watchedOn azalan → başlık; en fazla 5.
- Dağılımlar: kategori ("Türsüz" etiketi), platform ("Diğer"), çoktan aza + eşitlikte alfabetik (Türkçe, B-21); on yıl kovaları eskiden yeniye, yılı null olanlar dışarıda.
- `decadeLabel` tablo testi: 1960'lar, 1970'ler, 1980'ler, 1990'lar, 2000'ler, 2010'lar, 2020'ler, 1950'ler, 1930'lar, 1900'ler.

### `CategoryService` (`@DataJpaTest` + servis)
- Yeni tür kaydı; ad ve açıklama kırpılır, boş açıklama → null.
- Tekillik: "Bilim Kurgu" varken "bilim kurgu", "BİLİM KURGU", "Bilim-Kurgu", "Bılım Kurgu" reddedilir; kendi adını değiştirmeden güncelleme kabul edilir.
- İçinde yapım olan tür silinemez (mesajda sayı); boş tür silinir; olmayan id → 404.
- `findAll` Türkçe sıralı; `summaries()` boş türü 0/0 ile döndürür, izlenen sayısı doğru, sıralaması `findAll` ile aynı (B-21).

### `MediaRepository` / `CategoryRepository` / `MediaSpecs` (`@DataJpaTest`)
- `findWithCategoryById` ve `findAll(spec, sort)` sonrası transaction kapalıyken `media.getCategory().getName()` → `LazyInitializationException` yok (`Hibernate.isInitialized`).
- N+1 koruması: Hibernate `Statistics` ile `findAll()` tek sorgu (`getPrepareStatementCount() == 1`).
- Her `MediaSpecs` fabrikasının null girdide süzgeç uygulamaması ve birleşimlerin doğru SQL üretmesi.
- `countByCategoryId`, `findFirstByTitleIgnoreCaseAndType` (büyük/küçük harf, Türkçe İ dahil).
- `findAllSummaries` JPQL'i (Hibernate 7 yükseltmesinde regresyon kalkanı).
- Şema: Flyway V1 + `ddl-auto=validate` ile bağlam açılıyor; CHECK kısıtları ihlalde `DataIntegrityViolationException` (rating 11, film + bölüm, `http://` afiş).

### `MediaApiController` + `ApiExceptionHandler` (`@WebMvcTest`)
- Her uç için 200 ve JSON şekli (`before`/`after` alanları, `progressPercent`).
- Doğrulama: `rating: 11`, `delta: 500`, `status: null`, geçersiz enum → **400** ProblemDetail (`title`, `detail`, `errors`) — bugün 500 (B-02 regresyon testi).
- `text/plain` gövde → 415; GET ile POST ucuna → 405 JSON; olmayan id → 404 ProblemDetail; iş kuralı → 409.
- `/api/random`: boş havuz → 204; `type=xyz` yok sayılır; `/api/search` `limit` sınırları (0 → 1, 99 → 20), `limit=abc` → 400.
- `DELETE /api/media/{id}` → anlık görüntü; ikinci çağrı 404; `restore-deleted` → 201 + `Location` + geçersiz gövde 400.
- Advice seçimi: API istisnası **asla** HTML dönmez (B-03; `GlobalExceptionHandler` da bağlamda yüklü olarak test edin).

### `MediaController` / `CategoryController` / `DashboardController` / `StatsController` + `GlobalExceptionHandler` (`@WebMvcTest`)
- `/media?status=FOO&category=abc` → 200, süzgeçler yok sayılır; `/media/films` türü FILM'e sabitler; `/media/abc` → 404 hata sayfası; olmayan id → 404 + özel mesaj.
- `POST /media/save`: doğrulama hatasında form yeniden çizilir ve `categories/types/platforms/statuses/today` modelde; başarılıda `redirect:/media/{id}`; `episodesWatched > episodesTotal` → `episodeProgressValid` hatası; boşluklu alanlar kırpılır (`StringTrimmerEditor`).
- `POST /media/{id}/delete` → flash `notice`, `redirect:/media`.
- Kategori: yinelenen ad → alan hatası; içinde yapım olan türü silme → flash `alert`.
- Ana sayfa ve istatistik modeli doluyor; boş veritabanında 200.
- 409/405/500 için `error` görünümü ve doğru HTTP kodu.

### `WebSecurityFilter` (birim, `MockHttpServletRequest` + `MockFilterChain`)
- GET/HEAD/OPTIONS her zaman geçer; tüm güvenlik başlıkları ekli (CSP değeri birebir).
- POST + `Sec-Fetch-Site: cross-site` → 403; `same-site` → 403 (düzeltme sonrası); `same-origin`/`none` → geçer.
- Başlık yok + `Origin` eşleşmiyor → 403; `Origin` eşleşiyor → geçer; ikisi de yok → geçer (curl).
- 403 yanıtında da güvenlik başlıkları var (B-26).
- `/h2-console/**` CSP muaf ama CSRF kontrolüne tabi.

### `DataSeeder` (`@DataJpaTest` / `@SpringBootTest`)
- Boş DB → 8 tür, 100 yapım; `createdAt` sırası dosya sırasını korur; `app_meta.seed.loaded` yazılır.
- Kullanıcı tüm veriyi sildikten sonra yeniden başlatma → tohumlama **yapılmaz** (B-10 regresyonu).
- Dolu DB → yalnız boş alanlar doldurulur; kullanıcının özel dizi afişi korunur (B-09 regresyonu); `watchStatus` null satır uygulamayı düşürmez (B-35).
- `seans.seed.enabled=false` → bean yüklenmez.
- **Seed bütünlük testi** (`media.json`'u okuyup): tüm kategori anahtarları tanımlı; başlık+tür tekil; IZLENDI ⇒ `watchedOn` dolu; dizi IZLENDI ⇒ izlenen = toplam; IZLENIYOR ⇒ 0 < izlenen < toplam; IZLENECEK ⇒ izlenen 0; puanlar 1–10; afişler `https://`; alan uzunlukları `MediaForm` sınırları içinde; `Ã|Ä|Å` mojibake deseni yok (B-28).

### Yardımcılar ve değer nesneleri (saf birim)
- `TextFolding.fold` (parametrik): null/blank → ""; "Kış Uykusu" → "kis uykusu"; "IŞIK"/"ışık"/"İŞİK" → "isik"; "Schindler's List" / "Schindler’s" → "schindlers list"; "Mission: Impossible – Rogue" çoklu ayırıcı → tek boşluk; baştaki/sondaki noktalama yok; "é", "ñ" aksansız.
- `ViewFormatter`: `runtime` (0, 45, 60, 90, 120, 148, null), `span` (0, 59, 60, 1439, 1440, 24724), Türkçe tarih biçimleri ("6 Ekim 2026", "Salı, 6 Ekim"), `decimal(8.4)` → "8,4", `number(1234)` → "1.234", `index(6)` → "007", `episodes` (toplam var/yok, film → ""), `thumb/srcset` (TVmaze ve diğer), `initial` ("ılık" → "I", "istanbul" → "İ", emoji başlık — B-33).
- `Media`: `getProgressPercent` (toplam null/0, yuvarlama 1/3 → 33, %100 üstü kırpılır), `getWatchedMinutes`, `isSeries`.
- `MediaForm` (Jakarta `Validator`): yıl 1887/1888/2100/2101, süre 0/1/1500/1501, puan 0/1/10/11, afiş `""`/`https://x`/`http://x`/`https://a b`, `@PastOrPresent` sabit saatle (B-19), `isEpisodeProgressValid`; `from(media)` ↔ `applyTo` gidiş-dönüş eşitliği.
- `WatchStatus.next` döngüsü; `MediaType/Platform/WatchStatus.parse` (null, blank, küçük harf, geçersiz).
- `CategorySummary.watchedPercent`, `LibraryResult.typeTotal/statusTotal`, `LibraryStats.Bucket.percentOf(0)`.

### Uçtan uca (`@SpringBootTest` + MockMvc, Flyway açık)
1. Tür oluştur → dizi ekle (10 bölüm) → `/episode` ×10 → durum IZLENDI, `watchedOn` = sabit saat günü → `/restore` ile bir önceki duruma dön → istatistik sayfasında izleme süresi doğru.
2. Yapımı sil → `restore-deleted` → yeni id, aynı `createdAt`, tüm alanlar eşit; aynı istek tekrarı yinelenen kayıt üretmez.
3. İki "sekme": form `version=0` ile açık, API ile puan değiştir, form gönder → 409/form hatası (B-06).
4. Boş veritabanında Flyway V1 + seed; ikinci açılışta seed tekrar etmez.
5. (İsteğe bağlı) ArchUnit: `controller` paketi `repository`'ye erişmez; `entity` sınıfları `@RestController` dönüş tiplerinde yer almaz.
