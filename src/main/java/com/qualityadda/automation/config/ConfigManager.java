package com.qualityadda.automation.config;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration Manager - Loads and provides access to configuration properties.
 * Implements Singleton pattern for consistent configuration across the application.
 */
@Slf4j
public class ConfigManager {
    
    private static ConfigManager instance;
    private final Properties properties;
    private static final String CONFIG_FILE = "config.properties";
    
    private ConfigManager() {
        properties = new Properties();
        loadProperties();
    }
    
    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    private void loadProperties() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream != null) {
                properties.load(inputStream);
                log.info("Configuration loaded successfully from {}", CONFIG_FILE);
            } else {
                log.error("Configuration file {} not found in classpath", CONFIG_FILE);
                throw new RuntimeException("Configuration file not found: " + CONFIG_FILE);
            }
        } catch (IOException e) {
            log.error("Error loading configuration file: {}", e.getMessage());
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
    
    // Application URL
    public String getAppUrl() {
        return getRequiredProperty("app.url");
    }
    
    public String getAppName() {
        return getRequiredProperty("app.name");
    }
    
    // Browser Configuration
    public String getBrowserType() {
        return getRequiredProperty("browser.type");
    }
    
    public boolean isHeadless() {
        return Boolean.parseBoolean(getRequiredProperty("browser.headless"));
    }
    
    public boolean isMaximize() {
        return Boolean.parseBoolean(getRequiredProperty("browser.maximize"));
    }
    
    public int getImplicitWait() {
        return Integer.parseInt(getRequiredProperty("browser.implicit.wait"));
    }
    
    public int getExplicitWait() {
        return Integer.parseInt(getRequiredProperty("browser.explicit.wait"));
    }
    
    public int getPageLoadTimeout() {
        return Integer.parseInt(getRequiredProperty("browser.page.load.timeout"));
    }
    
    // Screenshot Configuration
    public boolean takeScreenshotOnFailure() {
        return Boolean.parseBoolean(getRequiredProperty("screenshot.on.failure"));
    }
    
    public boolean takeScreenshotOnSuccess() {
        return Boolean.parseBoolean(getRequiredProperty("screenshot.on.success"));
    }
    
    public String getScreenshotDirectory() {
        return getRequiredProperty("screenshot.directory");
    }
    
    // AWS Configuration
    public String getAwsRegion() {
        return getRequiredProperty("aws.region");
    }
    
    public String getBatchJobQueue() {
        return getRequiredProperty("aws.batch.job.queue");
    }
    
    public String getBatchJobDefinition() {
        return getRequiredProperty("aws.batch.job.definition");
    }
    
    public String getBatchJobName() {
        return getRequiredProperty("aws.batch.job.name");
    }
    
    public boolean isJobWaitEnabled() {
        return Boolean.parseBoolean(getRequiredProperty("aws.batch.job.wait.enabled"));
    }
    
    public int getJobPollingIntervalSeconds() {
        return Integer.parseInt(getRequiredProperty("aws.batch.job.polling.interval.seconds"));
    }
    
    public int getJobMaxWaitMinutes() {
        return Integer.parseInt(getRequiredProperty("aws.batch.job.max.wait.minutes"));
    }
    
    public String getS3BucketName() {
        return getRequiredProperty("aws.s3.bucket.name");
    }
    
    public String getS3OutputPrefix() {
        return getRequiredProperty("aws.s3.output.prefix");
    }
    
    // Report Configuration
    public String getReportDirectory() {
        return getRequiredProperty("report.directory");
    }
    
    public String getReportName() {
        return getRequiredProperty("report.name");
    }
    
    public String getReportTitle() {
        return getRequiredProperty("report.title");
    }
    
    // Generic property getter - returns null if not found
    public String getProperty(String key) {
        return properties.getProperty(key);
    }
    
    // Generic property getter with default value
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    // Get required property - throws exception if not found
    private String getRequiredProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            log.error("Required property '{}' not found in {}", key, CONFIG_FILE);
            throw new RuntimeException("Missing required property: " + key);
        }
        return value.trim();
    }
}
