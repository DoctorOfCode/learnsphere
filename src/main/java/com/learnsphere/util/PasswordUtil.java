package com.learnsphere.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Cryptographic helpers for password hashing (jBCrypt) and opaque token generation/digests.
 */
public final class PasswordUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int DEFAULT_BCRYPT_ROUNDS = 10;

    private PasswordUtil() {
    }

    public static String hashPassword(String plainPassword) {
        return hashPassword(plainPassword, DEFAULT_BCRYPT_ROUNDS);
    }

    public static String hashPassword(String plainPassword, int rounds) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(rounds));
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, storedHash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Generates a URL-safe cryptographically random token.
     */
    public static String generateSecureToken(int byteLength) {
        byte[] bytes = new byte[Math.max(16, byteLength)];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Produces a lowercase hex SHA-256 digest suitable for storing reset/remember-me tokens.
     */
    public static String sha256Hex(String value) {
        if (value == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                hex.append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }
}
