package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.WishlistDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link WishlistDAO}.
 */
public class JdbcWishlistDAO implements WishlistDAO {

    @Override
    public boolean exists(long userId, long courseId) {
        String sql = "SELECT 1 FROM wishlist WHERE user_id = ? AND course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to check wishlist", ex);
        }
    }

    @Override
    public void add(long userId, long courseId) {
        if (exists(userId, courseId)) {
            return;
        }
        String sql = "INSERT INTO wishlist (user_id, course_id) VALUES (?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to add wishlist item", ex);
        }
    }

    @Override
    public void remove(long userId, long courseId) {
        String sql = "DELETE FROM wishlist WHERE user_id = ? AND course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, courseId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to remove wishlist item", ex);
        }
    }

    @Override
    public List<Course> findCoursesByUser(long userId) {
        String sql = """
                SELECT c.id, c.instructor_id, c.category_id, c.title, c.slug, c.subtitle,
                       c.level, c.status, c.thumbnail_url, c.duration_minutes, c.price,
                       u.full_name AS instructor_name, cat.name AS category_name
                FROM wishlist w
                JOIN courses c ON w.course_id = c.id
                JOIN users u ON c.instructor_id = u.id
                JOIN categories cat ON c.category_id = cat.id
                WHERE w.user_id = ? AND c.status = 'PUBLISHED'
                ORDER BY w.created_at DESC
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Course> list = new ArrayList<>();
                while (rs.next()) {
                    Course c = Course.builder()
                            .id(rs.getLong("id"))
                            .instructorId(rs.getLong("instructor_id"))
                            .categoryId(rs.getLong("category_id"))
                            .title(rs.getString("title"))
                            .slug(rs.getString("slug"))
                            .subtitle(rs.getString("subtitle"))
                            .level(CourseLevel.fromString(rs.getString("level")))
                            .status(CourseStatus.fromString(rs.getString("status")))
                            .thumbnailUrl(rs.getString("thumbnail_url"))
                            .durationMinutes(rs.getInt("duration_minutes"))
                            .price(rs.getBigDecimal("price"))
                            .instructorName(rs.getString("instructor_name"))
                            .categoryName(rs.getString("category_name"))
                            .build();
                    list.add(c);
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load wishlist courses", ex);
        }
    }

    @Override
    public List<Long> findCourseIdsByUser(long userId) {
        String sql = "SELECT course_id FROM wishlist WHERE user_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Long> ids = new ArrayList<>();
                while (rs.next()) {
                    ids.add(rs.getLong("course_id"));
                }
                return ids;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load wishlist course IDs", ex);
        }
    }
}
