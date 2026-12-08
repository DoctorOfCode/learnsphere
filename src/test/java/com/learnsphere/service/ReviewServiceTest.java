package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.ReviewDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Review;
import com.learnsphere.model.Student;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock private ReviewDAO reviewDAO;
    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private CourseDAO courseDAO;
    @Mock private CacheManager cacheManager;

    private ReviewService reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewService(reviewDAO, enrollmentDAO, courseDAO, cacheManager);
    }

    @Test
    void enforcesEnrollmentAndRatingBounds() {
        Student student = new Student();
        student.setId(6L);
        Course course = Course.builder().id(1L).slug("java").build();
        when(courseDAO.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.empty());

        assertThrows(EnrollmentException.class,
                () -> reviewService.submitReview(student, 1L, 5, "Good", "Liked it"));

        when(enrollmentDAO.findByStudentAndCourse(6L, 1L)).thenReturn(Optional.of(new Enrollment()));
        assertThrows(ValidationException.class,
                () -> reviewService.submitReview(student, 1L, 6, "Too high", "Invalid"));

        when(reviewDAO.upsertReview(any())).thenAnswer(inv -> inv.getArgument(0));
        Review saved = reviewService.submitReview(student, 1L, 5, "Great", "Very thorough course");
        assertEquals(5, saved.getRating());
        verify(cacheManager).invalidateCourse(1L, "java");
    }
}
