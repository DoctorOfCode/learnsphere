package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.SectionDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Section;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link SectionDAO}.
 */
public class JdbcSectionDAO implements SectionDAO {

    @Override
    public Optional<Section> findById(Long id) {
        String sql = "SELECT id, course_id, title, sort_order FROM sections WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch section", ex);
        }
    }

    @Override
    public List<Section> findAll() {
        String sql = "SELECT id, course_id, title, sort_order FROM sections ORDER BY course_id, sort_order";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Section> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch sections", ex);
        }
    }

    @Override
    public List<Section> findByCourseId(long courseId) {
        String sql = "SELECT id, course_id, title, sort_order FROM sections WHERE course_id = ? ORDER BY sort_order ASC, id ASC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Section> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load sections for course", ex);
        }
    }

    @Override
    public int nextSortOrder(long courseId) {
        String sql = "SELECT COALESCE(MAX(sort_order), 0) + 1 FROM sections WHERE course_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to compute next section order", ex);
        }
    }

    @Override
    public Section save(Section entity) {
        String sql = "INSERT INTO sections (course_id, title, sort_order) VALUES (?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getCourseId());
            ps.setString(2, entity.getTitle());
            ps.setInt(3, entity.getSortOrder());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save section", ex);
        }
    }

    @Override
    public void update(Section entity) {
        String sql = "UPDATE sections SET title = ?, sort_order = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getTitle());
            ps.setInt(2, entity.getSortOrder());
            ps.setLong(3, entity.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update section", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM sections WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete section", ex);
        }
    }

    private Section mapRow(ResultSet rs) throws SQLException {
        Section s = new Section();
        s.setId(rs.getLong("id"));
        s.setCourseId(rs.getLong("course_id"));
        s.setTitle(rs.getString("title"));
        s.setSortOrder(rs.getInt("sort_order"));
        return s;
    }
}
