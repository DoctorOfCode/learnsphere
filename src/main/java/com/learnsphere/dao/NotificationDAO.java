package com.learnsphere.dao;

import com.learnsphere.model.Notification;
import java.util.List;

/**
 * Persistence contract for user {@link Notification} records including batch dispatch.
 */
public interface NotificationDAO extends Repository<Notification, Long> {

    List<Notification> findRecentByUser(long userId, int limit);

    int countUnreadByUser(long userId);

    void markAsRead(long notificationId, long userId);

    void markAllAsRead(long userId);

    void saveBatch(List<Notification> notifications);
}
