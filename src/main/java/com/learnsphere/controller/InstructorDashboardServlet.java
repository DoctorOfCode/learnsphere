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
 * Renders the Instructor analytics dashboard and assignment grading workspace.
 */
@WebServlet(urlPatterns = {"/instructor/dashboard", "/instructor/submissions"})
public class InstructorDashboardServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User instructor = requireUser(req);
        ServiceRegistry svc = services(req);
        DashboardService.InstructorDashboardData data = svc.getDashboardService().getInstructorDashboard(instructor);
        req.setAttribute("dashboard", data);

        if ("/instructor/submissions".equals(req.getServletPath())) {
            req.setAttribute("pageTitle", "Assignment Submissions — LearnSphere");
            render(req, resp, "instructor/submissions.jsp");
            return;
        }
        req.setAttribute("pageTitle", "Instructor Studio — LearnSphere");
        render(req, resp, "instructor/dashboard.jsp");
    }
}
