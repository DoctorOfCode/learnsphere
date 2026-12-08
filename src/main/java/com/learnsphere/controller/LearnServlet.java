package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.model.Assignment;
import com.learnsphere.model.Submission;
import com.learnsphere.model.User;
import com.learnsphere.service.LearningService;
import com.learnsphere.util.HtmlUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Drives the interactive course learning player with video embeds, lesson notes,
 * sidebar checklist, quizzes, and assignment submissions.
 */
@WebServlet("/learn")
public class LearnServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User student = requireUser(req);
        long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");
        Long lessonId = optionalPositiveLong(req.getParameter("lessonId"));

        ServiceRegistry svc = services(req);
        LearningService.PlayerContext ctx = svc.getLearningService()
                .loadPlayerContext(student, courseId, lessonId);

        if (ctx.activeLesson() != null && ctx.activeLesson().getContentBody() != null) {
            req.setAttribute("renderedNotesHtml",
                    HtmlUtils.renderSafeLessonNotes(ctx.activeLesson().getContentBody()));
        }

        List<Assignment> assignments = svc.getAssignmentService().getAssignmentsByCourse(courseId);
        Map<Long, Submission> mySubmissions = new HashMap<>();
        for (Assignment a : assignments) {
            svc.getAssignmentService().getStudentSubmission(a.getId(), student.getId())
                    .ifPresent(s -> mySubmissions.put(a.getId(), s));
        }

        req.setAttribute("player", ctx);
        req.setAttribute("quizzes", svc.getQuizService().getQuizzesByCourse(courseId));
        req.setAttribute("assignments", assignments);
        req.setAttribute("mySubmissions", mySubmissions);
        req.setAttribute("discussions", svc.getDiscussionService().getCourseDiscussions(courseId));
        req.setAttribute("pageTitle", ctx.course().getTitle() + " — Learning Player");
        render(req, resp, "student/learn.jsp");
    }
}
