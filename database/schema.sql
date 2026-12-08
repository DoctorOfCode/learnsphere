-- ============================================================================
-- LearnSphere LMS — MySQL 8.0 Normalized (3NF) Database Schema
-- ============================================================================
-- Engine: InnoDB | Charset: utf8mb4 | Collation: utf8mb4_unicode_ci
-- ============================================================================

CREATE DATABASE IF NOT EXISTS learnsphere
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE learnsphere;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS study_logs;
DROP TABLE IF EXISTS remember_tokens;
DROP TABLE IF EXISTS password_resets;
DROP TABLE IF EXISTS user_badges;
DROP TABLE IF EXISTS badges;
DROP TABLE IF EXISTS certificates;
DROP TABLE IF EXISTS replies;
DROP TABLE IF EXISTS discussions;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS wishlist;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS submissions;
DROP TABLE IF EXISTS assignments;
DROP TABLE IF EXISTS quiz_attempts;
DROP TABLE IF EXISTS options;
DROP TABLE IF EXISTS questions;
DROP TABLE IF EXISTS quizzes;
DROP TABLE IF EXISTS lesson_progress;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS lessons;
DROP TABLE IF EXISTS sections;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Roles
-- ----------------------------------------------------------------------------
CREATE TABLE roles (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name        VARCHAR(32)     NOT NULL,
    description VARCHAR(255)    NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_roles_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Users
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    role_id         BIGINT UNSIGNED NOT NULL,
    full_name       VARCHAR(120)    NOT NULL,
    email           VARCHAR(180)    NOT NULL,
    password_hash   VARCHAR(100)    NOT NULL,
    avatar_url      VARCHAR(500)    NULL,
    headline        VARCHAR(180)    NULL,
    bio             TEXT            NULL,
    current_streak  INT UNSIGNED    NOT NULL DEFAULT 0,
    longest_streak  INT UNSIGNED    NOT NULL DEFAULT 0,
    last_study_date DATE            NULL,
    is_active       TINYINT(1)      NOT NULL DEFAULT 1,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_role (role_id),
    KEY idx_users_active (is_active),
    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES roles (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Categories
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name        VARCHAR(80)     NOT NULL,
    slug        VARCHAR(100)    NOT NULL,
    icon_class  VARCHAR(64)     NOT NULL DEFAULT 'bi-book',
    description VARCHAR(300)    NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categories_name (name),
    UNIQUE KEY uk_categories_slug (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Courses
-- ----------------------------------------------------------------------------
CREATE TABLE courses (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    instructor_id     BIGINT UNSIGNED NOT NULL,
    category_id       BIGINT UNSIGNED NOT NULL,
    title             VARCHAR(180)    NOT NULL,
    slug              VARCHAR(200)    NOT NULL,
    subtitle          VARCHAR(300)    NOT NULL,
    description       TEXT            NOT NULL,
    learning_outcomes TEXT            NOT NULL,
    level             ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') NOT NULL DEFAULT 'BEGINNER',
    status            ENUM('DRAFT', 'PUBLISHED', 'ARCHIVED')       NOT NULL DEFAULT 'DRAFT',
    thumbnail_url     VARCHAR(500)    NOT NULL,
    duration_minutes  INT UNSIGNED    NOT NULL DEFAULT 0,
    price             DECIMAL(10, 2)  NOT NULL DEFAULT 0.00,
    max_seats         INT UNSIGNED    NOT NULL DEFAULT 500,
    language          VARCHAR(50)     NOT NULL DEFAULT 'English',
    created_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_courses_slug (slug),
    KEY idx_courses_instructor (instructor_id),
    KEY idx_courses_category_status (category_id, status),
    KEY idx_courses_status_created (status, created_at),
    FULLTEXT KEY ftx_courses_search (title, subtitle, description),
    CONSTRAINT chk_courses_price CHECK (price >= 0.00),
    CONSTRAINT chk_courses_seats CHECK (max_seats >= 1),
    CONSTRAINT fk_courses_instructor
        FOREIGN KEY (instructor_id) REFERENCES users (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_courses_category
        FOREIGN KEY (category_id) REFERENCES categories (id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Sections
-- ----------------------------------------------------------------------------
CREATE TABLE sections (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id  BIGINT UNSIGNED NOT NULL,
    title      VARCHAR(180)    NOT NULL,
    sort_order INT UNSIGNED    NOT NULL DEFAULT 1,
    created_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sections_course_order (course_id, sort_order),
    CONSTRAINT fk_sections_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Lessons
-- ----------------------------------------------------------------------------
CREATE TABLE lessons (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    section_id       BIGINT UNSIGNED NOT NULL,
    title            VARCHAR(180)    NOT NULL,
    lesson_type      ENUM('VIDEO', 'TEXT', 'RESOURCE', 'QUIZ') NOT NULL DEFAULT 'VIDEO',
    video_url        VARCHAR(500)    NULL,
    content_body     MEDIUMTEXT      NULL,
    resource_url     VARCHAR(500)    NULL,
    duration_seconds INT UNSIGNED    NOT NULL DEFAULT 0,
    sort_order       INT UNSIGNED    NOT NULL DEFAULT 1,
    is_preview       TINYINT(1)      NOT NULL DEFAULT 0,
    created_at       TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lessons_section_order (section_id, sort_order),
    CONSTRAINT fk_lessons_section
        FOREIGN KEY (section_id) REFERENCES sections (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Enrollments
-- ----------------------------------------------------------------------------
CREATE TABLE enrollments (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id       BIGINT UNSIGNED NOT NULL,
    course_id        BIGINT UNSIGNED NOT NULL,
    status           ENUM('ACTIVE', 'COMPLETED', 'DROPPED') NOT NULL DEFAULT 'ACTIVE',
    progress_percent DECIMAL(5, 2)   NOT NULL DEFAULT 0.00,
    last_lesson_id   BIGINT UNSIGNED NULL,
    enrolled_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at     TIMESTAMP       NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_enrollments_student_course (student_id, course_id),
    KEY idx_enrollments_course_status (course_id, status),
    KEY idx_enrollments_student_status (student_id, status),
    CONSTRAINT chk_enrollments_progress CHECK (progress_percent >= 0.00 AND progress_percent <= 100.00),
    CONSTRAINT fk_enrollments_student
        FOREIGN KEY (student_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_enrollments_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_enrollments_last_lesson
        FOREIGN KEY (last_lesson_id) REFERENCES lessons (id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Lesson Progress
-- ----------------------------------------------------------------------------
CREATE TABLE lesson_progress (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    enrollment_id         BIGINT UNSIGNED NOT NULL,
    lesson_id             BIGINT UNSIGNED NOT NULL,
    is_completed          TINYINT(1)      NOT NULL DEFAULT 0,
    last_position_seconds INT UNSIGNED    NOT NULL DEFAULT 0,
    time_spent_seconds    INT UNSIGNED    NOT NULL DEFAULT 0,
    completed_at          TIMESTAMP       NULL,
    last_accessed_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_progress_enrollment_lesson (enrollment_id, lesson_id),
    KEY idx_progress_lesson (lesson_id),
    CONSTRAINT fk_progress_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES enrollments (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_progress_lesson
        FOREIGN KEY (lesson_id) REFERENCES lessons (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. Quizzes
-- ----------------------------------------------------------------------------
CREATE TABLE quizzes (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id             BIGINT UNSIGNED NOT NULL,
    lesson_id             BIGINT UNSIGNED NULL,
    title                 VARCHAR(180)    NOT NULL,
    description           TEXT            NULL,
    time_limit_minutes    INT UNSIGNED    NOT NULL DEFAULT 15,
    passing_score_percent INT UNSIGNED    NOT NULL DEFAULT 70,
    max_attempts          INT UNSIGNED    NOT NULL DEFAULT 3,
    grading_mode          ENUM('STANDARD', 'PENALTY') NOT NULL DEFAULT 'STANDARD',
    created_at            TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_quizzes_course (course_id),
    KEY idx_quizzes_lesson (lesson_id),
    CONSTRAINT chk_quizzes_pass CHECK (passing_score_percent BETWEEN 1 AND 100),
    CONSTRAINT fk_quizzes_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_quizzes_lesson
        FOREIGN KEY (lesson_id) REFERENCES lessons (id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 10. Questions
-- ----------------------------------------------------------------------------
CREATE TABLE questions (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    quiz_id       BIGINT UNSIGNED NOT NULL,
    question_text TEXT            NOT NULL,
    points        INT UNSIGNED    NOT NULL DEFAULT 1,
    sort_order    INT UNSIGNED    NOT NULL DEFAULT 1,
    explanation   TEXT            NULL,
    PRIMARY KEY (id),
    KEY idx_questions_quiz_order (quiz_id, sort_order),
    CONSTRAINT fk_questions_quiz
        FOREIGN KEY (quiz_id) REFERENCES quizzes (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 11. Options
-- ----------------------------------------------------------------------------
CREATE TABLE options (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    question_id BIGINT UNSIGNED NOT NULL,
    option_text VARCHAR(500)    NOT NULL,
    is_correct  TINYINT(1)      NOT NULL DEFAULT 0,
    sort_order  INT UNSIGNED    NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    KEY idx_options_question_order (question_id, sort_order),
    CONSTRAINT fk_options_question
        FOREIGN KEY (question_id) REFERENCES questions (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 12. Quiz Attempts
-- ----------------------------------------------------------------------------
CREATE TABLE quiz_attempts (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    quiz_id      BIGINT UNSIGNED NOT NULL,
    student_id   BIGINT UNSIGNED NOT NULL,
    score_points DECIMAL(6, 2)   NOT NULL DEFAULT 0.00,
    total_points DECIMAL(6, 2)   NOT NULL DEFAULT 0.00,
    percentage   DECIMAL(5, 2)   NOT NULL DEFAULT 0.00,
    passed       TINYINT(1)      NOT NULL DEFAULT 0,
    answers_json TEXT            NULL,
    started_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_attempts_quiz_student (quiz_id, student_id),
    KEY idx_attempts_student (student_id),
    CONSTRAINT fk_attempts_quiz
        FOREIGN KEY (quiz_id) REFERENCES quizzes (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_attempts_student
        FOREIGN KEY (student_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 13. Assignments
-- ----------------------------------------------------------------------------
CREATE TABLE assignments (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id    BIGINT UNSIGNED NOT NULL,
    title        VARCHAR(180)    NOT NULL,
    instructions TEXT            NOT NULL,
    max_points   INT UNSIGNED    NOT NULL DEFAULT 100,
    due_at       TIMESTAMP       NULL,
    created_at   TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_assignments_course (course_id),
    CONSTRAINT fk_assignments_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 14. Submissions
-- ----------------------------------------------------------------------------
CREATE TABLE submissions (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    assignment_id   BIGINT UNSIGNED NOT NULL,
    student_id      BIGINT UNSIGNED NOT NULL,
    submission_text TEXT            NOT NULL,
    attachment_url  VARCHAR(500)    NULL,
    score           INT UNSIGNED    NULL,
    feedback        TEXT            NULL,
    status          ENUM('SUBMITTED', 'GRADED', 'RETURNED') NOT NULL DEFAULT 'SUBMITTED',
    graded_by       BIGINT UNSIGNED NULL,
    submitted_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    graded_at       TIMESTAMP       NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_submissions_assignment_student (assignment_id, student_id),
    KEY idx_submissions_student (student_id),
    KEY idx_submissions_status (status),
    CONSTRAINT fk_submissions_assignment
        FOREIGN KEY (assignment_id) REFERENCES assignments (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_submissions_student
        FOREIGN KEY (student_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_submissions_grader
        FOREIGN KEY (graded_by) REFERENCES users (id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 15. Reviews
-- ----------------------------------------------------------------------------
CREATE TABLE reviews (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id  BIGINT UNSIGNED NOT NULL,
    student_id BIGINT UNSIGNED NOT NULL,
    rating     TINYINT UNSIGNED NOT NULL,
    title      VARCHAR(150)    NULL,
    comment    TEXT            NOT NULL,
    created_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_reviews_course_student (course_id, student_id),
    KEY idx_reviews_course_rating (course_id, rating),
    CONSTRAINT chk_reviews_rating CHECK (rating BETWEEN 1 AND 5),
    CONSTRAINT fk_reviews_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_reviews_student
        FOREIGN KEY (student_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 16. Wishlist
-- ----------------------------------------------------------------------------
CREATE TABLE wishlist (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    course_id  BIGINT UNSIGNED NOT NULL,
    created_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wishlist_user_course (user_id, course_id),
    KEY idx_wishlist_course (course_id),
    CONSTRAINT fk_wishlist_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_wishlist_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 17. Notifications
-- ----------------------------------------------------------------------------
CREATE TABLE notifications (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    title      VARCHAR(180)    NOT NULL,
    message    TEXT            NOT NULL,
    type       ENUM('ENROLLMENT', 'GRADE', 'COURSE', 'BADGE', 'DISCUSSION', 'SYSTEM') NOT NULL DEFAULT 'SYSTEM',
    target_url VARCHAR(500)    NULL,
    is_read    TINYINT(1)      NOT NULL DEFAULT 0,
    created_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_notifications_user_read (user_id, is_read, created_at),
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 18. Discussions
-- ----------------------------------------------------------------------------
CREATE TABLE discussions (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id   BIGINT UNSIGNED NOT NULL,
    author_id   BIGINT UNSIGNED NOT NULL,
    title       VARCHAR(200)    NOT NULL,
    body        TEXT            NOT NULL,
    is_resolved TINYINT(1)      NOT NULL DEFAULT 0,
    is_pinned   TINYINT(1)      NOT NULL DEFAULT 0,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_discussions_course_created (course_id, is_pinned, created_at),
    CONSTRAINT fk_discussions_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_discussions_author
        FOREIGN KEY (author_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 19. Replies
-- ----------------------------------------------------------------------------
CREATE TABLE replies (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    discussion_id BIGINT UNSIGNED NOT NULL,
    author_id     BIGINT UNSIGNED NOT NULL,
    body          TEXT            NOT NULL,
    is_accepted   TINYINT(1)      NOT NULL DEFAULT 0,
    created_at    TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_replies_discussion (discussion_id, created_at),
    CONSTRAINT fk_replies_discussion
        FOREIGN KEY (discussion_id) REFERENCES discussions (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_replies_author
        FOREIGN KEY (author_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 20. Certificates
-- ----------------------------------------------------------------------------
CREATE TABLE certificates (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    student_id       BIGINT UNSIGNED NOT NULL,
    course_id        BIGINT UNSIGNED NOT NULL,
    certificate_code VARCHAR(64)     NOT NULL,
    issued_at        TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_certificates_code (certificate_code),
    UNIQUE KEY uk_certificates_student_course (student_id, course_id),
    CONSTRAINT fk_certificates_student
        FOREIGN KEY (student_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_certificates_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 21. Badges
-- ----------------------------------------------------------------------------
CREATE TABLE badges (
    id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    code               VARCHAR(64)     NOT NULL,
    name               VARCHAR(100)    NOT NULL,
    description        VARCHAR(255)    NOT NULL,
    icon_class         VARCHAR(64)     NOT NULL,
    criteria_type      ENUM('COURSES_COMPLETED', 'STREAK_DAYS', 'QUIZ_ACE', 'DISCUSSIONS_POSTED') NOT NULL,
    criteria_threshold INT UNSIGNED    NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uk_badges_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 22. User Badges
-- ----------------------------------------------------------------------------
CREATE TABLE user_badges (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    badge_id   BIGINT UNSIGNED NOT NULL,
    awarded_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_badges (user_id, badge_id),
    CONSTRAINT fk_user_badges_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_user_badges_badge
        FOREIGN KEY (badge_id) REFERENCES badges (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 23. Password Resets
-- ----------------------------------------------------------------------------
CREATE TABLE password_resets (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id    BIGINT UNSIGNED NOT NULL,
    token_hash VARCHAR(128)    NOT NULL,
    expires_at TIMESTAMP       NOT NULL,
    is_used    TINYINT(1)      NOT NULL DEFAULT 0,
    created_at TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_password_resets_token (token_hash),
    KEY idx_password_resets_user_exp (user_id, expires_at),
    CONSTRAINT fk_password_resets_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 24. Remember-Me Tokens
-- ----------------------------------------------------------------------------
CREATE TABLE remember_tokens (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id        BIGINT UNSIGNED NOT NULL,
    selector       VARCHAR(64)     NOT NULL,
    validator_hash VARCHAR(128)    NOT NULL,
    expires_at     TIMESTAMP       NOT NULL,
    created_at     TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_remember_selector (selector),
    KEY idx_remember_user_exp (user_id, expires_at),
    CONSTRAINT fk_remember_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 25. Study Logs (Daily Study Time & Streak Analytics)
-- ----------------------------------------------------------------------------
CREATE TABLE study_logs (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id         BIGINT UNSIGNED NOT NULL,
    course_id       BIGINT UNSIGNED NOT NULL,
    study_date      DATE            NOT NULL,
    minutes_studied INT UNSIGNED    NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_study_logs_user_course_date (user_id, course_id, study_date),
    KEY idx_study_logs_user_date (user_id, study_date),
    CONSTRAINT fk_study_logs_user
        FOREIGN KEY (user_id) REFERENCES users (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_study_logs_course
        FOREIGN KEY (course_id) REFERENCES courses (id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
