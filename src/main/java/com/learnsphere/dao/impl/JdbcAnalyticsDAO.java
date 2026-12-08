package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.AnalyticsDAO;
import com.learnsphere.exception.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JDBC implementation of {@link AnalyticsDAO} for platform and instructor charts.
 */
public class JdbcAnalyticsDAO implements AnalyticsDAO {

    @Override
    public Map<String, Long> countUsersByRole() {
        String sql = """
                SELECT r.name, COUNT(u.id) AS cnt
                FROM roles r
                LEFT JOIN users u ON u.role_id = r.id
                GROUP BY r.name
                ORDER BY r.name ASC
                """;
        Map<String, Long> map = new LinkedHashMap<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getLong("cnt"));
            }
            return map;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count users by role", ex);
        }
    }

    @Override
    public Map<String, Long> countCoursesByCategory() {
        String sql = """
                SELECT cat.name, COUNT(c.id) AS cnt
                FROM categories cat
                LEFT JOIN courses c ON c.category_id = cat.id AND c.status = 'PUBLISHED'
                GROUP BY cat.name
                ORDER BY cnt DESC, cat.name ASC
                """;
        Map<String, Long> map = new LinkedHashMap<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getLong("cnt"));
            }
            return map;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count courses by category", ex);
        }
    }

    @Override
    public Map<String, Long> countEnrollmentsLast7Days() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Map<String, Long> series = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            series.put(today.minusDays(i).toString(), 0L);
        }

        String sql = "SELECT enrolled_at FROM enrollments WHERE enrolled_at >= ?";
        Instant sevenDaysAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.from(sevenDaysAgo));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("enrolled_at");
                    if (ts != null) {
                        String day = ts.toInstant().atZone(ZoneOffset.UTC).toLocalDate().toString();
                        if (series.containsKey(day)) {
                            series.put(day, series.get(day) + 1L);
                        }
                    }
                }
            }
            return series;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to query 7-day enrollments", ex);
        }
    }

    @Override
    public Map<String, Double> averageQuizScoreByCourse(long instructorId) {
        String sql = """
                SELECT c.title, COALESCE(AVG(qa.percentage), 0) AS avg_pct
                FROM courses c
                LEFT JOIN quizzes q ON q.course_id = c.id
                LEFT JOIN quiz_attempts qa ON qa.quiz_id = q.id
                WHERE c.instructor_id = ?
                GROUP BY c.id, c.title
                ORDER BY c.title ASC
                """;
        Map<String, Double> map = new LinkedHashMap<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double rounded = Math.round(rs.getDouble("avg_pct") * 10.0) / 10.0;
                    map.put(rs.getString("title"), rounded);
                }
            }
            return map;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to compute quiz averages", ex);
        }
    }

    @Override
    public long countTotalEnrollments() {
        String sql = "SELECT COUNT(*) FROM enrollments";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count total enrollments", ex);
        }
    }

    @Override
    public long countCertificatesIssued() {
        String sql = "SELECT COUNT(*) FROM certificates";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count certificates", ex);
        }
    }

    @Override
    public double estimatedInstructorRevenue(long instructorId) {
        String sql = """
                SELECT COALESCE(SUM(c.price), 0)
                FROM enrollments e
                JOIN courses c ON e.course_id = c.id
                WHERE c.instructor_id = ? AND e.status IN ('ACTIVE', 'COMPLETED')
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to calculate estimated revenue", ex);
        }
    }
}
