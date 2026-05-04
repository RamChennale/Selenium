package com.automation.utils;

import com.automation.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils - Centralized explicit wait helper methods.
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final int DEFAULT_TIMEOUT = ConfigReader.getInstance().getExplicitWait();

    private WaitUtils() { /* Utility class */ }

    // ---------------------------------------------------------------
    // Get a new WebDriverWait instance
    // ---------------------------------------------------------------
    private static WebDriverWait getWait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    // ---------------------------------------------------------------
    // Wait for Element to be Visible
    // ---------------------------------------------------------------
    public static WebElement waitForVisibility(WebDriver driver, WebElement element) {
        log.debug("Waiting for element to be visible: {}", element);
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOf(element));
    }

    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        log.debug("Waiting for locator to be visible: {}", locator);
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // ---------------------------------------------------------------
    // Wait for Element to be Clickable
    // ---------------------------------------------------------------
    public static WebElement waitForClickable(WebDriver driver, WebElement element) {
        log.debug("Waiting for element to be clickable");
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.elementToBeClickable(element));
    }

    public static WebElement waitForClickable(WebDriver driver, By locator) {
        log.debug("Waiting for locator to be clickable: {}", locator);
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    // ---------------------------------------------------------------
    // Wait for URL to Contain
    // ---------------------------------------------------------------
    public static boolean waitForUrlContains(WebDriver driver, String urlFragment) {
        log.debug("Waiting for URL to contain: {}", urlFragment);
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.urlContains(urlFragment));
    }

    // ---------------------------------------------------------------
    // Wait for Text to be Present
    // ---------------------------------------------------------------
    public static boolean waitForTextPresent(WebDriver driver, WebElement element, String text) {
        log.debug("Waiting for text '{}' to appear in element", text);
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    // ---------------------------------------------------------------
    // Wait for Element to be Invisible
    // ---------------------------------------------------------------
    public static boolean waitForInvisibility(WebDriver driver, WebElement element) {
        log.debug("Waiting for element to become invisible");
        return getWait(driver, DEFAULT_TIMEOUT)
                .until(ExpectedConditions.invisibilityOf(element));
    }

    // ---------------------------------------------------------------
    // Static sleep (use sparingly!)
    // ---------------------------------------------------------------
    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Sleep interrupted", e);
        }
    }
}