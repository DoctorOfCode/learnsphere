package com.learnsphere.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Single question inside a {@link Quiz} containing ordered {@link QuestionOption} choices.
 */
public class Question {

    private long id;
    private long quizId;
    private String questionText;
    private int points = 1;
    private int sortOrder = 1;
    private String explanation;
    private List<QuestionOption> options = new ArrayList<>();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getQuizId() {
        return quizId;
    }

    public void setQuizId(long quizId) {
        this.quizId = quizId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public List<QuestionOption> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOption> options) {
        this.options = options == null ? new ArrayList<>() : options;
    }
}
