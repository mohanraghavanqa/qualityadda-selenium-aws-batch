package com.qualityadda.automation.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.qualityadda.automation.config.ConfigManager;
import lombok.extern.slf4j.Slf4j;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Extent Report Listener - Generates beautiful HTML test reports.
 */
@Slf4j
public class ExtentReportListener implements ITestListener {
    
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    private final ConfigManager config = ConfigManager.getInstance();
    
    @Override
    public void onStart(ITestContext context) {
        // Create reports directory
        String reportDir = config.getReportDirectory();
        new File(reportDir).mkdirs();
        
        // Generate report filename with timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String reportPath = reportDir + File.separator + config.getReportName() + "_" + timestamp + ".html";
        
        // Initialize Extent Reports
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle(config.getReportTitle());
        sparkReporter.config().setReportName(config.getReportName());
        sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");
        
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Application", config.getAppName());
        extent.setSystemInfo("URL", config.getAppUrl());
        extent.setSystemInfo("Browser", config.getBrowserType());
        extent.setSystemInfo("AWS Region", config.getAwsRegion());
        extent.setSystemInfo("Batch Job Queue", config.getBatchJobQueue());
        extent.setSystemInfo("Batch Job Definition", config.getBatchJobDefinition());
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        
        log.info("Extent Report initialized: {}", reportPath);
    }
    
    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
        log.info("Extent Report generated successfully");
    }
    
    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        
        ExtentTest extentTest = extent.createTest(testName, description);
        test.set(extentTest);
        
        extentTest.info("Test Started: " + testName);
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        test.get().log(Status.PASS, "Test Passed: " + result.getMethod().getMethodName());
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        test.get().log(Status.FAIL, "Test Failed: " + result.getMethod().getMethodName());
        test.get().log(Status.FAIL, "Error: " + result.getThrowable().getMessage());
        
        // Add screenshot if available
        try {
            String screenshotPath = config.getScreenshotDirectory() + File.separator + 
                    result.getMethod().getMethodName() + "_FAILED.png";
            if (new File(screenshotPath).exists()) {
                test.get().addScreenCaptureFromPath(screenshotPath);
            }
        } catch (Exception e) {
            log.warn("Could not attach screenshot to report");
        }
    }
    
    @Override
    public void onTestSkipped(ITestResult result) {
        test.get().log(Status.SKIP, "Test Skipped: " + result.getMethod().getMethodName());
        if (result.getThrowable() != null) {
            test.get().log(Status.SKIP, "Reason: " + result.getThrowable().getMessage());
        }
    }
    
    /**
     * Get current test for logging.
     */
    public static ExtentTest getTest() {
        return test.get();
    }
    
    /**
     * Log info message to report.
     */
    public static void logInfo(String message) {
        if (test.get() != null) {
            test.get().log(Status.INFO, message);
        }
    }
    
    /**
     * Log pass message to report.
     */
    public static void logPass(String message) {
        if (test.get() != null) {
            test.get().log(Status.PASS, message);
        }
    }
    
    /**
     * Log fail message to report.
     */
    public static void logFail(String message) {
        if (test.get() != null) {
            test.get().log(Status.FAIL, message);
        }
    }

    /**
     * Log warning message to report.
     */
    public static void logWarning(String message) {
        if (test.get() != null) {
            test.get().log(Status.WARNING, message);
        }
    }

    /**
     * Verify condition and log pass/fail accordingly.
     * Does NOT throw exception - test continues.
     * @param condition The condition to verify
     * @param passMessage Message to log if condition is true
     * @param failMessage Message to log if condition is false
     * @return true if condition passed, false otherwise
     */
    public static boolean verify(boolean condition, String passMessage, String failMessage) {
        if (condition) {
            logPass(passMessage);
            return true;
        } else {
            logFail(failMessage);
            return false;
        }
    }

    /**
     * Assert condition and log pass/fail.
     * THROWS AssertionError if condition is false - test fails immediately.
     * @param condition The condition to assert
     * @param passMessage Message to log if condition is true
     * @param failMessage Message to log if condition is false
     */
    public static void assertCondition(boolean condition, String passMessage, String failMessage) {
        if (condition) {
            logPass(passMessage);
        } else {
            logFail(failMessage);
            throw new AssertionError(failMessage);
        }
    }

    /**
     * Verify string contains expected text and log result.
     * Does NOT throw exception - test continues.
     * @param actual The actual string
     * @param expectedContains The expected substring
     * @param elementName Name of the element being verified (for logging)
     * @return true if actual contains expected, false otherwise
     */
    public static boolean verifyContains(String actual, String expectedContains, String elementName) {
        boolean result = actual != null && actual.contains(expectedContains);
        if (result) {
            logPass(elementName + " contains expected text: '" + expectedContains + "'");
        } else {
            logFail(elementName + " does NOT contain expected text. Expected: '" + expectedContains + "', Actual: '" + actual + "'");
        }
        return result;
    }

    /**
     * Assert string contains expected text and log result.
     * THROWS AssertionError if condition is false - test fails immediately.
     * @param actual The actual string
     * @param expectedContains The expected substring
     * @param elementName Name of the element being verified (for logging)
     */
    public static void assertContains(String actual, String expectedContains, String elementName) {
        boolean result = actual != null && actual.contains(expectedContains);
        if (result) {
            logPass(elementName + " contains expected text: '" + expectedContains + "'");
        } else {
            String failMessage = elementName + " does NOT contain expected text. Expected: '" + expectedContains + "', Actual: '" + actual + "'";
            logFail(failMessage);
            throw new AssertionError(failMessage);
        }
    }

    /**
     * Verify strings are equal and log result.
     * Does NOT throw exception - test continues.
     * @param actual The actual string
     * @param expected The expected string
     * @param elementName Name of the element being verified (for logging)
     * @return true if strings are equal, false otherwise
     */
    public static boolean verifyEquals(String actual, String expected, String elementName) {
        boolean result = (actual != null && actual.equals(expected)) || (actual == null && expected == null);
        if (result) {
            logPass(elementName + " equals expected: '" + expected + "'");
        } else {
            logFail(elementName + " does NOT equal expected. Expected: '" + expected + "', Actual: '" + actual + "'");
        }
        return result;
    }

    /**
     * Assert strings are equal and log result.
     * THROWS AssertionError if not equal - test fails immediately.
     * @param actual The actual string
     * @param expected The expected string
     * @param elementName Name of the element being verified (for logging)
     */
    public static void assertEquals(String actual, String expected, String elementName) {
        boolean result = (actual != null && actual.equals(expected)) || (actual == null && expected == null);
        if (result) {
            logPass(elementName + " equals expected: '" + expected + "'");
        } else {
            String failMessage = elementName + " does NOT equal expected. Expected: '" + expected + "', Actual: '" + actual + "'";
            logFail(failMessage);
            throw new AssertionError(failMessage);
        }
    }

    /**
     * Verify element is displayed and log result.
     * Does NOT throw exception - test continues.
     * @param isDisplayed Whether element is displayed
     * @param elementName Name of the element being verified
     * @return true if element is displayed, false otherwise
     */
    public static boolean verifyDisplayed(boolean isDisplayed, String elementName) {
        if (isDisplayed) {
            logPass(elementName + " is displayed");
        } else {
            logFail(elementName + " is NOT displayed");
        }
        return isDisplayed;
    }

    /**
     * Assert element is displayed and log result.
     * THROWS AssertionError if not displayed - test fails immediately.
     * @param isDisplayed Whether element is displayed
     * @param elementName Name of the element being verified
     */
    public static void assertDisplayed(boolean isDisplayed, String elementName) {
        if (isDisplayed) {
            logPass(elementName + " is displayed");
        } else {
            String failMessage = elementName + " is NOT displayed";
            logFail(failMessage);
            throw new AssertionError(failMessage);
        }
    }
}
