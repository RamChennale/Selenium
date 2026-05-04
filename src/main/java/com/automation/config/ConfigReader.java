package com.automation.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - Reads configuration from config.properties file.
 * Singleton pattern ensures only one instance throughout test execution.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static ConfigReader instance;
    private final Properties properties;

    private static final String CONFIG_FILE = "src/test/resources/config.properties";

    // ---------------------------------------------------------------
    // Private Constructor (Singleton)
    // ---------------------------------------------------------------
    private ConfigReader() {
        properties = new Properties();
        loadProperties();
    }

    public static ConfigReader getInstance() {
        if (instance == null) {
            synchronized (ConfigReader.class) {
                if (instance == null) {
                    instance = new ConfigReader();
                }
            }
        }
        return instance;
    }

    // ---------------------------------------------------------------
    // Load Properties
    // ---------------------------------------------------------------
    private void loadProperties() {
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
            log.info("Configuration loaded successfully from: {}", CONFIG_FILE);
        } catch (IOException e) {
            log.error("Failed to load config file: {}", CONFIG_FILE, e);
            throw new RuntimeException("Cannot load config.properties: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------
    public String getAppUrl()           { return getProperty("app.url"); }
    public String getAppTitle()         { return getProperty("app.title"); }
    public String getValidUsername()    { return getProperty("valid.username"); }
    public String getValidPassword()    { return getProperty("valid.password"); }
    public String getInvalidUsername()  { return getProperty("invalid.username"); }
    public String getInvalidPassword()  { return getProperty("invalid.password"); }
    public String getBrowser()          { return getProperty("browser"); }
    public boolean isHeadless()         { return Boolean.parseBoolean(getProperty("headless")); }
    public int getImplicitWait()        { return Integer.parseInt(getProperty("implicit.wait")); }
    public int getExplicitWait()        { return Integer.parseInt(getProperty("explicit.wait")); }
    public int getPageLoadTimeout()     { return Integer.parseInt(getProperty("page.load.timeout")); }
    public boolean isScreenshotOnFail() { return Boolean.parseBoolean(getProperty("screenshot.on.failure")); }
    public String getScreenshotPath()   { return getProperty("screenshot.path"); }
    public String getReportPath()       { return getProperty("report.path"); }
    public String getReportName()       { return getProperty("report.name"); }
    public String getReportTitle()      { return getProperty("report.title"); }

    private String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            log.warn("Property '{}' not found in config file", key);
        }
        return value;
    }
}