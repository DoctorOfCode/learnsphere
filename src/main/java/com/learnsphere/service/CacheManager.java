package com.learnsphere.service;

import com.learnsphere.model.Category;
import com.learnsphere.model.Course;
import com.learnsphere.util.LruCache;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe in-memory cache layer combining a bounded {@link LruCache}
 * (backed by {@code LinkedHashMap} + {@link ReentrantReadWriteLock}) for course details
 * and a {@link ConcurrentHashMap} for category and catalog snapshots.
 */
public class CacheManager {

    private static final String KEY_CATEGORIES = "ALL_CATEGORIES";
    private static final String KEY_FEATURED = "FEATURED_COURSES";

    private final LruCache<Long, Course> courseByIdCache;
    private final LruCache<String, Course> courseBySlugCache;
    private final ConcurrentHashMap<String, List<?>> listCache = new ConcurrentHashMap<>();
    private final ReentrantReadWriteLock snapshotLock = new ReentrantReadWriteLock();

    public CacheManager(int maxEntries, long ttlSeconds) {
        this.courseByIdCache = new LruCache<>(maxEntries, ttlSeconds);
        this.courseBySlugCache = new LruCache<>(maxEntries, ttlSeconds);
    }

    public Optional<Course> getCourse(long courseId) {
        return courseByIdCache.get(courseId);
    }

    public Optional<Course> getCourseBySlug(String slug) {
        return courseBySlugCache.get(slug);
    }

    public void putCourse(Course course) {
        if (course == null) {
            return;
        }
        courseByIdCache.put(course.getId(), course);
        if (course.getSlug() != null) {
            courseBySlugCache.put(course.getSlug(), course);
        }
    }

    public void invalidateCourse(long courseId, String slug) {
        courseByIdCache.invalidate(courseId);
        if (slug != null) {
            courseBySlugCache.invalidate(slug);
        }
        snapshotLock.writeLock().lock();
        try {
            listCache.remove(KEY_FEATURED);
            listCache.remove(KEY_CATEGORIES);
        } finally {
            snapshotLock.writeLock().unlock();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Category> getCategories() {
        snapshotLock.readLock().lock();
        try {
            return (List<Category>) listCache.get(KEY_CATEGORIES);
        } finally {
            snapshotLock.readLock().unlock();
        }
    }

    public void putCategories(List<Category> categories) {
        snapshotLock.writeLock().lock();
        try {
            listCache.put(KEY_CATEGORIES, List.copyOf(categories));
        } finally {
            snapshotLock.writeLock().unlock();
        }
    }

    @SuppressWarnings("unchecked")
    public List<Course> getFeaturedCourses() {
        snapshotLock.readLock().lock();
        try {
            return (List<Course>) listCache.get(KEY_FEATURED);
        } finally {
            snapshotLock.readLock().unlock();
        }
    }

    public void putFeaturedCourses(List<Course> courses) {
        snapshotLock.writeLock().lock();
        try {
            listCache.put(KEY_FEATURED, List.copyOf(courses));
        } finally {
            snapshotLock.writeLock().unlock();
        }
    }

    public void clearAll() {
        courseByIdCache.clear();
        courseBySlugCache.clear();
        snapshotLock.writeLock().lock();
        try {
            listCache.clear();
        } finally {
            snapshotLock.writeLock().unlock();
        }
    }
}
