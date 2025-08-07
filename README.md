# American Express Multi-Locale Automation Framework

A comprehensive Selenium Java TestNG-based automation framework designed to test the American Express website across multiple locales and cultures.

## Framework Overview

This framework provides:
- **Multi-locale support**: Test the same functionality across different locales (en-us, fr-fr, de-de, es-es, it-it, en-gb, ja-jp, en-au)
- **Parallel execution**: Run tests in parallel across different locales using TestNG
- **Page Object Model**: Clean and maintainable page object implementation
- **Comprehensive reporting**: ExtentReports with screenshots and detailed logging
- **Configuration management**: Centralized configuration for different environments
- **Data-driven testing**: JSON-based test data management for different locales

## Project Structure

```
├── src/
│   ├── main/java/com/automation/
│   │   ├── driver/           # WebDriver management with locale support
│   │   ├── listeners/        # TestNG listeners for reporting and retry logic
│   │   ├── pages/           # Page Object Model classes
│   │   └── utils/           # Utility classes for configuration and locale management
│   └── test/
│       ├── java/com/automation/
│       │   ├── base/        # Base test classes
│       │   └── tests/       # Test classes organized by functionality
│       └── resources/
│           ├── locales/     # Locale configuration files
│           ├── testdata/    # Test data for different locales
│           └── testng.xml   # TestNG configuration files
├── logs/                    # Application logs
├── test-output/            # Test reports and screenshots
├── pom.xml                 # Maven dependencies and configuration
└── README.md              # This file
```

## Key Features

### 1. Multi-Locale Support
- Support for 8 different locales with proper URL routing
- Locale-specific WebDriver configuration (language, timezone, currency)
- Automatic locale detection and validation

### 2. WebDriver Management
- **DriverManager**: Thread-safe WebDriver management
- Browser support: Chrome, Firefox, Edge, Safari
- Locale-specific browser configuration
- Automatic driver setup using WebDriverManager

### 3. Test Configuration
- **ConfigManager**: Centralized configuration management
- **LocaleManager**: Locale-specific settings and validation
- **TestDataManager**: JSON-based test data for different locales

### 4. Reporting & Logging
- **ExtentReports**: Rich HTML reports with screenshots
- **Log4j2**: Structured logging with different levels
- **TestNG listeners**: Automatic test lifecycle management
- Screenshot capture on test failures

### 5. Parallel Execution
- TestNG parallel execution across different locales
- Thread-safe design for concurrent test execution
- Configurable thread count for optimal performance

## Supported Locales

| Locale | Language | Country | Currency | Date Format |
|--------|----------|---------|----------|-------------|
| en-us  | English  | US      | USD ($)  | MM/dd/yyyy  |
| fr-fr  | French   | France  | EUR (€)  | dd/MM/yyyy  |
| de-de  | German   | Germany | EUR (€)  | dd.MM.yyyy  |
| es-es  | Spanish  | Spain   | EUR (€)  | dd/MM/yyyy  |
| it-it  | Italian  | Italy   | EUR (€)  | dd/MM/yyyy  |
| en-gb  | English  | UK      | GBP (£)  | dd/MM/yyyy  |
| ja-jp  | Japanese | Japan   | JPY (¥)  | yyyy/MM/dd  |
| en-au  | English  | Australia| AUD (A$) | dd/MM/yyyy  |

## Prerequisites

- **Java 11** or higher
- **Maven 3.6+**
- **Chrome/Firefox/Edge** browser installed
- **Internet connection** for WebDriverManager and website access

## Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd amex-locale-testing
```

### 2. Install Dependencies
```bash
mvn clean install
```

### 3. Configure Properties
Edit `src/test/resources/config.properties` if needed:
```properties
# Browser Configuration
browser=chrome
headless=false
maximize=true

# Wait Configuration
implicit.wait=10
explicit.wait=20
page.load.timeout=30

# Parallel Execution
parallel.execution=true
thread.count=3
```

## Running Tests

### 1. Run All Tests (All Locales)
```bash
mvn test
```

### 2. Run Smoke Tests Only
```bash
mvn test -DsuiteXmlFile=src/test/resources/testng-smoke.xml
```

### 3. Run Tests for Specific Locale
```bash
mvn test -Dlocale=fr-fr
```

### 4. Run Tests with Specific Browser
```bash
mvn test -Dbrowser=firefox
```

### 5. Run in Headless Mode
```bash
mvn test -Dheadless=true
```

### 6. Run with Custom Thread Count
```bash
mvn test -DthreadCount=5
```

## Test Categories

### Smoke Tests
- Basic homepage loading
- Navigation elements verification
- Logo and branding checks

### Regression Tests
- Full navigation testing
- Form functionality
- Search features
- Footer links

### Localization Tests
- URL structure validation
- Currency and date format verification
- Language-specific content validation
- Locale switching functionality

## Configuration Files

### TestNG Configuration (`testng.xml`)
```xml
<suite name="AmexMultiLocaleSuite" parallel="tests" thread-count="3">
    <test name="French_Locale_Tests">
        <parameter name="locale" value="fr-fr"/>
        <classes>
            <class name="com.automation.tests.HomePageTests"/>
            <class name="com.automation.tests.NavigationTests"/>
            <class name="com.automation.tests.LocalizationTests"/>
        </classes>
    </test>
    <!-- Additional locale tests... -->
</suite>
```

### Locale Configuration (`locales.json`)
```json
{
  "locales": [
    {
      "code": "fr-fr",
      "name": "Français (France)",
      "language": "fr",
      "country": "FR",
      "currency": "EUR",
      "dateFormat": "dd/MM/yyyy",
      "url": "https://www.americanexpress.com/fr-fr/",
      "timezone": "Europe/Paris"
    }
  ]
}
```

## Test Data Management

Test data is organized by locale in `testdata/locale-testdata.json`:

```json
{
  "testData": {
    "fr-fr": {
      "searchTerms": {
        "creditCard": "carte de crédit",
        "business": "entreprises"
      },
      "expectedTexts": {
        "navigation": ["Cartes", "Particuliers", "Entreprises"]
      }
    }
  }
}
```

## Page Object Model Example

```java
public class AmexHomePage extends BasePage {
    private static final By MAIN_LOGO = By.cssSelector(".dls-accent-white-01");
    private static final By NAVIGATION_MENU = By.cssSelector("nav[role='navigation']");
    
    public boolean isPageLoaded() {
        return isElementDisplayed(MAIN_LOGO) && isElementDisplayed(NAVIGATION_MENU);
    }
    
    public void clickPersonalTab() {
        clickElement(PERSONAL_TAB);
    }
}
```

## Test Example

```java
@Test(groups = {"smoke", "homepage"})
public void testHomePageLoads() {
    AmexHomePage homePage = new AmexHomePage();
    
    Assert.assertTrue(homePage.isPageLoaded(), "Homepage should be loaded");
    Assert.assertTrue(homePage.isLogoVisible(), "Logo should be visible");
    
    String currentUrl = homePage.getCurrentPageUrl();
    Assert.assertTrue(currentUrl.contains(getCurrentLocaleCode()), 
                     "URL should contain locale code");
}
```

## Reporting

### ExtentReports
- Rich HTML reports with test details
- Screenshots for failed tests
- Locale-specific categorization
- Browser and environment information

### Logs
- Structured logging with Log4j2
- Separate log files for different components
- Rolling file appenders for log management

### Report Location
- HTML reports: `test-output/reports/`
- Screenshots: `test-output/screenshots/`
- Logs: `logs/`

## Best Practices

### 1. Locale-Aware Testing
- Always use locale-specific test data
- Verify URL structure contains correct locale
- Check currency and date format expectations

### 2. Robust Element Identification
- Use multiple fallback selectors for different locales
- Implement language-agnostic element identification
- Handle dynamic content and overlays

### 3. Parallel Execution
- Design tests to be independent and stateless
- Use ThreadLocal for WebDriver management
- Avoid shared state between test methods

### 4. Error Handling
- Implement retry logic for flaky tests
- Capture screenshots on failures
- Log detailed error information

## Troubleshooting

### Common Issues

1. **WebDriver Not Found**
   - Ensure internet connection for WebDriverManager
   - Check browser installation

2. **Locale Not Supported**
   - Verify locale code in `locales.json`
   - Check URL accessibility for the locale

3. **Test Failures**
   - Check screenshots in `test-output/screenshots/`
   - Review logs in `logs/automation.log`
   - Verify element selectors for locale-specific changes

### Debug Mode
```bash
mvn test -Dlog.level=DEBUG -Dheadless=false
```

## Contributing

1. Follow the existing code structure and naming conventions
2. Add appropriate test documentation and comments
3. Update test data for new locales
4. Ensure all tests pass before submitting changes

## Framework Architecture

```
BaseTest (Setup/Teardown) 
    ↓
DriverManager (WebDriver Management)
    ↓
BasePage (Common Page Actions)
    ↓
Specific Page Objects (AmexHomePage)
    ↓
Test Classes (HomePageTests, NavigationTests)
```

## Future Enhancements

- API testing integration
- Mobile testing support
- Visual regression testing
- Performance testing capabilities
- CI/CD pipeline integration
- Database validation
- Email testing functionality

## License

This framework is created for educational and testing purposes for the American Express website automation across multiple locales.

---

For questions or support, please refer to the framework documentation or contact the automation team.