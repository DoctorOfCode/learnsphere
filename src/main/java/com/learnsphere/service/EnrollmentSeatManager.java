package com.learnsphere.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe seat reservation guard preventing race conditions when multiple
 * learners attempt to enroll concurrently in a seat-capped course.
 */
public class EnrollmentSeatManager {

    private final ConcurrentHashMap<Long, AtomicInteger> activeSeatsByCourse = new ConcurrentHashMap<>();

    /**
     * Seeds initial enrollment seat counts at startup or cache warm-up.
     */
    public void initializeCounts(Map<Long, Integer> counts) {
        activeSeatsByCourse.clear();
        if (counts != null) {
            counts.forEach((courseId, count) -> activeSeatsByCourse.put(courseId, new AtomicInteger(count)));
        }
    }

    /**
     * Synchronizes per-course seat checks to guarantee atomic reservation without oversubscription.
     *
     * @return {@code true} if a seat was reserved, {@code false} if course is at capacity
     */
    public synchronized boolean tryReserveSeat(long courseId, int maxSeats) {
        AtomicInteger counter = activeSeatsByCourse.computeIfAbsent(courseId, id -> new AtomicInteger(0));
        if (counter.get() >= maxSeats) {
            return false;
        }
        counter.incrementAndGet();
        return true;
    }

    /**
     * Releases a previously reserved seat if a downstream database transaction rolls back.
     */
    public synchronized void releaseSeat(long courseId) {
        AtomicInteger counter = activeSeatsByCourse.get(courseId);
        if (counter != null && counter.get() > 0) {
            counter.decrementAndGet();
        }
    }

    public void syncCourseCount(long courseId, int actualCount) {
        activeSeatsByCourse.put(courseId, new AtomicInteger(Math.max(0, actualCount)));
    }

    public int getRemainingSeats(long courseId, int maxSeats) {
        AtomicInteger counter = activeSeatsByCourse.get(courseId);
        int taken = counter == null ? 0 : counter.get();
        return Math.max(0, maxSeats - taken);
    }
}
