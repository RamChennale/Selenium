package com.automation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage - Page Object for the Login screen.
 * Target: https://www.saucedemo.com (Sauce Demo - a practice login app)
 *
 * All locators are centralized here. Tests never use raw selectors.
 */
public class LoginPage extends BasePage {

    // ---------------------------------------------------------------
    // Page URL
    // ---------------------------------------------------------------
    private static final String PAGE_URL = "https://www.saucedemo.com";

    // ---------------------------------------------------------------
    // Web Elements (using @FindBy annotations via PageFactory)
    // ---------------------------------------------------------------

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    @FindBy(css = ".bot_column")
    private WebElement robotImage;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------
    public LoginPage(WebDriver driver) {
        super(driver);
        log.info("LoginPage initialized");
    }

    // ---------------------------------------------------------------
    // Page Actions
    // ---------------------------------------------------------------

    /** Navigate to Login page */
    public LoginPage openLoginPage() {
        log.info("Navigating to Login page: {}", PAGE_URL);
        driver.get(PAGE_URL);
        waitForPageLoad();
        return this;
    }

    /** Enter username */
    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        type(usernameField, username);
        return this;
    }

    /** Enter password */
    public LoginPage enterPassword(String password) {
        log.info("Entering password");
        type(passwordField, password);
        return this;
    }

    /** Click Login button */
    public LoginPage clickLoginButton() {
        log.info("Clicking login button");
        click(loginButton);
        return this;
    }

    /** Full login action (chain of steps) */
    public DashboardPage loginWith(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        log.info("Login submitted with username: {}", username);
        return new DashboardPage(driver);
    }

    /** Attempt login that is expected to FAIL */
    public LoginPage loginWithInvalidCredentials(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        log.info("Invalid login attempted with username: {}", username);
        return this;
    }

    // ---------------------------------------------------------------
    // Validations / Getters
    // ---------------------------------------------------------------

    /** Get error message text */
    public String getErrorMessage() {
        log.info("Retrieving error message text");
        return getText(errorMessage);
    }

    /** Check if error message is displayed */
    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }

    /** Check if login page is loaded (logo is visible) */
    public boolean isLoginPageLoaded() {
        return isDisplayed(loginLogo);
    }

    /** Check if username field is empty */
    public boolean isUsernameFieldEmpty() {
        return getAttribute(usernameField, "value").isEmpty();
    }

    /** Check if password field is empty */
    public boolean isPasswordFieldEmpty() {
        return getAttribute(passwordField, "value").isEmpty();
    }

    /** Clear username field */
    public LoginPage clearUsername() {
        usernameField.clear();
        return this;
    }

    /** Clear password field */
    public LoginPage clearPassword() {
        passwordField.clear();
        return this;
    }

    /** Get the current URL */
    public String getUrl() {
        return getCurrentUrl();
    }
}