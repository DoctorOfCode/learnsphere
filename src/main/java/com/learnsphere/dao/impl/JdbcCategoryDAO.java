package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.CategoryDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Category;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link CategoryDAO}.
 */
public class JdbcCategoryDAO implements CategoryDAO {

    @Override
    public Optional<Category> findById(Long id) {
        String sql = "SELECT id, name, slug, icon_class, description FROM categories WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs, false)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch category", ex);
        }
    }

    @Override
    public Optional<Category> findBySlug(String slug) {
        String sql = "SELECT id, name, slug, icon_class, description FROM categories WHERE slug = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, slug);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs, false)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch category by slug", ex);
        }
    }

    @Override
    public List<Category> findAll() {
        return findAllWithCourseCounts();
    }

    @Override
    public List<Category> findAllWithCourseCounts() {
        String sql = """
                SELECT cat.id, cat.name, cat.slug, cat.icon_class, cat.description,
                       COUNT(c.id) AS course_count
                FROM categories cat
                LEFT JOIN courses c ON c.category_id = cat.id AND c.status = 'PUBLISHED'
                GROUP BY cat.id, cat.name, cat.slug, cat.icon_class, cat.description
                ORDER BY cat.name ASC
                """;
        List<Category> list = new ArrayList<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs, true));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list categories", ex);
        }
    }

    @Override
    public Category save(Category entity) {
        String sql = "INSERT INTO categories (name, slug, icon_class, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entity.getName());
            ps.setString(2, entity.getSlug());
            ps.setString(3, entity.getIconClass());
            ps.setString(4, entity.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create category", ex);
        }
    }

    @Override
    public void update(Category entity) {
        String sql = "UPDATE categories SET name = ?, slug = ?, icon_class = ?, description = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entity.getName());
            ps.setString(2, entity.getSlug());
            ps.setString(3, entity.getIconClass());
            ps.setString(4, entity.getDescription());
            ps.setLong(5, entity.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update category", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete category", ex);
        }
    }

    private Category mapRow(ResultSet rs, boolean includeCount) throws SQLException {
        Category c = new Category();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setSlug(rs.getString("slug"));
        c.setIconClass(rs.getString("icon_class"));
        c.setDescription(rs.getString("description"));
        if (includeCount) {
            c.setCourseCount(rs.getInt("course_count"));
        }
        return c;
    }
}
