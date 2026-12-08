package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.filter.AuthFilter;
import com.learnsphere.filter.EncodingSecurityFilter;
import com.learnsphere.model.RoleType;
import com.learnsphere.model.User;
import com.learnsphere.service.AuthService;
import com.learnsphere.util.RateLimiter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;

/**
 * Handles user login, registration, remember-me cookie issuance, and POST-only logout,
 * protected by per-IP rate limiting and strict open-redirect validation.
 */
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    private static final RateLimiter LOGIN_LIMITER = new RateLimiter(10, 300);
    private static final RateLimiter REGISTER_LIMITER = new RateLimiter(5, 600);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            // Reject GET logout to prevent Logout CSRF; logout requires POST + CSRF token
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Logout requires POST.");
            return;
        }
        User existing = currentUser(req);
        if (existing != null) {
            redirect(req, resp, existing.getDashboardPath());
            return;
        }
        if ("/register".equals(path)) {
            req.setAttribute("pageTitle", "Create Account — LearnSphere");
            render(req, resp, "auth/register.jsp");
        } else {
            req.setAttribute("nextUrl", req.getParameter("next"));
            req.setAttribute("showDemoButtons", services(req).getConfig().isDevelopment());
            req.setAttribute("pageTitle", "Sign In — LearnSphere");
            render(req, resp, "auth/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            performLogout(req, resp);
            return;
        }
        if ("/register".equals(path)) {
            handleRegister(req, resp);
        } else {
            handleLogin(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        boolean rememberMe = "on".equalsIgnoreCase(req.getParameter("rememberMe"))
                || "true".equalsIgnoreCase(req.getParameter("rememberMe"));
        String nextUrl = req.getParameter("next");

        String rateKey = "login:" + clientIp(req);
        if (!LOGIN_LIMITER.allow(rateKey)) {
            resp.setStatus(429);
            req.setAttribute("errorMessage", "Too many sign-in attempts. Please wait a few minutes and try again.");
            req.setAttribute("enteredEmail", email);
            req.setAttribute("nextUrl", nextUrl);
            req.setAttribute("showDemoButtons", services(req).getConfig().isDevelopment());
            req.setAttribute("pageTitle", "Sign In — LearnSphere");
            render(req, resp, "auth/login.jsp");
            return;
        }

        try {
            AuthService auth = services(req).getAuthService();
            User user = auth.authenticate(email, password);

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", user);

            if (rememberMe) {
                String tokenVal = auth.issueRememberMeToken(user.getId());
                Cookie cookie = new Cookie(AuthFilter.REMEMBER_COOKIE, tokenVal);
                cookie.setHttpOnly(true);
                cookie.setSecure(EncodingSecurityFilter.isHttps(req));
                cookie.setAttribute("SameSite", "Lax");
                cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
                cookie.setMaxAge(services(req).getConfig().getRememberMeDays() * 86400);
                resp.addCookie(cookie);
            }

            if (isSafeLocalRedirect(nextUrl, req.getContextPath())) {
                resp.sendRedirect(nextUrl);
            } else {
                redirect(req, resp, user.getDashboardPath());
            }
        } catch (LmsException ex) {
            req.setAttribute("errorMessage", ex.getMessage());
            req.setAttribute("enteredEmail", email);
            req.setAttribute("nextUrl", nextUrl);
            req.setAttribute("showDemoButtons", services(req).getConfig().isDevelopment());
            req.setAttribute("pageTitle", "Sign In — LearnSphere");
            render(req, resp, "auth/login.jsp");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String roleParam = req.getParameter("role");

        if (!REGISTER_LIMITER.allow("register:" + clientIp(req))) {
            resp.setStatus(429);
            req.setAttribute("errorMessage", "Too many registration attempts. Please try again later.");
            req.setAttribute("enteredName", fullName);
            req.setAttribute("enteredEmail", email);
            req.setAttribute("enteredRole", roleParam);
            req.setAttribute("pageTitle", "Create Account — LearnSphere");
            render(req, resp, "auth/register.jsp");
            return;
        }

        try {
            if (confirmPassword != null && !confirmPassword.equals(password)) {
                throw new ValidationException("Passwords do not match.");
            }
            RoleType requestedRole = "INSTRUCTOR".equalsIgnoreCase(roleParam)
                    ? RoleType.INSTRUCTOR
                    : RoleType.STUDENT;

            User user = services(req).getAuthService().register(fullName, email, password, requestedRole);
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", user);
            setFlash(req, "success", "Welcome to LearnSphere, " + user.getFullName() + "!");
            redirect(req, resp, user.getDashboardPath());
        } catch (LmsException ex) {
            req.setAttribute("errorMessage", ex.getMessage());
            req.setAttribute("enteredName", fullName);
            req.setAttribute("enteredEmail", email);
            req.setAttribute("enteredRole", roleParam);
            req.setAttribute("pageTitle", "Create Account — LearnSphere");
            render(req, resp, "auth/register.jsp");
        }
    }

    private void performLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (AuthFilter.REMEMBER_COOKIE.equals(c.getName())) {
                    services(req).getAuthService().revokeRememberMe(c.getValue());
                    c.setValue("");
                    c.setHttpOnly(true);
                    c.setSecure(EncodingSecurityFilter.isHttps(req));
                    c.setAttribute("SameSite", "Lax");
                    c.setMaxAge(0);
                    c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
                    resp.addCookie(c);
                }
            }
        }
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirect(req, resp, "/login");
    }

    static boolean isSafeLocalRedirect(String nextUrl, String contextPath) {
        if (nextUrl == null || nextUrl.isBlank()) {
            return false;
        }
        if (nextUrl.contains("\\") || nextUrl.contains("\r") || nextUrl.contains("\n")) {
            return false;
        }
        String prefix = (contextPath == null ? "" : contextPath) + "/";
        if (!nextUrl.startsWith(prefix) || nextUrl.startsWith("//")
                || nextUrl.startsWith(prefix + "/")) {
            return false;
        }
        try {
            URI parsed = URI.create(nextUrl);
            return parsed.getScheme() == null && parsed.getHost() == null && parsed.getAuthority() == null;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static String clientIp(HttpServletRequest req) {
        return req.getRemoteAddr() == null ? "unknown" : req.getRemoteAddr();
    }
}
