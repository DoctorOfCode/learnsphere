package com.learnsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.learnsphere.dao.AssignmentDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Assignment;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Instructor;
import com.learnsphere.model.Notification;
import com.learnsphere.model.Student;
import com.learnsphere.model.Submission;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock private AssignmentDAO assignmentDAO;
    @Mock private CourseDAO courseDAO;
    @Mock private EnrollmentDAO enrollmentDAO;
    @Mock private NotificationDispatcher dispatcher;

    private AssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        assignmentService = new AssignmentService(assignmentDAO, courseDAO, enrollmentDAO, dispatcher);
    }

    @Test
    void submitsAndGradesAssignmentWithOwnershipValidation() {
        Student student = new Student();
        student.setId(6L);
        student.setFullName("Alex");

        Instructor owner = new Instructor();
        owner.setId(2L);
        owner.setFullName("Marcus");

        Instructor other = new Instructor();
        other.setId(9L);

        Assignment a = new Assignment();
        a.setId(1L);
        a.setCourseId(10L);
        a.setTitle("JDBC Lab");
        a.setMaxPoints(100);

        Course course = Course.builder().id(10L).instructorId(2L).build();

        when(assignmentDAO.findById(1L)).thenReturn(Optional.of(a));
        when(enrollmentDAO.findByStudentAndCourse(6L, 10L)).thenReturn(Optional.of(new Enrollment()));
        when(courseDAO.findById(10L)).thenReturn(Optional.of(course));
        when(assignmentDAO.saveOrUpdateSubmission(any())).thenAnswer(inv -> inv.getArgument(0));

        Submission sub = assignmentService.submitAssignment(student, 1L, "My solution", "https://github.com/a/b");
        assertEquals(6L, sub.getStudentId());
        verify(dispatcher).publish(any(Notification.class));

        sub.setId(77L);
        sub.setCourseId(10L);
        sub.setMaxPoints(100);
        sub.setAssignmentTitle("JDBC Lab");
        when(assignmentDAO.findSubmissionById(77L)).thenReturn(Optional.of(sub));

        assertThrows(AuthenticationException.class, () -> assignmentService.gradeSubmission(other, 77L, 90, "No"));
        assertThrows(ValidationException.class, () -> assignmentService.gradeSubmission(owner, 77L, 120, "Too high"));

        assignmentService.gradeSubmission(owner, 77L, 95, "Great structure!");
        verify(assignmentDAO).gradeSubmission(77L, 95, "Great structure!", 2L);
    }
}
