package com.learnsphere.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.dao.impl.JdbcCourseDAO;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Page;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcCourseDAOTest {

    private CourseDAO courseDAO;

    @BeforeEach
    void setUp() throws Exception {
        H2DatabaseSupport.initSchemaAndSeed();
        courseDAO = new JdbcCourseDAO();
    }

    @Test
    void savesAndSearchesPublishedCourses() {
        Course c = Course.builder()
                .instructorId(1L)
                .categoryId(1L)
                .title("Java 17 Mastery")
                .slug("java-17-mastery")
                .subtitle("Deep dive into JDBC and Threads")
                .description("Full curriculum covering Java 17 and concurrency")
                .learningOutcomes("Master JDBC")
                .level(CourseLevel.INTERMEDIATE)
                .status(CourseStatus.PUBLISHED)
                .thumbnailUrl("/assets/images/courses/java-systems.svg")
                .price(BigDecimal.ZERO)
                .maxSeats(100)
                .build();
        Course saved = courseDAO.save(c);
        assertTrue(saved.getId() > 0);

        Page<Course> page = courseDAO.searchPublished("jdbc", 1L, CourseLevel.INTERMEDIATE, "popular", 1, 10);
        assertEquals(1, page.getTotalElements());
        assertEquals("Java 17 Mastery", page.getContent().get(0).getTitle());
    }
}
