package com.learnsphere.service;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates personalized course recommendations by combining category-similarity
 * and collaborative co-enrollment strategies via a {@link PriorityQueue}.
 */
public class RecommendationService {

    private final CourseDAO courseDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final List<RecommendationStrategy> strategies;

    public RecommendationService(CourseDAO courseDAO, EnrollmentDAO enrollmentDAO) {
        this.courseDAO = courseDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.strategies = List.of(
                new CategorySimilarityStrategy(),
                new CoEnrollmentStrategy()
        );
    }

    /**
     * Ranks un-enrolled published courses for a learner using combined strategy scores.
     */
    public List<Course> recommendForStudent(long studentId, int limit) {
        List<Course> published = courseDAO.searchPublished(null, null, null, "popular", 1, 50).getContent();
        Set<Long> enrolledIds = enrollmentDAO.findByStudent(studentId).stream()
                .map(Enrollment::getCourseId)
                .collect(Collectors.toSet());

        Map<Long, List<Long>> coEnrollments = enrollmentDAO.findCourseCoEnrollments();
        Map<Long, Double> combinedScores = new HashMap<>();

        for (RecommendationStrategy strategy : strategies) {
            Map<Long, Double> partial = strategy.scoreCandidates(studentId, enrolledIds, published, coEnrollments);
            partial.forEach((courseId, score) -> combinedScores.merge(courseId, score, Double::sum));
        }

        Map<Long, Course> courseById = published.stream()
                .collect(Collectors.toMap(Course::getId, c -> c, (a, b) -> a));

        PriorityQueue<ScoredCourse> maxHeap = new PriorityQueue<>(
                Comparator.comparingDouble(ScoredCourse::score).reversed());

        for (Map.Entry<Long, Double> entry : combinedScores.entrySet()) {
            Course course = courseById.get(entry.getKey());
            if (course != null && !enrolledIds.contains(course.getId())) {
                maxHeap.offer(new ScoredCourse(course, entry.getValue()));
            }
        }

        List<Course> recommendations = new ArrayList<>();
        while (!maxHeap.isEmpty() && recommendations.size() < Math.max(1, limit)) {
            recommendations.add(maxHeap.poll().course());
        }
        return recommendations;
    }

    private record ScoredCourse(Course course, double score) {
    }
}
