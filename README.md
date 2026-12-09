<div align="center">

<img src="docs/assets/learnsphere-banner.png" alt="LearnSphere — Learn Without Limits" width="720">

# LearnSphere — Open-Source Learning Management System

**Structured Curricula, Timed Assessments, Automated Certificates & Role-Tailored Analytics.**

</div>

> A full-stack Java 17 web platform engineered with **Jakarta Servlet 6**, **JSP 3.1 / JSTL 3.0**, **raw JDBC + HikariCP**, **MySQL 8**, and a light/dark **Bootstrap 5.3** workspace — built cleanly without heavy ORM or framework abstractions.

[![Java](https://img.shields.io/badge/Java-17%20|%2021%20LTS-4f46e5?style=flat-square&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10%20(Servlet%206.0)-0d9488?style=flat-square)](https://jakarta.ee/)
[![Tomcat](https://img.shields.io/badge/Apache%20Tomcat-10.1-f59e0b?style=flat-square&logo=apachetomcat&logoColor=white)](https://tomcat.apache.org/)
[![Database](https://img.shields.io/badge/Database-MySQL%208.0%20|%20H2-4479a1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Connection Pool](https://img.shields.io/badge/Connection%20Pool-HikariCP%205.1-0284c7?style=flat-square)](https://github.com/brettwooldridge/HikariCP)
[![Security](https://img.shields.io/badge/Security-jBCrypt%20%2B%20CSRF%20%2B%20RBAC-16a34a?style=flat-square)](SECURITY.md)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-50%2F50%20Passing-22c55e?style=flat-square&logo=junit5&logoColor=white)](docs/test-plan.md)
[![CI Workflow](https://img.shields.io/badge/GitHub%20Actions-CI%20Configured-64748b?style=flat-square&logo=githubactions&logoColor=white)](.github/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-2563eb?style=flat-square)](LICENSE)

**Quick Links:** [Architecture Guide](docs/architecture.md) | [ER Diagram & Schema](docs/er-diagram.md) | [Test Plan & Coverage](docs/test-plan.md) | [REST & MVC Routes](#9-rest--json-api--mvc-route-reference) | [One-Click Launchers](#7-quick-start--deployment) | [Contributing](CONTRIBUTING.md)

---

## Table of Contents

1. [Executive Summary & Problem Statement](#1-executive-summary--problem-statement)
2. [Why LearnSphere?](#2-why-learnsphere)
3. [Implemented Feature Matrix](#3-implemented-feature-matrix)
   - [Student Capabilities](#student-capabilities)
   - [Instructor Capabilities](#instructor-capabilities)
   - [Administrator Capabilities](#administrator-capabilities)
   - [Platform Security & Concurrency](#platform-security--concurrency)
4. [System Architecture](#4-system-architecture)
   - [Architectural Layers](#architectural-layers)
   - [Architecture Diagram](#architecture-diagram)
   - [Request Lifecycle & 5-Filter Pipeline](#request-lifecycle--5-filter-pipeline)
5. [Database Architecture & Schema](#5-database-architecture--schema)
   - [Relational ER Diagram](#relational-er-diagram)
   - [25-Table 3NF Domain Breakdown](#25-table-3nf-domain-breakdown)
6. [Tech Stack & Dependencies](#6-tech-stack--dependencies)
7. [Quick Start & Deployment](#7-quick-start--deployment)
   - [Option 1: One-Click Windows Launchers (`start.bat` / `stop.bat`)](#option-1-one-click-windows-launchers-startbat--stopbat)
   - [Option 2: Docker Compose CLI (macOS / Linux / Windows)](#option-2-docker-compose-cli-macos--linux--windows)
   - [Option 3: Local Tomcat 10.1 + MySQL 8 Setup](#option-3-local-tomcat-101--mysql-8-setup)
   - [Environment Configuration Reference](#environment-configuration-reference)
8. [Development Demo Accounts](#8-development-demo-accounts)
9. [REST / JSON API & MVC Route Reference](#9-rest--json-api--mvc-route-reference)
10. [Verification, Test Suite & Measured Coverage](#10-verification-test-suite--measured-coverage)
11. [Project Structure](#11-project-structure)
12. [Troubleshooting](#12-troubleshooting)
13. [Known Scope & Future Roadmap](#13-known-scope--future-roadmap)
14. [Contributing & Security Policy](#14-contributing--security-policy)
15. [Maintainer & Acknowledgements](#15-maintainer--acknowledgements)

---

## 1. Executive Summary & Problem Statement

Many lightweight LMS prototypes leave out authentication hardening, concurrent seat enforcement, and end-to-end assessment workflows, while heavy enterprise platforms require large infrastructure footprints before running locally.

**LearnSphere** provides a complete, self-hostable LMS written cleanly on standard Java web primitives:
- **Zero framework lock-in:** Thin Jakarta 6 Servlets, JSP/JSTL views, and parameterized JDBC over HikariCP.
- **Deterministic domain boundaries:** Strict layering across HTTP filters, controllers, business services, strategy/factory abstractions, and transactional DAOs backed by a normalized 25-table MySQL 8 schema.
- **Portable container runtime:** Multi-stage non-root Tomcat 10.1 Dockerfile paired with MySQL 8 healthchecks and development-gated seed initialization.

---

## 2. Why LearnSphere?

| Common Prototype Pitfall | LearnSphere Implementation |
| :--- | :--- |
| Course over-enrollment under concurrent clicks | `SELECT ... FOR UPDATE` row locking in `JdbcEnrollmentDAO` + `EnrollmentSeatManager` concurrency guard with rollback recovery |
| Plaintext passwords or client-trusted role registration | jBCrypt (`$2a$10$`) hashing; public `/register` strictly limits roles to `STUDENT` and `INSTRUCTOR` |
| Static, insecure remember-me / reset cookies | `Selector:Validator` remember-me tokens with SHA-256 DB hashes, `MessageDigest.isEqual` check, and automatic token rotation |
| Quiz answer leaks & client-only timer enforcement | Questions render without correctness flags before submit; server validates attempt counts and `startedAt + timeLimit` |
| Formula-injectable spreadsheet exports | RFC-4180 CSV serialization quoting leading whitespace/`=`/`+`/`-`/`@`/`\t`/`\r` cells (`CsvExportUtil`) |
| Heavy multi-step machine setup | Single-command `docker compose up --build` (or plain `mvn -B clean package` WAR deploy) |

---

## 3. Implemented Feature Matrix

### Student Capabilities
- **Discovery & Live Filtering:** Full-text keyword search, discipline/difficulty filters, multi-sort ordering (`popular`, `rating`, `newest`, `price_asc`, `title`), wishlist saving (`/api/wishlist/toggle`), and course previews.
- **Interactive Learning Player (`/learn`):** Privacy-enhanced `youtube-nocookie.com` embeds with creator search links, markdown-lite safe notes rendering (`HtmlUtils.renderSafeLessonNotes`), collapsible module sidebar, AJAX progress updates (`/api/progress`), and **Continue where you left off** dashboard resume links.
- **Timed Quizzes (`/quiz`):** Live countdown badge synced with server-side deadline validation, `STANDARD` vs `PENALTY` scoring strategies, attempt caps, and color-coded answer review with explanations.
- **Assignments & OpenPDF Certificates:** Written + attachment-URL submissions with instructor grades/feedback; automatic OpenPDF landscape certificate issuance at 100% progress, PDF download (`/certificates/download`), and public code verification (`/certificates/verify`).
- **Gamification & Community:** Consecutive-day study streaks, unlockable badges, streak leaderboard, category + co-enrollment recommendations, course reviews, Q&A discussions, and Chart.js 7-day study-time charts.

### Instructor Capabilities
- **Course Authoring Studio (`/instructor/course-builder`):** Create, edit, and publish multi-section courses, configure prices/seat caps, add lessons (Video / Notes / Resource), create timed MCQ quizzes and questions, and define assignments with full ownership checks.
- **Submission Review (`/instructor/submissions`):** Review learner submissions, score within assignment maximums, write feedback, and trigger asynchronous learner notifications.
- **Instructor Analytics & Gradebook Export:** Quiz average Chart.js visualizations and formula-safe CSV exports (`/export/grades?courseId={id}&type=quizzes|assignments`).

### Administrator Capabilities
- **Platform Telemetry (`/admin/dashboard`):** Live active HTTP sessions + online user counter (`SessionTrackingListener`), 7-day enrollment trends, category breakdown charts, user governance (role assignment / account activation toggles), and catalog moderation (`PUBLISHED` / `ARCHIVED`).

### Platform Security & Concurrency
- **Defense in Depth:** Per-session synchronizer CSRF tokens (`CsrfFilter`), IP-scoped fixed-window `RateLimiter` on `/login`, `/register`, and `/forgot-password`, session fixation rotation on login/register, `HttpOnly` + `SameSite=Lax` cookies (with `Secure` & `Strict-Transport-Security` over HTTPS), `CSP`, `X-Frame-Options: SAMEORIGIN`, and `Referrer-Policy: strict-origin-when-cross-origin`.
- **Concurrency Components:** Thread-safe `LruCache` backed by `ReentrantReadWriteLock` (`CacheManager`), producer-consumer `BlockingQueue` (`NotificationDispatcher`), `MaintenanceScheduler` background cleanup, and `AppContextListener` graceful pool shutdown.

---

## 4. System Architecture

### Architectural Layers

1. **Presentation Layer:** JSP 3.1 views stored safely under `WEB-INF/views/` (`JSTL 3.0`), `Bootstrap 5.3.3` dark/light responsive CSS, ES6+ AJAX modules (`learnsphere.js`), and `Chart.js 4.4.3`.
2. **Filter Chain (`web.xml`):** Strictly ordered security, request tracing, CSRF validation, authentication, and RBAC authorization filters.
3. **Controller Layer:** 22 thin `HttpServlet` subclasses handling parameter parsing, validation, and forwarding or JSON `Result<T>` responses.
4. **Service & Concurrency Layer:** Domain services, Strategy/Factory patterns (`GradingStrategy`, `RecommendationStrategy`, `UserFactory`), caches, seat locks, and background executors.
5. **DAO & Persistence Layer:** Generic `Repository<T, ID>`, 18 DAO interfaces, and 18 `Jdbc*DAO` implementations using `PreparedStatement`, `try-with-resources`, batch inserts, and explicit JDBC transactions over `HikariCP`.

### Architecture Diagram

```mermaid
flowchart TB
    Browser["Bootstrap 5.3 + JSP/JSTL + Vanilla JS + Chart.js"] --> Filters
    subgraph Filters["Ordered Jakarta Filter Chain"]
        F1["EncodingSecurityFilter<br/>UTF-8 · CSP · X-Frame-Options · HSTS"] --> F2["RequestLoggingFilter<br/>SLF4J MDC Trace ID & Latency"]
        F2 --> F3["CsrfFilter<br/>Synchronizer Token + X-CSRF-Token"]
        F3 --> F4["AuthFilter<br/>Session + Rotated Remember-Me Cookie"]
        F4 --> F5["RoleFilter<br/>RBAC: ADMIN · INSTRUCTOR · STUDENT"]
    end
    Filters --> Servlets["22 Thin Servlets (MVC Views & /api/* JSON Endpoints)"]
    Servlets --> Services["Service Layer · Grading & Recommendation Strategies · Concurrency Managers"]
    Services --> DAOs["18 JDBC DAO Implementations (PreparedStatement & Explicit Transactions)"]
    DAOs --> Pool["HikariCP Connection Pool"]
    Pool --> DB[("MySQL 8.0<br/>25 Normalized 3NF Tables")]
```

### Request Lifecycle & 5-Filter Pipeline

Every incoming HTTP request traverses `EncodingSecurityFilter` -> `RequestLoggingFilter` -> `CsrfFilter` -> `AuthFilter` -> `RoleFilter` before reaching any servlet (`BaseServlet` helpers enforce safe redirects, entity ownership, and typed path/parameter validation). Detailed lifecycle notes live in [docs/architecture.md](docs/architecture.md).

---

## 5. Database Architecture & Schema

### Relational ER Diagram

Canonical Mermaid definition: [database/er-diagram.mmd](database/er-diagram.mmd) · Detailed guide: [docs/er-diagram.md](docs/er-diagram.md).

```mermaid
erDiagram
    ROLES ||--o{ USERS : "assigned_to"
    USERS ||--o{ COURSES : "instructs"
    USERS ||--o{ ENROLLMENTS : "enrolls_in"
    CATEGORIES ||--o{ COURSES : "categorizes"
    COURSES ||--o{ SECTIONS : "contains"
    SECTIONS ||--o{ LESSONS : "organizes"
    ENROLLMENTS ||--o{ LESSON_PROGRESS : "tracks"
    LESSONS ||--o{ LESSON_PROGRESS : "recorded_in"
    COURSES ||--o{ QUIZZES : "includes"
    QUIZZES ||--o{ QUESTIONS : "contains"
    QUESTIONS ||--o{ OPTIONS : "offers"
    QUIZZES ||--o{ QUIZ_ATTEMPTS : "records"
    USERS ||--o{ QUIZ_ATTEMPTS : "takes"
    COURSES ||--o{ ASSIGNMENTS : "includes"
    ASSIGNMENTS ||--o{ SUBMISSIONS : "collects"
    COURSES ||--o{ REVIEWS : "receives"
    COURSES ||--o{ DISCUSSIONS : "hosts"
    DISCUSSIONS ||--o{ REPLIES : "has"
    COURSES ||--o{ CERTIFICATES : "grants"
    BADGES ||--o{ USER_BADGES : "awarded_as"
    USERS ||--o{ WISHLIST : "saves"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ PASSWORD_RESETS : "requests"
    USERS ||--o{ REMEMBER_TOKENS : "holds"
    USERS ||--o{ STUDY_LOGS : "records"
```

### 25-Table 3NF Domain Breakdown

| Cluster | Tables | Purpose |
| :--- | :--- | :--- |
| **Identity & Security** | `roles`, `users`, `password_resets`, `remember_tokens` | RBAC roles, jBCrypt credentials, hashed single-use reset & rotated remember-me tokens |
| **Curriculum & Discovery** | `categories`, `courses`, `sections`, `lessons` | Categorized catalog, ordered syllabus sections, video/note/resource lessons |
| **Learning & Assessment** | `enrollments`, `lesson_progress`, `quizzes`, `questions`, `options`, `quiz_attempts`, `assignments`, `submissions` | Atomic seat enrollments, completion state, MCQ banks, timed attempts, graded projects |
| **Community & Gamification** | `reviews`, `wishlist`, `notifications`, `discussions`, `replies`, `certificates`, `badges`, `user_badges`, `study_logs` | Reviews, saved courses, async alerts, Q&A threads, OpenPDF certificates, streaks |

---

## 6. Tech Stack & Dependencies

| Layer | Technology & Version |
| :--- | :--- |
| **Language & Runtime** | Java 17 bytecode (`maven.compiler.release=17`), Apache Tomcat 10.1 (`eclipse-temurin:17` Docker image) |
| **Web APIs & Views** | Jakarta Servlet 6.0, JSP 3.1, EL 5.0, JSTL 3.0 (`org.glassfish.web`) |
| **Persistence** | MySQL 8.0 (`mysql-connector-j 8.3.0`), `HikariCP 5.1.0` |
| **Security & Docs** | `jBCrypt 0.4`, `OpenPDF 1.3.39`, `Gson 2.10.1` |
| **Observability** | `SLF4J 2.0.12`, `Logback 1.5.16` (rolling file + console pattern with MDC trace ID) |
| **Frontend** | Bootstrap `5.3.3`, Bootstrap Icons `1.11.3`, Chart.js `4.4.3`, Vanilla ES6 JS, CSS custom properties |
| **Testing & Coverage** | `JUnit 5.10.2`, `Mockito 5.11.0`, `H2 2.3.232` (`MODE=MySQL`), `JaCoCo 0.8.12`, Python 3 stdlib link checker |

---

## 7. Quick Start & Deployment

### Option 1: One-Click Windows Launchers (`start.bat` / `stop.bat`)

```powershell
# Uses Docker Compose when running; otherwise auto-detects JDK 17/21, Maven, MySQL 8,
# and Tomcat 10.1 (reading its HTTP port from conf/server.xml, e.g. 8080 or 8085),
# imports schema/seed if needed, deploys learnersphere.war, and opens the browser
start.bat

# Force local native Tomcat 10.1 + MySQL 8 mode directly
start.bat --local

# Stop running Docker containers or local Tomcat cleanly
stop.bat

# Also delete Docker MySQL volume or undeploy local Tomcat WAR
stop.bat --clean
```

### Option 2: Docker Compose CLI (macOS / Linux / Windows)

```bash
cp .env.example .env
# Edit .env and set strong DB_PASSWORD and DB_ROOT_PASSWORD values.
# Keep APP_ENV=development for seeded demo accounts/courses, or use APP_ENV=production for a blank DB.
docker compose up --build
```

- Application URL: **`http://localhost:8080`** (deployed as non-root `ROOT.war` with stack traces hidden)
- MySQL runs on internal container port `3306` only (`expose` without host port binding)
- `database/schema.sql` always runs on initial volume creation; `docker/mysql-init-dev.sh` imports `database/seed.sql` **only** when `APP_ENV=development` or `dev`.

### Option 3: Local Tomcat 10.1 + MySQL 8 Setup

1. Create the MySQL schema (and optionally seed demo data for local development):
   ```bash
   mysql -u root -p < database/schema.sql
   # Development only:
   mysql -u root -p learnsphere < database/seed.sql
   ```
2. Set environment variables (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_ENV`, `APP_BASE_URL`) before booting Tomcat. Defaults live in [src/main/resources/config.properties](src/main/resources/config.properties) (`db.password` defaults blank, `app.env` defaults `production`).
3. Build the WAR artifact:
   ```bash
   mvn -B clean package
   ```
4. Deploy `target/learnsphere.war` to Tomcat 10.1 (`webapps/learnsphere.war`) and open **`http://localhost:8080/learnsphere`**.

### Environment Configuration Reference

| Variable | Config Property Fallback | Default (`docker-compose.yml` / `config.properties`) | Notes |
| :--- | :--- | :--- | :--- |
| `DB_URL` | `db.url` | `jdbc:mysql://localhost:3306/learnsphere?...` (container uses `mysql:3306`) | Parameterized JDBC URL |
| `DB_USER` | `db.username` | `learnsphere` | MySQL application user |
| `DB_PASSWORD` | `db.password` | *Required in `.env`*; blank in `config.properties` | Must be set before boot |
| `DB_ROOT_PASSWORD` | — | *Required in `.env`* | Used only by MySQL Docker container |
| `DB_POOL_MAX` | `db.pool.maxSize` | `20` | HikariCP max connections |
| `DB_POOL_MIN_IDLE` | `db.pool.minIdle` | `5` | HikariCP min idle pool |
| `APP_ENV` | `app.env` | `production` | Set `development` to load `seed.sql` & login demo quick-fill |
| `APP_BASE_URL` | `app.baseUrl` | `http://localhost:8080` (container) / `/learnsphere` (local WAR) | Used when logging dev reset URLs |

---

## 8. Development Demo Accounts

Available **only** when seeded with `database/seed.sql` under `APP_ENV=development`. Every demo account uses password **`LearnSphere@2026`**:

| Role | Name | Email | Capabilities |
| :--- | :--- | :--- | :--- |
| **Admin** | Elena Vance | `admin@learnsphere.dev` | User role/status management, catalog moderation, platform analytics |
| **Instructor** | Marcus Chen | `marcus@learnsphere.dev` | Course builder, timed quiz authoring, grading, CSV exports |
| **Instructor** | Priya Nair | `priya@learnsphere.dev` | Course builder, submission review, CSV exports |
| **Student** | Alex Rivera | `alex@learnsphere.dev` | Course player, quizzes, assignments, PDF certificates, streaks |
| **Student** | Maya Patel | `maya@learnsphere.dev` | Course player, wishlist, reviews, Q&A discussions |

---

## 9. REST / JSON API & MVC Route Reference

### JSON Endpoints (`/api/*`)

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/courses/search` | Public | Live course search (`q`, `category`, `level`, `sort`, `page`, `size`) |
| `POST` | `/api/progress` | Authenticated | Mark lesson complete, save video timestamp, log study duration (`0–3600s`) |
| `GET` | `/api/notifications` | Authenticated | Recent notifications & unread count |
| `POST` | `/api/notifications/read` | Authenticated | Mark notification(s) read (requires CSRF token) |
| `POST` | `/api/wishlist/toggle` | Authenticated | Add/remove a course from wishlist (requires CSRF token) |
| `GET` | `/api/analytics` | Authenticated | Role-tailored Chart.js JSON datasets |

### Primary Web Routes (`@WebServlet`)

- **Public & Auth:** `/`, `/home`, `/catalog`, `/course?id={id}`, `/login`, `/register`, `/logout` (`POST`), `/forgot-password`, `/reset-password`, `/certificates/verify?code={code}`, `/error`
- **Student / Authenticated:** `/student/dashboard`, `/student/wishlist`, `/learn?courseId={id}`, `/quiz?id={id}`, `/enroll` (`POST`), `/review` (`POST`), `/assignment` (`POST`), `/discussion` (`POST`), `/certificates`, `/certificates/download?code={code}`, `/profile`
- **Instructor / Admin:** `/instructor/dashboard`, `/instructor/submissions`, `/instructor/course-builder`, `/export/grades?courseId={id}&type=quizzes|assignments`
- **Admin:** `/admin/dashboard`

---

## 10. Verification, Test Suite & Measured Coverage

Run all unit and H2 integration tests locally with JaCoCo reporting:

```bash
mvn -B clean test
```

Check every YouTube video & creator link referenced in `database/seed.sql`:

```bash
python scripts/check_seed_videos.py
```

| Check | Scope & Environment | Latest Measured Result |
| :--- | :--- | :--- |
| **Maven Automated Suite (`mvn -B clean test`)** | Unit (Mockito) + H2 `MODE=MySQL` DAO + Security hardening tests (JDK 21 -> Java 17 target) | **50 / 50 passed** (`0` failures, `0` errors, `0` skipped) |
| **JaCoCo Code Coverage (`137` classes)** | Generated on `mvn -B clean test` | `service`: **80.1% lines** (`864/1079`) · `util`: **76.5% lines** (`241/315`) · `model`: **65.3% lines** (`606/928`) · `dao.impl`: **19.4% lines** (`405/2087`) · overall: **39.3% lines** (`2180/5546`) |
| **Seed Video Link Check (`check_seed_videos.py`)** | Live HTTP verification of YouTube oEmbed & creator search URLs in `seed.sql` | **15 / 15 reachable** (`HTTP 200`, `0` failures) |
| **Live Container / Browser E2E (`E2E-01`–`E2E-04`)** | Full Tomcat 10.1 + MySQL 8 runtime, Filter/Listener execution (`0.0%` unit coverage), and `360px`/`768px`/`1440px` browser screenshots | **Not run** in automated suite (see [docs/test-plan.md](docs/test-plan.md)) |

---

## 11. Project Structure

```text
learnsphere/
├── .github/
│   ├── ISSUE_TEMPLATE/         # bug_report.md, feature_request.md
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/
│       ├── ci.yml              # GitHub Actions JDK 17 Maven build, test & JaCoCo workflow
│       └── release.yml         # Tag-triggered GitHub Release WAR & GHCR image publisher
├── database/
│   ├── schema.sql              # 25 normalized 3NF MySQL 8 tables & constraints
│   ├── seed.sql                # Development sample courses, quizzes & demo accounts
│   └── er-diagram.mmd          # Canonical Mermaid ER source
├── docker/
│   └── mysql-init-dev.sh       # Conditional seed initializer (APP_ENV=development|dev)
├── docs/
│   ├── assets/learnsphere-banner.png  # README hero banner
│   ├── architecture.md         # Filter chain, layering & concurrency design
│   ├── er-diagram.md           # Domain clusters & 3NF normalization notes
│   └── test-plan.md            # Executed tests & manual E2E verification checklist
├── scripts/
│   └── check_seed_videos.py    # YouTube seed URL reachability verifier
├── src/
│   ├── main/
│   │   ├── java/com/learnsphere/
│   │   │   ├── config/         # AppConfig, DataSourceProvider, ServiceRegistry
│   │   │   ├── controller/     # 22 MVC & /api/* JSON Servlets
│   │   │   ├── dao/ & impl/    # Repository<T,ID>, 18 DAO interfaces & Jdbc* DAOs
│   │   │   ├── exception/      # Typed LmsException hierarchy
│   │   │   ├── filter/         # EncodingSecurity, RequestLogging, Csrf, Auth, Role filters
│   │   │   ├── listener/       # AppContextListener, SessionTrackingListener
│   │   │   ├── model/          # Polymorphic User hierarchy, Builder, Factory, DTOs
│   │   │   ├── service/        # Domain services, strategies, caches & schedulers
│   │   │   └── util/           # jBCrypt, CSRF, CSV, HTML/XSS, LRU cache, PDF, RateLimiter, YouTube
│   │   ├── resources/          # config.properties, logback.xml
│   │   └── webapp/             # WEB-INF/web.xml, 24 JSPs, CSS, JS, brand logo & 8 SVG thumbnails
│   └── test/java/com/learnsphere/
│       ├── controller/         # SecurityHardeningTest
│       ├── dao/                # H2DatabaseSupport & 4 Jdbc*DAOTest classes
│       ├── service/            # 14 service & concurrency test suites
│       └── util/               # 6 utility test suites
├── .env.example
├── .gitignore
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── Dockerfile
├── LICENSE
├── SECURITY.md
├── docker-compose.yml
├── pom.xml
├── start.bat
└── stop.bat
```

---

## 12. Troubleshooting

| Symptom | Resolution |
| :--- | :--- |
| **`mvn test` fails with JaCoCo / ByteBuddy `Unsupported class file major version 70`** | Ensure `JAVA_HOME` points to **JDK 17** or **JDK 21 LTS** (JDK 26 is unsupported by JaCoCo `0.8.12` / ByteBuddy `1.14.12`). |
| **`docker compose up` exits with `Set DB_PASSWORD in .env`** | Copy `.env.example` to `.env` and fill in `DB_PASSWORD` and `DB_ROOT_PASSWORD`. |
| **Demo accounts don't work on fresh Docker DB startup** | Ensure `APP_ENV=development` in `.env` before the first volume initialization (`docker compose down -v && docker compose up --build`). |
| **`403 Forbidden` on AJAX or form POST** | Ensure cookies/sessions are enabled so `CsrfFilter` `_csrf` meta/input matches session `CSRF_TOKEN`, and avoid multi-tab logout while submitting. |
| **`429 Too Many Requests` on `/login` or `/forgot-password`** | Wait 60 seconds for the fixed-window `RateLimiter` bucket to reset. |

---

## 13. Known Scope & Future Roadmap

### Current Scope Limitations
- **Password Reset Email Transport:** `AuthService.initiatePasswordReset` writes expiring SHA-256 tokens in `password_resets` and logs dev recovery paths in `APP_ENV=development`, without bundling an external SMTP server.
- **Assignment Submission Format:** Accepts written explanations plus validated `http://`/`https://` attachment URLs (no local disk multipart file upload storage).
- **TLS Termination:** `Dockerfile` runs Tomcat on port `8080` over HTTP; terminate TLS at a reverse proxy forwarding `X-Forwarded-Proto: https` in production so `Secure` cookies and `HSTS` activate.

### Planned Enhancements
- [ ] Configurable `jakarta.mail` SMTP delivery for password resets and notification digests
- [ ] Automated live-container integration tests (Testcontainers + MySQL 8 + Playwright) covering Filters, Listeners, and responsive UI screenshots
- [ ] Course prerequisite enforcement prior to seat reservation
- [ ] Pagination and search filtering for large admin user tables

---

## 14. Contributing & Security Policy

Contributions, bug fixes, and test expansions are welcome! Please review [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md) before opening a pull request:
- Branch naming (`feat/<topic>`, `fix/<topic>`, `test/<topic>`, `docs/<topic>`)
- PreparedStatements exclusively (zero string-concatenated SQL), CSRF checks on all state-changing endpoints, and `<c:out>` / `HtmlUtils` XSS escaping
- Report security issues privately via [SECURITY.md](SECURITY.md)

---

## 15. Maintainer & Acknowledgements

- **DrCode ([@DoctorOfCode](https://github.com/DoctorOfCode))** — Repository Owner, Architecture, Security Hardening & Maintenance
- Seeded demo lesson links reference public educational series from **freeCodeCamp.org**, **Programming with Mosh**, **Traversy Media**, **Telusko**, **Apna College**, and **CodeWithHarry**.
- Built with **OpenPDF**, **HikariCP**, **jBCrypt**, **Bootstrap 5**, **Chart.js**, **Logback**, **JUnit 5**, **Mockito**, and **H2**.
- Licensed under the [MIT License](LICENSE).
