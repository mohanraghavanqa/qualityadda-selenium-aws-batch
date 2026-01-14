package com.qualityadda.automation.pages;

import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.driver.DriverFactory;
import com.qualityadda.automation.utils.SeleniumUtils;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Base Page - Contains common page object methods and utilities.
 * All page objects should extend this class.
 */
@Slf4j
public abstract class BasePage {
    
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected ConfigManager config;
    
    public BasePage() {
        this.driver = DriverFactory.getDriver();
        this.config = ConfigManager.getInstance();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(config.getExplicitWait()));
    }
    
    /**
     * Navigate to the application URL.
     */
    public void navigateToApp() {
        String url = config.getAppUrl();
        log.info("Navigating to: {}", url);
        driver.get(url);
        SeleniumUtils.waitForPageLoad();
    }
    
    /**
     * Get the current page title.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
    
    /**
     * Get the current page URL.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    
    /**
     * Refresh the current page.
     */
    public void refreshPage() {
        log.info("Refreshing page");
        driver.navigate().refresh();
        SeleniumUtils.waitForPageLoad();
    }
    
    /**
     * Go back to the previous page.
     */
    public void goBack() {
        log.info("Going back to previous page");
        driver.navigate().back();
        SeleniumUtils.waitForPageLoad();
    }
    
    /**
     * Check if an element is present on the page.
     */
    protected boolean isElementPresent(By locator) {
        return SeleniumUtils.isElementDisplayed(locator);
    }
    
    /**
     * Click on an element.
     */
    protected void click(By locator) {
        SeleniumUtils.safeClick(locator);
    }
    
    /**
     * Enter text into an element.
     */
    protected void enterText(By locator, String text) {
        SeleniumUtils.safeSendKeys(locator, text);
    }
    
    /**
     * Get text from an element.
     */
    protected String getText(By locator) {
        return SeleniumUtils.getElementText(locator);
    }
    
    /**
     * Take a screenshot with the page name.
     */
    public String takeScreenshot(String testName) {
        return SeleniumUtils.takeScreenshot(getClass().getSimpleName() + "_" + testName);
    }
    
    /**
     * Wait for specified seconds (use sparingly).
     */
    protected void waitSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Wait interrupted");
        }
    }
}
