package com.learnsphere.service;

import com.learnsphere.dao.AssignmentDAO;
import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Assignment;
import com.learnsphere.model.Course;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.Submission;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import java.util.List;
import java.util.Optional;

/**
 * Manages course assignments, student submissions, and instructor grading workflows.
 */
public class AssignmentService {

    private final AssignmentDAO assignmentDAO;
    private final CourseDAO courseDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final NotificationDispatcher dispatcher;

    public AssignmentService(AssignmentDAO assignmentDAO, CourseDAO courseDAO,
                             EnrollmentDAO enrollmentDAO, NotificationDispatcher dispatcher) {
        this.assignmentDAO = assignmentDAO;
        this.courseDAO = courseDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.dispatcher = dispatcher;
    }

    public List<Assignment> getAssignmentsByCourse(long courseId) {
        return assignmentDAO.findByCourseId(courseId);
    }

    public Optional<Submission> getStudentSubmission(long assignmentId, long studentId) {
        return assignmentDAO.findSubmission(assignmentId, studentId);
    }

    public List<Submission> getStudentSubmissions(long studentId) {
        return assignmentDAO.findSubmissionsByStudent(studentId);
    }

    public List<Submission> getInstructorSubmissions(long instructorId) {
        return assignmentDAO.findSubmissionsByInstructor(instructorId);
    }

    public List<Submission> getCourseSubmissions(long courseId) {
        return assignmentDAO.findSubmissionsByCourse(courseId);
    }

    public Submission submitAssignment(User student, long assignmentId, String submissionText, String attachmentUrl) {
        Assignment assignment = assignmentDAO.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found."));

        if (enrollmentDAO.findByStudentAndCourse(student.getId(), assignment.getCourseId()).isEmpty()) {
            throw new EnrollmentException("You must be enrolled in this course to submit assignments.", 403);
        }
        String cleanText = ValidationUtil.requireNonBlank(submissionText, "submissionText", 8000);
        if (!ValidationUtil.isSafeHttpUrl(attachmentUrl)) {
            throw new ValidationException("Attachment URL must be a valid HTTP or HTTPS link.");
        }

        Submission submission = new Submission();
        submission.setAssignmentId(assignmentId);
        submission.setStudentId(student.getId());
        submission.setSubmissionText(cleanText);
        submission.setAttachmentUrl(attachmentUrl == null ? null : attachmentUrl.trim());
        Submission saved = assignmentDAO.saveOrUpdateSubmission(submission);

        Course course = courseDAO.findById(assignment.getCourseId()).orElse(null);
        if (course != null) {
            dispatcher.publish(new Notification(
                    course.getInstructorId(),
                    "New Assignment Submission",
                    student.getFullName() + " submitted \"" + assignment.getTitle() + "\".",
                    NotificationType.GRADE,
                    "/instructor/submissions"
            ));
        }
        return saved;
    }

    public void gradeSubmission(User grader, long submissionId, int score, String feedback) {
        Submission sub = assignmentDAO.findSubmissionById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found."));
        Course course = courseDAO.findById(sub.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));

        if (grader.getRoleType() != RoleType.ADMIN && course.getInstructorId() != grader.getId()) {
            throw new AuthenticationException("Only the course instructor or admin can grade this submission.", 403);
        }
        if (score < 0 || score > sub.getMaxPoints()) {
            throw new ValidationException("Score must be between 0 and " + sub.getMaxPoints() + ".");
        }
        String cleanFeedback = feedback == null ? "" : feedback.trim();
        assignmentDAO.gradeSubmission(submissionId, score, cleanFeedback, grader.getId());

        dispatcher.publish(new Notification(
                sub.getStudentId(),
                "Assignment Graded (" + score + "/" + sub.getMaxPoints() + ")",
                grader.getFullName() + " reviewed your submission for \"" + sub.getAssignmentTitle() + "\".",
                NotificationType.GRADE,
                "/student/dashboard"
        ));
    }

    public Assignment createAssignment(User actor, long courseId, String title, String instructions, int maxPoints) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        if (actor.getRoleType() != RoleType.ADMIN && course.getInstructorId() != actor.getId()) {
            throw new AuthenticationException("Forbidden", 403);
        }
        Assignment a = new Assignment();
        a.setCourseId(courseId);
        a.setTitle(ValidationUtil.requireNonBlank(title, "title", 180));
        a.setInstructions(ValidationUtil.requireNonBlank(instructions, "instructions", 4000));
        a.setMaxPoints(Math.max(1, Math.min(1000, maxPoints)));
        return assignmentDAO.save(a);
    }
}
