package com.automation.pages;

import com.automation.driver.DriverManager;
import com.automation.listeners.ExtentReportListener;
import com.automation.utils.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Base page class providing common functionality for all page objects
 */
public abstract class BasePage {
    protected static final Logger logger = LogManager.getLogger(BasePage.class);
    protected static final ConfigManager configManager = ConfigManager.getInstance();
    
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor jsExecutor;

    /**
     * Constructor
     */
    public BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(configManager.getExplicitWait()));
        this.jsExecutor = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    /**
     * Wait for element to be visible
     */
    protected WebElement waitForElementVisible(By locator) {
        try {
            logger.debug("Waiting for element to be visible: {}", locator);
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            logger.error("Element not visible: {}", locator, e);
            ExtentReportListener.logFail("Element not visible: " + locator);
            throw e;
        }
    }

    /**
     * Wait for element to be clickable
     */
    protected WebElement waitForElementClickable(By locator) {
        try {
            logger.debug("Waiting for element to be clickable: {}", locator);
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (Exception e) {
            logger.error("Element not clickable: {}", locator, e);
            ExtentReportListener.logFail("Element not clickable: " + locator);
            throw e;
        }
    }

    /**
     * Wait for element to be present
     */
    protected WebElement waitForElementPresent(By locator) {
        try {
            logger.debug("Waiting for element to be present: {}", locator);
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            logger.error("Element not present: {}", locator, e);
            ExtentReportListener.logFail("Element not present: " + locator);
            throw e;
        }
    }

    /**
     * Find element with wait
     */
    protected WebElement findElement(By locator) {
        return waitForElementVisible(locator);
    }

    /**
     * Find elements
     */
    protected List<WebElement> findElements(By locator) {
        try {
            logger.debug("Finding elements: {}", locator);
            return driver.findElements(locator);
        } catch (Exception e) {
            logger.error("Elements not found: {}", locator, e);
            return List.of(); // Return empty list instead of null
        }
    }

    /**
     * Click element
     */
    protected void clickElement(By locator) {
        try {
            WebElement element = waitForElementClickable(locator);
            element.click();
            logger.debug("Clicked element: {}", locator);
            ExtentReportListener.logInfo("Clicked element: " + locator);
        } catch (Exception e) {
            logger.error("Failed to click element: {}", locator, e);
            ExtentReportListener.logFail("Failed to click element: " + locator);
            throw e;
        }
    }

    /**
     * Click element using JavaScript
     */
    protected void clickElementJS(By locator) {
        try {
            WebElement element = waitForElementPresent(locator);
            jsExecutor.executeScript("arguments[0].click();", element);
            logger.debug("Clicked element using JS: {}", locator);
            ExtentReportListener.logInfo("Clicked element using JS: " + locator);
        } catch (Exception e) {
            logger.error("Failed to click element using JS: {}", locator, e);
            ExtentReportListener.logFail("Failed to click element using JS: " + locator);
            throw e;
        }
    }

    /**
     * Type text in element
     */
    protected void typeText(By locator, String text) {
        try {
            WebElement element = waitForElementVisible(locator);
            element.clear();
            element.sendKeys(text);
            logger.debug("Typed text '{}' in element: {}", text, locator);
            ExtentReportListener.logInfo("Typed text in element: " + locator);
        } catch (Exception e) {
            logger.error("Failed to type text in element: {}", locator, e);
            ExtentReportListener.logFail("Failed to type text in element: " + locator);
            throw e;
        }
    }

    /**
     * Get text from element
     */
    protected String getElementText(By locator) {
        try {
            WebElement element = waitForElementVisible(locator);
            String text = element.getText().trim();
            logger.debug("Got text '{}' from element: {}", text, locator);
            return text;
        } catch (Exception e) {
            logger.error("Failed to get text from element: {}", locator, e);
            ExtentReportListener.logFail("Failed to get text from element: " + locator);
            throw e;
        }
    }

    /**
     * Get attribute value from element
     */
    protected String getElementAttribute(By locator, String attribute) {
        try {
            WebElement element = waitForElementPresent(locator);
            String value = element.getAttribute(attribute);
            logger.debug("Got attribute '{}' value '{}' from element: {}", attribute, value, locator);
            return value;
        } catch (Exception e) {
            logger.error("Failed to get attribute '{}' from element: {}", attribute, locator, e);
            ExtentReportListener.logFail("Failed to get attribute from element: " + locator);
            throw e;
        }
    }

    /**
     * Check if element is displayed
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            boolean isDisplayed = element.isDisplayed();
            logger.debug("Element displayed status: {} for locator: {}", isDisplayed, locator);
            return isDisplayed;
        } catch (Exception e) {
            logger.debug("Element not found or not displayed: {}", locator);
            return false;
        }
    }

    /**
     * Check if element exists
     */
    protected boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            logger.debug("Element present: {}", locator);
            return true;
        } catch (Exception e) {
            logger.debug("Element not present: {}", locator);
            return false;
        }
    }

    /**
     * Scroll to element
     */
    protected void scrollToElement(By locator) {
        try {
            WebElement element = waitForElementPresent(locator);
            jsExecutor.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
            Thread.sleep(1000); // Wait for scroll animation
            logger.debug("Scrolled to element: {}", locator);
            ExtentReportListener.logInfo("Scrolled to element: " + locator);
        } catch (Exception e) {
            logger.error("Failed to scroll to element: {}", locator, e);
            ExtentReportListener.logFail("Failed to scroll to element: " + locator);
            throw e;
        }
    }

    /**
     * Hover over element
     */
    protected void hoverOverElement(By locator) {
        try {
            WebElement element = waitForElementVisible(locator);
            org.openqa.selenium.interactions.Actions actions = new org.openqa.selenium.interactions.Actions(driver);
            actions.moveToElement(element).perform();
            Thread.sleep(500); // Wait for hover effect
            logger.debug("Hovered over element: {}", locator);
            ExtentReportListener.logInfo("Hovered over element: " + locator);
        } catch (Exception e) {
            logger.error("Failed to hover over element: {}", locator, e);
            ExtentReportListener.logFail("Failed to hover over element: " + locator);
            throw e;
        }
    }

    /**
     * Wait for page to load completely
     */
    protected void waitForPageLoad() {
        try {
            wait.until(webDriver -> jsExecutor.executeScript("return document.readyState").equals("complete"));
            logger.debug("Page loaded completely");
        } catch (Exception e) {
            logger.warn("Page load wait timed out", e);
        }
    }

    /**
     * Get current page title
     */
    protected String getPageTitle() {
        String title = driver.getTitle();
        logger.debug("Current page title: {}", title);
        return title;
    }

    /**
     * Get current page URL
     */
    protected String getCurrentUrl() {
        String url = driver.getCurrentUrl();
        logger.debug("Current page URL: {}", url);
        return url;
    }

    /**
     * Accept cookies if banner is present
     */
    protected void acceptCookiesIfPresent() {
        try {
            // Common cookie acceptance selectors for American Express
            By[] cookieSelectors = {
                By.cssSelector("[data-module-name='Cookies'] button"),
                By.cssSelector(".cookie-banner button"),
                By.xpath("//button[contains(text(), 'Accept')]"),
                By.xpath("//button[contains(text(), 'Accepter')]"),
                By.xpath("//button[contains(text(), 'Akzeptieren')]"),
                By.xpath("//button[contains(text(), 'Aceptar')]")
            };

            for (By selector : cookieSelectors) {
                if (isElementPresent(selector) && isElementDisplayed(selector)) {
                    clickElement(selector);
                    logger.info("Accepted cookies using selector: {}", selector);
                    ExtentReportListener.logInfo("Accepted cookies");
                    Thread.sleep(1000);
                    return;
                }
            }
            
            logger.debug("No cookie banner found or already accepted");
        } catch (Exception e) {
            logger.warn("Failed to accept cookies", e);
        }
    }

    /**
     * Close any overlay or modal if present
     */
    protected void closeOverlayIfPresent() {
        try {
            By[] overlayCloseSelectors = {
                By.cssSelector(".modal-close"),
                By.cssSelector(".overlay-close"),
                By.cssSelector("[aria-label='Close']"),
                By.xpath("//button[contains(@aria-label, 'close')]")
            };

            for (By selector : overlayCloseSelectors) {
                if (isElementPresent(selector) && isElementDisplayed(selector)) {
                    clickElement(selector);
                    logger.info("Closed overlay using selector: {}", selector);
                    ExtentReportListener.logInfo("Closed overlay");
                    Thread.sleep(1000);
                    return;
                }
            }
        } catch (Exception e) {
            logger.warn("Failed to close overlay", e);
        }
    }

    /**
     * Abstract method to verify page is loaded - to be implemented by each page
     */
    public abstract boolean isPageLoaded();

    /**
     * Abstract method to get page identifier - to be implemented by each page
     */
    public abstract String getPageIdentifier();
}