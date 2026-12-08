package com.learnsphere.controller;

import com.learnsphere.model.Course;
import com.learnsphere.model.Page;
import com.learnsphere.model.Result;
import com.learnsphere.util.JsonUtil;
import com.learnsphere.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * REST-style JSON endpoint for live course catalog search, filtering, and pagination.
 */
@WebServlet("/api/courses/search")
public class CourseSearchApiServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = req.getParameter("q");
        Long categoryId = optionalPositiveLong(req.getParameter("category"));
        String level = req.getParameter("level");
        String sort = req.getParameter("sort");
        int page = ValidationUtil.parseIntInRange(req.getParameter("page"), 1, 1, 500);
        int size = ValidationUtil.parseIntInRange(req.getParameter("size"), 6, 1, 24);

        Page<Course> results = services(req).getCourseService()
                .searchCatalog(q, categoryId, level, sort, page, size);
        JsonUtil.writeJson(resp, HttpServletResponse.SC_OK, Result.ok(results));
    }
}
