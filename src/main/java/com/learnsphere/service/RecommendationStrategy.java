package com.learnsphere.service;

import com.learnsphere.model.Course;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Strategy contract for scoring candidate course recommendations for a learner.
 */
public interface RecommendationStrategy {

    /**
     * Produces relevance scores keyed by candidate {@code courseId} for un-enrolled courses.
     */
    Map<Long, Double> scoreCandidates(
            long studentId,
            Set<Long> enrolledCourseIds,
            List<Course> allPublishedCourses,
            Map<Long, List<Long>> coEnrollmentsByStudent);
}
