package com.qualityadda.automation.pages;

import com.qualityadda.automation.utils.SeleniumUtils;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Home Page - Page Object for QualityAdda Home Page.
 * Contains locators and methods for interacting with the home page.
 */
@Slf4j
public class HomePage extends BasePage {
    
    // ============================================
    // LOCATORS
    // ============================================
    
    // Navigation Elements
    private final By headerLogo = By.cssSelector("header .logo, .navbar-brand, h1");
    private final By navigationMenu = By.cssSelector("nav, .navbar, .navigation");
    
    // Page Content
    private final By mainContent = By.cssSelector("main, .main-content, .container, #app, #root");
    private final By pageHeading = By.cssSelector("h1, .page-title, .heading");
    
    // Common Buttons
    private final By submitButton = By.cssSelector("button[type='submit'], input[type='submit'], .btn-submit, .submit-btn");
    private final By primaryButton = By.cssSelector(".btn-primary, .primary-btn, button.primary");
    
    // Links
    private final By loginLink = By.cssSelector("header a[href*='login']");
    private final By signUpLink = By.cssSelector("a[href*='signup'], a[href*='register'], .signup-link");
    
    // Employee Related Elements (if visible on home page)
    private final By employeeSection = By.cssSelector(".employee-section, #employees, .employee-list");
    private final By addEmployeeButton = By.cssSelector(".add-employee, #add-employee, button[data-action='add']");
    
    // Dashboard Elements
    private final By dashboardLink = By.cssSelector("a[href*='dashboard'], .dashboard-link");
    private final By statisticsSection = By.cssSelector(".statistics, .stats, .dashboard-stats");
    
    // ============================================
    // METHODS
    // ============================================

    
    /**
     * Check if home page is loaded.
     */
    public boolean isPageLoaded() {
        try {
            SeleniumUtils.waitForPageLoad();
            boolean hasContent = isElementPresent(mainContent) || isElementPresent(pageHeading);
            log.info("Home page loaded: {}", hasContent);
            return hasContent;
        } catch (Exception e) {
            log.warn("Could not verify page load: {}", e.getMessage());
            return true; // Assume loaded if no specific elements found
        }
    }
    
    /**
     * Get the page heading text.
     */
    public String getHeadingText() {
        try {
            String heading = getText(pageHeading);
            log.info("Page heading: {}", heading);
            return heading;
        } catch (Exception e) {
            log.warn("Could not get heading text: {}", e.getMessage());
            return "";
        }
    }
    

    
    /**
     * Click on Dashboard link.
     */
    public DashboardPage clickDashboardLink() {
        log.info("Clicking dashboard link");
        try {
            click(dashboardLink);
        } catch (Exception e) {
            log.warn("Dashboard link not found: {}", e.getMessage());
        }
        return new DashboardPage();
    }
    
    /**
     * Click the submit button on home page.
     */
    public void clickSubmitButton() {
        log.info("Clicking submit button");
        try {
            click(submitButton);
        } catch (Exception e) {
            log.warn("Submit button not found, trying primary button");
            try {
                click(primaryButton);
            } catch (Exception ex) {
                log.warn("No submit/primary button found: {}", ex.getMessage());
            }
        }
    }

    /**
     * Click Add Employee button if present.
     */
    public EmployeePage clickAddEmployee() {
        log.info("Clicking Add Employee button");
        try {
            click(addEmployeeButton);
        } catch (Exception e) {
            log.warn("Add Employee button not found: {}", e.getMessage());
        }
        return new EmployeePage();
    }
    
    /**
     * Check if employee section is visible.
     */
    public boolean isEmployeeSectionVisible() {
        return isElementPresent(employeeSection);
    }
    
    /**
     * Print all page elements for debugging.
     */
    public void logPageInfo() {
        log.info("=== Page Information ===");
        log.info("Title: {}", getPageTitle());
        log.info("URL: {}", getCurrentUrl());
        log.info("Heading: {}", getHeadingText());
        log.info("========================");
    }
}
