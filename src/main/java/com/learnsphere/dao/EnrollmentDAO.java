package com.learnsphere.dao;

import com.learnsphere.model.Enrollment;
import com.learnsphere.model.Notification;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Persistence contract for {@link Enrollment} records, atomic seat-checked registration,
 * and co-enrollment recommendation data.
 */
public interface EnrollmentDAO extends Repository<Enrollment, Long> {

    Optional<Enrollment> findByStudentAndCourse(long studentId, long courseId);

    List<Enrollment> findByStudent(long studentId);

    List<Enrollment> findByCourse(long courseId);

    int countActiveByCourse(long courseId);

    Map<Long, Integer> countAllByCourse();

    /**
     * Atomically checks seat availability using row locking, inserts the enrollment,
     * and creates the welcome notification inside a single JDBC transaction.
     */
    Enrollment enrollWithNotificationTransaction(long studentId, long courseId, int maxSeats, Notification welcomeNotification);

    void updateProgress(long enrollmentId, BigDecimal progressPercent, Long lastLessonId, boolean completed);

    void updateLastLesson(long enrollmentId, long lastLessonId);

    Map<Long, List<Long>> findCourseCoEnrollments();
}
