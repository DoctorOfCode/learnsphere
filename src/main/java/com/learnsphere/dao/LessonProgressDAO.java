package com.learnsphere.dao;

import com.learnsphere.model.LessonProgress;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for per-lesson completion and video position checkpoints.
 */
public interface LessonProgressDAO {

    Optional<LessonProgress> findByEnrollmentAndLesson(long enrollmentId, long lessonId);

    List<LessonProgress> findByEnrollment(long enrollmentId);

    void upsertProgress(long enrollmentId, long lessonId, boolean completed, int lastPositionSeconds, int additionalTimeSeconds);

    int countCompletedLessons(long enrollmentId);
}
