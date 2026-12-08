package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.exception.LmsException;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.QuizAttempt;
import com.learnsphere.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serves timed MCQ quizzes, evaluates submitted answers, and renders attempt analytics.
 */
@WebServlet("/quiz")
public class QuizServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User student = requireUser(req);
        long quizId = requirePositiveLong(req.getParameter("id"), "id");

        ServiceRegistry svc = services(req);
        Quiz quiz = svc.getQuizService().loadQuizForStudent(student, quizId);
        List<QuizAttempt> attempts = svc.getQuizService().getStudentAttempts(student.getId(), quizId);

        req.getSession(true).setAttribute("quizStarted_" + quizId, Instant.now());
        req.setAttribute("quiz", quiz);
        req.setAttribute("attempts", attempts);
        req.setAttribute("remainingAttempts", Math.max(0, quiz.getMaxAttempts() - attempts.size()));
        req.setAttribute("pageTitle", quiz.getTitle() + " — Quiz");
        render(req, resp, "student/quiz.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User student = requireUser(req);
        long quizId = requirePositiveLong(req.getParameter("quizId"), "quizId");

        ServiceRegistry svc = services(req);
        try {
            Quiz quiz = svc.getQuizService().loadQuizForStudent(student, quizId);
            Map<Long, Long> answers = new HashMap<>();
            quiz.getQuestions().forEach(q -> {
                String raw = req.getParameter("q_" + q.getId());
                Long chosen = optionalPositiveLong(raw);
                if (chosen != null) {
                    answers.put(q.getId(), chosen);
                }
            });

            Instant startedAt = (Instant) req.getSession(true).getAttribute("quizStarted_" + quizId);
            QuizAttempt attempt = svc.getQuizService().submitQuiz(student, quizId, answers, startedAt);
            req.getSession(true).removeAttribute("quizStarted_" + quizId);

            req.setAttribute("quiz", quiz);
            req.setAttribute("attempt", attempt);
            req.setAttribute("chosenAnswers", answers);
            req.setAttribute("attempts", svc.getQuizService().getStudentAttempts(student.getId(), quizId));
            req.setAttribute("pageTitle", "Quiz Results — " + quiz.getTitle());
            render(req, resp, "student/quiz-result.jsp");
        } catch (LmsException ex) {
            setFlash(req, "danger", ex.getMessage());
            redirect(req, resp, "/quiz?id=" + quizId);
        }
    }
}
