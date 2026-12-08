package com.learnsphere.dao;

import java.util.Map;

/**
 * Read-only analytical aggregation queries for instructor and platform admin dashboards.
 */
public interface AnalyticsDAO {

    Map<String, Long> countUsersByRole();

    Map<String, Long> countCoursesByCategory();

    Map<String, Long> countEnrollmentsLast7Days();

    Map<String, Double> averageQuizScoreByCourse(long instructorId);

    long countTotalEnrollments();

    long countCertificatesIssued();

    double estimatedInstructorRevenue(long instructorId);
}
