package com.qualityadda.automation.pages;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Register Page - Handles user registration functionality.
 */
@Slf4j
public class RegisterPage extends BasePage {

    // Locators
    private final By loginLink = By.cssSelector("header a[href*='login']");
    private final By usernameInput = By.cssSelector("input[type='text']");
    private final By passwordInput = By.xpath("//label[text()='Password']/following-sibling::div/input");
    private final By confirmPasswordInput = By.xpath("//label[text()='Confirm Password']/following-sibling::div/input");
    private final By registerButton = By.cssSelector("button[type='submit']");
    private final By errorMessage = By.xpath("//p[contains(text(), 'Passwords do not match.')]");
    private final By successMessage = By.id("register-success-title");

    /**
     * Constructor for RegisterPage.
     */
    public RegisterPage() {
        super();
    }

    /**
     * Enter username in the registration form.
     * @param username The username to enter
     * @return RegisterPage for method chaining
     */
    public RegisterPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        enterText(usernameInput, username);
        return this;
    }

    /**
     * Enter password in the registration form.
     * @param password The password to enter
     * @return RegisterPage for method chaining
     */
    public RegisterPage enterPassword(String password) {
        log.info("Entering password");
        enterText(passwordInput, password);
        return this;
    }

    /**
     * Enter confirm password in the registration form.
     * @param confirmPassword The confirm password to enter
     * @return RegisterPage for method chaining
     */
    public RegisterPage enterConfirmPassword(String confirmPassword) {
        log.info("Entering confirm password");
        enterText(confirmPasswordInput, confirmPassword);
        return this;
    }

    /**
     * Click the register button.
     */
    public void clickRegister() {
        log.info("Clicking register button");
        click(registerButton);
    }

    /**
     * Register a new user with the provided credentials.
     * @param username The username for the new account
     * @param password The password for the new account
     * @param confirmPassword The confirm password
     */
    public void registerUser(String username, String password, String confirmPassword) {
        log.info("Registering new user: {}", username);
        enterUsername(username);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        clickRegister();
    }

    /**
     * Register a new user with matching passwords.
     * @param username The username for the new account
     * @param password The password for the new account
     */
    public void registerUser(String username, String password) {
        registerUser(username, password, password);
    }

    /**
     * Check if the registration was successful.
     * @return true if success message is displayed
     */
    public boolean isRegistrationSuccessful() {
        log.info("Checking if registration was successful");
        return isElementPresent(successMessage);
    }

    /**
     * Get the success message text.
     * @return The success message text
     */
    public String getSuccessMessage() {
        return getText(successMessage);
    }

    /**
     * Check if an error message is displayed.
     * @return true if error message is displayed
     */
    public boolean isErrorDisplayed() {
        log.info("Checking if error message is displayed");
        return isElementPresent(errorMessage);
    }

    /**
     * Get the error message text.
     * @return The error message text
     */
    public String getErrorMessage() {
        return getText(errorMessage);
    }

    /**
     * Click on the login link to navigate to login page.
     * @return LoginPage instance
     */
    public LoginPage clickLoginLink() {
        log.info("Clicking login link");
        click(loginLink);
        return new LoginPage();
    }

    /**
     * Check if registration page is displayed.
     * @return true if registration form elements are present
     */
    public boolean isRegisterPageDisplayed() {
        return isElementPresent(usernameInput) &&
               isElementPresent(passwordInput) &&
               isElementPresent(registerButton);
    }

}
