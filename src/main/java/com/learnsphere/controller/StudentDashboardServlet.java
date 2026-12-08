package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.model.User;
import com.learnsphere.service.DashboardService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Renders the Student dashboard (resume learning, streaks, badges, study chart) and wishlist.
 */
@WebServlet(urlPatterns = {"/student/dashboard", "/student/wishlist"})
public class StudentDashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User student = requireUser(req);
        ServiceRegistry svc = services(req);

        if ("/student/wishlist".equals(req.getServletPath())) {
            req.setAttribute("wishlistCourses", svc.getWishlistService().getWishlistCourses(student.getId()));
            req.setAttribute("pageTitle", "Saved Wishlist — LearnSphere");
            render(req, resp, "student/wishlist.jsp");
            return;
        }

        DashboardService.StudentDashboardData data = svc.getDashboardService().getStudentDashboard(student);
        req.setAttribute("dashboard", data);
        req.setAttribute("pageTitle", "Student Dashboard — LearnSphere");
        render(req, resp, "student/dashboard.jsp");
    }
}
