package com.automation.listeners;

import com.automation.driver.DriverManager;
import com.automation.utils.ConfigManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ExtentReports listener for generating detailed test reports
 */
public class ExtentReportListener implements ITestListener {
    private static final Logger logger = LogManager.getLogger(ExtentReportListener.class);
    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();
    private static final ConfigManager configManager = ConfigManager.getInstance();

    @Override
    public void onStart(org.testng.ITestContext context) {
        setupExtentReports();
        logger.info("ExtentReports initialized for test context: {}", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String className = result.getTestClass().getName();
        String locale = getCurrentLocale(result);
        
        ExtentTest test = extentReports.createTest(testName + " [" + locale + "]", 
                                                  "Test execution for " + className + " in locale: " + locale);
        
        // Add test categories
        test.assignCategory("Locale: " + locale);
        test.assignCategory("Class: " + className);
        
        // Add device/browser info
        test.assignDevice(configManager.getBrowser());
        
        extentTestThreadLocal.set(test);
        
        test.info("Test started: " + testName);
        test.info("Locale: " + locale);
        test.info("Browser: " + configManager.getBrowser());
        
        logger.info("Test started: {} for locale: {}", testName, locale);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = extentTestThreadLocal.get();
        if (test != null) {
            test.log(Status.PASS, MarkupHelper.createLabel("Test PASSED", ExtentColor.GREEN));
            test.pass("Test execution completed successfully");
            
            // Add screenshot for passed tests if configured
            addScreenshot(test, "Test Passed");
        }
        logger.info("Test passed: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = extentTestThreadLocal.get();
        if (test != null) {
            test.log(Status.FAIL, MarkupHelper.createLabel("Test FAILED", ExtentColor.RED));
            test.fail("Test execution failed");
            test.fail(result.getThrowable());
            
            // Add screenshot for failed tests
            addScreenshot(test, "Test Failed");
        }
        logger.error("Test failed: {}", result.getMethod().getMethodName(), result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = extentTestThreadLocal.get();
        if (test != null) {
            test.log(Status.SKIP, MarkupHelper.createLabel("Test SKIPPED", ExtentColor.ORANGE));
            test.skip("Test execution skipped");
            test.skip(result.getThrowable());
        }
        logger.warn("Test skipped: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(org.testng.ITestContext context) {
        if (extentReports != null) {
            extentReports.flush();
            logger.info("ExtentReports flushed for test context: {}", context.getName());
        }
    }

    /**
     * Setup ExtentReports configuration
     */
    private void setupExtentReports() {
        if (extentReports == null) {
            String reportPath = getReportPath();
            
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setDocumentTitle("American Express Multi-Locale Test Report");
            sparkReporter.config().setReportName(configManager.getReportTitle());
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
            
            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            
            // Add system information
            extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
            extentReports.setSystemInfo("Browser", configManager.getBrowser());
            extentReports.setSystemInfo("Environment", "Test");
            extentReports.setSystemInfo("Base URL Pattern", configManager.getBaseUrlPattern());
            
            logger.info("ExtentReports setup completed. Report will be generated at: {}", reportPath);
        }
    }

    /**
     * Add screenshot to the test report
     */
    private void addScreenshot(ExtentTest test, String description) {
        try {
            if (DriverManager.isDriverInitialized()) {
                WebDriver driver = DriverManager.getDriver();
                String screenshotPath = takeScreenshot(driver, test.getModel().getName());
                if (screenshotPath != null) {
                    test.addScreenCaptureFromPath(screenshotPath, description);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to add screenshot to report", e);
            test.warning("Failed to capture screenshot: " + e.getMessage());
        }
    }

    /**
     * Take screenshot and save to file
     */
    private String takeScreenshot(WebDriver driver, String testName) {
        try {
            TakesScreenshot takesScreenshot = (TakesScreenshot) driver;
            byte[] screenshot = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            
            String screenshotDir = configManager.getScreenshotPath();
            createDirectoryIfNotExists(screenshotDir);
            
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = screenshotDir + File.separator + fileName;
            
            Files.write(Paths.get(filePath), screenshot);
            
            logger.info("Screenshot saved: {}", filePath);
            return filePath;
            
        } catch (IOException e) {
            logger.error("Failed to save screenshot", e);
            return null;
        }
    }

    /**
     * Get current locale from test result
     */
    private String getCurrentLocale(ITestResult result) {
        try {
            if (DriverManager.isDriverInitialized()) {
                return DriverManager.getCurrentLocale();
            }
        } catch (Exception e) {
            // Fallback to parameter if driver not initialized
        }
        
        // Try to get locale from test parameters
        String locale = result.getTestContext().getCurrentXmlTest().getParameter("locale");
        return locale != null ? locale : configManager.getDefaultLocale();
    }

    /**
     * Generate report file path
     */
    private String getReportPath() {
        String reportDir = configManager.getReportPath();
        createDirectoryIfNotExists(reportDir);
        
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = "AmexLocaleTestReport_" + timestamp + ".html";
        
        return reportDir + File.separator + fileName;
    }

    /**
     * Create directory if it doesn't exist
     */
    private void createDirectoryIfNotExists(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (created) {
                logger.info("Directory created: {}", directoryPath);
            } else {
                logger.error("Failed to create directory: {}", directoryPath);
            }
        }
    }

    /**
     * Get current ExtentTest instance
     */
    public static ExtentTest getCurrentTest() {
        return extentTestThreadLocal.get();
    }

    /**
     * Log info message to current test
     */
    public static void logInfo(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.info(message);
        }
    }

    /**
     * Log pass message to current test
     */
    public static void logPass(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.pass(message);
        }
    }

    /**
     * Log fail message to current test
     */
    public static void logFail(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.fail(message);
        }
    }

    /**
     * Log warning message to current test
     */
    public static void logWarning(String message) {
        ExtentTest test = getCurrentTest();
        if (test != null) {
            test.warning(message);
        }
    }
}