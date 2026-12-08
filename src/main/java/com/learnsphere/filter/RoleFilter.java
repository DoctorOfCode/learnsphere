package com.learnsphere.filter;

import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Enforces role-based access control (RBAC) across admin, instructor, and student URL namespaces.
 */
public class RoleFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        User user = (User) req.getAttribute("currentUser");
        if (user == null && req.getSession(false) != null) {
            user = (User) req.getSession(false).getAttribute("currentUser");
        }

        if (user != null) {
            RoleType role = user.getRoleType();
            if (path.startsWith("/admin") && role != RoleType.ADMIN) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
                return;
            }
            if (path.startsWith("/instructor") && role != RoleType.INSTRUCTOR && role != RoleType.ADMIN) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Instructor access required.");
                return;
            }
            if (path.startsWith("/student") && role != RoleType.STUDENT && role != RoleType.ADMIN) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Student access required.");
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
