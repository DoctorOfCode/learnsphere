package com.learnsphere.model;

import java.time.Instant;

/**
 * Tracks completion state and video resume position for a single lesson inside an enrollment.
 */
public class LessonProgress {

    private long id;
    private long enrollmentId;
    private long lessonId;
    private boolean completed;
    private int lastPositionSeconds;
    private int timeSpentSeconds;
    private Instant completedAt;
    private Instant lastAccessedAt;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(long enrollmentId) {
        this.enrollmentId = enrollmentId;
    }

    public long getLessonId() {
        return lessonId;
    }

    public void setLessonId(long lessonId) {
        this.lessonId = lessonId;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public int getLastPositionSeconds() {
        return lastPositionSeconds;
    }

    public void setLastPositionSeconds(int lastPositionSeconds) {
        this.lastPositionSeconds = lastPositionSeconds;
    }

    public int getTimeSpentSeconds() {
        return timeSpentSeconds;
    }

    public void setTimeSpentSeconds(int timeSpentSeconds) {
        this.timeSpentSeconds = timeSpentSeconds;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    public Instant getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(Instant lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }
}
