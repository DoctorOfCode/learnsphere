package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.model.Result;
import com.learnsphere.model.User;
import com.learnsphere.service.LearningService;
import com.learnsphere.util.JsonUtil;
import com.learnsphere.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.stream.Collectors;

/**
 * REST-style JSON endpoint updating lesson completion, video resume position,
 * study time logs, and returning updated course completion percentage.
 */
@WebServlet("/api/progress")
public class ProgressApiServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User student = requireUser(req);
            long courseId;
            long lessonId;
            boolean completed;
            int positionSeconds;
            int studySeconds;

            String contentType = req.getContentType();
            if (contentType != null && contentType.contains("application/json")) {
                String body = req.getReader().lines().collect(Collectors.joining());
                ProgressPayload payload = JsonUtil.fromJson(body, ProgressPayload.class);
                if (payload == null || payload.courseId <= 0 || payload.lessonId <= 0) {
                    JsonUtil.writeJson(resp, HttpServletResponse.SC_BAD_REQUEST,
                            Result.fail("courseId and lessonId are required.", "VALIDATION_ERROR"));
                    return;
                }
                courseId = payload.courseId;
                lessonId = payload.lessonId;
                completed = payload.completed;
                positionSeconds = Math.max(0, Math.min(86400, payload.positionSeconds));
                studySeconds = Math.max(0, Math.min(3600, payload.studySeconds));
            } else {
                courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
                lessonId = requirePositiveLong(req.getParameter("lessonId"), "lessonId");
                completed = Boolean.parseBoolean(req.getParameter("completed"));
                positionSeconds = ValidationUtil.parseIntInRange(req.getParameter("positionSeconds"), 0, 0, 86400);
                studySeconds = ValidationUtil.parseIntInRange(req.getParameter("studySeconds"), 60, 0, 3600);
            }

            LearningService.ProgressUpdateResult update = services(req).getLearningService()
                    .updateLessonProgress(student, courseId, lessonId, completed, positionSeconds, studySeconds);
            JsonUtil.writeJson(resp, HttpServletResponse.SC_OK,
                    Result.ok(update, update.courseCompleted() ? "Course completed!" : "Progress saved."));
        } catch (LmsException ex) {
            JsonUtil.writeJson(resp, ex.getHttpStatus(), Result.fail(ex.getMessage(), ex.getErrorCode()));
        }
    }

    private static class ProgressPayload {
        long courseId;
        long lessonId;
        boolean completed;
        int positionSeconds;
        int studySeconds;
    }
}
