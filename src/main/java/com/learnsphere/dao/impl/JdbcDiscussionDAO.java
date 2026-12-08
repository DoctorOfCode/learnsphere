package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.DiscussionDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.Discussion;
import com.learnsphere.model.Reply;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC implementation of {@link DiscussionDAO}.
 */
public class JdbcDiscussionDAO implements DiscussionDAO {

    @Override
    public List<Discussion> findByCourseId(long courseId) {
        String dSql = """
                SELECT d.id, d.course_id, d.author_id, d.title, d.body, d.is_resolved, d.is_pinned, d.created_at,
                       u.full_name AS author_name, r.name AS author_role
                FROM discussions d
                JOIN users u ON d.author_id = u.id
                JOIN roles r ON u.role_id = r.id
                WHERE d.course_id = ?
                ORDER BY d.is_pinned DESC, d.created_at DESC
                """;
        String rSql = """
                SELECT rp.id, rp.discussion_id, rp.author_id, rp.body, rp.is_accepted, rp.created_at,
                       u.full_name AS author_name, r.name AS author_role
                FROM replies rp
                JOIN discussions d ON rp.discussion_id = d.id
                JOIN users u ON rp.author_id = u.id
                JOIN roles r ON u.role_id = r.id
                WHERE d.course_id = ?
                ORDER BY rp.is_accepted DESC, rp.created_at ASC
                """;
        try (Connection conn = DataSourceProvider.getConnection()) {
            Map<Long, Discussion> map = new LinkedHashMap<>();
            try (PreparedStatement dPs = conn.prepareStatement(dSql)) {
                dPs.setLong(1, courseId);
                try (ResultSet rs = dPs.executeQuery()) {
                    while (rs.next()) {
                        Discussion d = mapDiscussion(rs);
                        map.put(d.getId(), d);
                    }
                }
            }
            if (!map.isEmpty()) {
                try (PreparedStatement rPs = conn.prepareStatement(rSql)) {
                    rPs.setLong(1, courseId);
                    try (ResultSet rs = rPs.executeQuery()) {
                        while (rs.next()) {
                            Reply reply = mapReply(rs);
                            Discussion parent = map.get(reply.getDiscussionId());
                            if (parent != null) {
                                parent.getReplies().add(reply);
                            }
                        }
                    }
                }
            }
            return new ArrayList<>(map.values());
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load course discussions", ex);
        }
    }

    @Override
    public Optional<Discussion> findById(long discussionId) {
        String sql = """
                SELECT d.id, d.course_id, d.author_id, d.title, d.body, d.is_resolved, d.is_pinned, d.created_at,
                       u.full_name AS author_name, r.name AS author_role
                FROM discussions d
                JOIN users u ON d.author_id = u.id
                JOIN roles r ON u.role_id = r.id
                WHERE d.id = ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, discussionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapDiscussion(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find discussion", ex);
        }
    }

    @Override
    public Discussion saveDiscussion(Discussion discussion) {
        String sql = "INSERT INTO discussions (course_id, author_id, title, body, is_resolved, is_pinned) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, discussion.getCourseId());
            ps.setLong(2, discussion.getAuthorId());
            ps.setString(3, discussion.getTitle());
            ps.setString(4, discussion.getBody());
            ps.setBoolean(5, discussion.isResolved());
            ps.setBoolean(6, discussion.isPinned());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    discussion.setId(keys.getLong(1));
                }
            }
            return discussion;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to post discussion", ex);
        }
    }

    @Override
    public Reply saveReply(Reply reply) {
        String sql = "INSERT INTO replies (discussion_id, author_id, body, is_accepted) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, reply.getDiscussionId());
            ps.setLong(2, reply.getAuthorId());
            ps.setString(3, reply.getBody());
            ps.setBoolean(4, reply.isAccepted());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    reply.setId(keys.getLong(1));
                }
            }
            return reply;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to post reply", ex);
        }
    }

    @Override
    public void markResolved(long discussionId, boolean resolved) {
        String sql = "UPDATE discussions SET is_resolved = ? WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, resolved);
            ps.setLong(2, discussionId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update discussion status", ex);
        }
    }

    @Override
    public void markAcceptedReply(long discussionId, long replyId) {
        String resetSql = "UPDATE replies SET is_accepted = 0 WHERE discussion_id = ?";
        String acceptSql = "UPDATE replies SET is_accepted = 1 WHERE id = ? AND discussion_id = ?";
        String resolveSql = "UPDATE discussions SET is_resolved = 1 WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection()) {
            boolean prev = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement(resetSql)) {
                    ps1.setLong(1, discussionId);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(acceptSql)) {
                    ps2.setLong(1, replyId);
                    ps2.setLong(2, discussionId);
                    ps2.executeUpdate();
                }
                try (PreparedStatement ps3 = conn.prepareStatement(resolveSql)) {
                    ps3.setLong(1, discussionId);
                    ps3.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(prev);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to mark accepted reply", ex);
        }
    }

    @Override
    public int countByUser(long userId) {
        String sql = "SELECT COUNT(*) FROM discussions WHERE author_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count user discussions", ex);
        }
    }

    private Discussion mapDiscussion(ResultSet rs) throws SQLException {
        Discussion d = new Discussion();
        d.setId(rs.getLong("id"));
        d.setCourseId(rs.getLong("course_id"));
        d.setAuthorId(rs.getLong("author_id"));
        d.setTitle(rs.getString("title"));
        d.setBody(rs.getString("body"));
        d.setResolved(rs.getBoolean("is_resolved"));
        d.setPinned(rs.getBoolean("is_pinned"));
        Timestamp ts = rs.getTimestamp("created_at");
        d.setCreatedAt(ts == null ? null : ts.toInstant());
        d.setAuthorName(rs.getString("author_name"));
        d.setAuthorRole(rs.getString("author_role"));
        return d;
    }

    private Reply mapReply(ResultSet rs) throws SQLException {
        Reply r = new Reply();
        r.setId(rs.getLong("id"));
        r.setDiscussionId(rs.getLong("discussion_id"));
        r.setAuthorId(rs.getLong("author_id"));
        r.setBody(rs.getString("body"));
        r.setAccepted(rs.getBoolean("is_accepted"));
        Timestamp ts = rs.getTimestamp("created_at");
        r.setCreatedAt(ts == null ? null : ts.toInstant());
        r.setAuthorName(rs.getString("author_name"));
        r.setAuthorRole(rs.getString("author_role"));
        return r;
    }
}
