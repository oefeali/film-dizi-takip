<div align="center">

<img src="docs/img/logo.svg" alt="Seans logo" width="88">

# Seans

**A personal film & TV diary.** Keep track of what you have watched, what you are watching and what is next —
with the next episode of every series, a per-season episode map, ratings, notes and one-click catalogue lookup.

[![CI](https://github.com/oefeali/film-dizi-takip/actions/workflows/ci.yml/badge.svg)](https://github.com/oefeali/film-dizi-takip/actions/workflows/ci.yml)
![Java 17](https://img.shields.io/badge/Java-17-orange)
![Spring Boot 4.1](https://img.shields.io/badge/Spring%20Boot-4.1-6db33f)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1-005f0f)
![Tests](https://img.shields.io/badge/tests-111%20passing-brightgreen)
![E2E](https://img.shields.io/badge/e2e-33%20scenarios-brightgreen)
![Coverage](https://img.shields.io/badge/coverage-82%25-brightgreen)
![License MIT](https://img.shields.io/badge/license-MIT-blue)

🇹🇷 [Türkçe README](README.tr.md)

<img src="docs/ekran-goruntuleri/ana-sayfa.jpg" alt="Seans home page" width="860">

</div>

---

## The problem

A watch list lives in a notes app, the episode you stopped at lives in your head, and the "what was that film called?" moment never ends.
**Seans** (Turkish for *a screening*) puts all of it in one place that runs on your own computer: every film and series you care about,
its status, where you left off, what you thought of it — and for series, **exactly which episode is next**.

| | |
|---|---|
| **Who** | Someone who follows films and TV series, mostly in the evening, on a laptop or a phone |
| **Main job** | Find a title → update its status in one tap → look at its details. For a series: *"I watched the next episode"* |
| **Runs** | Locally (`127.0.0.1`), single user, no account needed; all data in one H2 file |

## Screenshots

| Library | Series page |
|---|---|
| ![Library](docs/ekran-goruntuleri/kutuphane.jpg) | ![Series page](docs/ekran-goruntuleri/dizi.jpg) |

| Statistics | Genres |
|---|---|
| ![Statistics](docs/ekran-goruntuleri/istatistikler.jpg) | ![Genres](docs/ekran-goruntuleri/turler.jpg) |

<details><summary>Phone layout, film page, add form</summary>

| Home (phone) | Series (phone) |
|---|---|
| <img src="docs/ekran-goruntuleri/ana-sayfa-telefon.jpg" width="260"> | <img src="docs/ekran-goruntuleri/dizi-telefon.jpg" width="260"> |

| Film page | Add a title |
|---|---|
| ![Film page](docs/ekran-goruntuleri/film.jpg) | ![Add form](docs/ekran-goruntuleri/yapim-ekle.jpg) |

</details>

<sub>Film posters are hidden in the screenshots for copyright reasons — you see the typographic tiles the app draws for titles without a poster.
In the running app posters are loaded by link from their source.</sub>

## Features

**Library**
- Poster grid or dense table; filter by format (film / series), status (with counts), genre, platform and favourites; sort; paginate
- Search across title, director and cast that ignores case, accents and the Turkish dotted/dotless *i* (`kis uykusu` → *Kış Uykusu*)
- One-tap status button on every card: *To watch* (empty ring) → *Watching* (half ring) → *Watched* (filled) — with **Undo** (also `Ctrl/⌘ Z`)

**Title page**
- Backdrop stage, poster, year, runtime, platform, synopsis, director / creator and cast; more titles from the same genre
- **Your record** panel: status, 1–10 rating ruler, watched-on date, favourite, and a private note that saves itself while you type
- Series: **next episode** ("Season 3, episode 4") with a single *Watched* button, and a **season map** — one square per episode;
  tap a square to mark everything up to it, use the arrow keys to move around, undo if you over-shoot

**Adding titles**
- **Fill from catalogue:** series from [TVmaze](https://www.tvmaze.com), films from [Wikipedia](https://www.wikipedia.org) +
  [Wikidata](https://www.wikidata.org) — poster, year, runtime, credits, synopsis (Turkish when available), season map, platform and a genre suggestion
- Warns when the title is already in your library; live card preview; an error summary that takes focus; unsaved-changes guard

**Everywhere**
- Home page with a *Tonight* stage and *Continue*, *Up next* and *Recently watched* shelves; *"What should I watch tonight?"* random pick
- Command palette (`Ctrl/⌘ K` or `/`) for titles and commands; statistics (hours watched, last 12 months, ratings, genres, platforms, decades)
- Soft delete with Undo — a deleted title comes back with the same address for 7 days
- Works without JavaScript (plain HTML forms); full keyboard support; WCAG AA contrast measured in both themes; dark by default

## Architecture

```mermaid
flowchart LR
    B["Browser<br/>server-rendered HTML + small vanilla JS"] --> F["WebSecurityFilter<br/>CSP · cross-site write guard"]
    F --> W["web (HTML)<br/>Thymeleaf controllers"]
    F --> A["api (JSON)<br/>RFC 9457 errors"]
    W --> S["service<br/>transactions · optimistic locking"]
    A --> S
    S --> D["domain<br/>MediaRules · EpisodeMap"]
    S --> R["repository<br/>Spring Data JPA"]
    R --> DB[("H2 file DB<br/>Flyway V1–V4")]
    A --> C["catalog<br/>TVmaze · Wikipedia/Wikidata"]
```

All consistency rules live in one class (`MediaRules`) and are mirrored by database `CHECK` constraints. Every quick action returns the state
**before and after**; *Undo* sends the old state back together with the version it saw and is refused (`409`) if the title changed in between.
More: [docs/03-mimari.md](docs/03-mimari.md) *(Turkish)* and the [architecture decision records](docs/adr/README.md).

```mermaid
stateDiagram-v2
    [*] --> IZLENECEK
    IZLENECEK --> IZLENIYOR : first episode / status button
    IZLENIYOR --> IZLENDI : last episode / status button
    IZLENDI --> IZLENIYOR : rewatch (progress restarts)
    IZLENDI --> IZLENECEK : status button
    note right of IZLENDI : watched-on date exists only here
```

## Tech stack

Java 17 · Spring Boot 4.1 (Web MVC, Data JPA, Validation, Actuator) · Thymeleaf 3.1 · Hibernate 7 · H2 · Flyway · springdoc-openapi ·
JUnit 5, AssertJ, Mockito, MockMvc, MockRestServiceServer · Playwright · JaCoCo · Maven Wrapper · Docker · GitHub Actions.
**Front end:** plain JavaScript and token-based CSS (OKLCH) — no build step, no CDN; the Fraunces and Geist fonts are self-hosted.

## Quick start

**Requirement:** JDK 17 or newer.

```bash
./mvnw spring-boot:run            # Windows: mvnw.cmd spring-boot:run
# -> http://127.0.0.1:8080
```

On first start the database is filled with sample data (8 genres, 100 titles). On Windows you can also double-click **`baslat.bat`**;
on Linux/macOS run `./baslat.sh` (both build the jar when needed and open the browser). `make help` lists the common tasks.

**Docker**

```bash
docker compose up --build         # -> http://127.0.0.1:8080, data kept in the "seans-data" volume
```

| Variable | Default | |
|---|---|---|
| `PORT` | `8080` | HTTP port |
| `SEANS_ADDRESS` | `127.0.0.1` | Listen address — the app has no login, so it is **local-only by default** |
| `SEANS_DATA_DIR` | `./data` | Folder of the H2 database file |
| `seans.catalog.enabled` | `true` | Catalogue lookup; set `false` to run fully offline |

Configuration, monitoring, backups, upgrading from 1.0.0 and troubleshooting: [docs/05-dagitim-ve-isletim.md](docs/05-dagitim-ve-isletim.md) *(Turkish)*.

**Always-on server (free):** `deploy/yayinla.sh ubuntu@SERVER_IP -i key` sets it up on an Oracle Cloud Always Free VM — HTTPS and a password in front (Caddy), no sleeping, no cold starts. Steps: [docs/05 §6.1](docs/05-dagitim-ve-isletim.md) *(Turkish)*.

## API

Interactive docs at **`/swagger-ui.html`**. Write endpoints accept `application/json` only.

| Area | Endpoints |
|---|---|
| Quick actions | `POST /api/media/{id}/status` · `/cycle` · `/favorite` · `/rating` · `/progress` · `/watched-on` · `PUT /api/media/{id}/notes` |
| Undo | `POST /api/media/{id}/restore` `{ target, expectedVersion }` — `409 STALE_STATE` if the title changed meanwhile |
| Trash | `DELETE /api/media/{id}` · `POST /api/media/{id}/undelete` |
| Search & pick | `GET /api/search?q=&limit=` · `GET /api/random?type=&maxMinutes=` (`204` when nothing matches) |
| Catalogue | `GET /api/catalog/search?q=&type=FILM\|DIZI` · `GET /api/catalog/details?ref=tvmaze:169` (`503` when the source is down) |
| Health | `GET /actuator/health` · `/actuator/health/liveness` · `/actuator/health/readiness` · `/actuator/info` |

Errors are [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details with a machine-readable `code`:
`400 VALIDATION` · `404 NOT_FOUND` · `409 STALE_STATE` · `415` wrong content type · `422 INVALID_INPUT` · `503 CATALOG_UNAVAILABLE`.

## Security

- **Local-only by default** (`127.0.0.1`); exposing it is an explicit setting, documented with a warning
- Strict CSP — `script-src 'self'; style-src 'self'`; no inline script, style or event handler anywhere (percentages travel as `data-p`)
- Cross-site write protection via `Sec-Fetch-Site` with an `Origin` fallback; JSON-only write API; session cookie `HttpOnly`, `SameSite=Strict`, never in URLs
- No stack traces or raw messages on error pages; external images loaded with `no-referrer`; self-hosted fonts (no third-party requests on page load)
- Data integrity: Flyway-versioned schema, `CHECK` constraints, optimistic locking, soft delete

Found something? See [SECURITY.md](SECURITY.md).

## Tests

```bash
./mvnw verify                              # 111 unit + integration tests, coverage gate (≥ 80 % per package)
cd e2e && npm ci && npx playwright test    # 33 browser scenarios, desktop 1440 px + Pixel 7
```

**82 % line coverage** (domain 99 %, service 93 %, web 92 %, api 88 %). Unit tests for the consistency rules, the season map, Turkish search
folding, the formatters, the security filter and the catalogue adapters (against a mock server — no network); integration tests through MockMvc on
an in-memory database built by the real Flyway migrations (every page renders completely, form and undo flows, error codes, optimistic locking);
a migration test that upgrades a **v1.0.0 database** and checks the new constraints; and Playwright flows that fail on any console error or CSP
violation. Report: [docs/04-test-plani-ve-raporu.md](docs/04-test-plani-ve-raporu.md) *(Turkish)*.

## Documentation

*(The documents are in Turkish.)*
[Project plan](docs/01-proje-plani.md) · [Requirements](docs/02-gereksinimler.md) · [Architecture](docs/03-mimari.md) · [ADRs](docs/adr/README.md) ·
[Design system](design.md) · [Test plan & report](docs/04-test-plani-ve-raporu.md) · [Deployment & operations](docs/05-dagitim-ve-isletim.md) ·
[User guide](docs/06-kullanici-kilavuzu.md) · [Independent reviews](docs/incelemeler/durum.md) · [Changelog](CHANGELOG.md) ·
[Contributing](CONTRIBUTING.md) · [Security policy](SECURITY.md) · [Third-party notices](THIRD_PARTY_NOTICES.md)

## Author

**Efe Ali Ocaklı** · [@oefeali](https://github.com/oefeali) — design, development, tests and documentation

## License

[MIT](LICENSE) © 2026 Efe Ali Ocaklı
