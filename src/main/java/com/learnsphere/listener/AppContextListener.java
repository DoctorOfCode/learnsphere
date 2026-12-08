package com.learnsphere.listener;

import com.learnsphere.config.AppConfig;
import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.config.ServiceRegistry;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bootstraps HikariCP, the service registry, async notification dispatcher,
 * and scheduled maintenance tasks on startup; shuts all resources down cleanly on undeploy.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        LOG.info("Starting LearnSphere application initialization...");

        AppConfig config = new AppConfig();
        DataSourceProvider.initialize(config);

        ServiceRegistry registry = new ServiceRegistry(config);
        registry.getNotificationDispatcher().start();
        registry.getMaintenanceScheduler().start();

        ctx.setAttribute(ServiceRegistry.CONTEXT_ATTR, registry);
        LOG.info("LearnSphere initialization completed successfully.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOG.info("Shutting down LearnSphere resources...");
        ServiceRegistry registry = ServiceRegistry.from(sce.getServletContext());
        if (registry != null) {
            registry.getMaintenanceScheduler().shutdown();
            registry.getNotificationDispatcher().shutdown();
            registry.getCacheManager().clearAll();
        }
        DataSourceProvider.shutdown();
        LOG.info("LearnSphere shutdown completed.");
    }
}
