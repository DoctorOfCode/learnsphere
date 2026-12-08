package com.learnsphere.service;

import com.learnsphere.dao.TokenDAO;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Background maintenance scheduler using {@link ScheduledExecutorService}
 * to purge expired security tokens and refresh catalog caches periodically.
 */
public class MaintenanceScheduler {

    private static final Logger LOG = LoggerFactory.getLogger(MaintenanceScheduler.class);

    private final TokenDAO tokenDAO;
    private final CacheManager cacheManager;
    private final ScheduledExecutorService scheduler;

    public MaintenanceScheduler(TokenDAO tokenDAO, CacheManager cacheManager) {
        this.tokenDAO = tokenDAO;
        this.cacheManager = cacheManager;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "learnsphere-maintenance");
            t.setDaemon(true);
            return t;
        });
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::runTokenCleanup, 1, 30, TimeUnit.MINUTES);
        LOG.info("MaintenanceScheduler initialized (30-minute cleanup interval).");
    }

    private void runTokenCleanup() {
        try {
            int purged = tokenDAO.purgeExpiredTokens();
            if (purged > 0) {
                LOG.info("Maintenance cleanup purged {} expired/used security tokens.", purged);
            }
        } catch (Exception ex) {
            LOG.error("Scheduled token cleanup failed", ex);
        }
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            LOG.info("MaintenanceScheduler shut down cleanly.");
        } catch (InterruptedException ex) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
