package com.learnsphere.service;

import com.learnsphere.model.Question;
import com.learnsphere.model.Quiz;
import java.util.Map;

/**
 * Penalty-aware grading strategy: deducts 25% of a question's points when an
 * incorrect option is selected (unanswered questions receive 0 penalty), clamped at 0.
 */
public class PenaltyGradingStrategy extends StandardGradingStrategy {

    private static final double PENALTY_FACTOR = 0.25;

    @Override
    public GradeOutcome grade(Quiz quiz, Map<Long, Long> selectedOptionByQuestionId) {
        double earned = 0.0;
        double total = 0.0;

        for (Question question : quiz.getQuestions()) {
            total += question.getPoints();
            Long chosenOptionId = selectedOptionByQuestionId.get(question.getId());
            if (chosenOptionId == null) {
                continue;
            }
            if (isOptionCorrect(question, chosenOptionId)) {
                earned += question.getPoints();
            } else {
                earned -= question.getPoints() * PENALTY_FACTOR;
            }
        }
        return buildOutcome(quiz, earned, total);
    }
}
