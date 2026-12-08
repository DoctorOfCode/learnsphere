package com.learnsphere.model;

import java.time.Instant;

/**
 * Course assignment deliverable implementing {@link Gradable}.
 */
public class Assignment implements Gradable {

    private long id;
    private long courseId;
    private String title;
    private String instructions;
    private int maxPoints = 100;
    private Instant dueAt;
    private Instant createdAt;

    @Override
    public double getMaxScore() {
        return maxPoints;
    }

    @Override
    public int getPassingPercent() {
        return 60;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public int getMaxPoints() {
        return maxPoints;
    }

    public void setMaxPoints(int maxPoints) {
        this.maxPoints = maxPoints;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
