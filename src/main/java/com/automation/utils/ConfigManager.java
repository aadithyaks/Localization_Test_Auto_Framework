package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Utility class for managing configuration properties
 */
public class ConfigManager {
    private static final Logger logger = LogManager.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private Properties properties;

    private ConfigManager() {
        loadProperties();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    /**
     * Load properties from config.properties file
     */
    private void loadProperties() {
        properties = new Properties();
        try {
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("config.properties");
            if (inputStream == null) {
                throw new RuntimeException("Configuration file not found");
            }
            properties.load(inputStream);
            logger.info("Configuration properties loaded successfully");
        } catch (IOException e) {
            logger.error("Failed to load configuration properties", e);
            throw new RuntimeException("Failed to load configuration properties", e);
        }
    }

    /**
     * Get property value
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Get property value with default
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get property as integer
     */
    public int getIntProperty(String key) {
        String value = getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property not found: " + key);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid integer property: " + key + " = " + value);
        }
    }

    /**
     * Get property as integer with default
     */
    public int getIntProperty(String key, int defaultValue) {
        String value = getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer property: {} = {}, using default: {}", key, value, defaultValue);
            return defaultValue;
        }
    }

    /**
     * Get property as boolean
     */
    public boolean getBooleanProperty(String key) {
        String value = getProperty(key);
        if (value == null) {
            throw new RuntimeException("Property not found: " + key);
        }
        return Boolean.parseBoolean(value);
    }

    /**
     * Get property as boolean with default
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value);
    }

    // Browser Configuration
    public String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public boolean isHeadless() {
        return getBooleanProperty("headless", false);
    }

    public boolean shouldMaximize() {
        return getBooleanProperty("maximize", true);
    }

    // Wait Configuration
    public int getImplicitWait() {
        return getIntProperty("implicit.wait", 10);
    }

    public int getExplicitWait() {
        return getIntProperty("explicit.wait", 20);
    }

    public int getPageLoadTimeout() {
        return getIntProperty("page.load.timeout", 30);
    }

    // URL Configuration
    public String getBaseUrlPattern() {
        return getProperty("base.url.pattern", "https://www.americanexpress.com/{locale}/");
    }

    public String getDefaultLocale() {
        return getProperty("default.locale", "en-us");
    }

    // Reporting Configuration
    public String getReportPath() {
        return getProperty("report.path", "test-output/reports");
    }

    public String getScreenshotPath() {
        return getProperty("screenshot.path", "test-output/screenshots");
    }

    public String getReportTitle() {
        return getProperty("report.title", "American Express Multi-Locale Test Report");
    }

    // Parallel Execution Configuration
    public boolean isParallelExecution() {
        return getBooleanProperty("parallel.execution", true);
    }

    public int getThreadCount() {
        return getIntProperty("thread.count", 3);
    }

    // Retry Configuration
    public int getRetryCount() {
        return getIntProperty("retry.count", 1);
    }

    // Log Configuration
    public String getLogLevel() {
        return getProperty("log.level", "INFO");
    }

    /**
     * Get URL for specific locale
     */
    public String getUrlForLocale(String locale) {
        String pattern = getBaseUrlPattern();
        return pattern.replace("{locale}", locale);
    }

    /**
     * Set system property (useful for runtime configuration)
     */
    public void setSystemProperty(String key, String value) {
        System.setProperty(key, value);
        logger.info("System property set: {} = {}", key, value);
    }

    /**
     * Get all properties
     */
    public Properties getAllProperties() {
        return new Properties(properties);
    }

    /**
     * Check if property exists
     */
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }
}