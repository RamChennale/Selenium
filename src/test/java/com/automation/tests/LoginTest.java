package com.automation.tests;

import com.automation.pages.DashboardPage;
import com.automation.pages.LoginPage;
import com.automation.utils.ExtentReportManager;
import com.aventstack.extentreports.Status;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * LoginTest - Comprehensive test class covering all login scenarios.
 *
 * Test Cases:
 *  TC_LOGIN_001 - Valid credentials → Successful login
 *  TC_LOGIN_002 - Invalid username  → Error message shown
 *  TC_LOGIN_003 - Invalid password  → Error message shown
 *  TC_LOGIN_004 - Empty username    → Error message shown
 *  TC_LOGIN_005 - Empty password    → Error message shown
 *  TC_LOGIN_006 - Both fields empty → Error message shown
 *  TC_LOGIN_007 - Data-driven login tests
 *  TC_LOGIN_008 - Verify login page title
 *  TC_LOGIN_009 - Verify dashboard after login
 *  TC_LOGIN_010 - Logout and verify redirect to login page
 */
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    // ---------------------------------------------------------------
    // Page Object Setup
    // ---------------------------------------------------------------
    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void initPage() {
        loginPage = new LoginPage(driver);
        loginPage.openLoginPage();
        log.info("Login page opened successfully");
    }

    // ================================================================
    // TC_LOGIN_001 - Valid Login
    // ================================================================
    @Test(priority = 1,
            description = "TC_LOGIN_001: Verify successful login with valid credentials")
    public void testValidLogin() {
        ExtentReportManager.createTest(
                "TC_LOGIN_001 - Valid Login",
                "Verify user can login with valid username and password");

        ExtentReportManager.getTest().log(Status.INFO,
                "Attempting login with valid credentials");

        DashboardPage dashboard = loginPage.loginWith(
                config.getValidUsername(),
                config.getValidPassword());

        // Assertions
        Assert.assertTrue(dashboard.isDashboardLoaded(),
                "FAIL: Dashboard did not load after valid login");
        Assert.assertTrue(dashboard.getCurrentPageUrl().contains("inventory"),
                "FAIL: URL does not contain 'inventory' after login");
        Assert.assertTrue(dashboard.isProductListVisible(),
                "FAIL: Product list not visible on dashboard");

        ExtentReportManager.getTest().pass("Login successful. Dashboard loaded correctly.");
        log.info("TC_LOGIN_001 PASSED - Valid login successful");
    }

    // ================================================================
    // TC_LOGIN_002 - Invalid Username
    // ================================================================
    @Test(priority = 2,
            description = "TC_LOGIN_002: Verify error message with invalid username",enabled = false)
    public void testInvalidUsername() {
        ExtentReportManager.createTest(
                "TC_LOGIN_002 - Invalid Username",
                "Verify error is shown when invalid username is entered");

        loginPage.loginWithInvalidCredentials(
                config.getInvalidUsername(),
                config.getValidPassword());

        // Assertions
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "FAIL: Error message not displayed for invalid username");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Username and password do not match"),
                "FAIL: Unexpected error message: " + errorMsg);

        ExtentReportManager.getTest().pass("Error message displayed correctly: " + errorMsg);
        log.info("TC_LOGIN_002 PASSED - Error shown for invalid username");
    }

    // ================================================================
    // TC_LOGIN_003 - Invalid Password
    // ================================================================
    @Test(priority = 3,
            description = "TC_LOGIN_003: Verify error message with invalid password",enabled = false)
    public void testInvalidPassword() {
        ExtentReportManager.createTest(
                "TC_LOGIN_003 - Invalid Password",
                "Verify error is shown when invalid password is entered");

        loginPage.loginWithInvalidCredentials(
                config.getValidUsername(),
                config.getInvalidPassword());

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "FAIL: Error message not displayed for invalid password");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Username and password do not match"),
                "FAIL: Unexpected error message: " + errorMsg);

        ExtentReportManager.getTest().pass("Error message displayed correctly: " + errorMsg);
        log.info("TC_LOGIN_003 PASSED - Error shown for invalid password");
    }

    // ================================================================
    // TC_LOGIN_004 - Empty Username
    // ================================================================
    @Test(priority = 4,
            description = "TC_LOGIN_004: Verify error message when username is empty")
    public void testEmptyUsername() {
        ExtentReportManager.createTest(
                "TC_LOGIN_004 - Empty Username",
                "Verify error is shown when username field is left empty");

        loginPage.loginWithInvalidCredentials("", config.getValidPassword());

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "FAIL: Error message not displayed for empty username");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Username is required"),
                "FAIL: Unexpected error message: " + errorMsg);

        ExtentReportManager.getTest().pass("Validation error shown for empty username: " + errorMsg);
        log.info("TC_LOGIN_004 PASSED - Validation error for empty username");
    }

    // ================================================================
    // TC_LOGIN_005 - Empty Password
    // ================================================================
    @Test(priority = 5,
            description = "TC_LOGIN_005: Verify error message when password is empty",enabled = false)
    public void testEmptyPassword() {
        ExtentReportManager.createTest(
                "TC_LOGIN_005 - Empty Password",
                "Verify error is shown when password field is left empty");

        loginPage.loginWithInvalidCredentials(config.getValidUsername(), "");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "FAIL: Error message not displayed for empty password");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertTrue(errorMsg.contains("Password is required"),
                "FAIL: Unexpected error message: " + errorMsg);

        ExtentReportManager.getTest().pass("Validation error shown for empty password: " + errorMsg);
        log.info("TC_LOGIN_005 PASSED - Validation error for empty password");
    }

    // ================================================================
    // TC_LOGIN_006 - Both Fields Empty
    // ================================================================
    @Test(priority = 6,
            description = "TC_LOGIN_006: Verify error message when both fields are empty",enabled = false)
    public void testBothFieldsEmpty() {
        ExtentReportManager.createTest(
                "TC_LOGIN_006 - Both Fields Empty",
                "Verify error is shown when both username and password are empty");

        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "FAIL: Error message not displayed when both fields are empty");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(), "FAIL: Error message is blank");

        ExtentReportManager.getTest().pass("Validation error shown for empty fields: " + errorMsg);
        log.info("TC_LOGIN_006 PASSED - Validation error for empty fields");
    }

    // ================================================================
    // TC_LOGIN_007 - Data-Driven Login Tests
    // ================================================================
    @Test(priority = 7,
            dataProvider = "invalidCredentials",
            description = "TC_LOGIN_007: Data-driven negative login tests",enabled = false)
    public void testLoginDataDriven(String username, String password, String expectedError) {
        ExtentReportManager.createTest(
                "TC_LOGIN_007 - Data Driven [" + username + "]",
                "Data-driven login test with credentials: " + username);

        ExtentReportManager.getTest().info(
                "Testing with username='" + username + "', password='" + password + "'");

        loginPage.loginWithInvalidCredentials(username, password);

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "FAIL: Error message not displayed");

        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedError),
                "FAIL: Expected error '" + expectedError + "' but got: '" + actualError + "'");

        ExtentReportManager.getTest().pass("Correct error shown: " + actualError);
        log.info("TC_LOGIN_007 data row passed - username: {}", username);
    }

    // ================================================================
    // TC_LOGIN_008 - Verify Login Page Title
    // ================================================================
    @Test(priority = 8,
            description = "TC_LOGIN_008: Verify the login page has the correct browser title",enabled = false)
    public void testLoginPageTitle() {
        ExtentReportManager.createTest(
                "TC_LOGIN_008 - Login Page Title",
                "Verify the browser tab title on the login page");

        Assert.assertTrue(loginPage.isLoginPageLoaded(),
                "FAIL: Login page logo not visible");

        String actualTitle = driver.getTitle();
        Assert.assertEquals(actualTitle, "Swag Labs",
                "FAIL: Page title mismatch. Expected 'Swag Labs', got: " + actualTitle);

        ExtentReportManager.getTest().pass("Page title verified: " + actualTitle);
        log.info("TC_LOGIN_008 PASSED - Page title: {}", actualTitle);
    }

    // ================================================================
    // TC_LOGIN_009 - Verify Dashboard URL After Login
    // ================================================================
    @Test(priority = 9,
            description = "TC_LOGIN_009: Verify URL redirects to inventory page after login",enabled = false)
    public void testDashboardUrlAfterLogin() {
        ExtentReportManager.createTest(
                "TC_LOGIN_009 - Dashboard URL",
                "Verify URL contains 'inventory' after successful login");

        DashboardPage dashboard = loginPage.loginWith(
                config.getValidUsername(),
                config.getValidPassword());

        String currentUrl = dashboard.getCurrentPageUrl();
        Assert.assertTrue(currentUrl.contains("inventory"),
                "FAIL: Expected URL to contain 'inventory', actual: " + currentUrl);

        ExtentReportManager.getTest().pass("URL verified after login: " + currentUrl);
        log.info("TC_LOGIN_009 PASSED - Dashboard URL: {}", currentUrl);
    }

    // ================================================================
    // TC_LOGIN_010 - Logout and Verify Redirect
    // ================================================================
    @Test(priority = 10,
            description = "TC_LOGIN_010: Verify logout redirects back to login page",enabled = false)
    public void testLogoutRedirectsToLoginPage() {
        ExtentReportManager.createTest(
                "TC_LOGIN_010 - Logout",
                "Verify logout returns user to the login page");

        // Step 1: Login
        DashboardPage dashboard = loginPage.loginWith(
                config.getValidUsername(),
                config.getValidPassword());
        Assert.assertTrue(dashboard.isDashboardLoaded(), "FAIL: Login failed - Dashboard not loaded");

        ExtentReportManager.getTest().info("Login successful. Proceeding to logout.");

        // Step 2: Logout
        LoginPage logoutPage = dashboard.logout();

        // Step 3: Verify back on login page
        Assert.assertTrue(logoutPage.isLoginPageLoaded(),
                "FAIL: Login page not visible after logout");

        String url = logoutPage.getUrl();
        Assert.assertFalse(url.contains("inventory"),
                "FAIL: Still on inventory page after logout. URL: " + url);

        ExtentReportManager.getTest().pass("Logout successful. Returned to login page: " + url);
        log.info("TC_LOGIN_010 PASSED - Logout and redirect verified");
    }

    // ================================================================
    // Data Provider
    // ================================================================
    @DataProvider(name = "invalidCredentials")
    public Object[][] provideInvalidCredentials() {
        return new Object[][] {
                // { username, password, expectedErrorSubstring }
                { "locked_out_user",    "secret_sauce",   "locked out"                          },
                { "invalid_user",       "secret_sauce",   "Username and password do not match"  },
                { "standard_user",      "wrong_pass",     "Username and password do not match"  },
                { "",                   "secret_sauce",   "Username is required"                },
                { "standard_user",      "",               "Password is required"                },
        };
    }
}