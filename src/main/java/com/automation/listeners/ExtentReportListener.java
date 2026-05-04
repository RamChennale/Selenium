package com.automation.listeners;

import com.automation.utils.ExtentReportManager;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * ExtentReportListener - TestNG listener that hooks into test lifecycle
 * to automatically populate Extent Report with pass/fail/skip status.
 *
 * Registered in testng.xml <listeners> section.
 */
public class ExtentReportListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(ExtentReportListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("Test context started: {}", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        log.info("Test started: {}", testName);

        // Only create if not already created by the test itself
        if (ExtentReportManager.getTest() == null) {
            ExtentReportManager.createTest(testName,
                    description != null ? description : "No description provided");
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("Test PASSED: {}", result.getName());
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.PASS, "Test passed successfully ✓");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("Test FAILED: {} | Reason: {}", result.getName(),
                result.getThrowable().getMessage());
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.FAIL,
                    "Test FAILED: " + result.getThrowable().getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("Test SKIPPED: {}", result.getName());
        if (ExtentReportManager.getTest() != null) {
            ExtentReportManager.getTest().log(Status.SKIP, "Test was skipped");
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("Test context finished: {} | Passed: {} | Failed: {} | Skipped: {}",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }
}