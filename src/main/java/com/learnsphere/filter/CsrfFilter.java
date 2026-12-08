package com.learnsphere.filter;

import com.learnsphere.model.Result;
import com.learnsphere.util.CsrfTokenUtil;
import com.learnsphere.util.JsonUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

/**
 * Enforces synchronizer-token CSRF protection on all state-changing HTTP requests.
 */
public class CsrfFilter implements Filter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(true);
        String token = CsrfTokenUtil.getOrCreateToken(session);
        req.setAttribute(CsrfTokenUtil.SESSION_ATTR, token);

        if (!SAFE_METHODS.contains(req.getMethod().toUpperCase())) {
            if (!CsrfTokenUtil.isValid(req)) {
                if (path.startsWith("/api/")) {
                    JsonUtil.writeJson(resp, HttpServletResponse.SC_FORBIDDEN,
                            Result.fail("Invalid or missing CSRF token.", "CSRF_INVALID"));
                } else {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Security token validation failed.");
                }
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
