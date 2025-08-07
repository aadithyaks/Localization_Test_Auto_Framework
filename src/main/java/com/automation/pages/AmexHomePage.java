package com.automation.pages;

import com.automation.listeners.ExtentReportListener;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object Model for American Express Homepage
 */
public class AmexHomePage extends BasePage {

    // Page elements using @FindBy annotations
    @FindBy(css = "nav[role='navigation']")
    private WebElement mainNavigation;

    @FindBy(css = ".dls-accent-white-01")
    private WebElement amexLogo;

    // Locators for dynamic elements that may vary by locale
    private static final By MAIN_LOGO = By.cssSelector(".dls-accent-white-01, .logo, [data-testid='logo']");
    private static final By NAVIGATION_MENU = By.cssSelector("nav[role='navigation'], .navigation, .main-nav");
    private static final By PERSONAL_TAB = By.xpath("//a[contains(text(), 'Personal') or contains(text(), 'Particuliers') or contains(text(), 'Privatkunden') or contains(text(), 'Personas')]");
    private static final By BUSINESS_TAB = By.xpath("//a[contains(text(), 'Business') or contains(text(), 'Entreprises') or contains(text(), 'Geschäftskunden') or contains(text(), 'Empresas')]");
    private static final By CARDS_MENU = By.xpath("//a[contains(text(), 'Cards') or contains(text(), 'Cartes') or contains(text(), 'Karten') or contains(text(), 'Tarjetas')]");
    private static final By CREDIT_CARDS_LINK = By.xpath("//a[contains(text(), 'Credit Cards') or contains(text(), 'Cartes de Crédit') or contains(text(), 'Kreditkarten') or contains(text(), 'Tarjetas de Crédito')]");
    
    // Cookie and overlay selectors
    private static final By COOKIE_ACCEPT_BUTTON = By.xpath("//button[contains(text(), 'Accept') or contains(text(), 'Accepter') or contains(text(), 'Akzeptieren') or contains(text(), 'Aceptar')]");
    private static final By OVERLAY_CLOSE = By.cssSelector("[aria-label*='close'], [aria-label*='fermer'], [aria-label*='schließen'], [aria-label*='cerrar']");
    
    // Search elements
    private static final By SEARCH_ICON = By.cssSelector("[data-testid='search-icon'], .search-icon, .search-trigger");
    private static final By SEARCH_INPUT = By.cssSelector("input[type='search'], .search-input");
    
    // Footer elements
    private static final By FOOTER = By.cssSelector("footer, .footer");
    private static final By FOOTER_LINKS = By.cssSelector("footer a, .footer a");

    /**
     * Constructor
     */
    public AmexHomePage() {
        super();
        waitForPageLoad();
        acceptCookiesIfPresent();
        closeOverlayIfPresent();
    }

    /**
     * Verify that the homepage is loaded
     */
    @Override
    public boolean isPageLoaded() {
        try {
            // Check for American Express logo
            if (isElementDisplayed(MAIN_LOGO)) {
                logger.info("Amex homepage is loaded - logo is visible");
                return true;
            }
            
            // Fallback check for navigation
            if (isElementDisplayed(NAVIGATION_MENU)) {
                logger.info("Amex homepage is loaded - navigation is visible");
                return true;
            }
            
            logger.warn("Amex homepage may not be fully loaded");
            return false;
        } catch (Exception e) {
            logger.error("Error checking if homepage is loaded", e);
            return false;
        }
    }

    /**
     * Get page identifier
     */
    @Override
    public String getPageIdentifier() {
        return "American Express Homepage";
    }

    /**
     * Click on Personal tab/section
     */
    public void clickPersonalTab() {
        try {
            logTestStep("Clicking on Personal tab");
            if (isElementDisplayed(PERSONAL_TAB)) {
                clickElement(PERSONAL_TAB);
                ExtentReportListener.logPass("Successfully clicked Personal tab");
            } else {
                ExtentReportListener.logWarning("Personal tab not found or not visible");
            }
        } catch (Exception e) {
            logger.error("Failed to click Personal tab", e);
            ExtentReportListener.logFail("Failed to click Personal tab: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Click on Business tab/section
     */
    public void clickBusinessTab() {
        try {
            logTestStep("Clicking on Business tab");
            if (isElementDisplayed(BUSINESS_TAB)) {
                clickElement(BUSINESS_TAB);
                ExtentReportListener.logPass("Successfully clicked Business tab");
            } else {
                ExtentReportListener.logWarning("Business tab not found or not visible");
            }
        } catch (Exception e) {
            logger.error("Failed to click Business tab", e);
            ExtentReportListener.logFail("Failed to click Business tab: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Hover over Cards menu
     */
    public void hoverOverCardsMenu() {
        try {
            logTestStep("Hovering over Cards menu");
            if (isElementDisplayed(CARDS_MENU)) {
                hoverOverElement(CARDS_MENU);
                Thread.sleep(1000); // Wait for submenu to appear
                ExtentReportListener.logPass("Successfully hovered over Cards menu");
            } else {
                ExtentReportListener.logWarning("Cards menu not found or not visible");
            }
        } catch (Exception e) {
            logger.error("Failed to hover over Cards menu", e);
            ExtentReportListener.logFail("Failed to hover over Cards menu: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Click on Credit Cards link
     */
    public void clickCreditCardsLink() {
        try {
            logTestStep("Clicking on Credit Cards link");
            if (isElementDisplayed(CREDIT_CARDS_LINK)) {
                clickElement(CREDIT_CARDS_LINK);
                ExtentReportListener.logPass("Successfully clicked Credit Cards link");
            } else {
                ExtentReportListener.logWarning("Credit Cards link not found or not visible");
            }
        } catch (Exception e) {
            logger.error("Failed to click Credit Cards link", e);
            ExtentReportListener.logFail("Failed to click Credit Cards link: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Get page title
     */
    public String getPageTitle() {
        String title = super.getPageTitle();
        ExtentReportListener.logInfo("Page title: " + title);
        return title;
    }

    /**
     * Verify navigation menu is present
     */
    public boolean isNavigationMenuVisible() {
        boolean isVisible = isElementDisplayed(NAVIGATION_MENU);
        logAssertion("Navigation menu is visible", isVisible);
        return isVisible;
    }

    /**
     * Verify logo is present
     */
    public boolean isLogoVisible() {
        boolean isVisible = isElementDisplayed(MAIN_LOGO);
        logAssertion("Amex logo is visible", isVisible);
        return isVisible;
    }

    /**
     * Get all navigation menu items
     */
    public List<WebElement> getNavigationMenuItems() {
        try {
            List<WebElement> menuItems = findElements(By.cssSelector("nav a, .navigation a, .main-nav a"));
            logger.info("Found {} navigation menu items", menuItems.size());
            ExtentReportListener.logInfo("Found " + menuItems.size() + " navigation menu items");
            return menuItems;
        } catch (Exception e) {
            logger.error("Failed to get navigation menu items", e);
            ExtentReportListener.logFail("Failed to get navigation menu items");
            throw e;
        }
    }

    /**
     * Search for specific text (if search functionality is available)
     */
    public void searchFor(String searchTerm) {
        try {
            logTestStep("Searching for: " + searchTerm);
            
            if (isElementDisplayed(SEARCH_ICON)) {
                clickElement(SEARCH_ICON);
                Thread.sleep(500);
            }
            
            if (isElementDisplayed(SEARCH_INPUT)) {
                typeText(SEARCH_INPUT, searchTerm);
                // Press Enter or click search button
                WebElement searchInput = findElement(SEARCH_INPUT);
                searchInput.submit();
                ExtentReportListener.logPass("Successfully searched for: " + searchTerm);
            } else {
                ExtentReportListener.logWarning("Search functionality not available on this page");
            }
        } catch (Exception e) {
            logger.error("Failed to search for: {}", searchTerm, e);
            ExtentReportListener.logFail("Failed to search for: " + searchTerm);
            throw e;
        }
    }

    /**
     * Verify footer is present
     */
    public boolean isFooterVisible() {
        boolean isVisible = isElementDisplayed(FOOTER);
        logAssertion("Footer is visible", isVisible);
        return isVisible;
    }

    /**
     * Get all footer links
     */
    public List<WebElement> getFooterLinks() {
        try {
            List<WebElement> footerLinks = findElements(FOOTER_LINKS);
            logger.info("Found {} footer links", footerLinks.size());
            ExtentReportListener.logInfo("Found " + footerLinks.size() + " footer links");
            return footerLinks;
        } catch (Exception e) {
            logger.error("Failed to get footer links", e);
            ExtentReportListener.logFail("Failed to get footer links");
            throw e;
        }
    }

    /**
     * Scroll to footer
     */
    public void scrollToFooter() {
        try {
            logTestStep("Scrolling to footer");
            scrollToElement(FOOTER);
            ExtentReportListener.logPass("Successfully scrolled to footer");
        } catch (Exception e) {
            logger.error("Failed to scroll to footer", e);
            ExtentReportListener.logFail("Failed to scroll to footer");
            throw e;
        }
    }

    /**
     * Get current URL
     */
    public String getCurrentPageUrl() {
        String url = super.getCurrentUrl();
        ExtentReportListener.logInfo("Current URL: " + url);
        return url;
    }

    /**
     * Verify page contains expected locale-specific elements
     */
    public boolean verifyLocaleSpecificContent() {
        try {
            logTestStep("Verifying locale-specific content");
            
            // Check if page title contains language-specific text
            String title = getPageTitle().toLowerCase();
            
            // Basic verification that page has loaded in correct locale
            boolean hasContent = !title.isEmpty() && isNavigationMenuVisible();
            
            logAssertion("Page has locale-specific content", hasContent);
            return hasContent;
            
        } catch (Exception e) {
            logger.error("Failed to verify locale-specific content", e);
            ExtentReportListener.logFail("Failed to verify locale-specific content");
            return false;
        }
    }

    /**
     * Helper method to log test steps
     */
    private void logTestStep(String step) {
        logger.info("Test Step: {}", step);
        ExtentReportListener.logInfo("Step: " + step);
    }

    /**
     * Helper method to log assertions
     */
    private void logAssertion(String assertion, boolean result) {
        if (result) {
            logger.info("Assertion PASSED: {}", assertion);
            ExtentReportListener.logPass("Assertion PASSED: " + assertion);
        } else {
            logger.error("Assertion FAILED: {}", assertion);
            ExtentReportListener.logFail("Assertion FAILED: " + assertion);
        }
    }
}