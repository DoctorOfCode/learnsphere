package com.learnsphere.dao;

import com.learnsphere.model.Review;
import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for {@link Review} ratings and comments.
 */
public interface ReviewDAO extends Repository<Review, Long> {

    List<Review> findByCourseId(long courseId);

    Optional<Review> findByCourseAndStudent(long courseId, long studentId);

    Review upsertReview(Review review);
}
