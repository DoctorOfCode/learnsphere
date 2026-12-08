package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles student assignment submissions and instructor grading actions.
 */
@WebServlet("/assignment")
public class AssignmentServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireUser(req);
        String action = req.getParameter("action");

        if ("grade".equals(action)) {
            long submissionId = requirePositiveLong(req.getParameter("submissionId"), "submissionId");
            String rawScore = req.getParameter("score");
            String feedback = req.getParameter("feedback");
            try {
                int score;
                try {
                    score = Integer.parseInt(rawScore == null ? "" : rawScore.trim());
                } catch (NumberFormatException nfe) {
                    throw new com.learnsphere.exception.ValidationException("Score must be a valid integer.");
                }
                services(req).getAssignmentService().gradeSubmission(user, submissionId, score, feedback);
                setFlash(req, "success", "Submission graded and learner notified.");
            } catch (LmsException ex) {
                setFlash(req, "danger", ex.getMessage());
            }
            redirect(req, resp, "/instructor/submissions");
        } else {
            long assignmentId = requirePositiveLong(req.getParameter("assignmentId"), "assignmentId");
            long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
            String text = req.getParameter("submissionText");
            String attachmentUrl = req.getParameter("attachmentUrl");
            try {
                services(req).getAssignmentService().submitAssignment(user, assignmentId, text, attachmentUrl);
                setFlash(req, "success", "Assignment submitted successfully!");
            } catch (LmsException ex) {
                setFlash(req, "danger", ex.getMessage());
            }
            redirect(req, resp, "/learn?courseId=" + courseId);
        }
    }
}
