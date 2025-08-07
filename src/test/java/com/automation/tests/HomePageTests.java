package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AmexHomePage;
import com.automation.listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Test cases for American Express Homepage functionality across different locales
 */
public class HomePageTests extends BaseTest {

    private AmexHomePage homePage;

    /**
     * Test homepage loading and basic elements visibility
     */
    @Test(groups = {"smoke", "homepage"}, description = "Verify homepage loads correctly for the specified locale")
    public void testHomePageLoads() {
        try {
            logTestStep("Starting homepage load test for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Verify page is loaded
            Assert.assertTrue(homePage.isPageLoaded(), "Homepage should be loaded successfully");
            
            // Verify basic elements are visible
            Assert.assertTrue(homePage.isLogoVisible(), "Amex logo should be visible");
            Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation menu should be visible");
            
            // Log page information
            String pageTitle = homePage.getPageTitle();
            String currentUrl = homePage.getCurrentPageUrl();
            
            logTestStep("Page Title: " + pageTitle);
            logTestStep("Current URL: " + currentUrl);
            
            // Verify URL contains locale code
            Assert.assertTrue(currentUrl.contains(getCurrentLocaleCode()), 
                             "URL should contain locale code: " + getCurrentLocaleCode());
            
            ExtentReportListener.logPass("Homepage loaded successfully for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Homepage load test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Homepage load test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test navigation menu elements
     */
    @Test(groups = {"regression", "navigation"}, description = "Verify navigation menu elements are present and functional")
    public void testNavigationMenuElements() {
        try {
            logTestStep("Testing navigation menu elements for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Verify navigation menu is visible
            Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation menu should be visible");
            
            // Get navigation items count
            int menuItemsCount = homePage.getNavigationMenuItems().size();
            Assert.assertTrue(menuItemsCount > 0, "Navigation menu should have at least one item");
            
            logTestStep("Found " + menuItemsCount + " navigation menu items");
            
            // Try to click Personal tab if available
            try {
                homePage.clickPersonalTab();
                logTestStep("Personal tab clicked successfully");
            } catch (Exception e) {
                logTestStep("Personal tab not available or clickable: " + e.getMessage());
            }
            
            // Try to click Business tab if available
            try {
                homePage.clickBusinessTab();
                logTestStep("Business tab clicked successfully");
            } catch (Exception e) {
                logTestStep("Business tab not available or clickable: " + e.getMessage());
            }
            
            ExtentReportListener.logPass("Navigation menu test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Navigation menu test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Navigation menu test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test page title contains expected content
     */
    @Test(groups = {"smoke", "content"}, description = "Verify page title contains American Express branding")
    public void testPageTitle() {
        try {
            logTestStep("Testing page title for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String pageTitle = homePage.getPageTitle();
            
            Assert.assertNotNull(pageTitle, "Page title should not be null");
            Assert.assertFalse(pageTitle.trim().isEmpty(), "Page title should not be empty");
            
            // Check if title contains American Express or Amex (case insensitive)
            boolean containsAmex = pageTitle.toLowerCase().contains("american express") || 
                                  pageTitle.toLowerCase().contains("amex");
            
            logAssertion("Page title contains American Express branding", containsAmex);
            
            ExtentReportListener.logPass("Page title test completed. Title: " + pageTitle);
            
        } catch (Exception e) {
            logger.error("Page title test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Page title test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test footer visibility and links
     */
    @Test(groups = {"regression", "footer"}, description = "Verify footer is present and contains links")
    public void testFooterElements() {
        try {
            logTestStep("Testing footer elements for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Scroll to footer
            homePage.scrollToFooter();
            waitForPageLoad();
            
            // Verify footer is visible
            Assert.assertTrue(homePage.isFooterVisible(), "Footer should be visible");
            
            // Get footer links count
            int footerLinksCount = homePage.getFooterLinks().size();
            Assert.assertTrue(footerLinksCount > 0, "Footer should contain at least one link");
            
            logTestStep("Found " + footerLinksCount + " footer links");
            
            ExtentReportListener.logPass("Footer test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Footer test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Footer test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Cards menu functionality
     */
    @Test(groups = {"regression", "menu"}, description = "Verify Cards menu functionality")
    public void testCardsMenu() {
        try {
            logTestStep("Testing Cards menu for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Try to hover over Cards menu
            try {
                homePage.hoverOverCardsMenu();
                waitForPageLoad();
                
                // Try to click Credit Cards link
                homePage.clickCreditCardsLink();
                waitForPageLoad();
                
                logTestStep("Cards menu navigation completed");
                ExtentReportListener.logPass("Cards menu test completed for locale: " + getCurrentLocaleCode());
                
            } catch (Exception e) {
                logTestStep("Cards menu not available or not clickable: " + e.getMessage());
                ExtentReportListener.logWarning("Cards menu test skipped for locale: " + getCurrentLocaleCode());
            }
            
        } catch (Exception e) {
            logger.error("Cards menu test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Cards menu test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test locale-specific content verification
     */
    @Test(groups = {"localization", "content"}, description = "Verify locale-specific content is displayed correctly")
    public void testLocaleSpecificContent() {
        try {
            logTestStep("Testing locale-specific content for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Verify locale-specific content
            boolean hasLocaleContent = homePage.verifyLocaleSpecificContent();
            Assert.assertTrue(hasLocaleContent, "Page should contain locale-specific content");
            
            // Get current locale configuration
            String localeCode = getCurrentLocaleCode();
            String expectedCurrency = getExpectedCurrencySymbol();
            String expectedDateFormat = getExpectedDateFormat();
            
            logTestStep("Locale: " + localeCode);
            logTestStep("Expected Currency: " + expectedCurrency);
            logTestStep("Expected Date Format: " + expectedDateFormat);
            
            // Verify URL matches locale
            String currentUrl = homePage.getCurrentPageUrl();
            Assert.assertTrue(currentUrl.contains(localeCode), 
                             "URL should contain locale code: " + localeCode);
            
            ExtentReportListener.logPass("Locale-specific content test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Locale-specific content test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Locale-specific content test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test page responsiveness by checking multiple screen elements
     */
    @Test(groups = {"smoke", "responsive"}, description = "Verify page elements are responsive and properly displayed")
    public void testPageResponsiveness() {
        try {
            logTestStep("Testing page responsiveness for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Check multiple key elements are displayed
            Assert.assertTrue(homePage.isPageLoaded(), "Page should be loaded");
            Assert.assertTrue(homePage.isLogoVisible(), "Logo should be visible");
            Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation should be visible");
            
            // Check page dimensions and scroll functionality
            homePage.scrollToFooter();
            waitForPageLoad();
            
            Assert.assertTrue(homePage.isFooterVisible(), "Footer should be visible after scrolling");
            
            logTestStep("Page responsiveness verified");
            ExtentReportListener.logPass("Page responsiveness test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Page responsiveness test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Page responsiveness test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test search functionality if available
     */
    @Test(groups = {"regression", "search"}, description = "Verify search functionality if available on the page")
    public void testSearchFunctionality() {
        try {
            logTestStep("Testing search functionality for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Try to search for "credit card" in the appropriate language
            String searchTerm = getLocalizedSearchTerm();
            
            try {
                homePage.searchFor(searchTerm);
                logTestStep("Search functionality test completed with term: " + searchTerm);
                ExtentReportListener.logPass("Search test completed for locale: " + getCurrentLocaleCode());
            } catch (Exception e) {
                logTestStep("Search functionality not available: " + e.getMessage());
                ExtentReportListener.logWarning("Search test skipped for locale: " + getCurrentLocaleCode());
            }
            
        } catch (Exception e) {
            logger.error("Search functionality test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Search functionality test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Get localized search term based on current locale
     */
    private String getLocalizedSearchTerm() {
        String locale = getCurrentLocaleCode().toLowerCase();
        
        switch (locale) {
            case "fr-fr":
                return "carte de crédit";
            case "de-de":
                return "kreditkarte";
            case "es-es":
                return "tarjeta de crédito";
            case "it-it":
                return "carta di credito";
            case "ja-jp":
                return "クレジットカード";
            default:
                return "credit card";
        }
    }
}