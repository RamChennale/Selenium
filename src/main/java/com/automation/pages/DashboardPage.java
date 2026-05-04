package com.automation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * DashboardPage - Page Object for the post-login Dashboard/Inventory page.
 * Represents the page the user lands on after successful login.
 */
public class DashboardPage extends BasePage {

    private static final String EXPECTED_URL_FRAGMENT = "inventory";
    private static final String EXPECTED_TITLE        = "Swag Labs";

    // ---------------------------------------------------------------
    // Web Elements
    // ---------------------------------------------------------------

    @FindBy(css = ".app_logo")
    private WebElement appLogo;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement hamburgerMenu;

    @FindBy(css = ".title")
    private WebElement pageTitle;

    @FindBy(css = ".shopping_cart_link")
    private WebElement shoppingCartIcon;

    @FindBy(css = ".inventory_list")
    private WebElement productList;

    // Logout elements (inside hamburger menu)
    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------
    public DashboardPage(WebDriver driver) {
        super(driver);
        log.info("DashboardPage initialized");
    }

    // ---------------------------------------------------------------
    // Page Actions
    // ---------------------------------------------------------------

    /** Check if the dashboard has loaded successfully */
    public boolean isDashboardLoaded() {
        try {
            return isDisplayed(appLogo) && getCurrentUrl().contains(EXPECTED_URL_FRAGMENT);
        } catch (Exception e) {
            log.warn("Dashboard not loaded: {}", e.getMessage());
            return false;
        }
    }

    /** Get page title text */
    public String getPageHeaderTitle() {
        return getText(pageTitle);
    }

    /** Get browser tab title */
    public String getBrowserTitle() {
        return getPageTitle();
    }

    /** Open hamburger/side menu */
    public DashboardPage openMenu() {
        log.info("Opening hamburger menu");
        click(hamburgerMenu);
        return this;
    }

    /** Logout from application */
    public LoginPage logout() {
        log.info("Logging out from application");
        openMenu();
        click(logoutLink);
        return new LoginPage(driver);
    }

    /** Check if product list is displayed */
    public boolean isProductListVisible() {
        return isDisplayed(productList);
    }

    /** Get current URL */
    public String getCurrentPageUrl() {
        return getCurrentUrl();
    }
}