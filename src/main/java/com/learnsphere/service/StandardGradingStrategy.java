package com.learnsphere.service;

import com.learnsphere.model.Question;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Standard non-negative grading strategy: awards full question points for a correct choice
 * and zero points for unanswered or incorrect choices.
 */
public class StandardGradingStrategy implements GradingStrategy {

    @Override
    public GradeOutcome grade(Quiz quiz, Map<Long, Long> selectedOptionByQuestionId) {
        double earned = 0.0;
        double total = 0.0;

        for (Question question : quiz.getQuestions()) {
            total += question.getPoints();
            Long chosenOptionId = selectedOptionByQuestionId.get(question.getId());
            if (chosenOptionId != null && isOptionCorrect(question, chosenOptionId)) {
                earned += question.getPoints();
            }
        }
        return buildOutcome(quiz, earned, total);
    }

    protected static boolean isOptionCorrect(Question question, long optionId) {
        for (QuestionOption opt : question.getOptions()) {
            if (opt.getId() == optionId && opt.isCorrect()) {
                return true;
            }
        }
        return false;
    }

    protected static GradeOutcome buildOutcome(Quiz quiz, double earned, double total) {
        double clampedEarned = Math.max(0.0, earned);
        BigDecimal scoreBd = BigDecimal.valueOf(clampedEarned).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalBd = BigDecimal.valueOf(total).setScale(2, RoundingMode.HALF_UP);
        double pct = total > 0 ? (clampedEarned / total) * 100.0 : 0.0;
        BigDecimal pctBd = BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP);
        boolean passed = quiz.isPassed(pct);
        return new GradeOutcome(scoreBd, totalBd, pctBd, passed);
    }
}
