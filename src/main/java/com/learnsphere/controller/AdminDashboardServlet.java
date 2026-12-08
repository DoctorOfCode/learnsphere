package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.exception.LmsException;
import com.learnsphere.listener.SessionTrackingListener;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Renders the Admin platform dashboard and executes user/course moderation actions.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        requireUser(req);
        DashboardService.AdminDashboardData data = services(req).getDashboardService()
                .getAdminDashboard(SessionTrackingListener.getActiveSessionCount());

        req.setAttribute("dashboard", data);
        req.setAttribute("onlineUsers", SessionTrackingListener.getOnlineUserCount());
        req.setAttribute("pageTitle", "Platform Administration — LearnSphere");
        render(req, resp, "admin/dashboard.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = requireUser(req);
        ServiceRegistry svc = services(req);
        String action = req.getParameter("action");

        try {
            if ("toggleUser".equals(action)) {
                long userId = requirePositiveLong(req.getParameter("userId"), "userId");
                boolean active = Boolean.parseBoolean(req.getParameter("active"));
                if (userId != admin.getId()) {
                    svc.getAuthService().setUserActive(userId, active);
                    setFlash(req, "success", "User account status updated.");
                } else {
                    setFlash(req, "warning", "You cannot deactivate your own active admin session.");
                }
            } else if ("changeRole".equals(action)) {
                long userId = requirePositiveLong(req.getParameter("userId"), "userId");
                RoleType role = RoleType.fromName(req.getParameter("role"));
                svc.getAuthService().setUserRole(userId, role);
                setFlash(req, "success", "User role updated to " + role.getDisplayName() + ".");
            } else if ("moderateCourse".equals(action)) {
                long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
                CourseStatus status = CourseStatus.fromString(req.getParameter("status"));
                svc.getCourseService().updateCourseStatus(admin, courseId, status);
                setFlash(req, "success", "Course moderation status updated.");
            }
        } catch (LmsException ex) {
            setFlash(req, "danger", ex.getMessage());
        }
        redirect(req, resp, "/admin/dashboard");
    }
}
