package com.learnsphere.service;

import com.learnsphere.dao.WishlistDAO;
import com.learnsphere.model.Course;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Manages learner course bookmarks and wishlist toggles.
 */
public class WishlistService {

    private final WishlistDAO wishlistDAO;

    public WishlistService(WishlistDAO wishlistDAO) {
        this.wishlistDAO = wishlistDAO;
    }

    public boolean toggle(long userId, long courseId) {
        if (wishlistDAO.exists(userId, courseId)) {
            wishlistDAO.remove(userId, courseId);
            return false;
        }
        wishlistDAO.add(userId, courseId);
        return true;
    }

    public boolean isSaved(long userId, long courseId) {
        return wishlistDAO.exists(userId, courseId);
    }

    public List<Course> getWishlistCourses(long userId) {
        return wishlistDAO.findCoursesByUser(userId);
    }

    public Set<Long> getWishlistCourseIds(long userId) {
        return new HashSet<>(wishlistDAO.findCourseIdsByUser(userId));
    }
}
