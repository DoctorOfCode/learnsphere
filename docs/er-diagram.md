# LearnSphere — Entity Relationship Diagram & PNG Export Guide

## 1. Mermaid ER Diagram

The canonical ER source is stored in [er-diagram.mmd](../database/er-diagram.mmd).

```mermaid
erDiagram
    ROLES ||--o{ USERS : "assigned_to"
    USERS ||--o{ COURSES : "instructs"
    USERS ||--o{ ENROLLMENTS : "enrolls_in"
    USERS ||--o{ QUIZ_ATTEMPTS : "takes"
    USERS ||--o{ SUBMISSIONS : "submits"
    USERS ||--o{ REVIEWS : "writes"
    USERS ||--o{ WISHLIST : "saves"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ DISCUSSIONS : "posts"
    USERS ||--o{ REPLIES : "authors"
    USERS ||--o{ CERTIFICATES : "earns"
    USERS ||--o{ USER_BADGES : "unlocks"
    USERS ||--o{ PASSWORD_RESETS : "requests"
    USERS ||--o{ REMEMBER_TOKENS : "holds"
    USERS ||--o{ STUDY_LOGS : "records"

    CATEGORIES ||--o{ COURSES : "categorizes"

    COURSES ||--o{ SECTIONS : "contains"
    COURSES ||--o{ ENROLLMENTS : "has"
    COURSES ||--o{ QUIZZES : "includes"
    COURSES ||--o{ ASSIGNMENTS : "includes"
    COURSES ||--o{ REVIEWS : "receives"
    COURSES ||--o{ WISHLIST : "listed_in"
    COURSES ||--o{ DISCUSSIONS : "hosts"
    COURSES ||--o{ CERTIFICATES : "grants"
    COURSES ||--o{ STUDY_LOGS : "tracked_for"

    SECTIONS ||--o{ LESSONS : "organizes"

    LESSONS ||--o{ LESSON_PROGRESS : "tracked_by"
    LESSONS ||--o| QUIZZES : "links_to"

    ENROLLMENTS ||--o{ LESSON_PROGRESS : "tracks"

    QUIZZES ||--o{ QUESTIONS : "contains"
    QUIZZES ||--o{ QUIZ_ATTEMPTS : "recorded_in"
    QUESTIONS ||--o{ OPTIONS : "offers"

    ASSIGNMENTS ||--o{ SUBMISSIONS : "collects"
    DISCUSSIONS ||--o{ REPLIES : "has"
    BADGES ||--o{ USER_BADGES : "awarded_as"
```

## 2. PNG-Ready Layout & Visual Specification

When exporting the ER diagram to high-resolution PNG (`3840x2160` landscape) for architecture reviews or README documentation (e.g., via `mmdc -i database/er-diagram.mmd -o docs/er-diagram.png -w 3840 -H 2160` or Draw.io):

| Domain Cluster | Color Accent | Tables Included | Key Cardinalities |
| :--- | :--- | :--- | :--- |
| **Identity & Security** | Indigo (`#4F46E5`) | `roles`, `users`, `password_resets`, `remember_tokens` | `roles 1:N users`; `users 1:N password_resets`; `users 1:N remember_tokens` |
| **Curriculum & Content** | Teal (`#0D9488`) | `categories`, `courses`, `sections`, `lessons` | `categories 1:N courses`; `courses 1:N sections`; `sections 1:N lessons` |
| **Learning & Assessment** | Amber (`#D97706`) | `enrollments`, `lesson_progress`, `quizzes`, `questions`, `options`, `quiz_attempts`, `assignments`, `submissions` | `enrollments 1:N lesson_progress`; `quizzes 1:N questions 1:N options`; `assignments 1:N submissions` |
| **Community, Credentials & Gamification** | Emerald (`#059669`) | `reviews`, `wishlist`, `notifications`, `discussions`, `replies`, `certificates`, `badges`, `user_badges`, `study_logs` | `discussions 1:N replies`; `badges 1:N user_badges`; `users M:N courses` via `enrollments`, `wishlist`, `reviews`, `certificates` |

### 3NF Normalization Guarantees
- **1NF**: All columns are atomic; quiz choices are normalized into `options`, curriculum modules into `sections`/`lessons`, and discussion threads into `discussions`/`replies`.
- **2NF**: All non-key attributes depend on the full primary key (`id` surrogate PK + composite `UNIQUE` keys such as `(student_id, course_id)` on `enrollments` and `(enrollment_id, lesson_id)` on `lesson_progress`).
- **3NF**: Derived aggregates (course average rating, enrollment count, lesson counts) are never stored redundantly on `courses`; they are computed via indexed SQL queries and cached in `CacheManager`. Role metadata lives in `roles` rather than repeating descriptions on `users`.
