package com.qualityadda.automation.driver;

import com.qualityadda.automation.config.ConfigManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * WebDriver Factory - Creates and manages WebDriver instances.
 * Uses ThreadLocal for parallel test execution support.
 */
@Slf4j
public class DriverFactory {
    
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    private static final ConfigManager config = ConfigManager.getInstance();
    
    private DriverFactory() {
        // Private constructor to prevent instantiation
    }
    
    /**
     * Initialize WebDriver based on configuration.
     */
    public static WebDriver initDriver() {
        String browserType = config.getBrowserType().toLowerCase();
        log.info("Initializing {} browser", browserType);
        
        WebDriver driver = switch (browserType) {
            case "chrome" -> createChromeDriver();
            case "firefox" -> createFirefoxDriver();
            case "edge" -> createEdgeDriver();
            default -> {
                log.warn("Unknown browser type: {}. Defaulting to Chrome.", browserType);
                yield createChromeDriver();
            }
        };
        
        configureDriver(driver);
        driverThreadLocal.set(driver);
        log.info("WebDriver initialized successfully");
        
        return driver;
    }
    
    /**
     * Get the current WebDriver instance.
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            log.warn("WebDriver not initialized. Initializing now...");
            driver = initDriver();
        }
        return driver;
    }
    
    /**
     * Quit the WebDriver and remove from ThreadLocal.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Quitting WebDriver");
            driver.quit();
            driverThreadLocal.remove();
        }
    }
    
    private static WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        
        if (config.isHeadless()) {
            options.addArguments("--headless=new");
        }
        
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--remote-allow-origins=*");
        
        // Performance optimizations
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-notifications");
        
        return new ChromeDriver(options);
    }
    
    private static WebDriver createFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();
        
        FirefoxOptions options = new FirefoxOptions();
        
        if (config.isHeadless()) {
            options.addArguments("--headless");
        }
        
        return new FirefoxDriver(options);
    }
    
    private static WebDriver createEdgeDriver() {
        WebDriverManager.edgedriver().setup();
        
        EdgeOptions options = new EdgeOptions();
        
        if (config.isHeadless()) {
            options.addArguments("--headless");
        }
        
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        
        return new EdgeDriver(options);
    }
    
    private static void configureDriver(WebDriver driver) {
        // Set timeouts
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        
        // Maximize browser window
        if (config.isMaximize()) {
            driver.manage().window().maximize();
        }
        
        // Delete all cookies
        driver.manage().deleteAllCookies();
    }
}
