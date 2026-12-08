package com.learnsphere.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Loads and resolves LearnSphere runtime configuration from {@code config.properties}
 * with environment variable overrides for containerized and production deployments.
 */
public final class AppConfig {

    private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);
    private static final String CONFIG_RESOURCE = "/config.properties";

    private final Properties properties = new Properties();

    /**
     * Constructs an {@code AppConfig} instance by reading {@code config.properties}
     * from the application classpath.
     */
    public AppConfig() {
        try (InputStream in = AppConfig.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (in != null) {
                properties.load(in);
            } else {
                LOG.warn("Configuration resource {} not found; relying on environment variables.", CONFIG_RESOURCE);
            }
        } catch (IOException ex) {
            LOG.error("Failed to read configuration resource {}", CONFIG_RESOURCE, ex);
        }
    }

    /**
     * Resolves a configuration key by checking environment variables first,
     * then system properties, and finally {@code config.properties}.
     *
     * @param propKey property key in {@code config.properties}
     * @param envKey optional environment variable name
     * @param defaultValue fallback value if neither is configured
     * @return resolved non-null configuration string
     */
    public String get(String propKey, String envKey, String defaultValue) {
        if (envKey != null) {
            String envVal = System.getenv(envKey);
            if (envVal != null && !envVal.isBlank()) {
                return envVal.trim();
            }
        }
        String sysVal = System.getProperty(propKey);
        if (sysVal != null && !sysVal.isBlank()) {
            return sysVal.trim();
        }
        String fileVal = properties.getProperty(propKey);
        if (fileVal != null && !fileVal.isBlank()) {
            return fileVal.trim();
        }
        return defaultValue;
    }

    public int getInt(String propKey, String envKey, int defaultValue) {
        String raw = get(propKey, envKey, null);
        if (raw == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            LOG.warn("Invalid integer for key {}: '{}'; using default {}", propKey, raw, defaultValue);
            return defaultValue;
        }
    }

    public String getDbDriver() {
        return get("db.driver", "DB_DRIVER", "com.mysql.cj.jdbc.Driver");
    }

    public String getDbUrl() {
        return get("db.url", "DB_URL",
                "jdbc:mysql://localhost:3306/learnsphere?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    public String getDbUsername() {
        return get("db.username", "DB_USER", "learnsphere");
    }

    public String getDbPassword() {
        return get("db.password", "DB_PASSWORD", "");
    }

    public int getDbPoolMaxSize() {
        return getInt("db.pool.maxSize", "DB_POOL_MAX", 20);
    }

    public int getDbPoolMinIdle() {
        return getInt("db.pool.minIdle", "DB_POOL_MIN_IDLE", 5);
    }

    public long getConnectionTimeoutMs() {
        return getInt("db.pool.connectionTimeoutMs", null, 10000);
    }

    public String getAppBaseUrl() {
        return get("app.baseUrl", "APP_BASE_URL", "http://localhost:8080/learnsphere");
    }

    public String getAppEnv() {
        return get("app.env", "APP_ENV", "production");
    }

    public boolean isDevelopment() {
        return "development".equalsIgnoreCase(getAppEnv()) || "dev".equalsIgnoreCase(getAppEnv());
    }

    public int getCacheMaxCourseEntries() {
        return getInt("app.cache.maxCourseEntries", null, 256);
    }

    public int getCacheTtlSeconds() {
        return getInt("app.cache.ttlSeconds", null, 300);
    }

    public int getBcryptRounds() {
        return getInt("app.security.bcryptRounds", null, 10);
    }

    public int getRememberMeDays() {
        return getInt("app.security.rememberMeDays", null, 14);
    }

    public int getResetTokenMinutes() {
        return getInt("app.security.resetTokenMinutes", null, 30);
    }
}
