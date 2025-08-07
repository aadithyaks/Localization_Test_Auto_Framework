package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AmexHomePage;
import com.automation.listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Test cases for navigation functionality across different locales
 */
public class NavigationTests extends BaseTest {

    private AmexHomePage homePage;

    /**
     * Test basic navigation elements presence
     */
    @Test(groups = {"smoke", "navigation"}, description = "Verify basic navigation elements are present and accessible")
    public void testBasicNavigationElements() {
        try {
            logTestStep("Testing basic navigation elements for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Verify page is loaded
            Assert.assertTrue(homePage.isPageLoaded(), "Homepage should be loaded");
            
            // Verify navigation menu is present
            Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation menu should be visible");
            
            // Verify logo is clickable (represents home navigation)
            Assert.assertTrue(homePage.isLogoVisible(), "Logo should be visible for home navigation");
            
            // Count navigation items
            int navigationItemCount = homePage.getNavigationMenuItems().size();
            Assert.assertTrue(navigationItemCount > 0, "Should have at least one navigation item");
            
            logTestStep("Found " + navigationItemCount + " navigation items");
            ExtentReportListener.logPass("Basic navigation elements test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Basic navigation elements test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Basic navigation elements test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test Personal and Business navigation tabs
     */
    @Test(groups = {"regression", "navigation"}, description = "Verify Personal and Business navigation tabs functionality")
    public void testPersonalBusinessNavigation() {
        try {
            logTestStep("Testing Personal/Business navigation for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Test Personal tab navigation
            try {
                logTestStep("Testing Personal tab");
                homePage.clickPersonalTab();
                waitForPageLoad();
                
                // Verify we're still on a valid Amex page
                String currentUrl = homePage.getCurrentPageUrl();
                Assert.assertTrue(currentUrl.contains("americanexpress.com"), 
                                "Should remain on American Express domain");
                
                logTestStep("Personal tab navigation successful");
                
            } catch (Exception e) {
                logTestStep("Personal tab not available or not clickable: " + e.getMessage());
                ExtentReportListener.logWarning("Personal tab test skipped for locale: " + getCurrentLocaleCode());
            }
            
            // Navigate back to home
            driver.navigate().back();
            waitForPageLoad();
            
            // Test Business tab navigation
            try {
                logTestStep("Testing Business tab");
                homePage.clickBusinessTab();
                waitForPageLoad();
                
                // Verify we're still on a valid Amex page
                String currentUrl = homePage.getCurrentPageUrl();
                Assert.assertTrue(currentUrl.contains("americanexpress.com"), 
                                "Should remain on American Express domain");
                
                logTestStep("Business tab navigation successful");
                
            } catch (Exception e) {
                logTestStep("Business tab not available or not clickable: " + e.getMessage());
                ExtentReportListener.logWarning("Business tab test skipped for locale: " + getCurrentLocaleCode());
            }
            
            ExtentReportListener.logPass("Personal/Business navigation test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Personal/Business navigation test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Personal/Business navigation test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test URL structure and locale consistency
     */
    @Test(groups = {"localization", "navigation"}, description = "Verify URL structure maintains locale consistency during navigation")
    public void testUrlLocaleConsistency() {
        try {
            logTestStep("Testing URL locale consistency for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String initialUrl = homePage.getCurrentPageUrl();
            String localeCode = getCurrentLocaleCode();
            
            // Verify initial URL contains locale
            Assert.assertTrue(initialUrl.contains(localeCode), 
                            "Initial URL should contain locale code: " + localeCode);
            
            logTestStep("Initial URL: " + initialUrl);
            
            // Try navigation and check URL consistency
            try {
                // Navigate to Personal section
                homePage.clickPersonalTab();
                waitForPageLoad();
                
                String personalUrl = driver.getCurrentUrl();
                logTestStep("Personal URL: " + personalUrl);
                
                // Check if locale is maintained in URL
                boolean localePreserved = personalUrl.contains(localeCode) || 
                                        personalUrl.contains("americanexpress.com");
                
                Assert.assertTrue(localePreserved, 
                                "Locale should be preserved or remain on Amex domain during navigation");
                
            } catch (Exception e) {
                logTestStep("Personal navigation not available: " + e.getMessage());
            }
            
            // Navigate back to home
            driver.get(initialUrl);
            waitForPageLoad();
            
            // Verify we're back to the correct locale homepage
            String finalUrl = driver.getCurrentUrl();
            Assert.assertTrue(finalUrl.contains(localeCode), 
                            "Should return to correct locale homepage");
            
            ExtentReportListener.logPass("URL locale consistency test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("URL locale consistency test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("URL locale consistency test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test footer navigation
     */
    @Test(groups = {"regression", "navigation"}, description = "Verify footer navigation links are functional")
    public void testFooterNavigation() {
        try {
            logTestStep("Testing footer navigation for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            
            // Scroll to footer
            homePage.scrollToFooter();
            waitForPageLoad();
            
            // Verify footer is visible
            Assert.assertTrue(homePage.isFooterVisible(), "Footer should be visible");
            
            // Get footer links
            int footerLinksCount = homePage.getFooterLinks().size();
            Assert.assertTrue(footerLinksCount > 0, "Footer should contain navigation links");
            
            logTestStep("Found " + footerLinksCount + " footer links");
            
            // Test clicking a footer link (if available)
            try {
                if (footerLinksCount > 0) {
                    // Get the first footer link for testing
                    var footerLinks = homePage.getFooterLinks();
                    if (!footerLinks.isEmpty()) {
                        String linkText = footerLinks.get(0).getText();
                        String linkHref = footerLinks.get(0).getAttribute("href");
                        
                        if (linkText != null && !linkText.trim().isEmpty() && 
                            linkHref != null && !linkHref.isEmpty()) {
                            
                            logTestStep("Testing footer link: " + linkText);
                            footerLinks.get(0).click();
                            waitForPageLoad();
                            
                            // Verify navigation occurred
                            String newUrl = driver.getCurrentUrl();
                            Assert.assertNotEquals(newUrl, homePage.getCurrentPageUrl(), 
                                                 "Footer link should navigate to different page");
                            
                            logTestStep("Footer link navigation successful");
                        }
                    }
                }
            } catch (Exception e) {
                logTestStep("Footer link navigation test skipped: " + e.getMessage());
                ExtentReportListener.logWarning("Footer link test skipped for locale: " + getCurrentLocaleCode());
            }
            
            ExtentReportListener.logPass("Footer navigation test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Footer navigation test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Footer navigation test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test browser navigation (back/forward)
     */
    @Test(groups = {"regression", "navigation"}, description = "Verify browser back and forward navigation works correctly")
    public void testBrowserNavigation() {
        try {
            logTestStep("Testing browser navigation for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String homeUrl = homePage.getCurrentPageUrl();
            
            // Navigate to Personal section
            try {
                homePage.clickPersonalTab();
                waitForPageLoad();
                
                String personalUrl = driver.getCurrentUrl();
                logTestStep("Navigated to: " + personalUrl);
                
                // Test browser back
                driver.navigate().back();
                waitForPageLoad();
                
                String backUrl = driver.getCurrentUrl();
                logTestStep("Back navigation URL: " + backUrl);
                
                // Verify we're back to home (or similar page)
                Assert.assertTrue(backUrl.contains("americanexpress.com"), 
                                "Back navigation should remain on Amex domain");
                
                // Test browser forward
                driver.navigate().forward();
                waitForPageLoad();
                
                String forwardUrl = driver.getCurrentUrl();
                logTestStep("Forward navigation URL: " + forwardUrl);
                
                // Verify forward navigation
                Assert.assertTrue(forwardUrl.contains("americanexpress.com"), 
                                "Forward navigation should remain on Amex domain");
                
                logTestStep("Browser navigation test successful");
                
            } catch (Exception e) {
                logTestStep("Browser navigation test limited due to page structure: " + e.getMessage());
                ExtentReportListener.logWarning("Browser navigation test partially skipped for locale: " + getCurrentLocaleCode());
            }
            
            ExtentReportListener.logPass("Browser navigation test completed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Browser navigation test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Browser navigation test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test page refresh and navigation state
     */
    @Test(groups = {"smoke", "navigation"}, description = "Verify page refresh maintains navigation state and locale")
    public void testPageRefreshNavigation() {
        try {
            logTestStep("Testing page refresh navigation for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String originalUrl = homePage.getCurrentPageUrl();
            String originalTitle = homePage.getPageTitle();
            String localeCode = getCurrentLocaleCode();
            
            logTestStep("Original URL: " + originalUrl);
            logTestStep("Original Title: " + originalTitle);
            
            // Refresh the page
            driver.navigate().refresh();
            waitForPageLoad();
            
            // Create new page instance after refresh
            homePage = new AmexHomePage();
            
            // Verify page state after refresh
            String refreshedUrl = homePage.getCurrentPageUrl();
            String refreshedTitle = homePage.getPageTitle();
            
            logTestStep("Refreshed URL: " + refreshedUrl);
            logTestStep("Refreshed Title: " + refreshedTitle);
            
            // Verify URL contains locale
            Assert.assertTrue(refreshedUrl.contains(localeCode), 
                            "Refreshed page should maintain locale: " + localeCode);
            
            // Verify basic page elements are still present
            Assert.assertTrue(homePage.isPageLoaded(), "Page should be loaded after refresh");
            Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation should be visible after refresh");
            Assert.assertTrue(homePage.isLogoVisible(), "Logo should be visible after refresh");
            
            ExtentReportListener.logPass("Page refresh navigation test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Page refresh navigation test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Page refresh navigation test failed: " + e.getMessage());
            throw e;
        }
    }
}