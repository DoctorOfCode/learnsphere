package com.learnsphere.controller;

import com.learnsphere.config.ServiceRegistry;
import com.learnsphere.exception.LmsException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Enrollment;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

/**
 * Displays course details, curriculum, reviews, and Q&A discussions; handles enrollment and review posts.
 */
@WebServlet(urlPatterns = {"/course", "/enroll", "/review"})
public class CourseDetailServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ServiceRegistry svc = services(req);
        User user = currentUser(req);
        String slug = req.getParameter("slug");
        Long courseIdParam = (slug != null && !slug.isBlank()) ? null : requirePositiveLong(req.getParameter("id"), "id");
        Course course = svc.getCourseService().getVisibleCourse(user, courseIdParam, slug);

        boolean enrolled = false;
        boolean wishlisted = false;
        if (user != null) {
            Optional<Enrollment> enr = svc.getEnrollmentService().getEnrollment(user.getId(), course.getId());
            enrolled = enr.isPresent();
            enr.ifPresent(e -> req.setAttribute("enrollment", e));
            wishlisted = svc.getWishlistService().isSaved(user.getId(), course.getId());
        }

        svc.getSeatManager().syncCourseCount(course.getId(), course.getEnrolledCount());
        req.setAttribute("course", course);
        req.setAttribute("enrolled", enrolled);
        req.setAttribute("wishlisted", wishlisted);
        req.setAttribute("remainingSeats", Math.max(0, course.getMaxSeats() - course.getEnrolledCount()));
        req.setAttribute("reviews", svc.getReviewService().getCourseReviews(course.getId()));
        req.setAttribute("discussions", svc.getDiscussionService().getCourseDiscussions(course.getId()));
        req.setAttribute("quizzes", svc.getQuizService().getQuizzesByCourse(course.getId()));
        req.setAttribute("assignments", svc.getAssignmentService().getAssignmentsByCourse(course.getId()));
        req.setAttribute("pageTitle", course.getTitle() + " — LearnSphere");
        render(req, resp, "public/course-detail.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = requireUser(req);
        String path = req.getServletPath();
        long courseId = requirePositiveLong(req.getParameter("courseId"), "courseId");

        if ("/enroll".equals(path)) {
            try {
                services(req).getEnrollmentService().enroll(user, courseId);
                setFlash(req, "success", "Enrolled successfully! Start learning below.");
                redirect(req, resp, "/learn?courseId=" + courseId);
            } catch (LmsException ex) {
                setFlash(req, "danger", ex.getMessage());
                redirect(req, resp, "/course?id=" + courseId);
            }
        } else if ("/review".equals(path)) {
            int rating = ValidationUtil.parseIntInRange(req.getParameter("rating"), 5, 1, 5);
            String title = req.getParameter("title");
            String comment = req.getParameter("comment");
            try {
                services(req).getReviewService().submitReview(user, courseId, rating, title, comment);
                setFlash(req, "success", "Thank you for reviewing this course!");
            } catch (LmsException ex) {
                setFlash(req, "danger", ex.getMessage());
            }
            redirect(req, resp, "/course?id=" + courseId + "#reviews");
        }
    }
}
