package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.model.Category;
import com.learnsphere.model.Course;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Renders the public LearnSphere landing page with featured courses and categories.
 */
@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServiceRegistry svc = services(req);
        List<Category> categories = svc.getCourseService().listCategories();
        List<Course> featuredCourses = svc.getCourseService().getFeaturedCourses(6);

        req.setAttribute("categories", categories);
        req.setAttribute("featuredCourses", featuredCourses);
        req.setAttribute("pageTitle", "LearnSphere — Master Modern Engineering & Design");
        render(req, resp, "public/landing.jsp");
    }
}
