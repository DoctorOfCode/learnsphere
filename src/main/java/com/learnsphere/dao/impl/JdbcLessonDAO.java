package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.LessonDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Lesson;
import com.learnsphere.model.LessonType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link LessonDAO} supporting batch sort-order updates.
 */
public class JdbcLessonDAO implements LessonDAO {

    private static final String SELECT_COLS = """
            SELECT l.id, l.section_id, l.title, l.lesson_type, l.video_url, l.content_body,
                   l.resource_url, l.duration_seconds, l.sort_order, l.is_preview
            FROM lessons l
            """;

    @Override
    public Optional<Lesson> findById(Long id) {
        String sql = SELECT_COLS + " WHERE l.id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch lesson", ex);
        }
    }

    @Override
    public List<Lesson> findAll() {
        String sql = SELECT_COLS + " ORDER BY l.section_id, l.sort_order";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Lesson> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load lessons", ex);
        }
    }

    @Override
    public List<Lesson> findBySectionId(long sectionId) {
        String sql = SELECT_COLS + " WHERE l.section_id = ? ORDER BY l.sort_order ASC, l.id ASC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Lesson> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load lessons by section", ex);
        }
    }

    @Override
    public List<Lesson> findByCourseId(long courseId) {
        String sql = SELECT_COLS
                + " JOIN sections s ON l.section_id = s.id WHERE s.course_id = ? ORDER BY s.sort_order ASC, l.sort_order ASC, l.id ASC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Lesson> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load course lessons", ex);
        }
    }

    @Override
    public int countByCourseId(long courseId) {
        String sql = "SELECT COUNT(*) FROM lessons l JOIN sections s ON l.section_id = s.id WHERE s.course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count course lessons", ex);
        }
    }

    @Override
    public int sumDurationSecondsByCourseId(long courseId) {
        String sql = "SELECT COALESCE(SUM(l.duration_seconds), 0) FROM lessons l JOIN sections s ON l.section_id = s.id WHERE s.course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to sum lesson duration", ex);
        }
    }

    @Override
    public int nextSortOrder(long sectionId) {
        String sql = "SELECT COALESCE(MAX(sort_order), 0) + 1 FROM lessons WHERE section_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to compute next lesson order", ex);
        }
    }

    @Override
    public Lesson save(Lesson entity) {
        String sql = """
                INSERT INTO lessons (section_id, title, lesson_type, video_url, content_body,
                                     resource_url, duration_seconds, sort_order, is_preview)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getSectionId());
            ps.setString(2, entity.getTitle());
            ps.setString(3, entity.getLessonType().name());
            ps.setString(4, entity.getVideoUrl());
            ps.setString(5, entity.getContentBody());
            ps.setString(6, entity.getResourceUrl());
            ps.setInt(7, entity.getDurationSeconds());
            ps.setInt(8, entity.getSortOrder());
            ps.setBoolean(9, entity.isPreview());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save lesson", ex);
        }
    }

    @Override
    public void update(Lesson entity) {
        String sql = """
                UPDATE lessons
                SET title = ?, lesson_type = ?, video_url = ?, content_body = ?,
                    resource_url = ?, duration_seconds = ?, sort_order = ?, is_preview = ?
                WHERE id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getTitle());
            ps.setString(2, entity.getLessonType().name());
            ps.setString(3, entity.getVideoUrl());
            ps.setString(4, entity.getContentBody());
            ps.setString(5, entity.getResourceUrl());
            ps.setInt(6, entity.getDurationSeconds());
            ps.setInt(7, entity.getSortOrder());
            ps.setBoolean(8, entity.isPreview());
            ps.setLong(9, entity.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update lesson", ex);
        }
    }

    @Override
    public void updateSortOrdersBatch(List<Lesson> lessons) {
        if (lessons == null || lessons.isEmpty()) {
            return;
        }
        String sql = "UPDATE lessons SET sort_order = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Lesson lesson : lessons) {
                    ps.setInt(1, lesson.getSortOrder());
                    ps.setLong(2, lesson.getId());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to batch update lesson sort orders", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM lessons WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete lesson", ex);
        }
    }

    private Lesson mapRow(ResultSet rs) throws SQLException {
        Lesson l = new Lesson();
        l.setId(rs.getLong("id"));
        l.setSectionId(rs.getLong("section_id"));
        l.setTitle(rs.getString("title"));
        l.setLessonType(LessonType.fromString(rs.getString("lesson_type")));
        l.setVideoUrl(rs.getString("video_url"));
        l.setContentBody(rs.getString("content_body"));
        l.setResourceUrl(rs.getString("resource_url"));
        l.setDurationSeconds(rs.getInt("duration_seconds"));
        l.setSortOrder(rs.getInt("sort_order"));
        l.setPreview(rs.getBoolean("is_preview"));
        return l;
    }
}
