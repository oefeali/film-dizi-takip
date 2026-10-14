# Changelog

All notable changes are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project
uses [Semantic Versioning](https://semver.org/). *(Türkçe özet her sürümün başındadır.)*

## [2.0.0] — 2026-10-14

**TR:** Ürünün yeniden tasarımı: "Film & Dizi Takip" → **Seans**. Yeni tasarım sistemi, her yapımın kendi sayfası, dizide sıradaki bölüm ve
sezon haritası, katalogdan ekleme (TVmaze, Wikipedia/Wikidata), geri alınabilir işlemler, istatistikler; Spring Boot 4.1 ve Flyway'e geçiş;
111 otomatik test, 33 uçtan uca senaryo; belgeler, CI ve Docker. Ayrıntı: [docs/01-proje-plani.md](docs/01-proje-plani.md).

### Added
- Design system v2.0 ([design.md](design.md)): OKLCH tokens, Fraunces + Geist (self-hosted), dark theme by default, optional light theme.
- A page for every title: backdrop stage, credits and a **Your record** panel (status, rating, watched-on date, favourite, auto-saved note).
- Series: **next episode** and a **season map**; *Watched* advances one episode.
- **Fill from catalogue:** series from TVmaze, films from Wikipedia/Wikidata; genre suggestion; duplicate warning.
- Home page: *Tonight* stage and continue / up next / recently watched shelves; *"What should I watch tonight?"* pick.
- Library: one toolbar of filters, search that ignores Turkish accents, poster / table views, pagination.
- Command palette (`Ctrl/⌘ K`, `/`) for titles and commands.
- Statistics: hours watched, last 12 months, rating distribution, genres, platforms, decades, favourites.
- Soft delete (7-day trash) and **Undo** (including `Ctrl/⌘ Z`), working without JavaScript too.
- JSON API with OpenAPI docs (`/swagger-ui.html`) and RFC 9457 error bodies; health probes and build info.
- 111 automated tests (unit, integration, migration), 33 Playwright scenarios, JaCoCo coverage gate (80 %).
- Documentation (`docs/`), ADRs, GitHub Actions CI, Dockerfile and `docker-compose.yml`, launchers (`baslat.bat`, `baslat.sh`), `Makefile`,
  Dependabot, security policy, code of conduct, third-party notices, English and Turkish READMEs.

### Changed
- Spring Boot 3.3.5 → **4.1.1** (Spring 7, Hibernate 7, Jackson 3, Thymeleaf 3.1); Maven Wrapper (3.10).
- Schema managed by Flyway (V1–V4); Hibernate only validates.
- Platforms: Amazon Prime → Prime Video, BluTV → HBO Max; Apple TV+, MUBI, tabii and Cinema added.
- Every state change uses POST/PUT/DELETE; quick actions are version-checked.
- Sample data moved from code to `seed/media.json` and enriched (credits, season maps, backdrops).

### Fixed
- Deleting a genre silently deleted every title in it (now refused with an explanation).
- Broken Turkish characters in sample notes (repaired in existing databases by migration V4).
- Titles imported from 1.0.0 could not be found by search (migration V3).

### Security
- Listens on `127.0.0.1` by default.
- Strict CSP (no inline script or style), cross-site write protection, security headers.
- Session id only in an `HttpOnly`, `SameSite=Strict` cookie; no stack traces on error pages.

### Removed
- Bootstrap and CDN dependencies; Google Fonts.

## [1.0.0] — 2026-10-06

**TR:** Ders projesinin ilk sürümü (taban çizgisi).

Spring Boot 3.3.5, Thymeleaf, Bootstrap, H2; films, series and genres management.

[2.0.0]: https://github.com/oefeali/film-dizi-takip/compare/v1.0.0...v2.0.0
[1.0.0]: https://github.com/oefeali/film-dizi-takip/releases/tag/v1.0.0
