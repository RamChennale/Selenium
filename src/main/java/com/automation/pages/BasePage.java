package com.automation.pages;

import com.automation.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

/**
 * BasePage - Parent class for all Page Objects.
 * Contains common reusable methods for interacting with web elements.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger log;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------
    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.log = LogManager.getLogger(this.getClass());
        PageFactory.initElements(driver, this);
    }

    // ---------------------------------------------------------------
    // Common Element Actions
    // ---------------------------------------------------------------

    /** Click an element after waiting for it to be clickable */
    protected void click(WebElement element) {
        WaitUtils.waitForClickable(driver, element);
        element.click();
        log.debug("Clicked element: {}", element);
    }

    /** Clear field and type text */
    protected void type(WebElement element, String text) {
        WaitUtils.waitForVisibility(driver, element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element", text);
    }

    /** Get visible text of an element */
    protected String getText(WebElement element) {
        WaitUtils.waitForVisibility(driver, element);
        return element.getText().trim();
    }

    /** Check if element is displayed */
    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /** Select dropdown option by visible text */
    protected void selectByVisibleText(WebElement element, String text) {
        WaitUtils.waitForVisibility(driver, element);
        new Select(element).selectByVisibleText(text);
        log.debug("Selected '{}' from dropdown", text);
    }

    /** Get current page URL */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Get current page title */
    protected String getPageTitle() {
        return driver.getTitle();
    }

    /** Scroll element into view using JavaScript */
    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", element);
    }

    /** JavaScript click (fallback when normal click doesn't work) */
    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", element);
        log.debug("JavaScript click performed on element");
    }

    /** Get attribute value of an element */
    protected String getAttribute(WebElement element, String attribute) {
        WaitUtils.waitForVisibility(driver, element);
        return element.getAttribute(attribute);
    }

    /** Wait for page to load completely */
    protected void waitForPageLoad() {
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(30))
                .until(d -> ((JavascriptExecutor) d)
                        .executeScript("return document.readyState").equals("complete"));
        log.debug("Page fully loaded");
    }
}