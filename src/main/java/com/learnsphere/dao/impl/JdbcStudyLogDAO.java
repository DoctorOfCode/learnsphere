package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.StudyLogDAO;
import com.learnsphere.exception.DataAccessException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JDBC implementation of {@link StudyLogDAO}.
 */
public class JdbcStudyLogDAO implements StudyLogDAO {

    @Override
    public void addStudyMinutes(long userId, long courseId, LocalDate date, int minutes) {
        if (minutes <= 0) {
            return;
        }
        String updateSql = """
                UPDATE study_logs
                SET minutes_studied = minutes_studied + ?
                WHERE user_id = ? AND course_id = ? AND study_date = ?
                """;
        String insertSql = "INSERT INTO study_logs (user_id, course_id, study_date, minutes_studied) VALUES (?, ?, ?, ?)";
        Date sqlDate = Date.valueOf(date);
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement updPs = conn.prepareStatement(updateSql)) {
                    updPs.setInt(1, minutes);
                    updPs.setLong(2, userId);
                    updPs.setLong(3, courseId);
                    updPs.setDate(4, sqlDate);
                    updated = updPs.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                        insPs.setLong(1, userId);
                        insPs.setLong(2, courseId);
                        insPs.setDate(3, sqlDate);
                        insPs.setInt(4, minutes);
                        insPs.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prev);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to record study log", ex);
        }
    }

    @Override
    public Map<LocalDate, Integer> findDailyMinutes(long userId, int days) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(Math.max(1, days) - 1L);
        Map<LocalDate, Integer> timeline = new LinkedHashMap<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            timeline.put(d, 0);
        }

        String sql = """
                SELECT study_date, SUM(minutes_studied) AS total_mins
                FROM study_logs
                WHERE user_id = ? AND study_date >= ?
                GROUP BY study_date
                ORDER BY study_date ASC
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDate(2, Date.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate d = rs.getDate("study_date").toLocalDate();
                    if (timeline.containsKey(d)) {
                        timeline.put(d, rs.getInt("total_mins"));
                    }
                }
            }
            return timeline;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to query daily study minutes", ex);
        }
    }
}
