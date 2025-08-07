package com.automation.driver;

import com.automation.utils.ConfigManager;
import com.automation.utils.LocaleManager;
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
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * WebDriver management with locale support
 */
public class DriverManager {
    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<String> localeThreadLocal = new ThreadLocal<>();
    
    private static final ConfigManager configManager = ConfigManager.getInstance();
    private static final LocaleManager localeManager = LocaleManager.getInstance();

    /**
     * Initialize WebDriver for specific locale
     */
    public static void initializeDriver(String localeCode) {
        try {
            // Validate locale
            if (!localeManager.isLocaleSupported(localeCode)) {
                throw new RuntimeException("Unsupported locale: " + localeCode);
            }

            LocaleManager.Locale locale = localeManager.getLocaleByCode(localeCode)
                    .orElseThrow(() -> new RuntimeException("Locale not found: " + localeCode));

            String browser = configManager.getBrowser().toLowerCase();
            WebDriver driver;

            switch (browser) {
                case "chrome":
                    driver = createChromeDriver(locale);
                    break;
                case "firefox":
                    driver = createFirefoxDriver(locale);
                    break;
                case "edge":
                    driver = createEdgeDriver(locale);
                    break;
                case "safari":
                    driver = createSafariDriver(locale);
                    break;
                default:
                    throw new RuntimeException("Unsupported browser: " + browser);
            }

            // Configure timeouts
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(configManager.getImplicitWait()));
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(configManager.getPageLoadTimeout()));

            // Maximize window if configured
            if (configManager.shouldMaximize()) {
                driver.manage().window().maximize();
            }

            // Set thread-local variables
            driverThreadLocal.set(driver);
            localeThreadLocal.set(localeCode);

            logger.info("WebDriver initialized for locale: {} using browser: {}", localeCode, browser);

        } catch (Exception e) {
            logger.error("Failed to initialize WebDriver for locale: {}", localeCode, e);
            throw new RuntimeException("WebDriver initialization failed", e);
        }
    }

    /**
     * Create Chrome driver with locale-specific options
     */
    private static WebDriver createChromeDriver(LocaleManager.Locale locale) {
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        
        // Set locale and language preferences
        options.addArguments("--lang=" + locale.getLanguage());
        options.addArguments("--accept-lang=" + locale.getLanguage() + "," + locale.getCode());
        
        // Set geographic location based on country
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("intl.accept_languages", locale.getLanguage() + "," + locale.getCode());
        prefs.put("profile.default_content_setting_values.geolocation", 1);
        
        // Set timezone
        prefs.put("profile.managed_default_content_settings.geolocation", 1);
        options.setExperimentalOption("prefs", prefs);

        // Headless mode
        if (configManager.isHeadless()) {
            options.addArguments("--headless");
        }

        // Additional Chrome options for better compatibility
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-notifications");

        return new ChromeDriver(options);
    }

    /**
     * Create Firefox driver with locale-specific options
     */
    private static WebDriver createFirefoxDriver(LocaleManager.Locale locale) {
        WebDriverManager.firefoxdriver().setup();
        
        FirefoxOptions options = new FirefoxOptions();
        
        // Set locale preferences
        options.addPreference("intl.accept_languages", locale.getLanguage() + "," + locale.getCode());
        options.addPreference("general.useragent.locale", locale.getCode());
        
        // Headless mode
        if (configManager.isHeadless()) {
            options.addArguments("--headless");
        }

        return new FirefoxDriver(options);
    }

    /**
     * Create Edge driver with locale-specific options
     */
    private static WebDriver createEdgeDriver(LocaleManager.Locale locale) {
        WebDriverManager.edgedriver().setup();
        
        EdgeOptions options = new EdgeOptions();
        
        // Set locale and language preferences
        options.addArguments("--lang=" + locale.getLanguage());
        options.addArguments("--accept-lang=" + locale.getLanguage() + "," + locale.getCode());
        
        // Set preferences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("intl.accept_languages", locale.getLanguage() + "," + locale.getCode());
        options.setExperimentalOption("prefs", prefs);

        // Headless mode
        if (configManager.isHeadless()) {
            options.addArguments("--headless");
        }

        // Additional Edge options
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        return new EdgeDriver(options);
    }

    /**
     * Create Safari driver with locale-specific options
     */
    private static WebDriver createSafariDriver(LocaleManager.Locale locale) {
        // Note: Safari doesn't support all locale configurations like Chrome/Firefox
        SafariOptions options = new SafariOptions();
        
        logger.warn("Safari driver has limited locale configuration support");
        
        return new SafariDriver(options);
    }

    /**
     * Get current WebDriver instance
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new RuntimeException("WebDriver not initialized. Call initializeDriver() first.");
        }
        return driver;
    }

    /**
     * Get current locale code
     */
    public static String getCurrentLocale() {
        String locale = localeThreadLocal.get();
        if (locale == null) {
            throw new RuntimeException("Locale not set. Call initializeDriver() first.");
        }
        return locale;
    }

    /**
     * Get current locale object
     */
    public static LocaleManager.Locale getCurrentLocaleObject() {
        String localeCode = getCurrentLocale();
        return localeManager.getLocaleByCode(localeCode)
                .orElseThrow(() -> new RuntimeException("Current locale not found: " + localeCode));
    }

    /**
     * Navigate to locale-specific URL
     */
    public static void navigateToLocaleUrl() {
        WebDriver driver = getDriver();
        LocaleManager.Locale locale = getCurrentLocaleObject();
        String url = locale.getUrl();
        
        logger.info("Navigating to URL: {} for locale: {}", url, locale.getCode());
        driver.get(url);
    }

    /**
     * Navigate to specific URL
     */
    public static void navigateToUrl(String url) {
        WebDriver driver = getDriver();
        logger.info("Navigating to URL: {}", url);
        driver.get(url);
    }

    /**
     * Check if driver is initialized
     */
    public static boolean isDriverInitialized() {
        return driverThreadLocal.get() != null;
    }

    /**
     * Quit WebDriver and clean up
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                String locale = getCurrentLocale();
                logger.info("Quitting WebDriver for locale: {}", locale);
                driver.quit();
            } catch (Exception e) {
                logger.error("Error while quitting WebDriver", e);
            } finally {
                driverThreadLocal.remove();
                localeThreadLocal.remove();
            }
        }
    }

    /**
     * Restart driver with same locale
     */
    public static void restartDriver() {
        String currentLocale = getCurrentLocale();
        quitDriver();
        initializeDriver(currentLocale);
    }

    /**
     * Switch to different locale (quits current driver and starts new one)
     */
    public static void switchToLocale(String newLocaleCode) {
        logger.info("Switching from locale: {} to: {}", getCurrentLocale(), newLocaleCode);
        quitDriver();
        initializeDriver(newLocaleCode);
        navigateToLocaleUrl();
    }
}