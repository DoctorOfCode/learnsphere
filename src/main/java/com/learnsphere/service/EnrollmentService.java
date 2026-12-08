package com.learnsphere.service;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.EnrollmentStatus;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.User;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates thread-safe seat reservation, transactional enrollment persistence,
 * and resume-learning lookups.
 */
public class EnrollmentService {

    private final EnrollmentDAO enrollmentDAO;
    private final CourseDAO courseDAO;
    private final EnrollmentSeatManager seatManager;
    private final CacheManager cacheManager;
    private final NotificationDispatcher dispatcher;

    public EnrollmentService(EnrollmentDAO enrollmentDAO, CourseDAO courseDAO,
                             EnrollmentSeatManager seatManager, CacheManager cacheManager,
                             NotificationDispatcher dispatcher) {
        this.enrollmentDAO = enrollmentDAO;
        this.courseDAO = courseDAO;
        this.seatManager = seatManager;
        this.cacheManager = cacheManager;
        this.dispatcher = dispatcher;
    }

    /**
     * Enrolls a learner into a published course using atomic seat reservation
     * and a transactional database write with welcome notification.
     */
    public Enrollment enroll(User student, long courseId) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        if (!course.isPublished()) {
            throw new EnrollmentException("This course is not currently open for enrollment.", 400);
        }
        if (enrollmentDAO.findByStudentAndCourse(student.getId(), courseId).isPresent()) {
            throw new EnrollmentException("You are already enrolled in \"" + course.getTitle() + "\".");
        }

        if (!seatManager.tryReserveSeat(courseId, course.getMaxSeats())) {
            throw new EnrollmentException("Course capacity (" + course.getMaxSeats() + " seats) has been reached.");
        }

        try {
            Notification welcome = new Notification(
                    student.getId(),
                    "Enrolled in " + course.getTitle(),
                    "Welcome aboard! Start your first lesson whenever you are ready.",
                    NotificationType.ENROLLMENT,
                    "/learn?courseId=" + course.getId()
            );
            Enrollment enrollment = enrollmentDAO.enrollWithNotificationTransaction(
                    student.getId(), courseId, course.getMaxSeats(), welcome);

            // Notify instructor asynchronously via Producer-Consumer BlockingQueue
            dispatcher.publish(new Notification(
                    course.getInstructorId(),
                    "New Student Enrolled",
                    student.getFullName() + " enrolled in \"" + course.getTitle() + "\".",
                    NotificationType.ENROLLMENT,
                    "/instructor/dashboard"
            ));
            cacheManager.invalidateCourse(course.getId(), course.getSlug());
            return enrollment;
        } catch (RuntimeException ex) {
            seatManager.releaseSeat(courseId);
            throw ex;
        }
    }

    public Optional<Enrollment> getEnrollment(long studentId, long courseId) {
        return enrollmentDAO.findByStudentAndCourse(studentId, courseId);
    }

    public List<Enrollment> getStudentEnrollments(long studentId) {
        return enrollmentDAO.findByStudent(studentId);
    }

    public List<Enrollment> getCourseEnrollments(long courseId) {
        return enrollmentDAO.findByCourse(courseId);
    }

    /**
     * Returns the most relevant active enrollment for the "Continue where you left off" feature.
     */
    public Optional<Enrollment> findResumeLearningCourse(long studentId) {
        return enrollmentDAO.findByStudent(studentId).stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
                .sorted(Comparator.comparing(
                        (Enrollment e) -> e.getLastLessonId() != null ? 1 : 0).reversed()
                        .thenComparing(Enrollment::getEnrolledAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .findFirst();
    }
}
