package com.learnsphere.controller;

import com.learnsphere.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Exports course quiz or assignment grades as a downloadable CSV file.
 */
@WebServlet("/export/grades")
public class ExportServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User actor = requireUser(req);
        long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
        String type = req.getParameter("type");

        String csv = "assignments".equalsIgnoreCase(type)
                ? services(req).getExportService().exportAssignmentGradesCsv(actor, courseId)
                : services(req).getExportService().exportQuizGradesCsv(actor, courseId);

        String filename = "learnsphere-course-" + courseId + "-"
                + ("assignments".equalsIgnoreCase(type) ? "assignments" : "quizzes") + ".csv";

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        resp.getOutputStream().write(csv.getBytes(StandardCharsets.UTF_8));
    }
}
