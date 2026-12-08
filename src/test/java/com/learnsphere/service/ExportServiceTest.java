package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.AssignmentDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.QuizDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Instructor;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ExportServiceTest {

    @Mock private CourseDAO courseDAO;
    @Mock private QuizDAO quizDAO;
    @Mock private AssignmentDAO assignmentDAO;

    private ExportService exportService;

    @BeforeEach
    void setUp() {
        exportService = new ExportService(courseDAO, quizDAO, assignmentDAO);
    }

    @Test
    void exportsCsvForOwnerAndRejectsUnauthorizedInstructor() {
        Instructor owner = new Instructor();
        owner.setId(2L);
        Instructor other = new Instructor();
        other.setId(9L);

        Course course = Course.builder().id(1L).instructorId(2L).build();
        when(courseDAO.findById(1L)).thenReturn(Optional.of(course));
        when(quizDAO.findAttemptsByCourse(1L)).thenReturn(List.of());

        String csv = exportService.exportQuizGradesCsv(owner, 1L);
        assertTrue(csv.contains("Student Name"));

        assertThrows(AuthenticationException.class, () -> exportService.exportQuizGradesCsv(other, 1L));
    }
}
