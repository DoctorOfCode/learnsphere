package com.learnsphere.model;

import java.time.Instant;

/**
 * Persistent user notification implementing {@link Notifiable}.
 */
public class Notification implements Notifiable {

    private long id;
    private long userId;
    private String title;
    private String message;
    private NotificationType type = NotificationType.SYSTEM;
    private String targetUrl;
    private boolean read;
    private Instant createdAt;

    public Notification() {
    }

    public Notification(long userId, String title, String message, NotificationType type, String targetUrl) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type == null ? NotificationType.SYSTEM : type;
        this.targetUrl = targetUrl;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Override
    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    @Override
    public String getTargetUrl() {
        return targetUrl;
    }

    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
