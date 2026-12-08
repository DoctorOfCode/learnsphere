-- ============================================================================
-- LearnSphere LMS — Realistic Demo Seed Data
-- ============================================================================
-- Demo Password for ALL seeded accounts: LearnSphere@2026
-- Verified jBCrypt hash ($2a$10$): $2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6
-- ============================================================================

USE learnsphere;

-- ============================================================================
-- seed_videos: Centralized YouTube video & creator channel search links
-- ============================================================================
SET @vid_java_mosh           = 'https://www.youtube.com/watch?v=eIrMbAQSU34'; -- // verify link (Programming with Mosh - Java Tutorial for Beginners)
SET @vid_java_telusko_jdbc   = 'https://www.youtube.com/@Telusko/search?query=JDBC%20MySQL%20Tutorial'; -- // verify link (Telusko channel search)
SET @vid_java_apnacollege    = 'https://www.youtube.com/@ApnaCollegeOfficial/search?query=Java%20OOP'; -- // verify link (Apna College channel search)
SET @vid_python_mosh         = 'https://www.youtube.com/watch?v=_uQrJ0TkZlc'; -- // verify link (Programming with Mosh - Python Full Course)
SET @vid_python_fcc          = 'https://www.youtube.com/watch?v=rfscVS0vtbw'; -- // verify link (freeCodeCamp.org - Learn Python Full Course)
SET @vid_html_css_fcc        = 'https://www.youtube.com/watch?v=mU6anWqZJcc'; -- // verify link (freeCodeCamp.org - HTML5 and CSS3 Full Course)
SET @vid_css_traversy        = 'https://www.youtube.com/@TraversyMedia/search?query=CSS%20Grid%20Flexbox'; -- // verify link (Traversy Media channel search)
SET @vid_web_codewithharry   = 'https://www.youtube.com/@CodeWithHarry/search?query=Web%20Development'; -- // verify link (CodeWithHarry channel search)
SET @vid_js_fcc              = 'https://www.youtube.com/watch?v=PkZNo7MFNFg'; -- // verify link (freeCodeCamp.org - Learn JavaScript Full Course)
SET @vid_js_traversy         = 'https://www.youtube.com/@TraversyMedia/search?query=Async%20JavaScript%20Fetch%20API'; -- // verify link (Traversy Media channel search)
SET @vid_sql_fcc             = 'https://www.youtube.com/watch?v=HXV3zeQKqGY'; -- // verify link (freeCodeCamp.org - SQL Full Database Course)
SET @vid_datascience_fcc     = 'https://www.youtube.com/watch?v=ua-CiDNNj30'; -- // verify link (freeCodeCamp.org - Learn Data Science Full Course)
SET @vid_docker_fcc          = 'https://www.youtube.com/watch?v=fqMOX6JJhGo'; -- // verify link (freeCodeCamp.org - Docker Tutorial for Beginners)
SET @vid_git_fcc             = 'https://www.youtube.com/watch?v=RGOj5yH7evk'; -- // verify link (freeCodeCamp.org - Git and GitHub Crash Course)
SET @vid_uiux_fcc            = 'https://www.youtube.com/watch?v=c9Wg6Cb_YlU'; -- // verify link (freeCodeCamp.org - UI UX Design Tutorial in Figma)

-- ----------------------------------------------------------------------------
-- 1. Roles
-- ----------------------------------------------------------------------------
INSERT INTO roles (id, name, description) VALUES
(1, 'ADMIN',      'Platform administrator with full system, user, and catalog oversight'),
(2, 'INSTRUCTOR', 'Course author capable of building curricula, quizzes, and grading submissions'),
(3, 'STUDENT',    'Learner able to enroll in courses, take assessments, and earn certificates');

-- ----------------------------------------------------------------------------
-- 2. Users (Password: LearnSphere@2026)
-- ----------------------------------------------------------------------------
INSERT INTO users (id, role_id, full_name, email, password_hash, avatar_url, headline, bio, current_streak, longest_streak, last_study_date, is_active) VALUES
(1, 1, 'Elena Vance',   'admin@learnsphere.dev',  '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Platform Director & Systems Architect', 'Overseeing LearnSphere infrastructure, curriculum quality, and community governance.', 0, 0, NULL, 1),
(2, 2, 'Marcus Chen',   'marcus@learnsphere.dev', '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Principal Java & Web Systems Engineer', '12+ years building high-throughput JVM backends and modern frontend applications.', 5, 14, CURDATE(), 1),
(3, 2, 'Priya Nair',    'priya@learnsphere.dev',  '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Lead Data Scientist & SQL Educator', 'Specializes in relational database modeling, Python automation, and analytical pipelines.', 4, 11, CURDATE(), 1),
(4, 2, 'David Brooks',  'david@learnsphere.dev',  '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Cloud & DevOps Staff Engineer', 'Container orchestration, CI/CD automation, and production observability mentor.', 3, 9, CURDATE(), 1),
(5, 2, 'Sofia Alvarez', 'sofia@learnsphere.dev',  '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Staff Product Designer & UI Architect', 'Design systems, accessible interfaces, and responsive frontend craftsmanship.', 6, 15, CURDATE(), 1),
(6, 3, 'Alex Rivera',   'alex@learnsphere.dev',   '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Full-Stack Engineering Learner', 'Focused on Java backend engineering, SQL mastery, and container deployments.', 7, 12, CURDATE(), 1),
(7, 3, 'Maya Patel',    'maya@learnsphere.dev',   '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Aspiring Data & Backend Developer', 'Exploring Python, MySQL, and statistical analysis.', 4, 9, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 1),
(8, 3, 'Liam OConnor',  'liam@learnsphere.dev',   '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Frontend & Product Design Student', 'Passionate about accessible HTML/CSS, Figma systems, and modern JavaScript.', 3, 6, CURDATE(), 1),
(9, 3, 'Zara Khan',     'zara@learnsphere.dev',   '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Cloud Infrastructure Enthusiast', 'Learning Docker, Git workflows, and Linux automation.', 2, 5, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 1),
(10,3, 'Noah Kim',      'noah@learnsphere.dev',   '$2a$10$U2iqBYYiopb0MES.4N0.HuRrFvN3u6nad3D/VIdpqXHtJsKa0w8M6', NULL, 'Software Engineering Apprentice', 'Building foundational Java and SQL skills.', 1, 4, CURDATE(), 1);

-- ----------------------------------------------------------------------------
-- 3. Categories
-- ----------------------------------------------------------------------------
INSERT INTO categories (id, name, slug, icon_class, description) VALUES
(1, 'Programming',     'programming',     'bi-cpu',         'Core programming languages, object-oriented design, and backend systems.'),
(2, 'Web Development', 'web-development', 'bi-code-slash',  'HTML5, CSS3, modern JavaScript, and responsive full-stack web engineering.'),
(3, 'Data Science',    'data-science',    'bi-bar-chart',   'SQL databases, exploratory data analysis, and statistical reasoning.'),
(4, 'DevOps',          'devops',          'bi-hdd-network', 'Git workflows, Docker containers, CI/CD pipelines, and cloud operations.'),
(5, 'Design',          'design',          'bi-palette',     'User experience research, wireframing, prototyping, and UI design systems.');

-- ----------------------------------------------------------------------------
-- 4. Courses (8 Published Courses across 5 Categories)
-- ----------------------------------------------------------------------------
INSERT INTO courses (id, instructor_id, category_id, title, slug, subtitle, description, learning_outcomes, level, status, thumbnail_url, duration_minutes, price, max_seats, language) VALUES
(1, 2, 1,
 'Java 17 & JDBC Systems Engineering',
 'java-17-jdbc-systems',
 'Master object-oriented architecture, concurrent programming, and raw JDBC persistence with MySQL 8.',
 'A rigorous, hands-on engineering course taking you from Java 17 fundamentals and object-oriented design patterns through production JDBC connection pooling, transaction management, and thread-safe concurrency primitives.',
 'Design polymorphic domain models and custom exception hierarchies\nWrite SQL-injection-safe JDBC DAOs with PreparedStatements and transactions\nBuild thread-safe caches and producer-consumer queues with ExecutorService\nPackage and deploy Jakarta Servlet applications on Tomcat 10.1',
 'INTERMEDIATE', 'PUBLISHED', '/assets/images/courses/java-systems.svg', 340, 0.00, 250, 'English'),

(2, 3, 1,
 'Python Programming: Fundamentals to Automation',
 'python-fundamentals-automation',
 'Build rock-solid Python foundations, clean data structures, and practical automation scripts.',
 'Designed for new and transitioning programmers, this course covers Python syntax, control flow, modular functions, file automation, and object-oriented design with practical exercises.',
 'Write clean, idiomatic Python 3 scripts and CLI utilities\nModel domain data using lists, dictionaries, sets, and classes\nAutomate file parsing, CSV reporting, and API consumption\nDebug and unit-test Python modules confidently',
 'BEGINNER', 'PUBLISHED', '/assets/images/courses/python-core.svg', 390, 0.00, 300, 'English'),

(3, 5, 2,
 'Modern HTML5, CSS3 & Responsive UI Architecture',
 'modern-html5-css3-responsive-ui',
 'Craft accessible, mobile-first web interfaces with semantic HTML5, Flexbox, and CSS Grid.',
 'Learn how real-world design systems translate into clean semantic markup and fluid responsive layouts across mobile, tablet, and desktop viewports.',
 'Structure accessible documents using semantic HTML5 landmarks and ARIA\nBuild complex page layouts with CSS Grid and Flexbox\nImplement custom properties for seamless light and dark themes\nAudit contrast, keyboard navigation, and mobile responsiveness',
 'BEGINNER', 'PUBLISHED', '/assets/images/courses/html-css-ui.svg', 310, 0.00, 400, 'English'),

(4, 2, 2,
 'JavaScript ES6+ & Asynchronous Web Applications',
 'javascript-es6-async-web-apps',
 'Deep dive into DOM engineering, closures, Fetch API, and modular vanilla JavaScript.',
 'Go beyond surface-level scripting to build interactive single-page behaviors, live search debouncing, accessible modals, and asynchronous state updates without framework bloat.',
 'Master ES6+ syntax, closures, higher-order array methods, and modules\nHandle Promises, async/await, and Fetch API error states cleanly\nBuild accessible interactive UI widgets and live AJAX search\nStructure maintainable vanilla JS architectures for server-rendered apps',
 'INTERMEDIATE', 'PUBLISHED', '/assets/images/courses/js-async.svg', 260, 29.00, 200, 'English'),

(5, 3, 3,
 'SQL & Relational Database Design with MySQL 8',
 'sql-relational-database-mysql8',
 'Normalize schemas to 3NF, write analytical joins, and tune indexes for high-throughput queries.',
 'Understand relational theory and practical MySQL 8 administration: from ER modeling and foreign-key integrity to window functions, composite indexes, and query optimization.',
 'Translate business requirements into 3NF entity-relationship diagrams\nWrite multi-table joins, aggregations, CTEs, and subqueries\nDesign composite and full-text indexes for fast catalog searches\nEnforce referential integrity with constraints and transactions',
 'BEGINNER', 'PUBLISHED', '/assets/images/courses/sql-mysql.svg', 280, 0.00, 350, 'English'),

(6, 3, 3,
 'Applied Data Science & Exploratory Analytics',
 'applied-data-science-analytics',
 'Turn raw datasets into actionable insights using statistical thinking and reproducible notebooks.',
 'Explore the complete data science workflow: data cleaning, exploratory visualization, correlation analysis, and communicating findings clearly to engineering and product teams.',
 'Clean messy tabular datasets and handle missing values systematically\nCompute summary statistics, distributions, and cohort metrics\nVisualize trends effectively with multi-series charts\nDesign reproducible analytical workflows from raw CSV to insight',
 'INTERMEDIATE', 'PUBLISHED', '/assets/images/courses/data-science.svg', 320, 39.00, 180, 'English'),

(7, 4, 4,
 'Docker, Git & Production CI/CD Workflows',
 'docker-git-production-cicd',
 'Containerize web applications, manage multi-service stacks with Compose, and automate testing.',
 'Learn modern software delivery from clean Git branching and commit hygiene to multi-stage Dockerfiles, Tomcat + MySQL orchestration, and GitHub Actions CI pipelines.',
 'Collaborate cleanly with feature branches and conventional commits\nWrite optimized multi-stage Dockerfiles for Java and web services\nOrchestrate multi-container stacks using Docker Compose and healthchecks\nAutomate Maven builds and test suites in GitHub Actions',
 'INTERMEDIATE', 'PUBLISHED', '/assets/images/courses/devops-docker.svg', 240, 49.00, 150, 'English'),

(8, 5, 5,
 'Product UI/UX Design & Wireframing in Figma',
 'product-ui-ux-design-figma',
 'Design intuitive user journeys, interactive wireframes, and cohesive component libraries.',
 'Master the end-to-end product design process: user flows, information architecture, typography hierarchy, color tokens, and developer-ready Figma specifications.',
 'Conduct lightweight user flow mapping and wireframe exploration\nEstablish typographic scales, spacing grids, and accessible color palettes\nBuild reusable component variants and interactive prototypes in Figma\nDeliver clean, responsive design specs ready for engineering handoff',
 'BEGINNER', 'PUBLISHED', '/assets/images/courses/uiux-figma.svg', 210, 0.00, 300, 'English');

-- ----------------------------------------------------------------------------
-- 5. Sections (2-3 per course)
-- ----------------------------------------------------------------------------
INSERT INTO sections (id, course_id, title, sort_order) VALUES
(1,  1, 'Core Java & Object-Oriented Foundations', 1),
(2,  1, 'JDBC Persistence, Pooling & Concurrency',   2),
(3,  2, 'Python Language Essentials',                1),
(4,  2, 'Functions, Data Structures & Automation',   2),
(5,  3, 'Semantic HTML5 & Accessibility',            1),
(6,  3, 'Responsive Layouts with Flexbox & Grid',    2),
(7,  4, 'Modern JavaScript Foundations',             1),
(8,  4, 'DOM Engineering & Async Fetch Workflows',   2),
(9,  5, 'Relational Modeling & 3NF Normalization',   1),
(10, 5, 'Analytical SQL Queries & Indexing',         2),
(11, 6, 'Data Wrangling & Exploratory Analysis',     1),
(12, 6, 'Visualization & Statistical Storytelling',  2),
(13, 7, 'Git Collaboration & Branching Workflows',   1),
(14, 7, 'Docker Containers, Compose & CI/CD',        2),
(15, 8, 'UX Foundations & Wireframing',              1),
(16, 8, 'Visual Systems & Figma Prototyping',        2);

-- ----------------------------------------------------------------------------
-- 6. Lessons (referencing @vid_* variables from seed_videos)
-- ----------------------------------------------------------------------------
INSERT INTO lessons (id, section_id, title, lesson_type, video_url, content_body, resource_url, duration_seconds, sort_order, is_preview) VALUES
-- Course 1: Java 17 & JDBC Systems Engineering
(1,  1, 'Java 17 Fundamentals & Type System',           'VIDEO', @vid_java_mosh,        'Complete walkthrough of JVM execution, primitive vs reference types, control flow, and clean method design.', 'https://docs.oracle.com/en/java/javase/17/', 5400, 1, 1),
(2,  1, 'OOP Inheritance, Polymorphism & Interfaces',   'VIDEO', @vid_java_apnacollege, 'Designing abstract base classes, behavioral interfaces, and clean package boundaries.', NULL, 2400, 2, 0),
(3,  2, 'Raw JDBC, PreparedStatements & HikariCP',      'VIDEO', @vid_java_telusko_jdbc,'Connecting safely to MySQL 8 using try-with-resources, parameter binding, and connection pooling.', NULL, 2700, 1, 0),
(4,  2, 'Architecture Notes: Transactions & Threading', 'TEXT',  NULL, '# Transactions & Thread Safety in LearnSphere\n\nAlways wrap multi-table mutations (such as enrollment creation + notification insertion) inside explicit `conn.setAutoCommit(false)` boundaries with `commit()` and `rollback()`.\n\nFor seat reservation counters, pair an in-memory `AtomicInteger` guard with row-level database locks (`SELECT ... FOR UPDATE`) to prevent race conditions under concurrent enrollments.', NULL, 900, 2, 0),

-- Course 2: Python Programming
(5,  3, 'Python Core Syntax & Control Structures',      'VIDEO', @vid_python_mosh,      'Variables, strings, loops, functions, and Pythonic problem solving from scratch.', NULL, 4800, 1, 1),
(6,  4, 'Data Structures, Files & Automation Scripts',  'VIDEO', @vid_python_fcc,       'Dictionaries, tuples, exception handling, and building reusable automation scripts.', NULL, 3600, 1, 0),
(7,  4, 'Automation Lab Checklist & Reference Guide',   'TEXT',  NULL, '# Python Automation Lab\n\nPractice writing a script that parses CSV gradebooks, validates numeric ranges, and emits a summary report using Python standard library `csv` and `pathlib`.', NULL, 600, 2, 0),

-- Course 3: Modern HTML5 & CSS3
(8,  5, 'Semantic HTML5 Document Structure',            'VIDEO', @vid_html_css_fcc,     'Building accessible page landmarks, forms, and typography with pure HTML5 and CSS3.', NULL, 4200, 1, 1),
(9,  6, 'CSS Grid, Flexbox & Responsive Breakpoints',   'VIDEO', @vid_css_traversy,     'Layout architecture for cards, sticky navbars, and dashboard sidebars across screen sizes.', NULL, 2400, 1, 0),
(10, 6, 'Modern Web Layout Reference & Practice Notes', 'VIDEO', @vid_web_codewithharry,'Practical walkthrough of responsive forms, spacing tokens, and dark-mode CSS variables.', NULL, 1800, 2, 0),

-- Course 4: JavaScript ES6+
(11, 7, 'JavaScript Core: Scope, Closures & Arrays',    'VIDEO', @vid_js_fcc,           'Deep dive into JavaScript fundamentals, functional array pipelines, and ES6 syntax.', NULL, 4500, 1, 1),
(12, 8, 'Async/Await, Fetch API & Live Search UI',      'VIDEO', @vid_js_traversy,      'Consuming REST JSON endpoints cleanly with abortable requests, debouncing, and toast feedback.', NULL, 2100, 1, 0),

-- Course 5: SQL & MySQL 8
(13, 9, 'Relational Tables, Keys & 3NF Modeling',       'VIDEO', @vid_sql_fcc,          'Designing normalized schemas, primary/foreign keys, and join queries in SQL.', NULL, 4200, 1, 1),
(14, 10,'Indexing & Query Plan Optimization Notes',     'TEXT',  NULL, '# MySQL 8 Indexing Strategy\n\n- Place high-selectivity equality columns first in composite indexes (`(category_id, status)`).\n- Use `FULLTEXT` indexes for catalog keyword matching.\n- Inspect execution plans with `EXPLAIN ANALYZE` before shipping schema changes.', NULL, 900, 1, 0),

-- Course 6: Applied Data Science
(15, 11,'Exploratory Data Science Foundations',         'VIDEO', @vid_datascience_fcc,  'End-to-end introduction to data cleaning, statistical exploration, and visual storytelling.', NULL, 4800, 1, 1),
(16, 12,'Study Analytics & Metric Design Guide',        'TEXT',  NULL, '# Designing Learning Analytics Metrics\n\nFocus on actionable leading indicators: active learning streak days, weekly study minutes, quiz pass rates, and module completion velocity.', NULL, 750, 1, 0),

-- Course 7: Docker, Git & CI/CD
(17, 13,'Git Branching, Rebasing & Team Workflows',     'VIDEO', @vid_git_fcc,          'Conventional commits, pull requests, conflict resolution, and clean repository history.', NULL, 3000, 1, 1),
(18, 14,'Docker Images, Volumes & Compose Stacks',      'VIDEO', @vid_docker_fcc,       'Building reproducible containers and running multi-container web + database environments.', NULL, 4200, 1, 0),

-- Course 8: UI/UX Design in Figma
(19, 15,'User Flows, Wireframes & Visual Hierarchy',    'VIDEO', @vid_uiux_fcc,         'From low-fidelity wireframes to polished interactive mockups in Figma.', NULL, 3600, 1, 1),
(20, 16,'Design Token & Accessibility Checklist',       'TEXT',  NULL, '# Accessible UI Token Checklist\n\n1. Maintain >= 4.5:1 text contrast in both light and dark modes.\n2. Provide visible `:focus-visible` outlines for keyboard users.\n3. Never convey status by color alone; pair icons and labels.', NULL, 600, 1, 0);

-- ----------------------------------------------------------------------------
-- 7. Quizzes, Questions & Options
-- ----------------------------------------------------------------------------
INSERT INTO quizzes (id, course_id, lesson_id, title, description, time_limit_minutes, passing_score_percent, max_attempts, grading_mode) VALUES
(1, 1, 4, 'Java 17 & JDBC Mastery Check',       'Validate your understanding of OOP contracts, JDBC safety, and concurrency.', 15, 70, 3, 'STANDARD'),
(2, 2, 7, 'Python Foundations Assessment',      'Check your command of Python data structures, loops, and functions.',          10, 70, 3, 'STANDARD'),
(3, 5, 14,'SQL & 3NF Architecture Checkpoint',  'Test normalization rules, foreign-key actions, and indexing decisions.',        12, 70, 3, 'PENALTY');

INSERT INTO questions (id, quiz_id, question_text, points, sort_order, explanation) VALUES
(1, 1, 'Which JDBC construct safely prevents SQL injection when binding user input?', 2, 1, 'PreparedStatement separates SQL compilation from bound parameter values.'),
(2, 1, 'Which Java collection provides an O(1) LRU eviction policy when configured with accessOrder=true?', 2, 2, 'LinkedHashMap supports access-order iteration and removeEldestEntry overrides.'),
(3, 1, 'Why should ExecutorService pools be shut down in ServletContextListener.contextDestroyed?', 2, 3, 'Graceful shutdown prevents thread leaks and allows Tomcat undeploy/restart cleanly.'),
(4, 2, 'Which Python data structure guarantees unique elements and O(1) average membership lookup?', 2, 1, 'Sets use hash tables to store unique elements with constant-time average lookup.'),
(5, 2, 'What does the `with open(...)` context manager guarantee in Python?', 2, 2, 'It guarantees the file descriptor is closed automatically even if an exception occurs.'),
(6, 3, 'Which normal form eliminates transitive dependencies between non-key attributes?', 2, 1, 'Third Normal Form (3NF) requires that non-key attributes depend only on the primary key.'),
(7, 3, 'Which ON DELETE action removes child lesson_progress rows automatically when an enrollment is deleted?', 2, 2, 'ON DELETE CASCADE propagates parent row deletion to dependent child rows.');

INSERT INTO options (id, question_id, option_text, is_correct, sort_order) VALUES
(1,  1, 'PreparedStatement with ? placeholders', 1, 1),
(2,  1, 'Statement with String.format()',        0, 2),
(3,  1, 'StringBuilder SQL concatenation',       0, 3),
(4,  1, 'ResultSet.TYPE_SCROLL_INSENSITIVE',     0, 4),

(5,  2, 'LinkedHashMap',                         1, 1),
(6,  2, 'ArrayDeque',                            0, 2),
(7,  2, 'TreeSet',                               0, 3),
(8,  2, 'CopyOnWriteArrayList',                  0, 4),

(9,  3, 'To prevent thread leaks and allow clean server shutdown', 1, 1),
(10, 3, 'To bypass garbage collection in the JVM',                 0, 2),
(11, 3, 'To disable HTTP session cookies',                         0, 3),
(12, 3, 'To convert PreparedStatements into stored procedures',    0, 4),

(13, 4, 'set',   1, 1),
(14, 4, 'list',  0, 2),
(15, 4, 'tuple', 0, 3),
(16, 4, 'deque', 0, 4),

(17, 5, 'Automatic closing of the file handle on block exit', 1, 1),
(18, 5, 'Automatic conversion of text files to JSON',         0, 2),
(19, 5, 'Parallel multi-core file compression',              0, 3),
(20, 5, 'Compile-time static type checking',                  0, 4),

(21, 6, 'Third Normal Form (3NF)',   1, 1),
(22, 6, 'First Normal Form (1NF)',   0, 2),
(23, 6, 'Denormalized Star Schema',  0, 3),
(24, 6, 'Unnormalized Form (UNF)',   0, 4),

(25, 7, 'ON DELETE CASCADE',  1, 1),
(26, 7, 'ON DELETE RESTRICT', 0, 2),
(27, 7, 'ON DELETE NO ACTION',0, 3),
(28, 7, 'ON UPDATE SET NULL', 0, 4);

-- ----------------------------------------------------------------------------
-- 8. Enrollments & Lesson Progress
-- ----------------------------------------------------------------------------
INSERT INTO enrollments (id, student_id, course_id, status, progress_percent, last_lesson_id, enrolled_at, completed_at) VALUES
(1, 6, 1, 'COMPLETED', 100.00, 4, DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 6, 5, 'ACTIVE',     50.00, 13, DATE_SUB(NOW(), INTERVAL 6 DAY), NULL),
(3, 6, 7, 'ACTIVE',     50.00, 17, DATE_SUB(NOW(), INTERVAL 2 DAY), NULL),
(4, 7, 2, 'COMPLETED', 100.00, 7, DATE_SUB(NOW(), INTERVAL 14 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(5, 7, 5, 'ACTIVE',     50.00, 13, DATE_SUB(NOW(), INTERVAL 5 DAY), NULL),
(6, 8, 3, 'ACTIVE',     66.67, 9, DATE_SUB(NOW(), INTERVAL 7 DAY), NULL),
(7, 8, 8, 'ACTIVE',     50.00, 19, DATE_SUB(NOW(), INTERVAL 4 DAY), NULL),
(8, 9, 7, 'ACTIVE',     50.00, 17, DATE_SUB(NOW(), INTERVAL 5 DAY), NULL),
(9,10, 1, 'ACTIVE',     25.00, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), NULL);

INSERT INTO lesson_progress (enrollment_id, lesson_id, is_completed, last_position_seconds, time_spent_seconds, completed_at) VALUES
(1, 1, 1, 5400, 5400, DATE_SUB(NOW(), INTERVAL 15 DAY)),
(1, 2, 1, 2400, 2400, DATE_SUB(NOW(), INTERVAL 10 DAY)),
(1, 3, 1, 2700, 2700, DATE_SUB(NOW(), INTERVAL 6 DAY)),
(1, 4, 1,  900,  900, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 13,1, 4200, 4200, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 17,1, 3000, 3000, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(4, 5, 1, 4800, 4800, DATE_SUB(NOW(), INTERVAL 9 DAY)),
(4, 6, 1, 3600, 3600, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(4, 7, 1,  600,  600, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(6, 8, 1, 4200, 4200, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(6, 9, 1, 2400, 2400, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(7, 19,1, 3600, 3600, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(8, 17,1, 3000, 3000, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(9, 1, 1, 5400, 5400, DATE_SUB(NOW(), INTERVAL 1 DAY));

-- ----------------------------------------------------------------------------
-- 9. Quiz Attempts, Assignments & Submissions
-- ----------------------------------------------------------------------------
INSERT INTO quiz_attempts (quiz_id, student_id, score_points, total_points, percentage, passed, answers_json, started_at, submitted_at) VALUES
(1, 6, 6.00, 6.00, 100.00, 1, '{"1":1,"2":5,"3":9}', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 7, 4.00, 4.00, 100.00, 1, '{"4":13,"5":17}',      DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO assignments (id, course_id, title, instructions, max_points, due_at) VALUES
(1, 1, 'Build a Thread-Safe Enrollment DAO', 'Implement an atomic enrollment transaction using PreparedStatement, HikariCP, and rollback on seat overflow. Submit your GitHub Gist or architecture summary.', 100, DATE_ADD(NOW(), INTERVAL 14 DAY)),
(2, 3, 'Responsive Pricing & Catalog Grid',  'Design a 3-breakpoint responsive course catalog card layout supporting light and dark CSS variables.', 100, DATE_ADD(NOW(), INTERVAL 10 DAY));

INSERT INTO submissions (assignment_id, student_id, submission_text, attachment_url, score, feedback, status, graded_by, submitted_at, graded_at) VALUES
(1, 6, 'Implemented JdbcEnrollmentDAO with SELECT ... FOR UPDATE, HikariCP pool, and explicit rollback on SeatLimitExceeded.', 'https://github.com/learnsphere/sample-submission', 96, 'Clean transaction boundaries and thorough edge-case handling.', 'GRADED', 2, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 8, 'Created CSS Grid catalog cards using clamp() typography and prefers-color-scheme tokens.', NULL, NULL, NULL, 'SUBMITTED', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), NULL);

-- ----------------------------------------------------------------------------
-- 10. Reviews, Wishlist, Discussions, Replies
-- ----------------------------------------------------------------------------
INSERT INTO reviews (course_id, student_id, rating, title, comment) VALUES
(1, 6, 5, 'Production-grade Java depth',     'The JDBC transaction and concurrency modules explain concepts rarely covered cleanly in online courses.'),
(1,10, 5, 'Crystal clear OOP foundations',    'Great pacing from core Java types to real-world architectural patterns.'),
(2, 7, 5, 'Practical automation focus',       'Went from basic loops to building real CSV automation scripts in one weekend.'),
(3, 8, 5, 'Best CSS Grid breakdown',          'Finally understood responsive breakpoints and semantic landmarks.'),
(5, 6, 4, 'Strong 3NF normalization walkthrough','Clear ER examples and practical MySQL indexing rules.'),
(7, 9, 5, 'Docker Compose finally clicked',   'Loved the multi-container workflow and CI pipeline lessons.');

INSERT INTO wishlist (user_id, course_id) VALUES
(6, 4),
(6, 6),
(7, 1),
(8, 4);

INSERT INTO discussions (id, course_id, author_id, title, body, is_resolved, is_pinned) VALUES
(1, 1, 6, 'When should we use ReentrantReadWriteLock vs ConcurrentHashMap?', 'In a course catalog cache with frequent reads and occasional instructor updates, how do these two compare?', 1, 1),
(2, 5, 7, 'Composite index column order for category + status filtering', 'Should `status` or `category_id` come first when filtering published courses in a single category?', 1, 0);

INSERT INTO replies (discussion_id, author_id, body, is_accepted) VALUES
(1, 2, 'Use ConcurrentHashMap for lock-free per-bucket reads when entries are independent; use ReentrantReadWriteLock when coordinating multi-key snapshots or wrapping an LRU LinkedHashMap.', 1),
(2, 3, 'Put `category_id` first if queries filter by a specific category alongside `status = PUBLISHED`, because `category_id` has higher cardinality than the 3-value status enum.', 1);

-- ----------------------------------------------------------------------------
-- 11. Certificates, Badges, User Badges, Notifications & Study Logs
-- ----------------------------------------------------------------------------
INSERT INTO certificates (student_id, course_id, certificate_code, issued_at) VALUES
(6, 1, 'LS-2026-JAVA17-0001', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(7, 2, 'LS-2026-PY3-0002',    DATE_SUB(NOW(), INTERVAL 2 DAY));

INSERT INTO badges (id, code, name, description, icon_class, criteria_type, criteria_threshold) VALUES
(1, 'FIRST_COURSE',    'Course Finisher',    'Completed your first full LearnSphere course.',         'bi-award-fill',          'COURSES_COMPLETED', 1),
(2, 'STREAK_7',        '7-Day Momentum',     'Maintained a 7-day consecutive learning streak.',       'bi-fire',                'STREAK_DAYS',       7),
(3, 'QUIZ_ACE',        'Quiz Perfectionist', 'Scored 90% or higher on a graded course assessment.',   'bi-patch-check-fill',    'QUIZ_ACE',          90),
(4, 'COMMUNITY_HELPER','Forum Contributor',  'Started a technical discussion in a course Q&A forum.', 'bi-chat-heart-fill',     'DISCUSSIONS_POSTED',1);

INSERT INTO user_badges (user_id, badge_id) VALUES
(6, 1),
(6, 2),
(6, 3),
(6, 4),
(7, 1),
(7, 3);

INSERT INTO notifications (user_id, title, message, type, target_url, is_read) VALUES
(6, 'Certificate Issued',        'Your certificate for Java 17 & JDBC Systems Engineering is ready to download.', 'COURSE', '/certificates', 0),
(6, 'Assignment Graded (96/100)','Marcus Chen graded "Build a Thread-Safe Enrollment DAO" with feedback.',       'GRADE',  '/student/dashboard', 0),
(7, 'Badge Unlocked: Quiz Ace',  'You earned Quiz Perfectionist for scoring 100% on Python Foundations!',         'BADGE',  '/student/dashboard', 1);

INSERT INTO study_logs (user_id, course_id, study_date, minutes_studied) VALUES
(6, 1, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 45),
(6, 1, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 60),
(6, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 50),
(6, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 75),
(6, 5, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 40),
(6, 5, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 55),
(6, 7, CURDATE(),                           65),
(7, 2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 45),
(7, 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 60),
(7, 5, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 35);
