package com.learnsphere.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Thread-safe singleton provider managing the HikariCP JDBC connection pool.
 * Supports swapping in an isolated {@link DataSource} during automated tests.
 */
public final class DataSourceProvider {

    private static final Logger LOG = LoggerFactory.getLogger(DataSourceProvider.class);

    private static volatile DataSource dataSource;
    private static volatile HikariDataSource managedPool;

    private DataSourceProvider() {
    }

    /**
     * Initializes the HikariCP connection pool from {@link AppConfig}.
     *
     * @param config resolved application configuration
     */
    public static synchronized void initialize(AppConfig config) {
        if (managedPool != null && !managedPool.isClosed()) {
            LOG.info("HikariCP pool already initialized.");
            return;
        }
        HikariConfig hc = new HikariConfig();
        hc.setDriverClassName(config.getDbDriver());
        hc.setJdbcUrl(config.getDbUrl());
        hc.setUsername(config.getDbUsername());
        hc.setPassword(config.getDbPassword());
        hc.setMaximumPoolSize(config.getDbPoolMaxSize());
        hc.setMinimumIdle(config.getDbPoolMinIdle());
        hc.setConnectionTimeout(config.getConnectionTimeoutMs());
        hc.setPoolName("LearnSpherePool");
        hc.addDataSourceProperty("cachePrepStmts", "true");
        hc.addDataSourceProperty("prepStmtCacheSize", "250");
        hc.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        hc.addDataSourceProperty("useServerPrepStmts", "true");

        managedPool = new HikariDataSource(hc);
        dataSource = managedPool;
        LOG.info("HikariCP connection pool initialized (maxPoolSize={}, url={}).",
                config.getDbPoolMaxSize(), maskUrl(config.getDbUrl()));
    }

    /**
     * Registers an external {@link DataSource} for unit/DAO integration testing.
     *
     * @param testDataSource test database source (e.g., H2)
     */
    public static synchronized void setTestDataSource(DataSource testDataSource) {
        dataSource = testDataSource;
    }

    /**
     * Acquires a JDBC connection from the active pool.
     *
     * @return open JDBC {@link Connection}
     * @throws SQLException if the pool is uninitialized or connection acquisition fails
     */
    public static Connection getConnection() throws SQLException {
        DataSource active = dataSource;
        if (active == null) {
            throw new SQLException("DataSourceProvider has not been initialized.");
        }
        return active.getConnection();
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static boolean isInitialized() {
        return dataSource != null;
    }

    /**
     * Closes the managed HikariCP pool cleanly during servlet context shutdown.
     */
    public static synchronized void shutdown() {
        if (managedPool != null && !managedPool.isClosed()) {
            managedPool.close();
            LOG.info("HikariCP connection pool shut down cleanly.");
        }
        managedPool = null;
        dataSource = null;
    }

    private static String maskUrl(String url) {
        int queryIdx = url.indexOf('?');
        return queryIdx > 0 ? url.substring(0, queryIdx) : url;
    }
}
