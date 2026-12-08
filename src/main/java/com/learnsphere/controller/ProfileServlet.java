package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Displays and updates authenticated user profile details and passwords.
 */
@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireUser(req);
        req.setAttribute("badges", services(req).getGamificationService().getUserBadges(user.getId()));
        req.setAttribute("pageTitle", "Profile & Settings — LearnSphere");
        render(req, resp, "common/profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireUser(req);
        String action = req.getParameter("action");

        try {
            if ("changePassword".equals(action)) {
                services(req).getAuthService().changePassword(
                        user.getId(),
                        req.getParameter("currentPassword"),
                        req.getParameter("newPassword"));
                setFlash(req, "success", "Password changed successfully.");
            } else {
                User updated = services(req).getAuthService().updateProfile(
                        user.getId(),
                        req.getParameter("fullName"),
                        req.getParameter("headline"),
                        req.getParameter("bio"));
                req.getSession(true).setAttribute("currentUser", updated);
                setFlash(req, "success", "Profile updated.");
            }
        } catch (LmsException ex) {
            setFlash(req, "danger", ex.getMessage());
        }
        redirect(req, resp, "/profile");
    }
}
