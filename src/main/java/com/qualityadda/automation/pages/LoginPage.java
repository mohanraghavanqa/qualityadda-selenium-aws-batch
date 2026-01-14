package com.qualityadda.automation.pages;

import com.qualityadda.automation.utils.SeleniumUtils;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Login Page - Page Object for QualityAdda Login Page.
 * Contains locators and methods for login functionality.
 */
@Slf4j
public class LoginPage extends BasePage {

    // ============================================
    // LOCATORS
    // ============================================

    // Login Form Elements
    private final By loginLink = By.cssSelector("header a[href*='login']");
    private final By usernameInput = By.cssSelector("input[type='text']");
    private final By passwordInput = By.cssSelector("input[type='password']");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By goToDashboardButton = By.xpath("//button[contains(text(),'Go to Dashboard')]");


    // Error Messages
    private final By errorMessage = By.cssSelector(".error, .error-message, .alert-danger, .login-error, #error, p.MuiTypography-root.MuiTypography-alignCenter");
    private final By successMessage = By.cssSelector(".success, .success-message, .alert-success, h2.MuiDialogTitle-root");
    // Links

    private final By registerLink = By.cssSelector("header a[href*='register']");

    // ============================================
    // METHODS
    // ============================================

    /**
     * Navigate directly to login page.
     */
    public LoginPage open() {
        String loginUrl = config.getAppUrl();
        log.info("Opening login page: {}", loginUrl);
        driver.get(loginUrl);
        SeleniumUtils.waitForPageLoad();
        click(loginLink);
        SeleniumUtils.waitForPageLoad();
        return this;
    }

    /**
     * Check if login page is displayed.
     */
    public boolean isLoginPageDisplayed() {
        try {
            if (!isElementPresent(usernameInput)) {
                click(loginLink);
                SeleniumUtils.waitForPageLoad();
            }
            return isElementPresent(usernameInput) || isElementPresent(passwordInput);
        } catch (Exception e) {
            log.warn("Could not verify login page: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Enter username/email.
     */
    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        try {
            enterText(usernameInput, username);
        } catch (Exception e) {
            log.warn("Could not enter username: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Enter password.
     */
    public LoginPage enterPassword(String password) {
        log.info("Entering password");
        try {
            enterText(passwordInput, password);
        } catch (Exception e) {
            log.warn("Could not enter password: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Click login button.
     */
    public DashboardPage clickLogin() {
        log.info("Clicking login button");
        try {
            click(loginButton);
            SeleniumUtils.waitForPageLoad();
        } catch (Exception e) {
            log.warn("Could not click login button: {}", e.getMessage());
            // Try JavaScript click
            SeleniumUtils.executeScript("document.querySelector('button[type=\"submit\"]')?.click()");
        }
        return new DashboardPage();
    }

    /**
     * Perform complete login operation.
     */
    public DashboardPage login(String username, String password) {
        log.info("Performing login with username: {}", username);
        enterUsername(username);
        enterPassword(password);
        clickLogin();
        return clickGoToDashboard();

    }

    /**
     * Check if error message is displayed.
     */
    public boolean isErrorDisplayed() {
        return isElementPresent(errorMessage);
    }

    /**
     * Get error message text.
     */
    public String getErrorMessage() {
        try {
            return getText(errorMessage);
        } catch (Exception e) {
            return "";
        }
    }

    /**
     * Click Go to Dashboard button after successful login.
     */
    public DashboardPage clickGoToDashboard() {
        log.info("Clicking 'Go to Dashboard' button");
        try {
            click(goToDashboardButton);
            SeleniumUtils.waitForPageLoad();
        } catch (Exception e) {
            log.warn("Could not click 'Go to Dashboard' button: {}", e.getMessage());
        }
        return new DashboardPage();
    }

}