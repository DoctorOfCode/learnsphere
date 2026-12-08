# LearnSphere — System Architecture

## 1. Architectural Overview

LearnSphere follows a strict **layered MVC + Service + DAO architecture** running on Apache Tomcat 10.1 (Jakarta EE 10 / Servlet 6.0) with Java 17, raw JDBC over HikariCP, and MySQL 8.0.

```mermaid
flowchart TB
    subgraph Client["Client Tier (Browser)"]
        UI["Bootstrap 5 + JSP/JSTL Views<br/>Dark/Light Mode · Responsive UI"]
        JS["Vanilla JS + Chart.js<br/>AJAX Search · Quiz Timer · Toasts"]
    end

    subgraph Web["Web & Filter Tier (Tomcat 10.1 / Jakarta Servlet 6)"]
        F1["EncodingSecurityFilter<br/>(UTF-8, CSP, X-Frame-Options, XSS Headers)"]
        F2["RequestLoggingFilter<br/>(MDC Request ID, Latency)"]
        F3["CsrfFilter<br/>(Synchronizer Token Validation)"]
        F4["AuthFilter & RoleFilter<br/>(Session + Remember-Me + RBAC)"]
        S1["MVC Page Servlets<br/>(Home, Catalog, Learn, Quiz, Dashboards)"]
        S2["REST-style JSON Servlets (/api/*)<br/>(Search, Progress, Notifications, Analytics)"]
    end

    subgraph Service["Service & Concurrency Tier"]
        SVC["Domain Services<br/>(Auth, Course, Enrollment, Learning, Quiz,<br/>Assignment, Certificate, Gamification, Recommendation)"]
        STR["Strategy & Factory Patterns<br/>(GradingStrategy, RecommendationStrategy, UserFactory)"]
        CACHE["CacheManager<br/>(ConcurrentHashMap + ReentrantReadWriteLock + LRU)"]
        SEATS["EnrollmentSeatManager<br/>(Atomic Seat Counters + Synchronized Guard)"]
        QUEUE["NotificationDispatcher<br/>(BlockingQueue + ExecutorService Pool)"]
        SCHED["MaintenanceScheduler<br/>(ScheduledExecutorService: Token/Session Cleanup)"]
    end

    subgraph Data["Persistence Tier (Raw JDBC)"]
        DAO["DAO Interfaces & JDBC Implementations<br/>(PreparedStatements, Try-With-Resources, Transactions)"]
        POOL["HikariCP Connection Pool"]
        DB[("MySQL 8.0<br/>(3NF Schema · InnoDB · 25 Tables)")]
    end

    UI --> F1
    JS --> F1
    F1 --> F2 --> F3 --> F4
    F4 --> S1
    F4 --> S2
    S1 --> SVC
    S2 --> SVC
    SVC --> STR
    SVC --> CACHE
    SVC --> SEATS
    SVC --> QUEUE
    SCHED --> DAO
    SVC --> DAO
    QUEUE --> DAO
    DAO --> POOL --> DB
```

## 2. Request Lifecycle

1. **Ingress Filters**:
   - `EncodingSecurityFilter` enforces UTF-8 request/response encoding and attaches security headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Content-Security-Policy`).
   - `RequestLoggingFilter` assigns a trace ID, records request URI, authenticated user ID, and execution duration via SLF4J.
   - `CsrfFilter` issues a per-session cryptographically random CSRF token and validates `POST/PUT/DELETE` submissions (HTML forms and `X-CSRF-Token` AJAX headers).
   - `AuthFilter` checks the HTTP session (falling back to a rotated `remember_tokens` cookie if valid) and enforces authentication on protected routes.
   - `RoleFilter` verifies the polymorphic `User` subclass role (`ADMIN`, `INSTRUCTOR`, `STUDENT`) against the route prefix (`/admin/*`, `/instructor/*`, `/student/*`).
2. **Thin Controllers (Servlets)**:
   - Parse and validate parameters, delegate to the Service layer, set request attributes / flash messages, and dispatch to `WEB-INF/views/**.jsp` (or serialize `Result<T>` via `JsonUtil` for `/api/*`).
3. **Service Layer**:
   - Encapsulates business rules, transaction boundaries, caching (`CacheManager`), atomic seat checks (`EnrollmentSeatManager`), grading/recommendation strategies, and asynchronous event dispatch (`NotificationDispatcher`).
4. **DAO Layer**:
   - Pure JDBC (`PreparedStatement` only, `try-with-resources`, batch inserts/updates, explicit `commit`/`rollback` on multi-step operations) backed by `HikariCP`.

## 3. Concurrency & Lifecycle Management

- `AppContextListener` initializes configuration (`AppConfig`), `HikariDataSource` (`DataSourceProvider`), `CacheManager`, `NotificationDispatcher` (producer-consumer `BlockingQueue` + fixed `ExecutorService`), and `MaintenanceScheduler` (`ScheduledExecutorService` for expired password-reset/remember-me tokens and daily study reminders) on startup, and shuts all pools down cleanly on `contextDestroyed`.
- `SessionTrackingListener` tracks active authenticated sessions (`AtomicInteger` + `ConcurrentHashMap`) for real-time platform analytics on the Admin dashboard.
