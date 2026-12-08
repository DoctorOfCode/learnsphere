package com.learnsphere.util;

import static org.junit.jupiter.api.Assertions.*;

import com.learnsphere.model.QuizAttempt;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvExportUtilTest {

    @Test
    void neutralizesFormulaInjectionAndFormatsRfc4180() {
        assertEquals("\"'=SUM(A1:A2)\"", CsvExportUtil.escapeCell("=SUM(A1:A2)"));
        assertEquals("\"'+1+1\"", CsvExportUtil.escapeCell("+1+1"));
        assertEquals("\"hello \"\"world\"\"\"", CsvExportUtil.escapeCell("hello \"world\""));
    }

    @Test
    void exportsQuizAttemptsWithHeaders() {
        QuizAttempt qa = new QuizAttempt();
        qa.setStudentName("Alex Rivera");
        qa.setStudentEmail("alex@learnsphere.dev");
        qa.setQuizTitle("Java 17 Check");
        qa.setScorePoints(BigDecimal.valueOf(6));
        qa.setTotalPoints(BigDecimal.valueOf(6));
        qa.setPercentage(BigDecimal.valueOf(100));
        qa.setPassed(true);
        qa.setSubmittedAt(Instant.parse("2026-10-01T10:00:00Z"));

        String csv = CsvExportUtil.toCsv(List.of(qa), List.of("Fallback"));
        assertTrue(csv.startsWith("\"Student Name\",\"Student Email\""));
        assertTrue(csv.contains("\"Alex Rivera\",\"alex@learnsphere.dev\",\"Java 17 Check\""));
        assertTrue(csv.contains("\"PASS\""));
    }
}
