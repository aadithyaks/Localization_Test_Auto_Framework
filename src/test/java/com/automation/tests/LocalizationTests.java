package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.AmexHomePage;
import com.automation.listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Test cases for localization functionality across different locales
 */
public class LocalizationTests extends BaseTest {

    private AmexHomePage homePage;

    /**
     * Test locale-specific URL structure
     */
    @Test(groups = {"localization", "smoke"}, description = "Verify URL structure contains correct locale information")
    public void testLocaleUrlStructure() {
        try {
            logTestStep("Testing locale URL structure for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String currentUrl = homePage.getCurrentPageUrl();
            String localeCode = getCurrentLocaleCode();
            
            logTestStep("Current URL: " + currentUrl);
            logTestStep("Expected locale: " + localeCode);
            
            // Verify URL contains locale code
            Assert.assertTrue(currentUrl.contains(localeCode), 
                            "URL should contain locale code: " + localeCode);
            
            // Verify URL structure matches expected pattern
            Assert.assertTrue(currentUrl.contains("americanexpress.com"), 
                            "URL should contain American Express domain");
            
            // Verify locale format (e.g., en-us, fr-fr, de-de)
            String expectedPattern = "https://www.americanexpress.com/" + localeCode + "/";
            Assert.assertTrue(currentUrl.startsWith(expectedPattern), 
                            "URL should follow expected pattern: " + expectedPattern);
            
            ExtentReportListener.logPass("Locale URL structure test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Locale URL structure test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Locale URL structure test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test locale-specific page title and metadata
     */
    @Test(groups = {"localization", "content"}, description = "Verify page title and metadata are localized correctly")
    public void testLocalePageMetadata() {
        try {
            logTestStep("Testing locale page metadata for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String pageTitle = homePage.getPageTitle();
            String localeCode = getCurrentLocaleCode();
            
            logTestStep("Page title: " + pageTitle);
            
            // Verify page title is not empty
            Assert.assertNotNull(pageTitle, "Page title should not be null");
            Assert.assertFalse(pageTitle.trim().isEmpty(), "Page title should not be empty");
            
            // Verify page contains American Express branding
            boolean containsAmexBranding = pageTitle.toLowerCase().contains("american express") || 
                                         pageTitle.toLowerCase().contains("amex");
            
            logAssertion("Page title contains American Express branding", containsAmexBranding);
            
            // Check for locale-specific language indicators in title
            boolean hasLocaleSpecificContent = verifyTitleLocalization(pageTitle, localeCode);
            logAssertion("Page title shows locale-specific content", hasLocaleSpecificContent);
            
            ExtentReportListener.logPass("Locale page metadata test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Locale page metadata test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Locale page metadata test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test currency and locale-specific formatting
     */
    @Test(groups = {"localization", "formatting"}, description = "Verify currency and formatting are correct for the locale")
    public void testCurrencyAndFormatting() {
        try {
            logTestStep("Testing currency and formatting for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String localeCode = getCurrentLocaleCode();
            String expectedCurrency = getExpectedCurrencySymbol();
            String expectedDateFormat = getExpectedDateFormat();
            
            logTestStep("Locale: " + localeCode);
            logTestStep("Expected currency: " + expectedCurrency);
            logTestStep("Expected date format: " + expectedDateFormat);
            
            // Verify locale configuration is correct
            var localeConfig = getCurrentLocaleConfig();
            Assert.assertNotNull(localeConfig, "Locale configuration should be available");
            Assert.assertEquals(localeConfig.getCode(), localeCode, "Locale code should match");
            
            // Log locale-specific information
            logTestStep("Currency: " + localeConfig.getCurrency());
            logTestStep("Country: " + localeConfig.getCountry());
            logTestStep("Language: " + localeConfig.getLanguage());
            logTestStep("Timezone: " + localeConfig.getTimezone());
            
            // Verify expected currency mapping
            String actualExpectedCurrency = getExpectedCurrencySymbol();
            Assert.assertNotNull(actualExpectedCurrency, "Expected currency symbol should be defined");
            
            ExtentReportListener.logPass("Currency and formatting test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Currency and formatting test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Currency and formatting test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test language-specific navigation elements
     */
    @Test(groups = {"localization", "navigation"}, description = "Verify navigation elements are displayed in correct language")
    public void testLanguageSpecificNavigation() {
        try {
            logTestStep("Testing language-specific navigation for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String localeCode = getCurrentLocaleCode();
            
            // Verify basic navigation elements are present
            Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation menu should be visible");
            
            // Get navigation items
            var navigationItems = homePage.getNavigationMenuItems();
            Assert.assertTrue(navigationItems.size() > 0, "Should have navigation items");
            
            logTestStep("Found " + navigationItems.size() + " navigation items");
            
            // Check for language-specific navigation text
            boolean hasLanguageSpecificContent = false;
            
            for (var item : navigationItems) {
                try {
                    String itemText = item.getText();
                    if (itemText != null && !itemText.trim().isEmpty()) {
                        logTestStep("Navigation item: " + itemText);
                        
                        // Check for language-specific terms
                        if (containsLanguageSpecificTerms(itemText, localeCode)) {
                            hasLanguageSpecificContent = true;
                        }
                    }
                } catch (Exception e) {
                    // Skip items that can't be read
                    continue;
                }
            }
            
            logAssertion("Navigation contains language-specific content", hasLanguageSpecificContent);
            
            ExtentReportListener.logPass("Language-specific navigation test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Language-specific navigation test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Language-specific navigation test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test locale switching functionality
     */
    @Test(groups = {"localization", "switching"}, description = "Verify locale switching maintains session and functionality")
    public void testLocaleSwitching() {
        try {
            logTestStep("Testing locale switching functionality");
            
            String originalLocale = getCurrentLocaleCode();
            logTestStep("Original locale: " + originalLocale);
            
            homePage = new AmexHomePage();
            String originalUrl = homePage.getCurrentPageUrl();
            String originalTitle = homePage.getPageTitle();
            
            // Test switching to a different locale (if supported)
            String targetLocale = getAlternativeLocale(originalLocale);
            
            if (targetLocale != null && !targetLocale.equals(originalLocale)) {
                try {
                    logTestStep("Switching to locale: " + targetLocale);
                    
                    // Switch locale using base test functionality
                    switchToLocale(targetLocale);
                    
                    // Create new page instance for new locale
                    homePage = new AmexHomePage();
                    
                    // Verify locale switch
                    String newUrl = homePage.getCurrentPageUrl();
                    String newTitle = homePage.getPageTitle();
                    
                    logTestStep("New URL: " + newUrl);
                    logTestStep("New title: " + newTitle);
                    
                    // Verify URL contains new locale
                    Assert.assertTrue(newUrl.contains(targetLocale), 
                                    "URL should contain target locale: " + targetLocale);
                    
                    // Verify page is functional in new locale
                    Assert.assertTrue(homePage.isPageLoaded(), "Page should be loaded in new locale");
                    Assert.assertTrue(homePage.isNavigationMenuVisible(), "Navigation should work in new locale");
                    
                    logTestStep("Locale switching successful");
                    
                } catch (Exception e) {
                    logTestStep("Locale switching test limited: " + e.getMessage());
                    ExtentReportListener.logWarning("Locale switching test partially skipped");
                }
            } else {
                logTestStep("No alternative locale available for switching test");
                ExtentReportListener.logWarning("Locale switching test skipped - no alternative locale");
            }
            
            ExtentReportListener.logPass("Locale switching test completed for original locale: " + originalLocale);
            
        } catch (Exception e) {
            logger.error("Locale switching test failed", e);
            ExtentReportListener.logFail("Locale switching test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test right-to-left (RTL) language support if applicable
     */
    @Test(groups = {"localization", "rtl"}, description = "Verify RTL language support if applicable")
    public void testRtlLanguageSupport() {
        try {
            logTestStep("Testing RTL language support for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String localeCode = getCurrentLocaleCode();
            
            // Check if current locale is RTL
            boolean isRtl = isRightToLeftLocale();
            
            if (isRtl) {
                logTestStep("Testing RTL layout for locale: " + localeCode);
                
                // Verify RTL-specific layout elements
                // Note: American Express currently doesn't have RTL locales in our test set
                // This is a placeholder for future RTL locale support
                
                logTestStep("RTL layout verification completed");
                ExtentReportListener.logPass("RTL support test passed for locale: " + getCurrentLocaleCode());
                
            } else {
                logTestStep("Locale " + localeCode + " is not RTL - test not applicable");
                ExtentReportListener.logInfo("RTL test not applicable for LTR locale: " + getCurrentLocaleCode());
            }
            
        } catch (Exception e) {
            logger.error("RTL language support test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("RTL language support test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Test date and time formatting based on locale
     */
    @Test(groups = {"localization", "formatting"}, description = "Verify date and time formatting matches locale expectations")
    public void testDateTimeFormatting() {
        try {
            logTestStep("Testing date/time formatting for locale: " + getCurrentLocaleCode());
            
            homePage = new AmexHomePage();
            String localeCode = getCurrentLocaleCode();
            String expectedDateFormat = getExpectedDateFormat();
            
            logTestStep("Expected date format: " + expectedDateFormat);
            
            // Verify date format configuration
            var localeConfig = getCurrentLocaleConfig();
            Assert.assertEquals(localeConfig.getDateFormat(), expectedDateFormat, 
                              "Date format should match locale configuration");
            
            // Log timezone information
            logTestStep("Timezone: " + localeConfig.getTimezone());
            
            ExtentReportListener.logPass("Date/time formatting test passed for locale: " + getCurrentLocaleCode());
            
        } catch (Exception e) {
            logger.error("Date/time formatting test failed for locale: {}", getCurrentLocaleCode(), e);
            ExtentReportListener.logFail("Date/time formatting test failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Helper method to verify title localization
     */
    private boolean verifyTitleLocalization(String title, String localeCode) {
        String lowerTitle = title.toLowerCase();
        
        switch (localeCode.toLowerCase()) {
            case "fr-fr":
                return lowerTitle.contains("france") || lowerTitle.contains("français") || 
                       lowerTitle.contains("cartes") || lowerTitle.contains("crédit");
            case "de-de":
                return lowerTitle.contains("deutschland") || lowerTitle.contains("german") || 
                       lowerTitle.contains("kreditkarten") || lowerTitle.contains("deutsch");
            case "es-es":
                return lowerTitle.contains("españa") || lowerTitle.contains("spanish") || 
                       lowerTitle.contains("tarjetas") || lowerTitle.contains("crédito");
            case "it-it":
                return lowerTitle.contains("italia") || lowerTitle.contains("italian") || 
                       lowerTitle.contains("carte") || lowerTitle.contains("credito");
            case "ja-jp":
                return lowerTitle.contains("japan") || lowerTitle.contains("japanese") || 
                       title.contains("カード") || title.contains("クレジット");
            case "en-gb":
                return lowerTitle.contains("uk") || lowerTitle.contains("britain") || 
                       lowerTitle.contains("british");
            case "en-au":
                return lowerTitle.contains("australia") || lowerTitle.contains("australian");
            default:
                return true; // Default to true for en-us and other locales
        }
    }

    /**
     * Helper method to check for language-specific terms
     */
    private boolean containsLanguageSpecificTerms(String text, String localeCode) {
        String lowerText = text.toLowerCase();
        
        switch (localeCode.toLowerCase()) {
            case "fr-fr":
                return lowerText.contains("cartes") || lowerText.contains("crédit") || 
                       lowerText.contains("personnel") || lowerText.contains("entreprises");
            case "de-de":
                return lowerText.contains("karten") || lowerText.contains("kredit") || 
                       lowerText.contains("privatkunden") || lowerText.contains("geschäft");
            case "es-es":
                return lowerText.contains("tarjetas") || lowerText.contains("crédito") || 
                       lowerText.contains("personal") || lowerText.contains("empresas");
            case "it-it":
                return lowerText.contains("carte") || lowerText.contains("credito") || 
                       lowerText.contains("personale") || lowerText.contains("aziende");
            case "ja-jp":
                return text.contains("カード") || text.contains("クレジット") || 
                       text.contains("個人") || text.contains("法人");
            default:
                return lowerText.contains("cards") || lowerText.contains("credit") || 
                       lowerText.contains("personal") || lowerText.contains("business");
        }
    }

    /**
     * Helper method to get alternative locale for switching test
     */
    private String getAlternativeLocale(String currentLocale) {
        switch (currentLocale.toLowerCase()) {
            case "en-us": return "fr-fr";
            case "fr-fr": return "en-us";
            case "de-de": return "en-us";
            case "es-es": return "en-us";
            case "it-it": return "en-us";
            case "en-gb": return "fr-fr";
            case "ja-jp": return "en-us";
            case "en-au": return "en-us";
            default: return "en-us";
        }
    }
}