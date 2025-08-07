package com.automation.base;

import com.automation.driver.DriverManager;
import com.automation.listeners.ExtentReportListener;
import com.automation.utils.ConfigManager;
import com.automation.utils.LocaleManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;

/**
 * Base test class providing common functionality for all tests
 */
public class BaseTest {
    protected static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected static final ConfigManager configManager = ConfigManager.getInstance();
    protected static final LocaleManager localeManager = LocaleManager.getInstance();
    
    protected WebDriver driver;
    protected String currentLocale;
    protected LocaleManager.Locale localeConfig;

    /**
     * Suite level setup - runs once before all tests in the suite
     */
    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        logger.info("=== Starting Test Suite Setup ===");
        logger.info("Framework Configuration:");
        logger.info("Browser: {}", configManager.getBrowser());
        logger.info("Headless Mode: {}", configManager.isHeadless());
        logger.info("Parallel Execution: {}", configManager.isParallelExecution());
        logger.info("Thread Count: {}", configManager.getThreadCount());
        logger.info("Supported Locales: {}", localeManager.getSupportedLocales().size());
        logger.info("=== Suite Setup Completed ===");
    }

    /**
     * Test level setup - runs before each test method
     */
    @BeforeMethod(alwaysRun = true)
    @Parameters({"locale", "browser"})
    public void testSetup(@Optional("en-us") String locale, @Optional("chrome") String browser) {
        try {
            logger.info("=== Setting up test for locale: {} ===", locale);
            
            // Validate and set locale
            if (!localeManager.isLocaleSupported(locale)) {
                throw new RuntimeException("Unsupported locale: " + locale);
            }
            
            this.currentLocale = locale;
            this.localeConfig = localeManager.getLocaleByCode(locale)
                    .orElseThrow(() -> new RuntimeException("Locale configuration not found: " + locale));
            
            // Initialize WebDriver with locale support
            DriverManager.initializeDriver(locale);
            this.driver = DriverManager.getDriver();
            
            // Navigate to locale-specific URL
            DriverManager.navigateToLocaleUrl();
            
            logger.info("Test setup completed for locale: {}", locale);
            logger.info("Current URL: {}", driver.getCurrentUrl());
            
            // Log to ExtentReports
            ExtentReportListener.logInfo("Test setup completed for locale: " + locale);
            ExtentReportListener.logInfo("Navigated to URL: " + localeConfig.getUrl());
            
        } catch (Exception e) {
            logger.error("Test setup failed for locale: {}", locale, e);
            ExtentReportListener.logFail("Test setup failed: " + e.getMessage());
            throw new RuntimeException("Test setup failed", e);
        }
    }

    /**
     * Test level cleanup - runs after each test method
     */
    @AfterMethod(alwaysRun = true)
    public void testCleanup() {
        try {
            if (DriverManager.isDriverInitialized()) {
                logger.info("=== Cleaning up test for locale: {} ===", currentLocale);
                DriverManager.quitDriver();
                logger.info("Test cleanup completed for locale: {}", currentLocale);
            }
        } catch (Exception e) {
            logger.error("Error during test cleanup for locale: {}", currentLocale, e);
        }
    }

    /**
     * Suite level cleanup - runs once after all tests in the suite
     */
    @AfterSuite(alwaysRun = true)
    public void suiteCleanup() {
        logger.info("=== Test Suite Cleanup Completed ===");
    }

    /**
     * Get current locale configuration
     */
    protected LocaleManager.Locale getCurrentLocaleConfig() {
        return localeConfig;
    }

    /**
     * Get current locale code
     */
    protected String getCurrentLocaleCode() {
        return currentLocale;
    }

    /**
     * Get WebDriver instance
     */
    protected WebDriver getDriver() {
        return driver;
    }

    /**
     * Navigate to a specific path for current locale
     */
    protected void navigateToPath(String path) {
        String baseUrl = localeConfig.getUrl();
        String fullUrl = baseUrl.endsWith("/") ? baseUrl + path : baseUrl + "/" + path;
        
        logger.info("Navigating to path: {} for locale: {}", path, currentLocale);
        driver.get(fullUrl);
        
        ExtentReportListener.logInfo("Navigated to: " + fullUrl);
    }

    /**
     * Wait for page to load completely
     */
    protected void waitForPageLoad() {
        try {
            Thread.sleep(2000); // Basic wait - can be enhanced with WebDriverWait
            logger.debug("Page load wait completed");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Page load wait interrupted", e);
        }
    }

    /**
     * Take screenshot and attach to report
     */
    protected void takeScreenshot(String description) {
        try {
            // Screenshot functionality is handled by ExtentReportListener
            ExtentReportListener.logInfo("Screenshot captured: " + description);
        } catch (Exception e) {
            logger.error("Failed to take screenshot", e);
            ExtentReportListener.logWarning("Failed to capture screenshot: " + e.getMessage());
        }
    }

    /**
     * Log test step information
     */
    protected void logTestStep(String step) {
        logger.info("Test Step: {}", step);
        ExtentReportListener.logInfo("Step: " + step);
    }

    /**
     * Log test assertion
     */
    protected void logAssertion(String assertion, boolean result) {
        if (result) {
            logger.info("Assertion PASSED: {}", assertion);
            ExtentReportListener.logPass("Assertion PASSED: " + assertion);
        } else {
            logger.error("Assertion FAILED: {}", assertion);
            ExtentReportListener.logFail("Assertion FAILED: " + assertion);
        }
    }

    /**
     * Verify page title contains expected text
     */
    protected boolean verifyPageTitleContains(String expectedText) {
        String actualTitle = driver.getTitle();
        boolean result = actualTitle.toLowerCase().contains(expectedText.toLowerCase());
        
        logAssertion("Page title contains '" + expectedText + "'. Actual: '" + actualTitle + "'", result);
        return result;
    }

    /**
     * Verify current URL contains expected text
     */
    protected boolean verifyUrlContains(String expectedText) {
        String actualUrl = driver.getCurrentUrl();
        boolean result = actualUrl.toLowerCase().contains(expectedText.toLowerCase());
        
        logAssertion("URL contains '" + expectedText + "'. Actual: '" + actualUrl + "'", result);
        return result;
    }

    /**
     * Get expected currency symbol for current locale
     */
    protected String getExpectedCurrencySymbol() {
        switch (localeConfig.getCurrency()) {
            case "USD": return "$";
            case "EUR": return "€";
            case "GBP": return "£";
            case "JPY": return "¥";
            case "AUD": return "A$";
            default: return localeConfig.getCurrency();
        }
    }

    /**
     * Get expected date format pattern for current locale
     */
    protected String getExpectedDateFormat() {
        return localeConfig.getDateFormat();
    }

    /**
     * Check if current locale is right-to-left
     */
    protected boolean isRightToLeftLocale() {
        // Add RTL locales as needed
        return false; // Currently supported locales are all LTR
    }

    /**
     * Switch to different locale during test execution
     */
    protected void switchToLocale(String newLocaleCode) {
        try {
            logger.info("Switching from locale: {} to: {}", currentLocale, newLocaleCode);
            
            DriverManager.switchToLocale(newLocaleCode);
            
            this.currentLocale = newLocaleCode;
            this.localeConfig = localeManager.getLocaleByCode(newLocaleCode)
                    .orElseThrow(() -> new RuntimeException("Locale configuration not found: " + newLocaleCode));
            this.driver = DriverManager.getDriver();
            
            ExtentReportListener.logInfo("Switched to locale: " + newLocaleCode);
            
        } catch (Exception e) {
            logger.error("Failed to switch to locale: {}", newLocaleCode, e);
            ExtentReportListener.logFail("Failed to switch to locale: " + newLocaleCode);
            throw new RuntimeException("Locale switch failed", e);
        }
    }
}