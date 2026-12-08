package com.learnsphere.service;

import com.learnsphere.dao.AssignmentDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.QuizDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.model.Course;
import com.learnsphere.model.QuizAttempt;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Submission;
import com.learnsphere.model.User;
import com.learnsphere.util.CsvExportUtil;
import java.util.List;

/**
 * Exports course quiz and assignment gradebooks into RFC-4180 CSV format.
 */
public class ExportService {

    private final CourseDAO courseDAO;
    private final QuizDAO quizDAO;
    private final AssignmentDAO assignmentDAO;

    public ExportService(CourseDAO courseDAO, QuizDAO quizDAO, AssignmentDAO assignmentDAO) {
        this.courseDAO = courseDAO;
        this.quizDAO = quizDAO;
        this.assignmentDAO = assignmentDAO;
    }

    public String exportQuizGradesCsv(User actor, long courseId) {
        verifyAccess(actor, courseId);
        List<QuizAttempt> attempts = quizDAO.findAttemptsByCourse(courseId);
        return CsvExportUtil.toCsv(attempts,
                List.of("Student Name", "Student Email", "Quiz", "Score", "Total", "Percentage", "Passed", "Submitted At"));
    }

    public String exportAssignmentGradesCsv(User actor, long courseId) {
        verifyAccess(actor, courseId);
        List<Submission> submissions = assignmentDAO.findSubmissionsByCourse(courseId);
        return CsvExportUtil.toCsv(submissions,
                List.of("Course", "Assignment", "Student", "Email", "Status", "Score", "Max Points", "Feedback", "Submitted At"));
    }

    private void verifyAccess(User actor, long courseId) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        if (actor.getRoleType() != RoleType.ADMIN && course.getInstructorId() != actor.getId()) {
            throw new AuthenticationException("Only the course instructor or admin may export grades.", 403);
        }
    }
}
