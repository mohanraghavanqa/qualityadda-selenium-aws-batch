package com.qualityadda.automation.tests;

import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.driver.DriverFactory;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

/**
 * Base Test - Parent class for all test classes.
 * Handles WebDriver setup and teardown.
 */
@Slf4j
public abstract class BaseTest {
    
    protected WebDriver driver;
    protected ConfigManager config;
    
    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        log.info("Setting up test class: {}", this.getClass().getSimpleName());
        config = ConfigManager.getInstance();
    }
    
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        log.info("Setting up test method");
        driver = DriverFactory.initDriver();
    }
    
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        log.info("Tearing down test method");
        DriverFactory.quitDriver();
    }
    
    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        log.info("Tearing down test class: {}", this.getClass().getSimpleName());
    }
    
    /**main, .main-content, .container, #app, #root
     * Wait for specified seconds.
     */
    protected void waitSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
