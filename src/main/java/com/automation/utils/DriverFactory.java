package com.automation.utils;

import com.automation.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverFactory - Manages WebDriver instances using ThreadLocal
 * for parallel test execution support.
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // ThreadLocal ensures each thread (test) gets its own WebDriver instance
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverFactory() { /* Utility class - no instantiation */ }

    // ---------------------------------------------------------------
    // Initialize Driver
    // ---------------------------------------------------------------
    public static void initDriver(String browser) {
        ConfigReader config = ConfigReader.getInstance();
        boolean headless = config.isHeadless();

        WebDriver driver;
        String browserName = (browser != null && !browser.isEmpty())
                ? browser.toLowerCase()
                : config.getBrowser().toLowerCase();

        log.info("Initializing {} browser (headless={})", browserName, headless);

        switch (browserName) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions ffOptions = new FirefoxOptions();
                if (headless) ffOptions.addArguments("--headless");
                driver = new FirefoxDriver(ffOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless");
                driver = new EdgeDriver(edgeOptions);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                }
                chromeOptions.addArguments(
                        "--start-maximized",
                        "--disable-notifications",
                        "--disable-popup-blocking",
                        "--no-sandbox",
                        "--disable-dev-shm-usage",
                        "--disable-extensions"
                );
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        // Configure timeouts
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(config.getPageLoadTimeout()));
        driver.manage().window().maximize();

        driverThreadLocal.set(driver);
        log.info("{} driver initialized successfully", browserName);
    }

    // ---------------------------------------------------------------
    // Get Current Driver
    // ---------------------------------------------------------------
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver not initialized. Call DriverFactory.initDriver() first.");
        }
        return driver;
    }

    // ---------------------------------------------------------------
    // Quit Driver
    // ---------------------------------------------------------------
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Quitting WebDriver instance");
            driver.quit();
            driverThreadLocal.remove();
        }
    }
}