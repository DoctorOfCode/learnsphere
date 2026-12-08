package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.BadgeDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Badge;
import com.learnsphere.model.UserBadge;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link BadgeDAO}.
 */
public class JdbcBadgeDAO implements BadgeDAO {

    @Override
    public List<Badge> findAllBadges() {
        String sql = "SELECT id, code, name, description, icon_class, criteria_type, criteria_threshold FROM badges ORDER BY id ASC";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Badge> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapBadge(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch badges", ex);
        }
    }

    @Override
    public List<UserBadge> findUserBadges(long userId) {
        String sql = """
                SELECT ub.id, ub.user_id, ub.badge_id, ub.awarded_at,
                       b.code, b.name, b.description, b.icon_class, b.criteria_type, b.criteria_threshold
                FROM user_badges ub
                JOIN badges b ON ub.badge_id = b.id
                WHERE ub.user_id = ?
                ORDER BY ub.awarded_at DESC
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<UserBadge> list = new ArrayList<>();
                while (rs.next()) {
                    UserBadge ub = new UserBadge();
                    ub.setId(rs.getLong("id"));
                    ub.setUserId(rs.getLong("user_id"));
                    ub.setBadgeId(rs.getLong("badge_id"));
                    Timestamp ts = rs.getTimestamp("awarded_at");
                    ub.setAwardedAt(ts == null ? null : ts.toInstant());

                    Badge b = new Badge();
                    b.setId(ub.getBadgeId());
                    b.setCode(rs.getString("code"));
                    b.setName(rs.getString("name"));
                    b.setDescription(rs.getString("description"));
                    b.setIconClass(rs.getString("icon_class"));
                    b.setCriteriaType(rs.getString("criteria_type"));
                    b.setCriteriaThreshold(rs.getInt("criteria_threshold"));
                    ub.setBadge(b);
                    list.add(ub);
                }
                return list;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load user badges", ex);
        }
    }

    @Override
    public boolean awardBadgeIfAbsent(long userId, long badgeId) {
        String checkSql = "SELECT 1 FROM user_badges WHERE user_id = ? AND badge_id = ?";
        String insertSql = "INSERT INTO user_badges (user_id, badge_id) VALUES (?, ?)";
        try (Connection conn = DataSourceProvider.getConnection()) {
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setLong(1, userId);
                checkPs.setLong(2, badgeId);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }
            try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                insPs.setLong(1, userId);
                insPs.setLong(2, badgeId);
                insPs.executeUpdate();
                return true;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to award badge", ex);
        }
    }

    private Badge mapBadge(ResultSet rs) throws SQLException {
        Badge b = new Badge();
        b.setId(rs.getLong("id"));
        b.setCode(rs.getString("code"));
        b.setName(rs.getString("name"));
        b.setDescription(rs.getString("description"));
        b.setIconClass(rs.getString("icon_class"));
        b.setCriteriaType(rs.getString("criteria_type"));
        b.setCriteriaThreshold(rs.getInt("criteria_threshold"));
        return b;
    }
}
