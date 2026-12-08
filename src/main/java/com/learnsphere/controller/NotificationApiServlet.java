package com.learnsphere.controller;

import com.learnsphere.model.Notification;
import com.learnsphere.model.Result;
import com.learnsphere.model.User;
import com.learnsphere.service.NotificationService;
import com.learnsphere.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST-style JSON endpoint for listing recent notifications and marking them as read.
 */
@WebServlet(urlPatterns = {"/api/notifications", "/api/notifications/read"})
public class NotificationApiServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req);
        NotificationService ns = services(req).getNotificationService();
        List<Notification> recent = ns.getRecent(user.getId(), 12);
        int unread = ns.getUnreadCount(user.getId());
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
                Result.ok(Map.of("unreadCount", unread, "items", recent)));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req);
        NotificationService ns = services(req).getNotificationService();
        Long id = optionalPositiveLong(req.getParameter("id"));
        if (id != null) {
            ns.markRead(id, user.getId());
        } else {
            ns.markAllRead(user.getId());
        }
        int unread = ns.getUnreadCount(user.getId());
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
                Result.ok(Map.of("unreadCount", unread), "Notifications updated."));
    }
}
