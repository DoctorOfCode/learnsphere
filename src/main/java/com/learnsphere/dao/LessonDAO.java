package com.learnsphere.dao;

import com.learnsphere.model.Lesson;
import java.util.List;

/**
 * Persistence contract for {@link Lesson} entities including batch ordering updates.
 */
public interface LessonDAO extends Repository<Lesson, Long> {

    List<Lesson> findBySectionId(long sectionId);

    List<Lesson> findByCourseId(long courseId);

    int countByCourseId(long courseId);

    int sumDurationSecondsByCourseId(long courseId);

    int nextSortOrder(long sectionId);

    void updateSortOrdersBatch(List<Lesson> lessons);
}
