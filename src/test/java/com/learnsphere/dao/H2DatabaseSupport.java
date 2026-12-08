package com.learnsphere.dao;

import com.learnsphere.config.DataSourceProvider;
import java.sql.Connection;
import java.sql.Statement;
import org.h2.jdbcx.JdbcDataSource;

/**
 * Sets up an isolated H2 in-memory database (MySQL compatibility mode)
 * for automated JDBC DAO tests.
 */
public final class H2DatabaseSupport {

    private H2DatabaseSupport() {
    }

    public static void initSchemaAndSeed() throws Exception {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:learnsphere_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        ds.setUser("sa");
        ds.setPassword("");
        DataSourceProvider.setTestDataSource(ds);

        try (Connection conn = ds.getConnection(); Statement st = conn.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("""
                    CREATE TABLE roles (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(32) NOT NULL UNIQUE,
                        description VARCHAR(255) NOT NULL
                    )""");
            st.execute("""
                    CREATE TABLE users (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        role_id BIGINT NOT NULL,
                        full_name VARCHAR(120) NOT NULL,
                        email VARCHAR(180) NOT NULL UNIQUE,
                        password_hash VARCHAR(100) NOT NULL,
                        avatar_url VARCHAR(500),
                        headline VARCHAR(180),
                        bio TEXT,
                        current_streak INT DEFAULT 0,
                        longest_streak INT DEFAULT 0,
                        last_study_date DATE,
                        is_active TINYINT(1) DEFAULT 1,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (role_id) REFERENCES roles(id)
                    )""");
            st.execute("""
                    CREATE TABLE categories (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(80) NOT NULL UNIQUE,
                        slug VARCHAR(100) NOT NULL UNIQUE,
                        icon_class VARCHAR(64) DEFAULT 'bi-book',
                        description VARCHAR(300)
                    )""");
            st.execute("""
                    CREATE TABLE courses (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        instructor_id BIGINT NOT NULL,
                        category_id BIGINT NOT NULL,
                        title VARCHAR(180) NOT NULL,
                        slug VARCHAR(200) NOT NULL UNIQUE,
                        subtitle VARCHAR(300) NOT NULL,
                        description TEXT NOT NULL,
                        learning_outcomes TEXT NOT NULL,
                        level VARCHAR(20) DEFAULT 'BEGINNER',
                        status VARCHAR(20) DEFAULT 'DRAFT',
                        thumbnail_url VARCHAR(500) NOT NULL,
                        duration_minutes INT DEFAULT 0,
                        price DECIMAL(10,2) DEFAULT 0.00,
                        max_seats INT DEFAULT 500,
                        language VARCHAR(50) DEFAULT 'English',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (instructor_id) REFERENCES users(id),
                        FOREIGN KEY (category_id) REFERENCES categories(id)
                    )""");
            st.execute("""
                    CREATE TABLE sections (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        course_id BIGINT NOT NULL,
                        title VARCHAR(180) NOT NULL,
                        sort_order INT DEFAULT 1,
                        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
                    )""");
            st.execute("""
                    CREATE TABLE lessons (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        section_id BIGINT NOT NULL,
                        title VARCHAR(180) NOT NULL,
                        lesson_type VARCHAR(20) DEFAULT 'VIDEO',
                        video_url VARCHAR(500),
                        content_body TEXT,
                        resource_url VARCHAR(500),
                        duration_seconds INT DEFAULT 0,
                        sort_order INT DEFAULT 1,
                        is_preview TINYINT(1) DEFAULT 0,
                        FOREIGN KEY (section_id) REFERENCES sections(id) ON DELETE CASCADE
                    )""");
            st.execute("""
                    CREATE TABLE enrollments (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        student_id BIGINT NOT NULL,
                        course_id BIGINT NOT NULL,
                        status VARCHAR(20) DEFAULT 'ACTIVE',
                        progress_percent DECIMAL(5,2) DEFAULT 0.00,
                        last_lesson_id BIGINT,
                        enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        completed_at TIMESTAMP,
                        UNIQUE (student_id, course_id),
                        FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
                        FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
                    )""");
            st.execute("""
                    CREATE TABLE reviews (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        course_id BIGINT NOT NULL,
                        student_id BIGINT NOT NULL,
                        rating INT NOT NULL,
                        title VARCHAR(150),
                        comment TEXT NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");
            st.execute("""
                    CREATE TABLE notifications (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        user_id BIGINT NOT NULL,
                        title VARCHAR(180) NOT NULL,
                        message TEXT NOT NULL,
                        type VARCHAR(20) DEFAULT 'SYSTEM',
                        target_url VARCHAR(500),
                        is_read TINYINT(1) DEFAULT 0,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");

            st.execute("INSERT INTO roles (id, name, description) VALUES (1,'ADMIN','Admin'),(2,'INSTRUCTOR','Instructor'),(3,'STUDENT','Student')");
            st.execute("INSERT INTO categories (id, name, slug, icon_class) VALUES (1,'Programming','programming','bi-cpu'),(2,'DevOps','devops','bi-hdd-network')");
            st.execute("INSERT INTO users (id, role_id, full_name, email, password_hash) VALUES (1,2,'Marcus Chen','marcus@learnsphere.dev','$2a$10$hash'),(2,3,'Alex Rivera','alex@learnsphere.dev','$2a$10$hash')");
        }
    }
}
