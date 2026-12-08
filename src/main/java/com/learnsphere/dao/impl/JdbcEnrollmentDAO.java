package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.EnrollmentStatus;
import com.learnsphere.model.Notification;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC implementation of {@link EnrollmentDAO} featuring transactional enrollment
 * with row-level seat locking and welcome notification persistence.
 */
public class JdbcEnrollmentDAO implements EnrollmentDAO {

    private static final String BASE_SELECT = """
            SELECT e.id, e.student_id, e.course_id, e.status, e.progress_percent,
                   e.last_lesson_id, e.enrolled_at, e.completed_at,
                   c.title AS course_title, c.slug AS course_slug, c.thumbnail_url AS course_thumbnail,
                   cat.name AS category_name, inst.full_name AS instructor_name,
                   stu.full_name AS student_name, stu.email AS student_email,
                   ll.title AS last_lesson_title
            FROM enrollments e
            JOIN courses c ON e.course_id = c.id
            JOIN categories cat ON c.category_id = cat.id
            JOIN users inst ON c.instructor_id = inst.id
            JOIN users stu ON e.student_id = stu.id
            LEFT JOIN lessons ll ON e.last_lesson_id = ll.id
            """;

    @Override
    public Optional<Enrollment> findById(Long id) {
        String sql = BASE_SELECT + " WHERE e.id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch enrollment", ex);
        }
    }

    @Override
    public Optional<Enrollment> findByStudentAndCourse(long studentId, long courseId) {
        String sql = BASE_SELECT + " WHERE e.student_id = ? AND e.course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check enrollment", ex);
        }
    }

    @Override
    public List<Enrollment> findAll() {
        String sql = BASE_SELECT + " ORDER BY e.enrolled_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Enrollment> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list enrollments", ex);
        }
    }

    @Override
    public List<Enrollment> findByStudent(long studentId) {
        String sql = BASE_SELECT + " WHERE e.student_id = ? ORDER BY e.enrolled_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Enrollment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load student enrollments", ex);
        }
    }

    @Override
    public List<Enrollment> findByCourse(long courseId) {
        String sql = BASE_SELECT + " WHERE e.course_id = ? ORDER BY e.enrolled_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Enrollment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load course enrollments", ex);
        }
    }

    @Override
    public int countActiveByCourse(long courseId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_id = ? AND status IN ('ACTIVE', 'COMPLETED')";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count active enrollments", ex);
        }
    }

    @Override
    public Map<Long, Integer> countAllByCourse() {
        String sql = "SELECT course_id, COUNT(*) AS cnt FROM enrollments WHERE status IN ('ACTIVE', 'COMPLETED') GROUP BY course_id";
        Map<Long, Integer> counts = new HashMap<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getLong("course_id"), rs.getInt("cnt"));
            }
            return counts;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count enrollments by course", ex);
        }
    }

    @Override
    public Enrollment enrollWithNotificationTransaction(long studentId, long courseId, int maxSeats, Notification welcomeNotification) {
        String lockCourseSql = "SELECT id FROM courses WHERE id = ? FOR UPDATE";
        String countSql = "SELECT COUNT(*) FROM enrollments WHERE course_id = ? AND status IN ('ACTIVE', 'COMPLETED')";
        String dupSql = "SELECT id FROM enrollments WHERE student_id = ? AND course_id = ?";
        String insertEnrollSql = "INSERT INTO enrollments (student_id, course_id, status, progress_percent) VALUES (?, ?, 'ACTIVE', 0.00)";
        String insertNotifSql = "INSERT INTO notifications (user_id, title, message, type, target_url) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement lockPs = conn.prepareStatement(lockCourseSql)) {
                    lockPs.setLong(1, courseId);
                    try (ResultSet rs = lockPs.executeQuery()) {
                        if (!rs.next()) {
                            throw new EnrollmentException("Course does not exist.", 404);
                        }
                    }
                }

                try (PreparedStatement dupPs = conn.prepareStatement(dupSql)) {
                    dupPs.setLong(1, studentId);
                    dupPs.setLong(2, courseId);
                    try (ResultSet rs = dupPs.executeQuery()) {
                        if (rs.next()) {
                            throw new EnrollmentException("You are already enrolled in this course.");
                        }
                    }
                }

                try (PreparedStatement cntPs = conn.prepareStatement(countSql)) {
                    cntPs.setLong(1, courseId);
                    try (ResultSet rs = cntPs.executeQuery()) {
                        int activeCount = rs.next() ? rs.getInt(1) : 0;
                        if (activeCount >= maxSeats) {
                            throw new EnrollmentException("All " + maxSeats + " seats for this course are currently filled.");
                        }
                    }
                }

                Enrollment enrollment = new Enrollment();
                enrollment.setStudentId(studentId);
                enrollment.setCourseId(courseId);
                enrollment.setStatus(EnrollmentStatus.ACTIVE);
                enrollment.setProgressPercent(BigDecimal.ZERO);
                enrollment.setEnrolledAt(Instant.now());

                try (PreparedStatement insPs = conn.prepareStatement(insertEnrollSql, Statement.RETURN_GENERATED_KEYS)) {
                    insPs.setLong(1, studentId);
                    insPs.setLong(2, courseId);
                    insPs.executeUpdate();
                    try (ResultSet keys = insPs.getGeneratedKeys()) {
                        if (keys.next()) {
                            enrollment.setId(keys.getLong(1));
                        }
                    }
                }

                if (welcomeNotification != null) {
                    try (PreparedStatement notifPs = conn.prepareStatement(insertNotifSql)) {
                        notifPs.setLong(1, welcomeNotification.getUserId());
                        notifPs.setString(2, welcomeNotification.getTitle());
                        notifPs.setString(3, welcomeNotification.getMessage());
                        notifPs.setString(4, welcomeNotification.getType().name());
                        notifPs.setString(5, welcomeNotification.getTargetUrl());
                        notifPs.executeUpdate();
                    }
                }

                conn.commit();
                return enrollment;
            } catch (RuntimeException | SQLException ex) {
                conn.rollback();
                if (ex instanceof EnrollmentException eex) {
                    throw eex;
                }
                throw new DataAccessException("Enrollment transaction failed and was rolled back", ex);
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Database connection error during enrollment", ex);
        }
    }

    @Override
    public Enrollment save(Enrollment entity) {
        String sql = "INSERT INTO enrollments (student_id, course_id, status, progress_percent, last_lesson_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getStudentId());
            ps.setLong(2, entity.getCourseId());
            ps.setString(3, entity.getStatus().name());
            ps.setBigDecimal(4, entity.getProgressPercent());
            if (entity.getLastLessonId() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, entity.getLastLessonId());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save enrollment", ex);
        }
    }

    @Override
    public void update(Enrollment entity) {
        updateProgress(entity.getId(), entity.getProgressPercent(), entity.getLastLessonId(),
                entity.getStatus() == EnrollmentStatus.COMPLETED);
    }

    @Override
    public void updateProgress(long enrollmentId, BigDecimal progressPercent, Long lastLessonId, boolean completed) {
        String sql = """
                UPDATE enrollments
                SET progress_percent = ?,
                    last_lesson_id = COALESCE(?, last_lesson_id),
                    status = ?,
                    completed_at = CASE WHEN ? THEN COALESCE(completed_at, CURRENT_TIMESTAMP) ELSE completed_at END
                WHERE id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, progressPercent);
            if (lastLessonId == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, lastLessonId);
            }
            ps.setString(3, completed ? EnrollmentStatus.COMPLETED.name() : EnrollmentStatus.ACTIVE.name());
            ps.setBoolean(4, completed);
            ps.setLong(5, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update enrollment progress", ex);
        }
    }

    @Override
    public void updateLastLesson(long enrollmentId, long lastLessonId) {
        String sql = "UPDATE enrollments SET last_lesson_id = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, lastLessonId);
            ps.setLong(2, enrollmentId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update last lesson pointer", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete enrollment", ex);
        }
    }

    @Override
    public Map<Long, List<Long>> findCourseCoEnrollments() {
        String sql = "SELECT student_id, course_id FROM enrollments WHERE status IN ('ACTIVE', 'COMPLETED')";
        Map<Long, List<Long>> studentCourses = new HashMap<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                studentCourses
                        .computeIfAbsent(rs.getLong("student_id"), k -> new ArrayList<>())
                        .add(rs.getLong("course_id"));
            }
            return studentCourses;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch co-enrollment matrix", ex);
        }
    }

    private Enrollment mapRow(ResultSet rs) throws SQLException {
        Enrollment e = new Enrollment();
        e.setId(rs.getLong("id"));
        e.setStudentId(rs.getLong("student_id"));
        e.setCourseId(rs.getLong("course_id"));
        e.setStatus(EnrollmentStatus.fromString(rs.getString("status")));
        e.setProgressPercent(rs.getBigDecimal("progress_percent"));
        long lastLesson = rs.getLong("last_lesson_id");
        e.setLastLessonId(rs.wasNull() ? null : lastLesson);
        Timestamp enrolledAt = rs.getTimestamp("enrolled_at");
        e.setEnrolledAt(enrolledAt == null ? null : enrolledAt.toInstant());
        Timestamp completedAt = rs.getTimestamp("completed_at");
        e.setCompletedAt(completedAt == null ? null : completedAt.toInstant());
        e.setCourseTitle(rs.getString("course_title"));
        e.setCourseSlug(rs.getString("course_slug"));
        e.setCourseThumbnail(rs.getString("course_thumbnail"));
        e.setCategoryName(rs.getString("category_name"));
        e.setInstructorName(rs.getString("instructor_name"));
        e.setStudentName(rs.getString("student_name"));
        e.setStudentEmail(rs.getString("student_email"));
        e.setLastLessonTitle(rs.getString("last_lesson_title"));
        return e;
    }
}
