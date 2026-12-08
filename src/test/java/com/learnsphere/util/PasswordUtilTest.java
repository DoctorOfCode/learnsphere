package com.learnsphere.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void hashesAndVerifiesPasswordsWithBcrypt() {
        String hash = PasswordUtil.hashPassword("LearnSphere@2026", 4);
        assertTrue(PasswordUtil.verifyPassword("LearnSphere@2026", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPass123", hash));
        assertFalse(PasswordUtil.verifyPassword(null, hash));
    }

    @Test
    void generatesUniqueTokensAndConsistentSha256() {
        String t1 = PasswordUtil.generateSecureToken(24);
        String t2 = PasswordUtil.generateSecureToken(24);
        assertNotEquals(t1, t2);
        assertEquals(64, PasswordUtil.sha256Hex(t1).length());
        assertEquals(PasswordUtil.sha256Hex("abc"), PasswordUtil.sha256Hex("abc"));
    }
}
