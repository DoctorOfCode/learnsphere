package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.ReviewDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Review;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link ReviewDAO}.
 */
public class JdbcReviewDAO implements ReviewDAO {

    private static final String SELECT_SQL = """
            SELECT r.id, r.course_id, r.student_id, r.rating, r.title, r.comment, r.created_at,
                   u.full_name AS student_name
            FROM reviews r
            JOIN users u ON r.student_id = u.id
            """;

    @Override
    public Optional<Review> findById(Long id) {
        String sql = SELECT_SQL + " WHERE r.id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch review", ex);
        }
    }

    @Override
    public List<Review> findAll() {
        String sql = SELECT_SQL + " ORDER BY r.created_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Review> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list reviews", ex);
        }
    }

    @Override
    public List<Review> findByCourseId(long courseId) {
        String sql = SELECT_SQL + " WHERE r.course_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Review> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load course reviews", ex);
        }
    }

    @Override
    public Optional<Review> findByCourseAndStudent(long courseId, long studentId) {
        String sql = SELECT_SQL + " WHERE r.course_id = ? AND r.student_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            ps.setLong(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find student review", ex);
        }
    }

    @Override
    public Review upsertReview(Review review) {
        String updateSql = "UPDATE reviews SET rating = ?, title = ?, comment = ? WHERE course_id = ? AND student_id = ?";
        String insertSql = "INSERT INTO reviews (course_id, student_id, rating, title, comment) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int updated;
                try (PreparedStatement updPs = conn.prepareStatement(updateSql)) {
                    updPs.setInt(1, review.getRating());
                    updPs.setString(2, review.getTitle());
                    updPs.setString(3, review.getComment());
                    updPs.setLong(4, review.getCourseId());
                    updPs.setLong(5, review.getStudentId());
                    updated = updPs.executeUpdate();
                }
                if (updated == 0) {
                    try (PreparedStatement insPs = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        insPs.setLong(1, review.getCourseId());
                        insPs.setLong(2, review.getStudentId());
                        insPs.setInt(3, review.getRating());
                        insPs.setString(4, review.getTitle());
                        insPs.setString(5, review.getComment());
                        insPs.executeUpdate();
                        try (ResultSet keys = insPs.getGeneratedKeys()) {
                            if (keys.next()) {
                                review.setId(keys.getLong(1));
                            }
                        }
                    }
                }
                conn.commit();
                return review;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prev);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save review", ex);
        }
    }

    @Override
    public Review save(Review entity) {
        return upsertReview(entity);
    }

    @Override
    public void update(Review entity) {
        upsertReview(entity);
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete review", ex);
        }
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setCourseId(rs.getLong("course_id"));
        r.setStudentId(rs.getLong("student_id"));
        r.setRating(rs.getInt("rating"));
        r.setTitle(rs.getString("title"));
        r.setComment(rs.getString("comment"));
        Timestamp created = rs.getTimestamp("created_at");
        r.setCreatedAt(created == null ? null : created.toInstant());
        r.setStudentName(rs.getString("student_name"));
        return r;
    }
}
