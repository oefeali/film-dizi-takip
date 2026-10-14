# Katkı rehberi

## Çalışma akışı

1. `main` her zaman yayımlanabilir durumdadır; doğrudan `main`'e yazılmaz.
2. Her iş bir daldadır: `feature/…`, `fix/…`, `docs/…`, `chore/…`.
3. Commit mesajları [Conventional Commits](https://www.conventionalcommits.org/tr/v1.0.0/) biçimindedir: `feat(ui): …`, `fix(api): …`, `test: …`, `docs: …`. Konu satırı Türkçe ve emir kipinde olabilir; gövde *neden*i anlatır.
4. Birleştirme isteği (PR) şablondaki kontrol listesini doldurur; CI yeşil olmadan birleştirilmez.
5. Sürümler `vMAJOR.MINOR.PATCH` etiketiyle işaretlenir; [CHANGELOG](CHANGELOG.md) güncellenir.

## Yerel geliştirme

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # şablon/CSS değişiklikleri yeniden başlatmadan görünür
./mvnw verify                                           # testler + kapsam kapısı
cd e2e && npm ci && npx playwright test                 # uçtan uca
```

## Kod kuralları

- **Katmanlar:** `web` (HTML) ve `api` (JSON) yalnızca `service`'i çağırır; iş kuralları `domain/MediaRules` içindedir, başka yerde kopyalanmaz.
- **Şema:** her değişiklik yeni bir Flyway göçüdür (`V<n>__aciklama.sql` ya da SQL ile yapılamayan dönüşümler için `db/migration` altında Java göçü). Yayımlanmış göç dosyası değiştirilmez.
- **Şablonlar:** Thymeleaf 3.1 kısıtlı ifade modu nedeniyle `th:src`, `th:href`, `th:data-*`, `th:aria-*` gibi özniteliklerde bean çağrısı (`@fmt…`) yapılmaz; önce `th:with` ile değişkene alınır.
- **CSS:** ham renk, yazı tipi, boşluk değeri yazılmaz; yalnızca `tokens.css` token'ları. Satır içi `style` yoktur (CSP); yüzdeler `data-p` ile.
- **JavaScript:** derleme adımı yok; `window.Seans` ad alanı; satır içi betik ya da olay özniteliği yok. Sayfa JavaScript olmadan da temel işini yapmalı.
- **Metin:** kullanıcıya görünen her şey Türkçe ve diakritikli; hata mesajı "ne oldu · neden · ne yapmalı"; bkz. [design.md](design.md) "Copy voice".
- **Erişilebilirlik:** her etkileşimli öğe klavyeyle kullanılabilir ve erişilebilir ada sahiptir; durum yalnızca renkle anlatılmaz.
- **Testler:** yeni iş kuralı birim testiyle, yeni uç ya da sayfa entegrasyon testiyle, yeni kullanıcı akışı E2E senaryosuyla gelir.

## Mimari kararlar

Önemli bir karar (yeni bağımlılık, veri modeli değişikliği, güvenlik modeli) `docs/adr/` altında yeni bir ADR ile kayda geçirilir.
