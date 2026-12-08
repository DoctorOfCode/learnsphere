package com.learnsphere.service;

import com.learnsphere.dao.NotificationDAO;
import com.learnsphere.model.Notification;
import java.util.List;

/**
 * Queries and updates user notifications.
 */
public class NotificationService {

    private final NotificationDAO notificationDAO;

    public NotificationService(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    public List<Notification> getRecent(long userId, int limit) {
        return notificationDAO.findRecentByUser(userId, limit);
    }

    public int getUnreadCount(long userId) {
        return notificationDAO.countUnreadByUser(userId);
    }

    public void markRead(long notificationId, long userId) {
        notificationDAO.markAsRead(notificationId, userId);
    }

    public void markAllRead(long userId) {
        notificationDAO.markAllAsRead(userId);
    }
}
