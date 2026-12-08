package com.learnsphere.controller;

import com.learnsphere.listener.SessionTrackingListener;
import com.learnsphere.model.Result;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.service.DashboardService;
import com.learnsphere.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST-style JSON endpoint providing Chart.js datasets tailored to the caller's role.
 */
@WebServlet("/api/analytics")
public class AnalyticsApiServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = requireUser(req);
        DashboardService ds = services(req).getDashboardService();
        RoleType role = user.getRoleType();

        if (role == RoleType.ADMIN) {
            DashboardService.AdminDashboardData data = ds.getAdminDashboard(SessionTrackingListener.getActiveSessionCount());
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, Result.ok(Map.of(
                    "usersByRole", data.usersByRole(),
                    "coursesByCategory", data.coursesByCategory(),
                    "enrollments7d", data.enrollmentsLast7Days()
            )));
        } else if (role == RoleType.INSTRUCTOR) {
            DashboardService.InstructorDashboardData data = ds.getInstructorDashboard(user);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, Result.ok(Map.of(
                    "quizAverages", data.quizAveragesByCourse(),
                    "estimatedRevenue", data.estimatedRevenue(),
                    "totalStudents", data.totalStudents()
            )));
        } else {
            Map<String, Integer> studySeries = new LinkedHashMap<>();
            services(req).getLearningService().getStudyTimeline(user.getId(), 7)
                    .forEach((date, mins) -> studySeries.put(date.toString(), mins));
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, Result.ok(Map.of(
                    "studyMinutes7d", studySeries,
                    "currentStreak", user.getCurrentStreak()
            )));
        }
    }
}
