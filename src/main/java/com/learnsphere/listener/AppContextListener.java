package com.learnsphere.listener;

import com.learnsphere.config.AppConfig;
import com.learnsphere.config.DataSourceProvider;
import com.learnsphere.config.ServiceRegistry;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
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
        try {
            DataSourceProvider.initialize(config);

            ServiceRegistry registry = new ServiceRegistry(config);
            registry.getNotificationDispatcher().start();
            registry.getMaintenanceScheduler().start();

            ctx.setAttribute(ServiceRegistry.CONTEXT_ATTR, registry);
            LOG.info("LearnSphere initialization completed successfully.");
        } catch (RuntimeException ex) {
            DataSourceProvider.shutdown();
            cleanupJdbcDrivers();
            throw ex;
        }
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
        cleanupJdbcDrivers();
        LOG.info("LearnSphere shutdown completed.");
    }

    private static void cleanupJdbcDrivers() {
        ClassLoader webappLoader = AppContextListener.class.getClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            if (driver.getClass().getClassLoader() == webappLoader) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ex) {
                    LOG.warn("Failed to deregister JDBC driver {}", driver.getClass().getName(), ex);
                }
            }
        }
        try {
            com.mysql.cj.jdbc.AbandonedConnectionCleanupThread.checkedShutdown();
        } catch (Throwable ignored) {
            // Ignored outside runtime environments where MySQL driver cleanup thread is inactive.
        }
    }
}
