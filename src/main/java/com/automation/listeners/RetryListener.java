package com.automation.listeners;

import com.automation.utils.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer for failed tests
 */
public class RetryListener implements IRetryAnalyzer {
    private static final Logger logger = LogManager.getLogger(RetryListener.class);
    private static final ConfigManager configManager = ConfigManager.getInstance();
    private int retryCount = 0;
    private final int maxRetryCount;

    public RetryListener() {
        this.maxRetryCount = configManager.getRetryCount();
    }

    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < maxRetryCount) {
            retryCount++;
            String testName = result.getMethod().getMethodName();
            logger.warn("Retrying test: {} (Attempt {}/{})", testName, retryCount, maxRetryCount);
            logger.warn("Retry reason: ", result.getThrowable());
            return true;
        }
        logger.error("Test failed after {} retry attempts: {}", maxRetryCount, result.getMethod().getMethodName());
        return false;
    }

    /**
     * Reset retry count for new test
     */
    public void resetRetryCount() {
        retryCount = 0;
    }

    /**
     * Get current retry count
     */
    public int getRetryCount() {
        return retryCount;
    }

    /**
     * Get max retry count
     */
    public int getMaxRetryCount() {
        return maxRetryCount;
    }
}