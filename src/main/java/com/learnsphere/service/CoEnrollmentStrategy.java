package com.learnsphere.service;

import com.learnsphere.model.Course;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Collaborative-filtering recommendation strategy scoring courses commonly taken
 * alongside the learner's enrolled courses.
 */
public class CoEnrollmentStrategy implements RecommendationStrategy {

    @Override
    public Map<Long, Double> scoreCandidates(
            long studentId,
            Set<Long> enrolledCourseIds,
            List<Course> allPublishedCourses,
            Map<Long, List<Long>> coEnrollmentsByStudent) {

        Map<Long, Double> scores = new HashMap<>();
        if (enrolledCourseIds.isEmpty() || coEnrollmentsByStudent.isEmpty()) {
            return scores;
        }

        for (Map.Entry<Long, List<Long>> entry : coEnrollmentsByStudent.entrySet()) {
            if (entry.getKey() == studentId) {
                continue;
            }
            Set<Long> peerCourses = new HashSet<>(entry.getValue());
            long overlap = peerCourses.stream().filter(enrolledCourseIds::contains).count();
            if (overlap == 0) {
                continue;
            }
            for (Long candidateId : peerCourses) {
                if (!enrolledCourseIds.contains(candidateId)) {
                    scores.merge(candidateId, overlap * 3.0, Double::sum);
                }
            }
        }
        return scores;
    }
}
