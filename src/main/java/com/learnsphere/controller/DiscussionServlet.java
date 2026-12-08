package com.learnsphere.controller;

import com.learnsphere.exception.LmsException;
import com.learnsphere.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Handles course Q&A discussion creation, replies, and accepted answers.
 */
@WebServlet("/discussion")
public class DiscussionServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User actor = requireUser(req);
        String action = req.getParameter("action");
        long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
        String returnTo = "learn".equals(req.getParameter("source"))
                ? "/learn?courseId=" + courseId + "#discussions"
                : "/course?id=" + courseId + "#discussions";

        try {
            if ("reply".equals(action)) {
                long discussionId = requirePositiveLong(req.getParameter("discussionId"), "discussionId");
                services(req).getDiscussionService().postReply(actor, discussionId, req.getParameter("body"));
                setFlash(req, "success", "Reply posted.");
            } else if ("accept".equals(action)) {
                long discussionId = requirePositiveLong(req.getParameter("discussionId"), "discussionId");
                long replyId = requirePositiveLong(req.getParameter("replyId"), "replyId");
                services(req).getDiscussionService().acceptReply(actor, discussionId, replyId);
                setFlash(req, "success", "Answer marked as accepted.");
            } else {
                services(req).getDiscussionService().createThread(
                        actor, courseId, req.getParameter("title"), req.getParameter("body"));
                setFlash(req, "success", "Discussion question posted.");
            }
        } catch (LmsException ex) {
            setFlash(req, "danger", ex.getMessage());
        }
        redirect(req, resp, returnTo);
    }
}
