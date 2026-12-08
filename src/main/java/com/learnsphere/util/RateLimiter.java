package com.learnsphere.util;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe bounded fixed-window rate limiter protecting authentication
 * and password-recovery endpoints from brute-force abuse.
 */
public final class RateLimiter {

    private static final int MAX_TRACKED_KEYS = 10_000;

    private final int maxRequests;
    private final long windowSeconds;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();

    public RateLimiter(int maxRequests, long windowSeconds) {
        this.maxRequests = Math.max(1, maxRequests);
        this.windowSeconds = Math.max(1L, windowSeconds);
    }

    /**
     * Checks and consumes one attempt for the given key.
     *
     * @return {@code true} if allowed, {@code false} if rate limit exceeded
     */
    public boolean allow(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        long now = Instant.now().getEpochSecond();
        if (windows.size() > MAX_TRACKED_KEYS) {
            pruneExpired(now);
        }
        Window current = windows.compute(key, (k, existing) -> {
            if (existing == null || now - existing.windowStartSec >= windowSeconds) {
                return new Window(now, new AtomicInteger(1));
            }
            existing.count.incrementAndGet();
            return existing;
        });
        return current.count.get() <= maxRequests;
    }

    private void pruneExpired(long now) {
        for (Map.Entry<String, Window> entry : windows.entrySet()) {
            if (now - entry.getValue().windowStartSec >= windowSeconds) {
                windows.remove(entry.getKey(), entry.getValue());
            }
        }
    }

    private record Window(long windowStartSec, AtomicInteger count) {
    }
}
