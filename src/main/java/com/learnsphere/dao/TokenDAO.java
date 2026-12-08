package com.learnsphere.dao;

import com.learnsphere.model.PasswordResetToken;
import com.learnsphere.model.RememberMeToken;
import java.util.Optional;

/**
 * Persistence contract for security recovery and remember-me tokens.
 */
public interface TokenDAO {

    void savePasswordResetToken(PasswordResetToken token);

    Optional<PasswordResetToken> findValidPasswordResetToken(String tokenHash);

    void markPasswordResetUsed(long tokenId);

    void saveRememberMeToken(RememberMeToken token);

    Optional<RememberMeToken> findValidRememberMeToken(String selector);

    void deleteRememberMeBySelector(String selector);

    void deleteRememberMeByUser(long userId);

    int purgeExpiredTokens();
}
