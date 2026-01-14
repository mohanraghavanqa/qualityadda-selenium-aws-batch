package com.qualityadda.automation.listeners;

import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.utils.SeleniumUtils;
import lombok.extern.slf4j.Slf4j;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG Listener - Handles test events for logging and screenshots.
 */
@Slf4j
public class TestListener implements ITestListener {
    
    private final ConfigManager config = ConfigManager.getInstance();
    
    @Override
    public void onStart(ITestContext context) {
        log.info("========================================");
        log.info("Starting Test Suite: {}", context.getName());
        log.info("========================================");
    }
    
    @Override
    public void onFinish(ITestContext context) {
        log.info("========================================");
        log.info("Test Suite Completed: {}", context.getName());
        log.info("Passed: {}", context.getPassedTests().size());
        log.info("Failed: {}", context.getFailedTests().size());
        log.info("Skipped: {}", context.getSkippedTests().size());
        log.info("========================================");
    }
    
    @Override
    public void onTestStart(ITestResult result) {
        log.info("----------------------------------------");
        log.info("Starting Test: {}", result.getMethod().getMethodName());
        log.info("Description: {}", result.getMethod().getDescription());
        log.info("----------------------------------------");
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✓ Test PASSED: {}", result.getMethod().getMethodName());
        log.info("Duration: {} ms", result.getEndMillis() - result.getStartMillis());
        
        if (config.takeScreenshotOnSuccess()) {
            takeScreenshot(result, "PASSED");
        }
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        log.error("✗ Test FAILED: {}", result.getMethod().getMethodName());
        log.error("Error: {}", result.getThrowable().getMessage());
        
        if (config.takeScreenshotOnFailure()) {
            takeScreenshot(result, "FAILED");
        }
    }
    
    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⊘ Test SKIPPED: {}", result.getMethod().getMethodName());
        if (result.getThrowable() != null) {
            log.warn("Reason: {}", result.getThrowable().getMessage());
        }
    }
    
    private void takeScreenshot(ITestResult result, String status) {
        try {
            String screenshotName = result.getMethod().getMethodName() + "_" + status;
            String path = SeleniumUtils.takeScreenshot(screenshotName);
            log.info("Screenshot saved: {}", path);
        } catch (Exception e) {
            log.warn("Failed to take screenshot: {}", e.getMessage());
        }
    }
}
