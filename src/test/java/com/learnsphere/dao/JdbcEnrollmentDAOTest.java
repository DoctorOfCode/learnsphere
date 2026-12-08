package com.learnsphere.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.dao.impl.JdbcCourseDAO;
import com.learnsphere.dao.impl.JdbcEnrollmentDAO;
import com.learnsphere.dao.impl.JdbcNotificationDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcEnrollmentDAOTest {

    private CourseDAO courseDAO;
    private EnrollmentDAO enrollmentDAO;
    private NotificationDAO notificationDAO;

    @BeforeEach
    void setUp() throws Exception {
        H2DatabaseSupport.initSchemaAndSeed();
        courseDAO = new JdbcCourseDAO();
        enrollmentDAO = new JdbcEnrollmentDAO();
        notificationDAO = new JdbcNotificationDAO();
    }

    @Test
    void transactionalEnrollmentCreatesNotificationAndEnforcesSeatLimit() {
        Course course = courseDAO.save(Course.builder()
                .instructorId(1L)
                .categoryId(2L)
                .title("Docker Essentials")
                .slug("docker-essentials")
                .subtitle("Containers in practice")
                .description("Docker Compose and CI")
                .level(CourseLevel.BEGINNER)
                .status(CourseStatus.PUBLISHED)
                .maxSeats(1)
                .build());

        Notification welcome = new Notification(2L, "Welcome", "Enrolled!", NotificationType.ENROLLMENT, "/learn");
        Enrollment enrolled = enrollmentDAO.enrollWithNotificationTransaction(2L, course.getId(), 1, welcome);
        assertTrue(enrolled.getId() > 0);
        assertEquals(1, notificationDAO.countUnreadByUser(2L));

        // Second user exceeds seat limit (maxSeats=1) and rolls back cleanly
        assertThrows(EnrollmentException.class, () ->
                enrollmentDAO.enrollWithNotificationTransaction(1L, course.getId(), 1, null));
    }
}
