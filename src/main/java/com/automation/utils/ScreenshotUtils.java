package com.automation.utils;

import com.automation.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtils - Handles capturing and saving screenshots during test execution.
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR =
            ConfigReader.getInstance().getScreenshotPath();

    private ScreenshotUtils() { /* Utility class */ }

    // ---------------------------------------------------------------
    // Capture Screenshot and save to file
    // ---------------------------------------------------------------
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            log.warn("Driver is null - cannot take screenshot");
            return null;
        }

        try {
            // Create directory if it doesn't exist
            Path screenshotDir = Paths.get(SCREENSHOT_DIR);
            if (!Files.exists(screenshotDir)) {
                Files.createDirectories(screenshotDir);
            }

            // Generate timestamped filename
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            // Take screenshot
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), Paths.get(filePath));

            log.info("Screenshot saved: {}", filePath);
            return filePath;

        } catch (IOException e) {
            log.error("Failed to capture screenshot for test: {}", testName, e);
            return null;
        }
    }

    // ---------------------------------------------------------------
    // Capture Screenshot as Base64 (for Extent Reports)
    // ---------------------------------------------------------------
    public static String captureScreenshotAsBase64(WebDriver driver) {
        if (driver == null) {
            log.warn("Driver is null - cannot take screenshot");
            return null;
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture Base64 screenshot", e);
            return null;
        }
    }
}