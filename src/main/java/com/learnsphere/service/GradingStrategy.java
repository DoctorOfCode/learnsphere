package com.learnsphere.service;

import com.learnsphere.model.Quiz;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Strategy contract for evaluating student answers against a {@link Quiz}.
 */
public interface GradingStrategy {

    GradeOutcome grade(Quiz quiz, Map<Long, Long> selectedOptionByQuestionId);

    /**
     * Immutable evaluation result containing earned points, max points, percentage, and pass flag.
     */
    record GradeOutcome(BigDecimal scorePoints, BigDecimal totalPoints, BigDecimal percentage, boolean passed) {
    }
}
