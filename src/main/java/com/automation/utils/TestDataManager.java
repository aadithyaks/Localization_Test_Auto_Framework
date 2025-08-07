package com.automation.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Utility class for managing test data across different locales
 */
public class TestDataManager {
    private static final Logger logger = LogManager.getLogger(TestDataManager.class);
    private static TestDataManager instance;
    private Map<String, Object> testData;

    private TestDataManager() {
        loadTestData();
    }

    public static TestDataManager getInstance() {
        if (instance == null) {
            synchronized (TestDataManager.class) {
                if (instance == null) {
                    instance = new TestDataManager();
                }
            }
        }
        return instance;
    }

    /**
     * Load test data from JSON file
     */
    private void loadTestData() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream inputStream = getClass().getClassLoader().getResourceAsStream("testdata/locale-testdata.json");
            if (inputStream == null) {
                throw new RuntimeException("Test data file not found");
            }
            
            testData = mapper.readValue(inputStream, new TypeReference<Map<String, Object>>() {});
            logger.info("Test data loaded successfully");
        } catch (IOException e) {
            logger.error("Failed to load test data", e);
            throw new RuntimeException("Failed to load test data", e);
        }
    }

    /**
     * Get test data for specific locale
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getLocaleTestData(String localeCode) {
        Map<String, Object> testDataMap = (Map<String, Object>) testData.get("testData");
        if (testDataMap == null) {
            throw new RuntimeException("Test data map not found");
        }
        
        Map<String, Object> localeData = (Map<String, Object>) testDataMap.get(localeCode);
        if (localeData == null) {
            logger.warn("Test data not found for locale: {}, using default en-us", localeCode);
            localeData = (Map<String, Object>) testDataMap.get("en-us");
        }
        
        return localeData;
    }

    /**
     * Get search terms for specific locale
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> getSearchTerms(String localeCode) {
        Map<String, Object> localeData = getLocaleTestData(localeCode);
        return (Map<String, String>) localeData.get("searchTerms");
    }

    /**
     * Get specific search term for locale
     */
    public String getSearchTerm(String localeCode, String termKey) {
        Map<String, String> searchTerms = getSearchTerms(localeCode);
        return searchTerms.getOrDefault(termKey, "");
    }

    /**
     * Get expected texts for specific locale
     */
    @SuppressWarnings("unchecked")
    public Map<String, List<String>> getExpectedTexts(String localeCode) {
        Map<String, Object> localeData = getLocaleTestData(localeCode);
        return (Map<String, List<String>>) localeData.get("expectedTexts");
    }

    /**
     * Get navigation texts for locale
     */
    public List<String> getNavigationTexts(String localeCode) {
        Map<String, List<String>> expectedTexts = getExpectedTexts(localeCode);
        return expectedTexts.getOrDefault("navigation", List.of());
    }

    /**
     * Get page title texts for locale
     */
    public List<String> getPageTitleTexts(String localeCode) {
        Map<String, List<String>> expectedTexts = getExpectedTexts(localeCode);
        return expectedTexts.getOrDefault("pageTitle", List.of());
    }

    /**
     * Get button texts for locale
     */
    public List<String> getButtonTexts(String localeCode) {
        Map<String, List<String>> expectedTexts = getExpectedTexts(localeCode);
        return expectedTexts.getOrDefault("buttons", List.of());
    }

    /**
     * Get currency information for locale
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> getCurrencyInfo(String localeCode) {
        Map<String, Object> localeData = getLocaleTestData(localeCode);
        return (Map<String, String>) localeData.get("currency");
    }

    /**
     * Get currency symbol for locale
     */
    public String getCurrencySymbol(String localeCode) {
        Map<String, String> currencyInfo = getCurrencyInfo(localeCode);
        return currencyInfo.getOrDefault("symbol", "$");
    }

    /**
     * Get currency code for locale
     */
    public String getCurrencyCode(String localeCode) {
        Map<String, String> currencyInfo = getCurrencyInfo(localeCode);
        return currencyInfo.getOrDefault("code", "USD");
    }

    /**
     * Get currency format for locale
     */
    public String getCurrencyFormat(String localeCode) {
        Map<String, String> currencyInfo = getCurrencyInfo(localeCode);
        return currencyInfo.getOrDefault("format", "$#,##0.00");
    }

    /**
     * Get date format for locale
     */
    public String getDateFormat(String localeCode) {
        Map<String, Object> localeData = getLocaleTestData(localeCode);
        return (String) localeData.getOrDefault("dateFormat", "MM/dd/yyyy");
    }

    /**
     * Get phone format for locale
     */
    public String getPhoneFormat(String localeCode) {
        Map<String, Object> localeData = getLocaleTestData(localeCode);
        return (String) localeData.getOrDefault("phoneFormat", "(###) ###-####");
    }

    /**
     * Get common test data
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getCommonTestData() {
        return (Map<String, Object>) testData.get("commonTestData");
    }

    /**
     * Get valid email formats
     */
    @SuppressWarnings("unchecked")
    public List<String> getValidEmailFormats() {
        Map<String, Object> commonData = getCommonTestData();
        return (List<String>) commonData.getOrDefault("validEmailFormats", List.of());
    }

    /**
     * Get invalid email formats
     */
    @SuppressWarnings("unchecked")
    public List<String> getInvalidEmailFormats() {
        Map<String, Object> commonData = getCommonTestData();
        return (List<String>) commonData.getOrDefault("invalidEmailFormats", List.of());
    }

    /**
     * Get valid phone numbers for locale
     */
    @SuppressWarnings("unchecked")
    public List<String> getValidPhoneNumbers(String localeCode) {
        Map<String, Object> commonData = getCommonTestData();
        Map<String, List<String>> phoneNumbers = (Map<String, List<String>>) commonData.get("validPhoneNumbers");
        return phoneNumbers.getOrDefault(localeCode, List.of());
    }

    /**
     * Get test card numbers
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> getTestCardNumbers() {
        Map<String, Object> commonData = getCommonTestData();
        return (Map<String, String>) commonData.getOrDefault("testCardNumbers", Map.of());
    }

    /**
     * Get test postal codes for locale
     */
    @SuppressWarnings("unchecked")
    public List<String> getTestPostalCodes(String localeCode) {
        Map<String, Object> commonData = getCommonTestData();
        Map<String, List<String>> postalCodes = (Map<String, List<String>>) commonData.get("testPostalCodes");
        return postalCodes.getOrDefault(localeCode, List.of());
    }

    /**
     * Get page URLs for locale
     */
    @SuppressWarnings("unchecked")
    public Map<String, String> getPageUrls(String localeCode) {
        Map<String, Object> pageUrls = (Map<String, Object>) testData.get("pageUrls");
        return (Map<String, String>) pageUrls.getOrDefault(localeCode, Map.of());
    }

    /**
     * Get home URL for locale
     */
    public String getHomeUrl(String localeCode) {
        Map<String, String> urls = getPageUrls(localeCode);
        return urls.getOrDefault("home", "https://www.americanexpress.com/en-us/");
    }

    /**
     * Get personal cards URL for locale
     */
    public String getPersonalUrl(String localeCode) {
        Map<String, String> urls = getPageUrls(localeCode);
        return urls.getOrDefault("personal", "https://www.americanexpress.com/en-us/credit-cards/");
    }

    /**
     * Get business cards URL for locale
     */
    public String getBusinessUrl(String localeCode) {
        Map<String, String> urls = getPageUrls(localeCode);
        return urls.getOrDefault("business", "https://www.americanexpress.com/en-us/business/");
    }

    /**
     * Check if text contains any expected navigation terms for locale
     */
    public boolean containsNavigationTerms(String text, String localeCode) {
        List<String> navigationTexts = getNavigationTexts(localeCode);
        String lowerText = text.toLowerCase();
        
        return navigationTexts.stream()
                .anyMatch(term -> lowerText.contains(term.toLowerCase()));
    }

    /**
     * Check if text contains any expected page title terms for locale
     */
    public boolean containsPageTitleTerms(String text, String localeCode) {
        List<String> titleTexts = getPageTitleTexts(localeCode);
        String lowerText = text.toLowerCase();
        
        return titleTexts.stream()
                .anyMatch(term -> lowerText.contains(term.toLowerCase()));
    }

    /**
     * Check if text contains any expected button terms for locale
     */
    public boolean containsButtonTerms(String text, String localeCode) {
        List<String> buttonTexts = getButtonTexts(localeCode);
        String lowerText = text.toLowerCase();
        
        return buttonTexts.stream()
                .anyMatch(term -> lowerText.contains(term.toLowerCase()));
    }

    /**
     * Get random valid email
     */
    public String getRandomValidEmail() {
        List<String> validEmails = getValidEmailFormats();
        if (validEmails.isEmpty()) {
            return "test@example.com";
        }
        int randomIndex = (int) (Math.random() * validEmails.size());
        return validEmails.get(randomIndex);
    }

    /**
     * Get random invalid email
     */
    public String getRandomInvalidEmail() {
        List<String> invalidEmails = getInvalidEmailFormats();
        if (invalidEmails.isEmpty()) {
            return "invalid-email";
        }
        int randomIndex = (int) (Math.random() * invalidEmails.size());
        return invalidEmails.get(randomIndex);
    }

    /**
     * Get random valid phone number for locale
     */
    public String getRandomValidPhoneNumber(String localeCode) {
        List<String> phoneNumbers = getValidPhoneNumbers(localeCode);
        if (phoneNumbers.isEmpty()) {
            return "555-123-4567";
        }
        int randomIndex = (int) (Math.random() * phoneNumbers.size());
        return phoneNumbers.get(randomIndex);
    }

    /**
     * Get random postal code for locale
     */
    public String getRandomPostalCode(String localeCode) {
        List<String> postalCodes = getTestPostalCodes(localeCode);
        if (postalCodes.isEmpty()) {
            return "12345";
        }
        int randomIndex = (int) (Math.random() * postalCodes.size());
        return postalCodes.get(randomIndex);
    }

    /**
     * Get test credit card number by type
     */
    public String getTestCardNumber(String cardType) {
        Map<String, String> cardNumbers = getTestCardNumbers();
        return cardNumbers.getOrDefault(cardType.toLowerCase(), "4111111111111111");
    }

    /**
     * Check if locale is supported in test data
     */
    @SuppressWarnings("unchecked")
    public boolean isLocaleSupported(String localeCode) {
        Map<String, Object> testDataMap = (Map<String, Object>) testData.get("testData");
        return testDataMap != null && testDataMap.containsKey(localeCode);
    }

    /**
     * Get all supported locales from test data
     */
    @SuppressWarnings("unchecked")
    public List<String> getSupportedLocales() {
        Map<String, Object> testDataMap = (Map<String, Object>) testData.get("testData");
        if (testDataMap == null) {
            return List.of();
        }
        return List.copyOf(testDataMap.keySet());
    }

    /**
     * Validate test data structure
     */
    public boolean validateTestData() {
        try {
            // Check if main sections exist
            if (!testData.containsKey("testData") || 
                !testData.containsKey("commonTestData") || 
                !testData.containsKey("pageUrls")) {
                logger.error("Missing required test data sections");
                return false;
            }
            
            // Validate locale data structure
            @SuppressWarnings("unchecked")
            Map<String, Object> testDataMap = (Map<String, Object>) testData.get("testData");
            
            for (String locale : testDataMap.keySet()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> localeData = (Map<String, Object>) testDataMap.get(locale);
                
                if (!localeData.containsKey("searchTerms") || 
                    !localeData.containsKey("expectedTexts") || 
                    !localeData.containsKey("currency")) {
                    logger.error("Missing required data for locale: {}", locale);
                    return false;
                }
            }
            
            logger.info("Test data validation successful");
            return true;
            
        } catch (Exception e) {
            logger.error("Test data validation failed", e);
            return false;
        }
    }
}