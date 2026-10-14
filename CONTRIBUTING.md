# Contributing / Katkıda bulunma

Thanks for helping! Bug reports, tests, docs and features are all welcome. *(Türkçe notlar parantez içindedir.)*

## Getting set up

Requirements: **JDK 17+**. Nothing else is needed for the app (Maven Wrapper is included); **Node 22+** only for the end-to-end tests.

```bash
git clone https://github.com/oefeali/film-dizi-takip.git && cd film-dizi-takip
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # template/CSS edits show up without a restart, H2 console on
```

Run what CI runs:

```bash
./mvnw verify                              # unit + integration tests, coverage gate (≥ 80 % per package)
cd e2e && npm ci && npx playwright test    # browser tests (starts the app itself with the "e2e" profile)
```

## Workflow

1. `main` is always releasable — work happens on a branch (`feature/…`, `fix/…`, `docs/…`).
2. Commit messages are short, imperative English sentences (*"Add the season map keyboard navigation"*); the body explains **why**.
3. Open a pull request and fill in the checklist; it is merged only when CI is green.
4. Releases are tagged `vMAJOR.MINOR.PATCH` and recorded in [CHANGELOG.md](CHANGELOG.md).

*(Her iş ayrı bir dalda yapılır; commit mesajları kısa, emir kipinde İngilizce cümlelerdir; PR, CI yeşil olmadan birleştirilmez.)*

## Code rules

- **Layers:** `web` (HTML) and `api` (JSON) call only `service`; business rules live in `domain/MediaRules` and are never duplicated.
- **Schema:** every change is a new Flyway migration (`V<n>__description.sql`, or a Java migration under `db/migration` when SQL can't do it).
  Released migrations are never edited.
- **Templates:** Thymeleaf 3.1 runs in restricted mode — no bean calls (`@fmt…`) inside `th:src`, `th:href`, `th:data-*`, `th:aria-*`;
  compute the value with `th:with` first.
- **CSS:** no raw colours, fonts or spacing — only tokens from `tokens.css` ([design.md](design.md)). No inline `style` (CSP); percentages via `data-p`.
- **JavaScript:** no build step; one `window.Seans` namespace; no inline scripts or event attributes. Every page must still do its core job without JS.
- **Copy:** everything user-facing is Turkish with proper diacritics; errors say *what happened · why · what to do* (see design.md, "Copy voice").
- **Accessibility:** every control works from the keyboard and has an accessible name; status is never conveyed by colour alone.
- **Tests:** a new rule comes with a unit test, a new endpoint or page with an integration test, a new user flow with an E2E scenario.

## Architecture decisions

A significant decision (new dependency, data-model change, security model) is recorded as a new ADR under [docs/adr/](docs/adr/README.md).

## Code of conduct

By participating you agree to the [Code of Conduct](CODE_OF_CONDUCT.md). Security issues: please follow [SECURITY.md](SECURITY.md) instead of opening an issue.
