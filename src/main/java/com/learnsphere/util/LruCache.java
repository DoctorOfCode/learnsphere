package com.learnsphere.util;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe bounded LRU cache backed by {@link LinkedHashMap} in access-order mode
 * and guarded by a {@link ReentrantReadWriteLock} with per-entry TTL expiration.
 *
 * @param <K> cache key type
 * @param <V> cached value type
 */
public class LruCache<K, V> {

    private final int maxEntries;
    private final long ttlSeconds;
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Map<K, CacheEntry<V>> map;

    public LruCache(int maxEntries, long ttlSeconds) {
        this.maxEntries = Math.max(1, maxEntries);
        this.ttlSeconds = Math.max(1L, ttlSeconds);
        this.map = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, CacheEntry<V>> eldest) {
                return size() > LruCache.this.maxEntries;
            }
        };
    }

    public Optional<V> get(K key) {
        // Access-order LinkedHashMap mutates node pointers on get(), so acquire write lock on hit
        rwLock.writeLock().lock();
        try {
            CacheEntry<V> entry = map.get(key);
            if (entry == null) {
                return Optional.empty();
            }
            if (entry.isExpired()) {
                map.remove(key);
                return Optional.empty();
            }
            return Optional.ofNullable(entry.value);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void put(K key, V value) {
        rwLock.writeLock().lock();
        try {
            map.put(key, new CacheEntry<>(value, Instant.now().plusSeconds(ttlSeconds)));
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void invalidate(K key) {
        rwLock.writeLock().lock();
        try {
            map.remove(key);
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public void clear() {
        rwLock.writeLock().lock();
        try {
            map.clear();
        } finally {
            rwLock.writeLock().unlock();
        }
    }

    public int size() {
        rwLock.readLock().lock();
        try {
            return map.size();
        } finally {
            rwLock.readLock().unlock();
        }
    }

    private record CacheEntry<V>(V value, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }
}
