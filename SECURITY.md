# Security Policy

## Supported Versions

| Version | Supported |
| :--- | :--- |
| `1.0.x` | Yes |

## Reporting a Vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.

Instead, email **`security@learnsphere.dev`** with:
1. A clear description of the vulnerability and affected endpoint or class.
2. Steps to reproduce or a minimal proof of concept.
3. Any suggested remediation if known.

We aim to acknowledge reports within 48 hours and release a patched build as rapidly as possible.

## Built-In Security Controls

- **Password Storage:** jBCrypt adaptive hashing (`$2a$10$`) with per-user salts.
- **SQL Injection Prevention:** Parameterized `PreparedStatement` queries exclusively across all DAOs.
- **CSRF Protection:** Constant-time per-session synchronizer token enforcement on all `POST`/`PUT`/`DELETE` requests.
- **XSS & Headers:** JSTL `<c:out>` escaping, `HtmlUtils`, HTTP-only session cookies, CSP, `X-Frame-Options`, and `X-Content-Type-Options: nosniff`.
