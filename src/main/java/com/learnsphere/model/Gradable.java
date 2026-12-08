package com.learnsphere.model;

/**
 * Contract for entities that participate in learner assessment and scoring.
 */
public interface Gradable {

    double getMaxScore();

    int getPassingPercent();

    default boolean isPassed(double percentage) {
        return percentage >= getPassingPercent();
    }
}
