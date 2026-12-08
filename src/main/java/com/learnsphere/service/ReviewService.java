package com.learnsphere.service;

import com.learnsphere.dao.CourseDAO;
import com.learnsphere.dao.EnrollmentDAO;
import com.learnsphere.dao.ReviewDAO;
import com.learnsphere.exception.EnrollmentException;
import com.learnsphere.exception.ResourceNotFoundException;
import com.learnsphere.exception.ValidationException;
import com.learnsphere.model.Course;
import com.learnsphere.model.Review;
import com.learnsphere.model.User;
import com.learnsphere.util.ValidationUtil;
import java.util.List;

/**
 * Manages course ratings and learner reviews.
 */
public class ReviewService {

    private final ReviewDAO reviewDAO;
    private final EnrollmentDAO enrollmentDAO;
    private final CourseDAO courseDAO;
    private final CacheManager cacheManager;

    public ReviewService(ReviewDAO reviewDAO, EnrollmentDAO enrollmentDAO,
                         CourseDAO courseDAO, CacheManager cacheManager) {
        this.reviewDAO = reviewDAO;
        this.enrollmentDAO = enrollmentDAO;
        this.courseDAO = courseDAO;
        this.cacheManager = cacheManager;
    }

    public List<Review> getCourseReviews(long courseId) {
        return reviewDAO.findByCourseId(courseId);
    }

    public Review submitReview(User student, long courseId, int rating, String title, String comment) {
        Course course = courseDAO.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        if (enrollmentDAO.findByStudentAndCourse(student.getId(), courseId).isEmpty()) {
            throw new EnrollmentException("Enroll in this course before leaving a review.", 403);
        }
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5 stars.");
        }
        String cleanComment = ValidationUtil.requireNonBlank(comment, "comment", 2000);
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.length() > 150) {
            cleanTitle = cleanTitle.substring(0, 150);
        }

        Review review = new Review();
        review.setCourseId(courseId);
        review.setStudentId(student.getId());
        review.setRating(rating);
        review.setTitle(cleanTitle);
        review.setComment(cleanComment);

        Review saved = reviewDAO.upsertReview(review);
        cacheManager.invalidateCourse(courseId, course.getSlug());
        return saved;
    }
}
