# Security Policy / Güvenlik Politikası

## Supported versions

Only the latest release on the `main` branch receives security fixes.

## Reporting a vulnerability

Please **do not open a public issue** for security problems.

Use GitHub's private reporting: **Security → Report a vulnerability** on this repository.
Include what you found, how to reproduce it and the impact you expect. You will get an acknowledgement and updates until the fix is released.
Please allow a reasonable time for a fix before disclosing the issue publicly.

*(Güvenlik açıklarını herkese açık issue olarak bildirmeyin; GitHub'daki **Security → Report a vulnerability** özelliğini kullanın.)*

## Threat model

Seans is a **single-user application without authentication**, designed to run on the user's own computer. It listens on `127.0.0.1` by default;
anyone who can reach the port can read and change the library. Exposing it (`SEANS_ADDRESS=0.0.0.0`) is only meant for a trusted home network —
never the internet without an authenticating reverse proxy and HTTPS in front of it.

## What is in scope

- Cross-site request forgery: any way for another website to change data through the user's browser
- XSS or HTML injection through titles, notes, catalogue data or URL parameters; CSP bypasses
- Server-side template / expression injection (Thymeleaf)
- Data integrity: breaking the consistency rules, undo overwriting a newer change, migration data loss
- Information disclosure (stack traces, internal paths, session identifiers in URLs)
- Server-side request forgery or abuse through the catalogue lookup

## Built-in protections (summary)

Local-only bind by default · strict CSP (`script-src 'self'`, `style-src 'self'`, no inline code) · `Sec-Fetch-Site` / `Origin` check on every
state-changing request · JSON-only write API · session cookie `HttpOnly` + `SameSite=Strict`, cookie-only tracking · Thymeleaf auto-escaping and
restricted expression mode · `X-Frame-Options: DENY`, `nosniff`, `Referrer-Policy: same-origin`, `Permissions-Policy` · no stack traces on error pages ·
Bean Validation on every input · database `CHECK` constraints and optimistic locking · catalogue requests only to fixed hosts with 3 s / 6 s timeouts.
Details: [docs/03-mimari.md §6](docs/03-mimari.md#6-güvenlik-mimarisi).

## Deployment hygiene

Keep the default bind address unless you understand the threat model above, keep dependencies updated (Dependabot is enabled) and back up the
`data/` folder. Checklist: [docs/05-dagitim-ve-isletim.md](docs/05-dagitim-ve-isletim.md).
