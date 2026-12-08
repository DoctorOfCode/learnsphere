package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Page;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock private CourseDAO courseDAO;
    @Mock private EnrollmentDAO enrollmentDAO;

    private RecommendationService recommendationService;

    @BeforeEach
    void setUp() {
        recommendationService = new RecommendationService(courseDAO, enrollmentDAO);
    }

    @Test
    void ranksMatchingCategoryAndCoEnrolledCoursesHighestAndExcludesEnrolled() {
        Course enrolledCourse = Course.builder().id(1L).categoryId(10L).title("Java Basics").build();
        enrolledCourse.setAverageRating(4.8);
        Course sameCategoryCourse = Course.builder().id(2L).categoryId(10L).title("Java Concurrency").build();
        sameCategoryCourse.setAverageRating(4.9);
        Course unrelatedCourse = Course.builder().id(3L).categoryId(20L).title("Figma Basics").build();
        unrelatedCourse.setAverageRating(4.2);

        Enrollment myEnrollment = new Enrollment();
        myEnrollment.setCourseId(1L);

        when(courseDAO.searchPublished(null, null, null, "popular", 1, 50))
                .thenReturn(new Page<>(List.of(enrolledCourse, sameCategoryCourse, unrelatedCourse), 1, 50, 3));
        when(enrollmentDAO.findByStudent(6L)).thenReturn(List.of(myEnrollment));
        when(enrollmentDAO.findCourseCoEnrollments()).thenReturn(Map.of(
                6L, List.of(1L),
                7L, List.of(1L, 2L)
        ));

        List<Course> recs = recommendationService.recommendForStudent(6L, 3);
        assertEquals(2, recs.size());
        assertEquals(2L, recs.get(0).getId());
    }
}
