package com.automation.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * TestNGListener - Implements retry logic for flaky tests.
 * A failed test will be retried up to MAX_RETRY_COUNT times.
 *
 * Registered in testng.xml <listeners> section.
 */
public class TestNGListener implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(TestNGListener.class);

    private int retryCount = 0;
    private static final int MAX_RETRY_COUNT = 1; // Retry once on failure

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;
            log.warn("Retrying test '{}' - Attempt {} of {}",
                    result.getName(), retryCount, MAX_RETRY_COUNT);
            return true;
        }
        log.error("Test '{}' failed after {} retries", result.getName(), MAX_RETRY_COUNT);
        return false;
    }
}