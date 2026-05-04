package com.automation.utils;

import com.automation.config.ConfigReader;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * ExtentReportManager - Manages Extent Reports lifecycle.
 * Thread-safe via ThreadLocal for parallel execution support.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() { /* Utility class */ }

    // ---------------------------------------------------------------
    // Initialize ExtentReports (called once before all tests)
    // ---------------------------------------------------------------
    public static synchronized ExtentReports initReports() {
        if (extentReports == null) {
            ConfigReader config = ConfigReader.getInstance();
            String reportPath = config.getReportPath() + config.getReportName();

            try {
                Files.createDirectories(Paths.get(config.getReportPath()));
            } catch (Exception e) {
                log.warn("Could not create report directory", e);
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle(config.getReportTitle());
            sparkReporter.config().setReportName(config.getReportTitle());
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("Browser", config.getBrowser());
            extentReports.setSystemInfo("App URL", config.getAppUrl());
            extentReports.setSystemInfo("Tester", System.getProperty("user.name"));

            log.info("Extent Report initialized at: {}", reportPath);
        }
        return extentReports;
    }

    // ---------------------------------------------------------------
    // Create Test Node
    // ---------------------------------------------------------------
    public static synchronized void createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        extentTestThreadLocal.set(test);
        log.info("Extent test created: {}", testName);
    }

    // ---------------------------------------------------------------
    // Get Current Test
    // ---------------------------------------------------------------
    public static ExtentTest getTest() {
        return extentTestThreadLocal.get();
    }

    // ---------------------------------------------------------------
    // Flush Reports (called once after all tests)
    // ---------------------------------------------------------------
    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("Extent Reports flushed successfully");
        }
    }
}