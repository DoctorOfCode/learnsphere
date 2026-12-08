package com.learnsphere.service;

import com.learnsphere.model.Course;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Recommends published courses sharing categories with a learner's existing enrollments,
 * weighted by course rating and community popularity.
 */
public class CategorySimilarityStrategy implements RecommendationStrategy {

    @Override
    public Map<Long, Double> scoreCandidates(
            long studentId,
            Set<Long> enrolledCourseIds,
            List<Course> allPublishedCourses,
            Map<Long, List<Long>> coEnrollmentsByStudent) {

        Map<Long, Long> preferredCategories = allPublishedCourses.stream()
                .filter(c -> enrolledCourseIds.contains(c.getId()))
                .collect(Collectors.groupingBy(Course::getCategoryId, Collectors.counting()));

        Map<Long, Double> scores = new HashMap<>();
        for (Course candidate : allPublishedCourses) {
            if (enrolledCourseIds.contains(candidate.getId())) {
                continue;
            }
            long categoryMatches = preferredCategories.getOrDefault(candidate.getCategoryId(), 0L);
            double score = (categoryMatches * 5.0)
                    + candidate.getAverageRating()
                    + Math.min(3.0, candidate.getEnrolledCount() * 0.1);
            scores.put(candidate.getId(), score);
        }
        return scores;
    }
}
