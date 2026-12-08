package com.learnsphere.dao;

import com.learnsphere.model.Course;
import java.util.List;

/**
 * Persistence contract for user course wishlists.
 */
public interface WishlistDAO {

    boolean exists(long userId, long courseId);

    void add(long userId, long courseId);

    void remove(long userId, long courseId);

    List<Course> findCoursesByUser(long userId);

    List<Long> findCourseIdsByUser(long userId);
}
