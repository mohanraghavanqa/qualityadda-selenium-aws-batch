package com.qualityadda.automation.utils;

import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.driver.DriverFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Selenium Utilities - Common helper methods for Selenium operations.
 */
@Slf4j
public class SeleniumUtils {
    
    private static final ConfigManager config = ConfigManager.getInstance();
    
    private SeleniumUtils() {
        // Private constructor
    }
    
    /**
     * Wait for element to be visible.
     */
    public static WebElement waitForElementVisible(By locator) {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), 
                Duration.ofSeconds(config.getExplicitWait()));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    
    /**
     * Wait for element to be clickable.
     */
    public static WebElement waitForElementClickable(By locator) {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), 
                Duration.ofSeconds(config.getExplicitWait()));
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }
    
    /**
     * Wait for element to be present in DOM.
     */
    public static WebElement waitForElementPresent(By locator) {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), 
                Duration.ofSeconds(config.getExplicitWait()));
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }
    
    /**
     * Wait for element to disappear.
     */
    public static boolean waitForElementInvisible(By locator) {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), 
                Duration.ofSeconds(config.getExplicitWait()));
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }
    
    /**
     * Safe click with retry.
     */
    public static void safeClick(By locator) {
        int attempts = 0;
        while (attempts < 3) {
            try {
                waitForElementClickable(locator).click();
                log.debug("Clicked element: {}", locator);
                return;
            } catch (StaleElementReferenceException e) {
                log.warn("Stale element, retrying click: {}", locator);
                attempts++;
            }
        }
        throw new RuntimeException("Failed to click element after 3 attempts: " + locator);
    }
    
    /**
     * Safe send keys with clear.
     */
    public static void safeSendKeys(By locator, String text) {
        WebElement element = waitForElementVisible(locator);
        element.clear();
        element.sendKeys(text);
        log.debug("Entered text '{}' into element: {}", text, locator);
    }
    
    /**
     * Get element text safely.
     */
    public static String getElementText(By locator) {
        return waitForElementVisible(locator).getText();
    }

    /**
     * Check if element is displayed.
     */
    public static boolean isElementDisplayed(By locator) {
        try {
            WebDriver driver = DriverFactory.getDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(config.getExplicitWait()));
            wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * Scroll to element.
     */
    public static void scrollToElement(By locator) {
        WebElement element = waitForElementPresent(locator);
        JavascriptExecutor js = (JavascriptExecutor) DriverFactory.getDriver();
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
    }
    
    /**
     * Execute JavaScript.
     */
    public static Object executeScript(String script, Object... args) {
        JavascriptExecutor js = (JavascriptExecutor) DriverFactory.getDriver();
        return js.executeScript(script, args);
    }
    
    /**
     * Take screenshot with custom name.
     */
    public static String takeScreenshot(String screenshotName) {
        try {
            // Create screenshots directory if not exists
            File screenshotDir = new File(config.getScreenshotDirectory());
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }
            
            // Generate filename with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = screenshotName + "_" + timestamp + ".png";
            String filePath = config.getScreenshotDirectory() + File.separator + fileName;
            
            // Take screenshot
            TakesScreenshot ts = (TakesScreenshot) DriverFactory.getDriver();
            File source = ts.getScreenshotAs(OutputType.FILE);
            File destination = new File(filePath);
            FileUtils.copyFile(source, destination);
            
            log.info("Screenshot saved: {}", filePath);
            return filePath;
            
        } catch (IOException e) {
            log.error("Failed to take screenshot: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Wait for page to load completely.
     */
    public static void waitForPageLoad() {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), 
                Duration.ofSeconds(config.getPageLoadTimeout()));
        wait.until(driver -> {
            String readyState = ((JavascriptExecutor) driver)
                    .executeScript("return document.readyState").toString();
            return readyState.equals("complete");
        });
        log.debug("Page loaded completely");
    }
    
    /**
     * Wait for AJAX calls to complete.
     */
    public static void waitForAjax() {
        WebDriverWait wait = new WebDriverWait(DriverFactory.getDriver(), 
                Duration.ofSeconds(config.getExplicitWait()));
        wait.until(driver -> {
            Boolean isJQueryDefined = (Boolean) ((JavascriptExecutor) driver)
                    .executeScript("return typeof jQuery != 'undefined'");
            if (isJQueryDefined) {
                return (Boolean) ((JavascriptExecutor) driver)
                        .executeScript("return jQuery.active == 0");
            }
            return true;
        });
    }
    
    /**
     * Highlight element (useful for debugging).
     */
    public static void highlightElement(By locator) {
        WebElement element = DriverFactory.getDriver().findElement(locator);
        JavascriptExecutor js = (JavascriptExecutor) DriverFactory.getDriver();
        String originalStyle = element.getAttribute("style");
        js.executeScript("arguments[0].setAttribute('style', 'border: 3px solid red !important;');", element);
        
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        js.executeScript("arguments[0].setAttribute('style', arguments[1]);", element, originalStyle);
    }
}
