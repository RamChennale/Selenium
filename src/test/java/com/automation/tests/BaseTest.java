package com.automation.tests;

import com.automation.config.ConfigReader;
import com.automation.utils.DriverFactory;
import com.automation.utils.ExtentReportManager;
import com.automation.utils.ScreenshotUtils;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest - Parent class for all test classes.
 * Handles WebDriver lifecycle, Extent Reports, and setup/teardown.
 */
public abstract class BaseTest {

    protected final Logger log = LogManager.getLogger(this.getClass());
    protected WebDriver driver;
    protected ConfigReader config;

    // ---------------------------------------------------------------
    // Suite Level Setup (runs ONCE before entire test suite)
    // ---------------------------------------------------------------
    @BeforeSuite(alwaysRun = true)
    public void beforeSuite() {
        log.info("============================================================");
        log.info("  TEST SUITE STARTING");
        log.info("============================================================");
        ExtentReportManager.initReports();
    }

    // ---------------------------------------------------------------
    // Test Level Setup (runs before EACH test method)
    // ---------------------------------------------------------------
    @BeforeMethod(alwaysRun = true)
    @Parameters({"browser"})
    public void setUp(@Optional("chrome") String browser) {
        log.info("------------------------------------------------------------");
        log.info("  Setting up test - Browser: {}", browser);
        config = ConfigReader.getInstance();
        DriverFactory.initDriver(browser);
        driver = DriverFactory.getDriver();
        log.info("  WebDriver initialized");
    }

    // ---------------------------------------------------------------
    // Test Level Teardown (runs after EACH test method)
    // ---------------------------------------------------------------
    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        // Capture screenshot on failure
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("TEST FAILED: {}", result.getName());

            if (ConfigReader.getInstance().isScreenshotOnFail()) {
                String base64Screenshot = ScreenshotUtils.captureScreenshotAsBase64(driver);
                if (base64Screenshot != null && ExtentReportManager.getTest() != null) {
                    ExtentReportManager.getTest().fail("Test failed - screenshot attached",
                            MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());
                }
                ScreenshotUtils.captureScreenshot(driver, result.getName());
            }

            if (ExtentReportManager.getTest() != null) {
                ExtentReportManager.getTest().log(Status.FAIL,
                        "FAILURE: " + result.getThrowable().getMessage());
            }

        } else if (result.getStatus() == ITestResult.SKIP) {
            log.warn("TEST SKIPPED: {}", result.getName());
            if (ExtentReportManager.getTest() != null) {
                ExtentReportManager.getTest().log(Status.SKIP, "Test was skipped");
            }

        } else {
            log.info("TEST PASSED: {}", result.getName());
            if (ExtentReportManager.getTest() != null) {
                ExtentReportManager.getTest().log(Status.PASS, "Test passed successfully");
            }
        }

        DriverFactory.quitDriver();
        log.info("  WebDriver closed");
        log.info("------------------------------------------------------------");
    }

    // ---------------------------------------------------------------
    // Suite Level Teardown (runs ONCE after entire test suite)
    // ---------------------------------------------------------------
    @AfterSuite(alwaysRun = true)
    public void afterSuite() {
        ExtentReportManager.flushReports();
        log.info("============================================================");
        log.info("  TEST SUITE COMPLETED");
        log.info("============================================================");
    }
}