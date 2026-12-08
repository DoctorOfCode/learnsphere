# LearnSphere — Test Plan & Verification Report

## 1. Execution Summary

* **Automated Suite Executed:** `mvn -B test` under JDK 21 (targeting Java 17 bytecode)
  * **Unit & H2 Integration Result:** **50 / 50 tests passed** (`0` failures, `0` errors, `0` skipped)
  * **Service Layer (`com.learnsphere.service`) JaCoCo Coverage:** **80.1% line coverage** (`864/1079`), **76.0% instruction coverage** (`3880/5107`)
* **YouTube Seed Link Check Executed:** `python scripts/check_seed_videos.py`
  * **Result:** **15 / 15 YouTube video & channel search links returned HTTP 200**, `0` failures.
* **Live Tomcat 10.1 + MySQL 8 + Browser E2E:** **Not run** in this environment (execute via `cp .env.example .env && docker compose up --build`).

---

## 2. Automated Unit & H2 DAO Test Cases (Executed)

| Test ID | Test Case | Input | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| TC-01 | `AuthServiceTest.registersStudentAndRejectsAdminEscalation` | `new@learnsphere.dev`, valid password, `RoleType.ADMIN` | Creates `STUDENT` and dispatches welcome notification | Passed |
| TC-02 | `AuthServiceTest.rejectsDuplicateEmailOnRegistration` | Existing email `dup@learnsphere.dev` | Throws `ValidationException` | Passed |
| TC-03 | `AuthServiceTest.authenticatesValidUserAndBlocksWrongPasswordOrInactiveUser` | Valid vs wrong password & `active=false` | Returns user on match; throws `401`/`403` otherwise | Passed |
| TC-04 | `AuthServiceTest.rotatesRememberMeAndCompletesPasswordReset` | Remember-me token & valid reset token | Rotates remember token, updates password hash, marks token used | Passed |
| TC-05 | `AuthAndLearningExtendedTest.coversProfileUpdatesPasswordChangeResetInitiationAndAdminOps` | Profile edit, password change, reset init, role/active toggles | Persists updates via DAOs | Passed |
| TC-06 | `EnrollmentServiceTest.enrollsStudentAndReleasesSeatOnRollback` | `maxSeats=1`, DB rollback then retry | Releases reserved seat on rollback; succeeds on retry | Passed |
| TC-07 | `EnrollmentServiceTest.rejectsDraftOrDuplicateEnrollment` | `DRAFT` course & duplicate learner | Throws `EnrollmentException` | Passed |
| TC-08 | `EnrollmentServiceTest.preventsRaceConditionUnderConcurrentSeatReservations` | 25 threads competing for 5 seats | Exactly 5 succeed; 0 oversubscriptions | Passed |
| TC-09 | `QuizServiceTest.gradesStandardAndPenaltyQuizzesAccurately` | 1 right / 1 wrong in `STANDARD` & `PENALTY` | `50.0%` standard, `37.5%` penalty | Passed |
| TC-10 | `QuizServiceTest.enforcesMaxAttemptsAndServerSideQuizTimer` | Null `startedAt`, expired timer, attempt limit exceeded | Throws `ValidationException` in all 3 cases | Passed |
| TC-11 | `QuizServiceTest.blocksCrossCourseQuizOrQuestionModificationByOtherInstructor` | Non-owner `createQuiz` & mismatched `courseId`/`quizId` `addQuestion` | Throws `403 AuthenticationException` | Passed |
| TC-12 | `LearningServiceTest.issuesCertificateAutomaticallyWhenLastLessonCompleted` | Final lesson completion (`4/4`) + `600s` | Progress `100.00%`, logs 10m study, issues certificate | Passed |
| TC-13 | `LearningServiceTest.rejectsCrossCourseLessonProgressForgery` | `lessonId=99` not in `courseId=1` | Throws `403 EnrollmentException` without writing progress | Passed |
| TC-14 | `LearningServiceTest.loadsPlayerContextWithPrevNextNavigationAndCompletionState` | Course with 3 lessons, `lastLessonId=2` | Active `2`, prev `1`, next `3`, completed `1/3` | Passed |
| TC-15 | `GamificationServiceTest.incrementsConsecutiveStreakAndResetsAfterGap` | Consecutive study day & 3-day gap | Increments to 7, awards badge, resets to 1 after gap | Passed |
| TC-16 | `GamificationServiceTest.ordersLeaderboardByCurrentThenLongestStreak` | Alex (4/10) vs Maya (7/7) | Maya `#1`, Alex `#2` | Passed |
| TC-17 | `RecommendationServiceTest.ranksMatchingCategoryAndCoEnrolledCoursesHighestAndExcludesEnrolled` | Enrolled Course 1, peer co-enrolled Course 2 | Excludes Course 1, ranks Course 2 `#1` | Passed |
| TC-18 | `CertificateServiceTest.issuesCertificateAndGeneratesValidOpenPdfBytes` | 100% completion; owner vs stranger | Valid `%PDF-` bytes for owner; `403` for stranger | Passed |
| TC-19 | `CertificateServiceTest.rejectsCertificateWhenCourseIncomplete` | 40% completion | Throws `ValidationException` | Passed |
| TC-20 | `CourseServiceTest.createsUpdatesAndCachesCourseWithCurriculum` | CRUD, cache hit, non-owner draft/edit checks | Caches curriculum, blocks intruder (`404`/`403`) | Passed |
| TC-21 | `AssignmentServiceTest.submitsAndGradesAssignmentWithOwnershipValidation` | Submit, unauthorized grader, invalid score `120`, valid `95` | Enforces ownership and bounds | Passed |
| TC-22 | `DiscussionServiceTest.postsThreadReplyAndAcceptsAnswerAndBlocksDraftCourses` | Draft thread attempt, published thread, reply, accept | Blocks draft course; accepts reply on published course | Passed |
| TC-23 | `ReviewServiceTest.enforcesEnrollmentAndRatingBounds` | Unenrolled review, rating `6`, valid rating `5` | Rejects unenrolled & invalid bounds; saves & invalidates cache | Passed |
| TC-24 | `ExportServiceTest.exportsCsvForOwnerAndRejectsUnauthorizedInstructor` | Owner vs other instructor | Outputs CSV headers for owner; throws `403` for stranger | Passed |
| TC-25 | `DashboardAndSupportServicesTest.buildsStudentAndAdminDashboardsAndSupportsWishlistAndNotifications` | Student/admin snapshots, wishlist toggle, notifications | Populates timelines/KPIs and toggles state | Passed |
| TC-26 | `ConcurrencyServicesTest` (3 cases) | `BlockingQueue` notification batch, `CacheManager`, `MaintenanceScheduler` | Dispatches async batch & shuts down cleanly | Passed |
| TC-27 | `SecurityHardeningTest` (3 cases) | Open-redirect paths, `RateLimiter`, tab/space CSV formulas | Rejects `/\evil.com` & `//evil.com`, limits at 3 req, quotes `=CMD()` | Passed |
| TC-28 | Utility Tests (`LruCacheTest`, `ValidationUtilTest`, `HtmlUtilsTest`, `PasswordUtilTest`, `CsvExportUtilTest`, `YouTubeUtilTest` — 15 cases) | Eviction, TTL, XSS payloads, jBCrypt, CSV, YouTube links | All utility invariants verified | Passed |
| TC-29 | H2 DAO Integration Tests (`JdbcUserDAOTest`, `JdbcCourseDAOTest`, `JdbcEnrollmentDAOTest`, `JdbcAssessmentDAOTest` — 4 cases) | H2 `MODE=MySQL` schema + CRUD + transaction rollback | Persists records and rolls back full-seat enrollment | Passed |

---

## 3. End-to-End Tomcat / MySQL / Browser Cases (Not Run)

Run these against a live container stack (`cp .env.example .env && docker compose up --build`):

| Test ID | Flow | Steps | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| E2E-01 | Full Student Journey | Register/login -> browse `/catalog` -> enroll -> complete lessons in `/learn` -> submit quiz & assignment -> download PDF at `/certificates` | All JSPs compile via Jasper; MySQL 8 commits progress & certificate; PDF downloads | Not run |
| E2E-02 | Full Instructor Journey | Login as `marcus@learnsphere.dev` -> create course, section, lesson, quiz & question in `/instructor/course-builder` -> grade in `/instructor/submissions` -> export CSV | Course publishes, quiz saves questions, grade notifies student, CSV downloads | Not run |
| E2E-03 | Full Admin Journey | Login as `admin@learnsphere.dev` -> inspect Chart.js graphs -> change user role / suspend user -> moderate course | Charts render, role/status persists in MySQL 8 | Not run |
| E2E-04 | Filter Chain & Error Pages | Visit protected route unauthenticated, submit invalid CSRF, request `/nonexistent`, exceed `/login` rate limit | Redirects to `/login?next=...`, returns `403`, renders friendly `404`, returns `429` | Not run |
