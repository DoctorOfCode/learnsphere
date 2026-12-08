package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.model.Course;
import com.learnsphere.model.Page;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Renders the searchable, filterable, sortable, and paginated course catalog.
 */
@WebServlet("/catalog")
public class CatalogServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServiceRegistry svc = services(req);
        String query = req.getParameter("q");
        Long categoryId = optionalPositiveLong(req.getParameter("category"));
        String level = req.getParameter("level");
        String sortBy = req.getParameter("sort");
        int page = ValidationUtil.parseIntInRange(req.getParameter("page"), 1, 1, 500);
        int size = 6;

        Page<Course> coursePage = svc.getCourseService()
                .searchCatalog(query, categoryId, level, sortBy, page, size);

        User user = currentUser(req);
        if (user != null) {
            Set<Long> wishlistIds = svc.getWishlistService().getWishlistCourseIds(user.getId());
            req.setAttribute("wishlistIds", wishlistIds);
        }

        req.setAttribute("coursePage", coursePage);
        req.setAttribute("categories", svc.getCourseService().listCategories());
        req.setAttribute("q", query);
        req.setAttribute("selectedCategory", categoryId);
        req.setAttribute("selectedLevel", level);
        req.setAttribute("selectedSort", sortBy == null ? "popular" : sortBy);
        req.setAttribute("pageTitle", "Course Catalog — LearnSphere");
        render(req, resp, "public/catalog.jsp");
    }
}
