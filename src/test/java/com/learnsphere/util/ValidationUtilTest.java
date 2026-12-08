package com.learnsphere.util;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.exception.ValidationException;
import org.junit.jupiter.api.Test;

class ValidationUtilTest {

    @Test
    void normalizesAndValidatesEmail() {
        assertEquals("alex@learnsphere.dev", ValidationUtil.validateEmail("  Alex@LearnSphere.DEV "));
        assertThrows(ValidationException.class, () -> ValidationUtil.validateEmail("bad-email"));
    }

    @Test
    void enforcesPasswordComplexity() {
        assertDoesNotThrow(() -> ValidationUtil.validatePasswordStrength("LearnSphere@2026"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePasswordStrength("short1"));
        assertThrows(ValidationException.class, () -> ValidationUtil.validatePasswordStrength("onlyletters"));
    }

    @Test
    void blocksJavascriptAndProtocolRelativeUrls() {
        assertTrue(ValidationUtil.isSafeHttpUrl("https://www.youtube.com/watch?v=eIrMbAQSU34"));
        assertTrue(ValidationUtil.isSafeHttpUrl("/assets/images/courses/java-systems.svg"));
        assertFalse(ValidationUtil.isSafeHttpUrl("javascript:alert(1)"));
        assertFalse(ValidationUtil.isSafeHttpUrl("//evil.example.com/phish"));
    }

    @Test
    void buildsCleanSlugsAndClampsRanges() {
        assertEquals("java-17-jdbc-systems", ValidationUtil.toSlug("Java 17 & JDBC Systems!"));
        assertEquals(5, ValidationUtil.parseIntInRange("99", 1, 1, 5));
        assertEquals(2, ValidationUtil.parseIntInRange("bad", 2, 1, 5));
    }
}
