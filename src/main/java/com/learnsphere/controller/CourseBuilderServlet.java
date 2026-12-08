package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.exception.LmsException;
import com.learnsphere.model.Course;
import com.learnsphere.model.CourseLevel;
import com.learnsphere.model.CourseStatus;
import com.learnsphere.model.LessonType;
import com.learnsphere.model.QuestionOption;
import com.learnsphere.model.Quiz;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Instructor course builder supporting course creation/editing, section/lesson authoring,
 * quiz/question creation, and assignment creation.
 */
@WebServlet("/instructor/course-builder")
public class CourseBuilderServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User actor = requireUser(req);
        ServiceRegistry svc = services(req);
        Long courseId = optionalPositiveLong(req.getParameter("courseId"));

        req.setAttribute("categories", svc.getCourseService().listCategories());
        if (courseId != null) {
            Course course = svc.getCourseService().getCourseForEditing(actor, courseId);
            req.setAttribute("course", course);
            req.setAttribute("quizzes", svc.getQuizService().getQuizzesByCourse(courseId));
            req.setAttribute("assignments", svc.getAssignmentService().getAssignmentsByCourse(courseId));
            req.setAttribute("pageTitle", "Edit Course: " + course.getTitle());
        } else {
            req.setAttribute("pageTitle", "Create New Course — LearnSphere");
        }
        req.setAttribute("actor", actor);
        render(req, resp, "instructor/course-builder.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User actor = requireUser(req);
        ServiceRegistry svc = services(req);
        String action = req.getParameter("action");
        Long courseId = optionalPositiveLong(req.getParameter("courseId"));

        try {
            switch (action == null ? "" : action) {
                case "saveCourse" -> {
                    long categoryId = requirePositiveLong(req.getParameter("categoryId"), "categoryId");
                    String title = req.getParameter("title");
                    String subtitle = req.getParameter("subtitle");
                    String description = req.getParameter("description");
                    String outcomes = req.getParameter("learningOutcomes");
                    CourseLevel level = CourseLevel.fromString(req.getParameter("level"));
                    BigDecimal price = parsePrice(req.getParameter("price"));
                    int maxSeats = ValidationUtil.parseIntInRange(req.getParameter("maxSeats"), 250, 1, 10000);
                    String thumb = req.getParameter("thumbnailUrl");

                    if (courseId == null) {
                        Course created = svc.getCourseService().createCourse(
                                actor, categoryId, title, subtitle, description, outcomes, level, price, maxSeats, thumb);
                        setFlash(req, "success", "Course created! Add sections and lessons below.");
                        redirect(req, resp, "/instructor/course-builder?courseId=" + created.getId());
                    } else {
                        CourseStatus status = CourseStatus.fromString(req.getParameter("status"));
                        svc.getCourseService().updateCourse(
                                actor, courseId, categoryId, title, subtitle, description, outcomes, level, status, price, maxSeats, thumb);
                        setFlash(req, "success", "Course details updated.");
                        redirect(req, resp, "/instructor/course-builder?courseId=" + courseId);
                    }
                    return;
                }
                case "publish" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    CourseStatus nextStatus = CourseStatus.fromString(req.getParameter("status"));
                    svc.getCourseService().updateCourseStatus(actor, cid, nextStatus);
                    setFlash(req, "success", "Course status updated to " + nextStatus.name() + ".");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                case "addSection" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    svc.getCourseService().addSection(actor, cid, req.getParameter("sectionTitle"));
                    setFlash(req, "success", "Section added.");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                case "addLesson" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    long sectionId = requirePositiveLong(req.getParameter("sectionId"), "sectionId");
                    LessonType type = LessonType.fromString(req.getParameter("lessonType"));
                    int mins = ValidationUtil.parseIntInRange(req.getParameter("durationMinutes"), 10, 1, 600);
                    boolean preview = "on".equalsIgnoreCase(req.getParameter("isPreview"))
                            || "true".equalsIgnoreCase(req.getParameter("isPreview"));
                    svc.getCourseService().addLesson(
                            actor, cid, sectionId,
                            req.getParameter("lessonTitle"),
                            type,
                            req.getParameter("videoUrl"),
                            req.getParameter("contentBody"),
                            req.getParameter("resourceUrl"),
                            mins, preview);
                    setFlash(req, "success", "Lesson added to curriculum.");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                case "deleteLesson" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    long lessonId = requirePositiveLong(req.getParameter("lessonId"), "lessonId");
                    svc.getCourseService().deleteLesson(actor, cid, lessonId);
                    setFlash(req, "info", "Lesson removed.");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                case "addQuiz" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    int timeLimit = ValidationUtil.parseIntInRange(req.getParameter("timeLimitMinutes"), 15, 1, 180);
                    int passPct = ValidationUtil.parseIntInRange(req.getParameter("passingScorePercent"), 70, 1, 100);
                    int maxAtt = ValidationUtil.parseIntInRange(req.getParameter("maxAttempts"), 3, 1, 20);
                    Quiz quiz = svc.getQuizService().createQuiz(
                            actor, cid, req.getParameter("quizTitle"), req.getParameter("quizDescription"),
                            timeLimit, passPct, maxAtt, req.getParameter("gradingMode"));
                    setFlash(req, "success", "Quiz \"" + quiz.getTitle() + "\" created. Add questions below.");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                case "addQuestion" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    long quizId = requirePositiveLong(req.getParameter("quizId"), "quizId");
                    int pts = ValidationUtil.parseIntInRange(req.getParameter("points"), 2, 1, 20);
                    int correctIdx = ValidationUtil.parseIntInRange(req.getParameter("correctOption"), 1, 1, 4);
                    List<QuestionOption> options = new ArrayList<>();
                    for (int i = 1; i <= 4; i++) {
                        String text = req.getParameter("option" + i);
                        if (text != null && !text.isBlank()) {
                            QuestionOption opt = new QuestionOption();
                            opt.setOptionText(text.trim());
                            opt.setCorrect(i == correctIdx);
                            opt.setSortOrder(i);
                            options.add(opt);
                        }
                    }
                    svc.getQuizService().addQuestion(
                            actor, cid, quizId, req.getParameter("questionText"), pts, req.getParameter("explanation"), options);
                    setFlash(req, "success", "Question added to quiz.");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                case "addAssignment" -> {
                    long cid = requirePositiveLong(req.getParameter("courseId"), "courseId");
                    int maxPts = ValidationUtil.parseIntInRange(req.getParameter("maxPoints"), 100, 1, 1000);
                    svc.getAssignmentService().createAssignment(
                            actor, cid, req.getParameter("assignmentTitle"), req.getParameter("instructions"), maxPts);
                    setFlash(req, "success", "Assignment published.");
                    redirect(req, resp, "/instructor/course-builder?courseId=" + cid);
                    return;
                }
                default -> {
                    setFlash(req, "warning", "Unsupported builder action.");
                    redirect(req, resp, "/instructor/dashboard");
                }
            }
        } catch (LmsException ex) {
            setFlash(req, "danger", ex.getMessage());
            redirect(req, resp, courseId == null
                    ? "/instructor/course-builder"
                    : "/instructor/course-builder?courseId=" + courseId);
        }
    }

    private BigDecimal parsePrice(String raw) {
        if (raw == null || raw.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }
}
