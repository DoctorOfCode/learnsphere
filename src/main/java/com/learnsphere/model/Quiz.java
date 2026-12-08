package com.learnsphere.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Timed multiple-choice assessment implementing {@link Gradable}.
 */
public class Quiz implements Gradable {

    private long id;
    private long courseId;
    private Long lessonId;
    private String title;
    private String description;
    private int timeLimitMinutes = 15;
    private int passingScorePercent = 70;
    private int maxAttempts = 3;
    private String gradingMode = "STANDARD";
    private Instant createdAt;
    private List<Question> questions = new ArrayList<>();

    @Override
    public double getMaxScore() {
        return questions.stream().mapToInt(Question::getPoints).sum();
    }

    @Override
    public int getPassingPercent() {
        return passingScorePercent;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCourseId() {
        return courseId;
    }

    public void setCourseId(long courseId) {
        this.courseId = courseId;
    }

    public Long getLessonId() {
        return lessonId;
    }

    public void setLessonId(Long lessonId) {
        this.lessonId = lessonId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getTimeLimitMinutes() {
        return timeLimitMinutes;
    }

    public void setTimeLimitMinutes(int timeLimitMinutes) {
        this.timeLimitMinutes = timeLimitMinutes;
    }

    public int getPassingScorePercent() {
        return passingScorePercent;
    }

    public void setPassingScorePercent(int passingScorePercent) {
        this.passingScorePercent = passingScorePercent;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public String getGradingMode() {
        return gradingMode;
    }

    public void setGradingMode(String gradingMode) {
        this.gradingMode = gradingMode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions == null ? new ArrayList<>() : questions;
    }
}
