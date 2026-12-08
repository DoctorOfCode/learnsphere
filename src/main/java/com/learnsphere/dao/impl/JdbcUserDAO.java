package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.model.UserFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of {@link UserDAO} using HikariCP connections and {@link UserFactory}.
 */
public class JdbcUserDAO implements UserDAO {

    private static final String BASE_SELECT = """
            SELECT u.id, u.full_name, u.email, u.password_hash, u.avatar_url, u.headline,
                   u.bio, u.current_streak, u.longest_streak, u.last_study_date, u.is_active,
                   u.created_at, r.name AS role_name
            FROM users u
            JOIN roles r ON u.role_id = r.id
            """;

    @Override
    public Optional<User> findById(Long id) {
        String sql = BASE_SELECT + " WHERE u.id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch user by ID: " + id, ex);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = BASE_SELECT + " WHERE LOWER(u.email) = LOWER(?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch user by email", ex);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = BASE_SELECT + " ORDER BY u.created_at DESC";
        return queryList(sql, null);
    }

    @Override
    public List<User> findByRole(RoleType roleType) {
        String sql = BASE_SELECT + " WHERE r.name = ? ORDER BY u.full_name ASC";
        return queryList(sql, roleType.name());
    }

    @Override
    public User save(User entity) {
        String sql = """
                INSERT INTO users (role_id, full_name, email, password_hash, avatar_url, headline, bio, is_active)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getRoleType().getRoleId());
            ps.setString(2, entity.getFullName());
            ps.setString(3, entity.getEmail());
            ps.setString(4, entity.getPasswordHash());
            ps.setString(5, entity.getAvatarUrl());
            ps.setString(6, entity.getHeadline());
            ps.setString(7, entity.getBio());
            ps.setBoolean(8, entity.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
            return entity;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save user", ex);
        }
    }

    @Override
    public void update(User entity) {
        updateProfile(entity.getId(), entity.getFullName(), entity.getHeadline(), entity.getBio());
    }

    @Override
    public void updateProfile(long userId, String fullName, String headline, String bio) {
        String sql = "UPDATE users SET full_name = ?, headline = ?, bio = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, headline);
            ps.setString(3, bio);
            ps.setLong(4, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update user profile", ex);
        }
    }

    @Override
    public void updatePasswordHash(long userId, String passwordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update password hash", ex);
        }
    }

    @Override
    public void updateActiveStatus(long userId, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update user active status", ex);
        }
    }

    @Override
    public void updateUserRole(long userId, RoleType roleType) {
        String sql = "UPDATE users SET role_id = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, roleType.getRoleId());
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update user role", ex);
        }
    }

    @Override
    public void updateStreak(long userId, int currentStreak, int longestStreak, LocalDate lastStudyDate) {
        String sql = "UPDATE users SET current_streak = ?, longest_streak = ?, last_study_date = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentStreak);
            ps.setInt(2, longestStreak);
            ps.setDate(3, lastStudyDate == null ? null : Date.valueOf(lastStudyDate));
            ps.setLong(4, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update learning streak", ex);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete user", ex);
        }
    }

    @Override
    public long countAll() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count users", ex);
        }
    }

    @Override
    public long countByRole(RoleType roleType) {
        String sql = "SELECT COUNT(*) FROM users u JOIN roles r ON u.role_id = r.id WHERE r.name = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roleType.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count users by role", ex);
        }
    }

    private List<User> queryList(String sql, String roleParam) {
        List<User> list = new ArrayList<>();
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (roleParam != null) {
                ps.setString(1, roleParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to query users", ex);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = UserFactory.createFromRoleName(rs.getString("role_name"));
        user.setId(rs.getLong("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setAvatarUrl(rs.getString("avatar_url"));
        user.setHeadline(rs.getString("headline"));
        user.setBio(rs.getString("bio"));
        user.setCurrentStreak(rs.getInt("current_streak"));
        user.setLongestStreak(rs.getInt("longest_streak"));
        Date studyDate = rs.getDate("last_study_date");
        user.setLastStudyDate(studyDate == null ? null : studyDate.toLocalDate());
        user.setActive(rs.getBoolean("is_active"));
        Timestamp created = rs.getTimestamp("created_at");
        user.setCreatedAt(created == null ? null : created.toInstant());
        return user;
    }
}
