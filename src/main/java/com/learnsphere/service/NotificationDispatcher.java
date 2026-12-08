package com.learnsphere.service;

import com.learnsphere.dao.NotificationDAO;
import com.learnsphere.model.Notification;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Asynchronous producer-consumer notification dispatcher backed by a bounded
 * {@link BlockingQueue} and a dedicated {@link ExecutorService} worker pool.
 */
public class NotificationDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationDispatcher.class);
    private static final int QUEUE_CAPACITY = 1000;

    private final NotificationDAO notificationDAO;
    private final BlockingQueue<Notification> queue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);
    private final ExecutorService executor;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public NotificationDispatcher(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
        this.executor = Executors.newFixedThreadPool(2, r -> {
            Thread t = new Thread(r, "learnsphere-notif-worker");
            t.setDaemon(true);
            return t;
        });
    }

    public void start() {
        if (running.compareAndSet(false, true)) {
            executor.submit(this::consumeLoop);
            LOG.info("NotificationDispatcher started with BlockingQueue capacity {}.", QUEUE_CAPACITY);
        }
    }

    /**
     * Enqueues a notification for asynchronous persistence without blocking HTTP request threads.
     */
    public void publish(Notification notification) {
        if (notification == null) {
            return;
        }
        if (!running.get()) {
            // Direct fallback when running in unit tests without lifecycle startup
            notificationDAO.save(notification);
            return;
        }
        if (!queue.offer(notification)) {
            LOG.warn("Notification queue full; persisting inline for user {}", notification.getUserId());
            notificationDAO.save(notification);
        }
    }

    private void consumeLoop() {
        List<Notification> batch = new ArrayList<>(20);
        while (running.get() || !queue.isEmpty()) {
            try {
                Notification head = queue.poll(500, TimeUnit.MILLISECONDS);
                if (head == null) {
                    continue;
                }
                batch.add(head);
                queue.drainTo(batch, 19);
                notificationDAO.saveBatch(batch);
                LOG.debug("Dispatched {} async notifications.", batch.size());
                batch.clear();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                LOG.error("Error persisting notification batch", ex);
                batch.clear();
            }
        }
    }

    public void shutdown() {
        running.set(false);
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
            LOG.info("NotificationDispatcher shut down cleanly.");
        } catch (InterruptedException ex) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
