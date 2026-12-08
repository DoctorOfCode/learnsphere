package com.learnsphere.model;

/**
 * Contract for domain events or messages that can be dispatched as user notifications.
 */
public interface Notifiable {

    long getUserId();

    String getTitle();

    String getMessage();

    NotificationType getType();

    String getTargetUrl();
}
