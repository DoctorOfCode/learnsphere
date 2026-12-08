package com.learnsphere.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LruCacheTest {

    @Test
    void evictsLeastRecentlyUsedEntryWhenCapacityExceeded() {
        LruCache<Integer, String> cache = new LruCache<>(2, 60);
        cache.put(1, "A");
        cache.put(2, "B");
        assertEquals("A", cache.get(1).orElse(null)); // Access 1 so 2 becomes LRU
        cache.put(3, "C");

        assertTrue(cache.get(1).isPresent());
        assertTrue(cache.get(2).isEmpty());
        assertTrue(cache.get(3).isPresent());
    }

    @Test
    void expiresEntriesAfterTtl() throws InterruptedException {
        LruCache<String, String> cache = new LruCache<>(5, 1);
        cache.put("k", "val");
        assertEquals("val", cache.get("k").orElse(null));
        Thread.sleep(1150);
        assertTrue(cache.get("k").isEmpty());
    }

    @Test
    void invalidatesAndClearsEntries() {
        LruCache<String, String> cache = new LruCache<>(5, 60);
        cache.put("a", "1");
        cache.put("b", "2");
        cache.invalidate("a");
        assertTrue(cache.get("a").isEmpty());
        assertEquals(1, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
    }
}
