package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.util.RateLimiter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles password reset token request and password completion flow with rate limiting
 * and non-enumerating responses (reset links are never returned in HTTP responses).
 */
@WebServlet(urlPatterns = {"/forgot-password", "/reset-password"})
public class PasswordResetServlet extends BaseServlet {

    private static final RateLimiter RESET_LIMITER = new RateLimiter(5, 600);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if ("/reset-password".equals(req.getServletPath())) {
            req.setAttribute("token", req.getParameter("token"));
            req.setAttribute("pageTitle", "Reset Password — LearnSphere");
            render(req, resp, "auth/reset-password.jsp");
        } else {
            req.setAttribute("pageTitle", "Forgot Password — LearnSphere");
            render(req, resp, "auth/forgot-password.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String ip = req.getRemoteAddr() == null ? "unknown" : req.getRemoteAddr();
        if (!RESET_LIMITER.allow("reset:" + ip)) {
            resp.setStatus(429);
            req.setAttribute("errorMessage", "Too many password reset requests. Please wait before trying again.");
            String view = "/reset-password".equals(req.getServletPath())
                    ? "auth/reset-password.jsp"
                    : "auth/forgot-password.jsp";
            render(req, resp, view);
            return;
        }

        if ("/reset-password".equals(req.getServletPath())) {
            String token = req.getParameter("token");
            String newPassword = req.getParameter("newPassword");
            String confirmPassword = req.getParameter("confirmPassword");
            try {
                if (confirmPassword != null && !confirmPassword.equals(newPassword)) {
                    req.setAttribute("errorMessage", "Passwords do not match.");
                    req.setAttribute("token", token);
                    render(req, resp, "auth/reset-password.jsp");
                    return;
                }
                services(req).getAuthService().completePasswordReset(token, newPassword);
                setFlash(req, "success", "Your password has been updated. Please sign in.");
                redirect(req, resp, "/login");
            } catch (LmsException ex) {
                req.setAttribute("errorMessage", ex.getMessage());
                req.setAttribute("token", token);
                render(req, resp, "auth/reset-password.jsp");
            }
        } else {
            String email = req.getParameter("email");
            try {
                services(req).getAuthService().initiatePasswordReset(email);
                req.setAttribute("infoMessage",
                        "If an account matches that email, password recovery instructions have been dispatched.");
                render(req, resp, "auth/forgot-password.jsp");
            } catch (LmsException ex) {
                req.setAttribute("errorMessage", ex.getMessage());
                render(req, resp, "auth/forgot-password.jsp");
            }
        }
    }
}
