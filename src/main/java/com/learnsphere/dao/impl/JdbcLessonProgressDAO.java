package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.LessonProgressDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.LessonProgress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link LessonProgressDAO}.
 */
public class JdbcLessonProgressDAO implements LessonProgressDAO {

    @Override
    public Optional<LessonProgress> findByEnrollmentAndLesson(long enrollmentId, long lessonId) {
        String sql = """
                SELECT id, enrollment_id, lesson_id, is_completed, last_position_seconds,
                       time_spent_seconds, completed_at, last_accessed_at
                FROM lesson_progress
                WHERE enrollment_id = ? AND lesson_id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enrollmentId);
            ps.setLong(2, lessonId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find lesson progress", ex);
        }
    }

    @Override
    public List<LessonProgress> findByEnrollment(long enrollmentId) {
        String sql = """
                SELECT id, enrollment_id, lesson_id, is_completed, last_position_seconds,
                       time_spent_seconds, completed_at, last_accessed_at
                FROM lesson_progress
                WHERE enrollment_id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<LessonProgress> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load lesson progress list", ex);
        }
    }

    @Override
    public void upsertProgress(long enrollmentId, long lessonId, boolean completed,
                               int lastPositionSeconds, int additionalTimeSeconds) {
        String updateSql = """
                UPDATE lesson_progress
                SET is_completed = CASE WHEN is_completed = 1 OR ? = 1 THEN 1 ELSE 0 END,
                    last_position_seconds = ?,
                    time_spent_seconds = time_spent_seconds + ?,
                    completed_at = CASE WHEN ? = 1 THEN COALESCE(completed_at, CURRENT_TIMESTAMP) ELSE completed_at END,
                    last_accessed_at = CURRENT_TIMESTAMP
                WHERE enrollment_id = ? AND lesson_id = ?
                """;
        String insertSql = """
                INSERT INTO lesson_progress
                    (enrollment_id, lesson_id, is_completed, last_position_seconds, time_spent_seconds, completed_at)
                VALUES (?, ?, ?, ?, ?, CASE WHEN ? = 1 THEN CURRENT_TIMESTAMP ELSE NULL END)
                """;
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement updPs = conn.prepareStatement(updateSql)) {
                    updPs.setInt(1, completed ? 1 : 0);
                    updPs.setInt(2, Math.max(0, lastPositionSeconds));
                    updPs.setInt(3, Math.max(0, additionalTimeSeconds));
                    updPs.setInt(4, completed ? 1 : 0);
                    updPs.setLong(5, enrollmentId);
                    updPs.setLong(6, lessonId);
                    updated = updPs.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                        insPs.setLong(1, enrollmentId);
                        insPs.setLong(2, lessonId);
                        insPs.setInt(3, completed ? 1 : 0);
                        insPs.setInt(4, Math.max(0, lastPositionSeconds));
                        insPs.setInt(5, Math.max(0, additionalTimeSeconds));
                        insPs.setInt(6, completed ? 1 : 0);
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
            throw new DataAccessException("Failed to upsert lesson progress", ex);
        }
    }

    @Override
    public int countCompletedLessons(long enrollmentId) {
        String sql = "SELECT COUNT(*) FROM lesson_progress WHERE enrollment_id = ? AND is_completed = 1";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, enrollmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count completed lessons", ex);
        }
    }

    private LessonProgress mapRow(ResultSet rs) throws SQLException {
        LessonProgress lp = new LessonProgress();
        lp.setId(rs.getLong("id"));
        lp.setEnrollmentId(rs.getLong("enrollment_id"));
        lp.setLessonId(rs.getLong("lesson_id"));
        lp.setCompleted(rs.getBoolean("is_completed"));
        lp.setLastPositionSeconds(rs.getInt("last_position_seconds"));
        lp.setTimeSpentSeconds(rs.getInt("time_spent_seconds"));
        Timestamp completedAt = rs.getTimestamp("completed_at");
        lp.setCompletedAt(completedAt == null ? null : completedAt.toInstant());
        Timestamp lastAccess = rs.getTimestamp("last_accessed_at");
        lp.setLastAccessedAt(lastAccess == null ? null : lastAccess.toInstant());
        return lp;
    }
}
