package com.learnsphere.listener;

import com.learnsphere.model.User;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tracks active HTTP sessions and distinct authenticated user sessions thread-safely.
 */
@WebListener
public class SessionTrackingListener implements HttpSessionListener, HttpSessionAttributeListener {

    private static final AtomicInteger ACTIVE_SESSIONS = new AtomicInteger(0);
    private static final Set<Long> ONLINE_USERS = ConcurrentHashMap.newKeySet();

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        ACTIVE_SESSIONS.incrementAndGet();
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ACTIVE_SESSIONS.updateAndGet(v -> Math.max(0, v - 1));
        Object userObj = se.getSession().getAttribute("currentUser");
        if (userObj instanceof User user) {
            ONLINE_USERS.remove(user.getId());
        }
    }

    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if ("currentUser".equals(event.getName()) && event.getValue() instanceof User user) {
            ONLINE_USERS.add(user.getId());
        }
    }

    @Override
    public void attributeRemoved(HttpSessionBindingEvent event) {
        if ("currentUser".equals(event.getName()) && event.getValue() instanceof User user) {
            ONLINE_USERS.remove(user.getId());
        }
    }

    public static int getActiveSessionCount() {
        return ACTIVE_SESSIONS.get();
    }

    public static int getOnlineUserCount() {
        return ONLINE_USERS.size();
    }
}
