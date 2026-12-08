package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.AssignmentDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Assignment;
import com.learnsphere.model.Submission;
import com.learnsphere.model.SubmissionStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link AssignmentDAO}.
 */
public class JdbcAssignmentDAO implements AssignmentDAO {

    private static final String SUB_SELECT = """
            SELECT s.id, s.assignment_id, s.student_id, s.submission_text, s.attachment_url,
                   s.score, s.feedback, s.status, s.graded_by, s.submitted_at, s.graded_at,
                   a.title AS assignment_title, a.max_points, a.course_id,
                   c.title AS course_title,
                   u.full_name AS student_name, u.email AS student_email
            FROM submissions s
            JOIN assignments a ON s.assignment_id = a.id
            JOIN courses c ON a.course_id = c.id
            JOIN users u ON s.student_id = u.id
            """;

    @Override
    public Optional<Assignment> findById(Long id) {
        String sql = "SELECT id, course_id, title, instructions, max_points, due_at, created_at FROM assignments WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapAssignment(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch assignment", ex);
        }
    }

    @Override
    public List<Assignment> findAll() {
        String sql = "SELECT id, course_id, title, instructions, max_points, due_at, created_at FROM assignments ORDER BY created_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Assignment> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapAssignment(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list assignments", ex);
        }
    }

    @Override
    public List<Assignment> findByCourseId(long courseId) {
        String sql = "SELECT id, course_id, title, instructions, max_points, due_at, created_at FROM assignments WHERE course_id = ? ORDER BY id ASC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Assignment> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapAssignment(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load assignments for course", ex);
        }
    }

    @Override
    public Assignment save(Assignment entity) {
        String sql = "INSERT INTO assignments (course_id, title, instructions, max_points, due_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getCourseId());
            ps.setString(2, entity.getTitle());
            ps.setString(3, entity.getInstructions());
            ps.setInt(4, entity.getMaxPoints());
            if (entity.getDueAt() == null) {
                ps.setNull(5, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(5, Timestamp.from(entity.getDueAt()));
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create assignment", ex);
        }
    }

    @Override
    public void update(Assignment entity) {
        String sql = "UPDATE assignments SET title = ?, instructions = ?, max_points = ?, due_at = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getTitle());
            ps.setString(2, entity.getInstructions());
            ps.setInt(3, entity.getMaxPoints());
            if (entity.getDueAt() == null) {
                ps.setNull(4, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(4, Timestamp.from(entity.getDueAt()));
            }
            ps.setLong(5, entity.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update assignment", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM assignments WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete assignment", ex);
        }
    }

    @Override
    public Optional<Submission> findSubmission(long assignmentId, long studentId) {
        String sql = SUB_SELECT + " WHERE s.assignment_id = ? AND s.student_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assignmentId);
            ps.setLong(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSubmission(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find student submission", ex);
        }
    }

    @Override
    public Optional<Submission> findSubmissionById(long submissionId) {
        String sql = SUB_SELECT + " WHERE s.id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, submissionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSubmission(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find submission by id", ex);
        }
    }

    @Override
    public List<Submission> findSubmissionsByCourse(long courseId) {
        String sql = SUB_SELECT + " WHERE a.course_id = ? ORDER BY s.submitted_at DESC";
        return querySubmissions(sql, courseId);
    }

    @Override
    public List<Submission> findSubmissionsByInstructor(long instructorId) {
        String sql = SUB_SELECT + " WHERE c.instructor_id = ? ORDER BY s.status ASC, s.submitted_at DESC";
        return querySubmissions(sql, instructorId);
    }

    @Override
    public List<Submission> findSubmissionsByStudent(long studentId) {
        String sql = SUB_SELECT + " WHERE s.student_id = ? ORDER BY s.submitted_at DESC";
        return querySubmissions(sql, studentId);
    }

    @Override
    public Submission saveOrUpdateSubmission(Submission submission) {
        String updateSql = """
                UPDATE submissions
                SET submission_text = ?, attachment_url = ?, status = 'SUBMITTED', submitted_at = CURRENT_TIMESTAMP
                WHERE assignment_id = ? AND student_id = ?
                """;
        String insertSql = """
                INSERT INTO submissions (assignment_id, student_id, submission_text, attachment_url, status)
                VALUES (?, ?, ?, ?, 'SUBMITTED')
                """;
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement updPs = conn.prepareStatement(updateSql)) {
                    updPs.setString(1, submission.getSubmissionText());
                    updPs.setString(2, submission.getAttachmentUrl());
                    updPs.setLong(3, submission.getAssignmentId());
                    updPs.setLong(4, submission.getStudentId());
                    updated = updPs.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement insPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        insPs.setLong(1, submission.getAssignmentId());
                        insPs.setLong(2, submission.getStudentId());
                        insPs.setString(3, submission.getSubmissionText());
                        insPs.setString(4, submission.getAttachmentUrl());
                        insPs.executeUpdate();
                        try (ResultSet keys = insPs.getGeneratedKeys()) {
                            if (keys.next()) {
                                submission.setId(keys.getLong(1));
                            }
                        }
                    }
                }
                conn.commit();
                return submission;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prev);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save assignment submission", ex);
        }
    }

    @Override
    public void gradeSubmission(long submissionId, int score, String feedback, long graderId) {
        String sql = """
                UPDATE submissions
                SET score = ?, feedback = ?, status = 'GRADED', graded_by = ?, graded_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, score);
            ps.setString(2, feedback);
            ps.setLong(3, graderId);
            ps.setLong(4, submissionId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to grade submission", ex);
        }
    }

    private List<Submission> querySubmissions(String sql, long idParam) {
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idParam);
            try (ResultSet rs = ps.executeQuery()) {
                List<Submission> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapSubmission(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to query submissions", ex);
        }
    }

    private Assignment mapAssignment(ResultSet rs) throws SQLException {
        Assignment a = new Assignment();
        a.setId(rs.getLong("id"));
        a.setCourseId(rs.getLong("course_id"));
        a.setTitle(rs.getString("title"));
        a.setInstructions(rs.getString("instructions"));
        a.setMaxPoints(rs.getInt("max_points"));
        Timestamp due = rs.getTimestamp("due_at");
        a.setDueAt(due == null ? null : due.toInstant());
        Timestamp created = rs.getTimestamp("created_at");
        a.setCreatedAt(created == null ? null : created.toInstant());
        return a;
    }

    private Submission mapSubmission(ResultSet rs) throws SQLException {
        Submission s = new Submission();
        s.setId(rs.getLong("id"));
        s.setAssignmentId(rs.getLong("assignment_id"));
        s.setStudentId(rs.getLong("student_id"));
        s.setSubmissionText(rs.getString("submission_text"));
        s.setAttachmentUrl(rs.getString("attachment_url"));
        int scoreVal = rs.getInt("score");
        s.setScore(rs.wasNull() ? null : scoreVal);
        s.setFeedback(rs.getString("feedback"));
        s.setStatus(SubmissionStatus.fromString(rs.getString("status")));
        long gb = rs.getLong("graded_by");
        s.setGradedBy(rs.wasNull() ? null : gb);
        Timestamp subAt = rs.getTimestamp("submitted_at");
        s.setSubmittedAt(subAt == null ? null : subAt.toInstant());
        Timestamp gradedAt = rs.getTimestamp("graded_at");
        s.setGradedAt(gradedAt == null ? null : gradedAt.toInstant());
        s.setAssignmentTitle(rs.getString("assignment_title"));
        s.setMaxPoints(rs.getInt("max_points"));
        s.setCourseId(rs.getLong("course_id"));
        s.setCourseTitle(rs.getString("course_title"));
        s.setStudentName(rs.getString("student_name"));
        s.setStudentEmail(rs.getString("student_email"));
        return s;
    }
}
