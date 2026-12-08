package com.learnsphere.dao;

import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.Page;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Course} catalog browsing, filtering, and instructor authoring.
 */
public interface CourseDAO extends Repository<Course, Long> {

    Optional<Course> findBySlug(String slug);

    Page<Course> searchPublished(String query, Long categoryId, CourseLevel level, String sortBy, int page, int size);

    List<Course> findFeaturedPublished(int limit);

    List<Course> findByInstructor(long instructorId);

    List<Course> findAllForAdmin();

    List<Course> findPublishedByCategory(long categoryId);

    void updateStatus(long courseId, CourseStatus status);

    void updateDurationMinutes(long courseId, int durationMinutes);

    long countPublished();
}
