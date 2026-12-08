package com.learnsphere.filter;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.model.Result;
import com.learnsphere.model.User;
import com.learnsphere.service.AuthService;
import com.learnsphere.util.JsonUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Restores sessions via remember-me cookies when present and blocks unauthenticated
 * access to protected web and JSON API routes.
 */
public class AuthFilter implements Filter {

    public static final String REMEMBER_COOKIE = "learnsphere_remember";

    private static final List<String> PROTECTED_PREFIXES = List.of(
            "/student", "/instructor", "/admin", "/learn", "/quiz",
            "/assignment", "/certificates", "/profile", "/wishlist",
            "/discussion", "/export", "/enroll", "/review",
            "/api/progress", "/api/notifications", "/api/wishlist", "/api/analytics"
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        HttpSession session = req.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            currentUser = tryRememberMeLogin(req, resp);
        }

        if (currentUser != null) {
            req.setAttribute("currentUser", currentUser);
            ServiceRegistry services = ServiceRegistry.from(req.getServletContext());
            if (services != null && !path.startsWith("/assets/")) {
                req.setAttribute("unreadNotificationCount",
                        services.getNotificationService().getUnreadCount(currentUser.getId()));
            }
        }

        if (requiresAuth(path) && currentUser == null) {
            if (path.startsWith("/api/")) {
                JsonUtil.writeJson(resp, HttpServletResponse.SC_UNAUTHORIZED,
                        Result.fail("Authentication required.", "UNAUTHORIZED"));
            } else {
                String target = req.getRequestURI() + (req.getQueryString() != null ? "?" + req.getQueryString() : "");
                resp.sendRedirect(req.getContextPath() + "/login?next="
                        + URLEncoder.encode(target, StandardCharsets.UTF_8));
            }
            return;
        }

        chain.doFilter(request, response);
    }

    private User tryRememberMeLogin(HttpServletRequest req, HttpServletResponse resp) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        String tokenValue = null;
        for (Cookie c : cookies) {
            if (REMEMBER_COOKIE.equals(c.getName())) {
                tokenValue = c.getValue();
                break;
            }
        }
        if (tokenValue == null || tokenValue.isBlank()) {
            return null;
        }
        ServiceRegistry services = ServiceRegistry.from(req.getServletContext());
        if (services == null) {
            return null;
        }
        AuthService authService = services.getAuthService();
        Optional<User> userOpt = authService.authenticateWithRememberMe(tokenValue);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("currentUser", user);

            String rotated = authService.issueRememberMeToken(user.getId());
            Cookie rotatedCookie = new Cookie(REMEMBER_COOKIE, rotated);
            rotatedCookie.setHttpOnly(true);
            rotatedCookie.setSecure(EncodingSecurityFilter.isHttps(req));
            rotatedCookie.setAttribute("SameSite", "Lax");
            rotatedCookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            rotatedCookie.setMaxAge(services.getConfig().getRememberMeDays() * 86400);
            resp.addCookie(rotatedCookie);
            return user;
        } else {
            Cookie clear = new Cookie(REMEMBER_COOKIE, "");
            clear.setHttpOnly(true);
            clear.setSecure(EncodingSecurityFilter.isHttps(req));
            clear.setAttribute("SameSite", "Lax");
            clear.setMaxAge(0);
            clear.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            resp.addCookie(clear);
            return null;
        }
    }

    private boolean requiresAuth(String path) {
        for (String prefix : PROTECTED_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
