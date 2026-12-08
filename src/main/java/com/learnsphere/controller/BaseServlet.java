package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.exception.AuthenticationException;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Shared base servlet providing service-registry access, flash messaging,
 * authenticated-user resolution, and JSP view dispatching.
 */
public abstract class BaseServlet extends HttpServlet {

    protected static final String VIEW_ROOT = "/WEB-INF/views/";

    protected ServiceRegistry services(HttpServletRequest req) {
        return ServiceRegistry.from(req.getServletContext());
    }

    protected User currentUser(HttpServletRequest req) {
        User attr = (User) req.getAttribute("currentUser");
        if (attr != null) {
            return attr;
        }
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("currentUser");
    }

    protected User requireUser(HttpServletRequest req) {
        User user = currentUser(req);
        if (user == null) {
            throw new AuthenticationException("Authentication required.");
        }
        return user;
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String viewPath)
            throws ServletException, IOException {
        consumeFlash(req);
        req.getRequestDispatcher(VIEW_ROOT + viewPath).forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String relativePath)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + relativePath);
    }

    protected void setFlash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    protected void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object msg = session.getAttribute("flashMessage");
        if (msg != null) {
            req.setAttribute("flashMessage", msg);
            req.setAttribute("flashType", session.getAttribute("flashType"));
            session.removeAttribute("flashMessage");
            session.removeAttribute("flashType");
        }
    }

    protected long requirePositiveLong(String raw, String field) {
        return ValidationUtil.parsePositiveLong(raw, field);
    }

    protected Long optionalPositiveLong(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            long v = Long.parseLong(raw.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
