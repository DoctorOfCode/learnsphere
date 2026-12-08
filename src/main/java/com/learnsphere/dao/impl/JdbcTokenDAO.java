package com.learnsphere.dao.impl;

import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.dao.TokenDAO;
import com.learnsphere.exception.DataAccessException;
import com.learnsphere.model.PasswordResetToken;
import com.learnsphere.model.RememberMeToken;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

/**
 * JDBC implementation of {@link TokenDAO} managing recovery and remember-me tokens.
 */
public class JdbcTokenDAO implements TokenDAO {

    @Override
    public void savePasswordResetToken(PasswordResetToken token) {
        String sql = "INSERT INTO password_resets (user_id, token_hash, expires_at, is_used) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getTokenHash());
            ps.setTimestamp(3, Timestamp.from(token.getExpiresAt()));
            ps.setBoolean(4, token.isUsed());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    token.setId(keys.getLong(1));
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to store password reset token", ex);
        }
    }

    @Override
    public Optional<PasswordResetToken> findValidPasswordResetToken(String tokenHash) {
        String sql = """
                SELECT id, user_id, token_hash, expires_at, is_used
                FROM password_resets
                WHERE token_hash = ? AND is_used = 0 AND expires_at > ?
                """;
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            ps.setTimestamp(2, Timestamp.from(Instant.now()));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                PasswordResetToken t = new PasswordResetToken();
                t.setId(rs.getLong("id"));
                t.setUserId(rs.getLong("user_id"));
                t.setTokenHash(rs.getString("token_hash"));
                t.setExpiresAt(rs.getTimestamp("expires_at").toInstant());
                t.setUsed(rs.getBoolean("is_used"));
                return Optional.of(t);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to fetch password reset token", ex);
        }
    }

    @Override
    public void markPasswordResetUsed(long tokenId) {
        String sql = "UPDATE password_resets SET is_used = 1 WHERE id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, tokenId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to mark reset token used", ex);
        }
    }

    @Override
    public void saveRememberMeToken(RememberMeToken token) {
        String sql = "INSERT INTO remember_tokens (user_id, selector, validator_hash, expires_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, token.getUserId());
            ps.setString(2, token.getSelector());
            ps.setString(3, token.getValidatorHash());
            ps.setTimestamp(4, Timestamp.from(token.getExpiresAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    token.setId(keys.getLong(1));
                }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to save remember-me token", ex);
        }
    }

    @Override
    public Optional<RememberMeToken> findValidRememberMeToken(String selector) {
        String sql = "SELECT id, user_id, selector, validator_hash, expires_at FROM remember_tokens WHERE selector = ? AND expires_at > ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selector);
            ps.setTimestamp(2, Timestamp.from(Instant.now()));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                RememberMeToken t = new RememberMeToken();
                t.setId(rs.getLong("id"));
                t.setUserId(rs.getLong("user_id"));
                t.setSelector(rs.getString("selector"));
                t.setValidatorHash(rs.getString("validator_hash"));
                t.setExpiresAt(rs.getTimestamp("expires_at").toInstant());
                return Optional.of(t);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to find remember-me token", ex);
        }
    }

    @Override
    public void deleteRememberMeBySelector(String selector) {
        String sql = "DELETE FROM remember_tokens WHERE selector = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, selector);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete remember-me token", ex);
        }
    }

    @Override
    public void deleteRememberMeByUser(long userId) {
        String sql = "DELETE FROM remember_tokens WHERE user_id = ?";
        try (Connection conn = DataSourceProvider.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to clear user remember-me tokens", ex);
        }
    }

    @Override
    public int purgeExpiredTokens() {
        String resetSql = "DELETE FROM password_resets WHERE expires_at < ? OR is_used = 1";
        String rememberSql = "DELETE FROM remember_tokens WHERE expires_at < ?";
        Timestamp now = Timestamp.from(Instant.now());
        int purged = 0;
        try (Connection conn = DataSourceProvider.getConnection()) {
            try (PreparedStatement ps1 = conn.prepareStatement(resetSql)) {
                ps1.setTimestamp(1, now);
                purged += ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = conn.prepareStatement(rememberSql)) {
                ps2.setTimestamp(1, now);
                purged += ps2.executeUpdate();
            }
            return purged;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to purge expired tokens", ex);
        }
    }
}
