package com.learnsphere.service;

import com.learnsphere.config.AppConfig;
import com.learnsphere.dao.TokenDAO;
import com.learnsphere.dao.UserDAO;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Notification;
import com.learnsphere.model.NotificationType;
import com.learnsphere.model.PasswordResetToken;
import com.learnsphere.model.RememberMeToken;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.model.UserFactory;
import com.learnsphere.util.PasswordUtil;
import com.learnsphere.util.ValidationUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles registration, authentication, remember-me token rotation,
 * password resets, and user governance.
 */
public class AuthService {

    private static final Logger LOG = LoggerFactory.getLogger(AuthService.class);

    private final UserDAO userDAO;
    private final TokenDAO tokenDAO;
    private final NotificationDispatcher dispatcher;
    private final AppConfig config;

    public AuthService(UserDAO userDAO, TokenDAO tokenDAO, NotificationDispatcher dispatcher, AppConfig config) {
        this.userDAO = userDAO;
        this.tokenDAO = tokenDAO;
        this.dispatcher = dispatcher;
        this.config = config;
    }

    public User register(String fullName, String email, String rawPassword, RoleType requestedRole) {
        String cleanName = ValidationUtil.requireNonBlank(fullName, "fullName", 120);
        String cleanEmail = ValidationUtil.validateEmail(email);
        ValidationUtil.validatePasswordStrength(rawPassword);

        if (userDAO.findByEmail(cleanEmail).isPresent()) {
            throw new ValidationException("An account with this email already exists.",
                    Map.of("email", "Email is already registered."));
        }

        // Self-registration only permits STUDENT or INSTRUCTOR; ADMIN cannot be self-assigned
        RoleType safeRole = (requestedRole == RoleType.INSTRUCTOR) ? RoleType.INSTRUCTOR : RoleType.STUDENT;
        User user = UserFactory.create(safeRole);
        user.setFullName(cleanName);
        user.setEmail(cleanEmail);
        user.setPasswordHash(PasswordUtil.hashPassword(rawPassword, config.getBcryptRounds()));
        user.setHeadline(safeRole == RoleType.INSTRUCTOR ? "LearnSphere Instructor" : "LearnSphere Learner");
        user.setActive(true);

        User saved = userDAO.save(user);
        dispatcher.publish(new Notification(
                saved.getId(),
                "Welcome to LearnSphere!",
                "Your " + safeRole.getDisplayName() + " account is ready. Explore the course catalog to get started.",
                NotificationType.SYSTEM,
                "/catalog"
        ));
        return saved;
    }

    public User authenticate(String email, String rawPassword) {
        String cleanEmail = ValidationUtil.validateEmail(email);
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new AuthenticationException("Email and password are required.");
        }
        User user = userDAO.findByEmail(cleanEmail)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password."));

        if (!user.isActive()) {
            throw new AuthenticationException("Your account is deactivated. Contact support.", 403);
        }
        if (!PasswordUtil.verifyPassword(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password.");
        }
        return user;
    }

    /**
     * Issues a selector:validator remember-me cookie payload and persists the validator digest.
     */
    public String issueRememberMeToken(long userId) {
        String selector = PasswordUtil.generateSecureToken(12);
        String validator = PasswordUtil.generateSecureToken(24);
        RememberMeToken token = new RememberMeToken();
        token.setUserId(userId);
        token.setSelector(selector);
        token.setValidatorHash(PasswordUtil.sha256Hex(validator));
        token.setExpiresAt(Instant.now().plus(config.getRememberMeDays(), ChronoUnit.DAYS));
        tokenDAO.saveRememberMeToken(token);
        return selector + ":" + validator;
    }

    /**
     * Validates a remember-me cookie value and rotates the token on success.
     */
    public Optional<User> authenticateWithRememberMe(String cookieValue) {
        if (cookieValue == null || !cookieValue.contains(":")) {
            return Optional.empty();
        }
        String[] parts = cookieValue.split(":", 2);
        String selector = parts[0];
        String validator = parts[1];

        Optional<RememberMeToken> tokenOpt = tokenDAO.findValidRememberMeToken(selector);
        if (tokenOpt.isEmpty()) {
            return Optional.empty();
        }
        RememberMeToken token = tokenOpt.get();
        String expectedHash = token.getValidatorHash();
        String candidateHash = PasswordUtil.sha256Hex(validator);
        tokenDAO.deleteRememberMeBySelector(selector);

        if (!MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                candidateHash.getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }
        return userDAO.findById(token.getUserId()).filter(User::isActive);
    }

    public void revokeRememberMe(String cookieValue) {
        if (cookieValue != null && cookieValue.contains(":")) {
            tokenDAO.deleteRememberMeBySelector(cookieValue.split(":", 2)[0]);
        }
    }

    /**
     * Generates a single-use password reset token and returns the raw token for email/dev display.
     */
    public Optional<String> initiatePasswordReset(String email) {
        String cleanEmail = ValidationUtil.validateEmail(email);
        Optional<User> userOpt = userDAO.findByEmail(cleanEmail);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        User user = userOpt.get();
        String rawToken = PasswordUtil.generateSecureToken(24);
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(user.getId());
        resetToken.setTokenHash(PasswordUtil.sha256Hex(rawToken));
        resetToken.setExpiresAt(Instant.now().plus(config.getResetTokenMinutes(), ChronoUnit.MINUTES));
        resetToken.setUsed(false);
        tokenDAO.savePasswordResetToken(resetToken);

        LOG.info("Password reset requested for userId={} (token expires in {}m).",
                user.getId(), config.getResetTokenMinutes());
        if (config.isDevelopment()) {
            LOG.info("[DEV ONLY] Password reset URL: {}/reset-password?token={}",
                    config.getAppBaseUrl(), rawToken);
        }
        return Optional.of(rawToken);
    }

    public void completePasswordReset(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new ValidationException("Reset token is required.");
        }
        ValidationUtil.validatePasswordStrength(newPassword);

        String hash = PasswordUtil.sha256Hex(rawToken.trim());
        PasswordResetToken token = tokenDAO.findValidPasswordResetToken(hash)
                .orElseThrow(() -> new ValidationException("Reset link is invalid or has expired."));

        userDAO.updatePasswordHash(token.getUserId(),
                PasswordUtil.hashPassword(newPassword, config.getBcryptRounds()));
        tokenDAO.markPasswordResetUsed(token.getId());
        tokenDAO.deleteRememberMeByUser(token.getUserId());
    }

    public User updateProfile(long userId, String fullName, String headline, String bio) {
        String cleanName = ValidationUtil.requireNonBlank(fullName, "fullName", 120);
        String cleanHeadline = headline == null ? "" : headline.trim();
        if (cleanHeadline.length() > 180) {
            cleanHeadline = cleanHeadline.substring(0, 180);
        }
        String cleanBio = bio == null ? "" : bio.trim();
        if (cleanBio.length() > 2000) {
            cleanBio = cleanBio.substring(0, 2000);
        }
        userDAO.updateProfile(userId, cleanName, cleanHeadline, cleanBio);
        return userDAO.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    public void changePassword(long userId, String currentPassword, String newPassword) {
        User user = userDAO.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
            throw new ValidationException("Current password is incorrect.",
                    Map.of("currentPassword", "Current password does not match."));
        }
        ValidationUtil.validatePasswordStrength(newPassword);
        userDAO.updatePasswordHash(userId, PasswordUtil.hashPassword(newPassword, config.getBcryptRounds()));
    }

    public List<User> listAllUsers() {
        return userDAO.findAll();
    }

    public void setUserActive(long userId, boolean active) {
        userDAO.updateActiveStatus(userId, active);
    }

    public void setUserRole(long userId, RoleType roleType) {
        userDAO.updateUserRole(userId, roleType);
    }

    public Optional<User> findById(long userId) {
        return userDAO.findById(userId);
    }
}
