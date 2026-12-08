package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.model.Result;
import com.learnsphere.util.JsonUtil;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Global error handler servlet rendering friendly 403/404/500 pages or structured
 * JSON error payloads for {@code /api/*} requests.
 */
@WebServlet("/error")
public class ErrorServlet extends BaseServlet {

    private static final Logger LOG = LoggerFactory.getLogger(ErrorServlet.class);

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer statusCode = (Integer) req.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Throwable throwable = (Throwable) req.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        String originalUri = (String) req.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int status = statusCode != null ? statusCode : HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        String message = "An unexpected error occurred. Please try again.";
        String errorCode = "INTERNAL_ERROR";

        if (throwable != null) {
            Throwable root = unwrapLms(throwable);
            if (root instanceof LmsException lmsEx) {
                status = lmsEx.getHttpStatus();
                message = lmsEx.getMessage();
                errorCode = lmsEx.getErrorCode();
            } else {
                LOG.error("Unhandled exception at {}: {}", originalUri, root.getMessage(), root);
            }
        } else if (status == 404) {
            message = "The requested page or resource could not be found.";
            errorCode = "NOT_FOUND";
        } else if (status == 403) {
            message = "You do not have permission to access this resource.";
            errorCode = "FORBIDDEN";
        }

        if (originalUri != null && originalUri.contains("/api/")) {
            JsonUtil.writeJson(resp, status, Result.fail(message, errorCode));
            return;
        }

        resp.setStatus(status);
        req.setAttribute("errorStatus", status);
        req.setAttribute("errorMessage", message);
        req.setAttribute("errorCode", errorCode);

        String view = switch (status) {
            case 403 -> "error/403.jsp";
            case 404 -> "error/404.jsp";
            default -> "error/500.jsp";
        };
        req.setAttribute("pageTitle", "Error " + status + " — LearnSphere");
        req.getRequestDispatcher(VIEW_ROOT + view).forward(req, resp);
    }

    private Throwable unwrapLms(Throwable ex) {
        Throwable cursor = ex;
        while (cursor != null) {
            if (cursor instanceof LmsException) {
                return cursor;
            }
            cursor = cursor.getCause();
        }
        return ex;
    }
}
