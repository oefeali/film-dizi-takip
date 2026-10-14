# Third-party notices / Üçüncü taraf bileşenler

Seans's own code is MIT-licensed (see [LICENSE](LICENSE)). Pages load **no third-party scripts, styles or fonts** (no CDN, no analytics):
the user interface is plain JavaScript and CSS served by the application itself.

## Java dependencies (resolved by Maven, keep their own licenses)

| Component | License |
|---|---|
| Spring Boot, Spring Framework, Spring Data | Apache-2.0 |
| Apache Tomcat (embedded), Jackson, Thymeleaf | Apache-2.0 |
| Hibernate ORM | LGPL-2.1 |
| Flyway (Community) | Apache-2.0 |
| H2 Database | MPL-2.0 / EPL-1.0 |
| springdoc-openapi, Swagger UI | Apache-2.0 |
| JUnit, Mockito, AssertJ, Spring Test | EPL-2.0 / MIT / Apache-2.0 |
| JaCoCo | EPL-2.0 |

The full, current list: `./mvnw dependency:list`. End-to-end tests use [Playwright](https://playwright.dev) (Apache-2.0), installed under `e2e/` only.

## Fonts

| Font | License | File |
|---|---|---|
| [Fraunces](https://github.com/undercasetype/Fraunces) | SIL Open Font License 1.1 | `src/main/resources/static/fonts/OFL-Fraunces.txt` |
| [Geist](https://github.com/vercel/geist-font) | SIL Open Font License 1.1 | `src/main/resources/static/fonts/OFL-Geist.txt` |

## Data sources

| Source | Used for | License / terms |
|---|---|---|
| [TVmaze API](https://www.tvmaze.com/api) | Series lookup at run time; season maps, backdrop links and IDs in the sample data | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) — credited in the app footer |
| [Wikipedia](https://www.wikipedia.org) / [Wikidata](https://www.wikidata.org) | Film lookup at run time (summaries, credits, runtime) | Text CC BY-SA 4.0; Wikidata CC0 |

Only factual data (years, season and episode counts, identifiers) and **links** are stored in the repository. Catalogue texts are fetched
at run time and stored only in the user's own database.

## Images

- **Posters and backdrops** belong to their respective rights holders. The repository contains **no copies** — only links, which the browser loads
  from the source (`static.tvmaze.com`, `upload.wikimedia.org`) with `referrerpolicy="no-referrer"`.
- **Screenshots** in `docs/ekran-goruntuleri/` were taken with posters hidden; they show only the app's own typographic tiles.
- `static/img/favicon.svg`, `docs/img/logo.svg` and the inline icon sprite were drawn for this project (MIT). Icon geometry follows the
  [Lucide](https://lucide.dev) style (ISC).

## Sample data

The sample library (`src/main/resources/seed/media.json`) lists real, publicly known film and series titles with factual metadata. Ratings,
statuses, notes and watch dates in it are fictional.
