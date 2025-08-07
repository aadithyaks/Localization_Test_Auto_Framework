package com.automation.listeners;

import com.automation.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Basic test listener for logging test events
 */
public class TestListener implements ITestListener {
    private static final Logger logger = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String className = result.getTestClass().getName();
        logger.info("=== Starting Test: {} in Class: {} ===", testName, className);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration = result.getEndMillis() - result.getStartMillis();
        logger.info("=== Test PASSED: {} (Duration: {}ms) ===", testName, duration);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        long duration = result.getEndMillis() - result.getStartMillis();
        logger.error("=== Test FAILED: {} (Duration: {}ms) ===", testName, duration);
        logger.error("Failure reason: ", result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        logger.warn("=== Test SKIPPED: {} ===", testName);
        if (result.getThrowable() != null) {
            logger.warn("Skip reason: ", result.getThrowable());
        }
    }

    @Override
    public void onStart(org.testng.ITestContext context) {
        logger.info("=== Starting Test Suite: {} ===", context.getName());
        logger.info("Total tests to run: {}", context.getAllTestMethods().length);
    }

    @Override
    public void onFinish(org.testng.ITestContext context) {
        logger.info("=== Finished Test Suite: {} ===", context.getName());
        logger.info("Tests passed: {}", context.getPassedTests().size());
        logger.info("Tests failed: {}", context.getFailedTests().size());
        logger.info("Tests skipped: {}", context.getSkippedTests().size());
    }
}