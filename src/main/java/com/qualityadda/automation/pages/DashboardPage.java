package com.qualityadda.automation.pages;

import com.qualityadda.automation.utils.SeleniumUtils;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;

/**
 * Dashboard Page - Page Object for QualityAdda Dashboard.
 * Contains locators and methods for dashboard interactions.
 */
@Slf4j
public class DashboardPage extends BasePage {
    
    // ============================================
    // LOCATORS
    // ============================================
    
    // Dashboard Container
    private final By dashboardTitle = By.xpath("//*[contains(text(), 'Overview Dashboard')]");

    // Statistics Cards
    private final By totalEmployees = By.cssSelector("//*[contains(text(), 'Total Employees')]/following-sibling::h3");
    private final By totalDepartments = By.cssSelector("//*[contains(text(), 'Total Departments')]/following-sibling::h3");
    
    // Navigation Menu
    private final By employeesMenu = By.cssSelector("header a[href*='employee'], .menu-employees, #employees-link");
    private final By departmentsMenu = By.cssSelector("header a[href*='department'], .menu-departments, #departments-link");

    
    // Action Buttons
    private final By addEmployeeBtn = By.xpath("//button[.//text()[normalize-space()='Add employee']]");

    // User Menu
    private final By userProfile = By.cssSelector("header a[href*='profile']");
    private final By logoutBtn = By.cssSelector("//button[contains(text(), 'Logout')]");
    
    // Loading Indicator
    //private final By loadingSpinner = By.cssSelector(".loading, .spinner, .loader, [data-loading]");
    
    // ============================================
    // METHODS
    // ============================================
    
    /**
     * Check if dashboard is loaded.
     */
    public boolean isDashboardLoaded() {
        try {
            SeleniumUtils.waitForPageLoad();
            boolean isLoaded = isElementPresent(dashboardTitle) ||
                              getCurrentUrl().contains("dashboard") ;
            log.info("Dashboard loaded: {}", isLoaded);
            return isLoaded;
        } catch (Exception e) {
            log.warn("Could not verify dashboard: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Wait for loading to complete.
     */
    public void waitForDashboardToLoad() {
        log.info("Waiting for dashboard to fully load");
        SeleniumUtils.waitForPageLoad();

        waitSeconds(2); // Additional buffer for dynamic content
    }
    
    /**
     * Get dashboard title.
     */
    public String getDashboardTitle() {
        try {
            return getText(dashboardTitle);
        } catch (Exception e) {
            log.warn("Could not get dashboard title: {}", e.getMessage());
            return "";
        }
    }
    
    /**
     * Click on Employees menu.
     */
    public EmployeePage clickEmployeesMenu() {
        log.info("Clicking Employees menu");
        try {
            click(employeesMenu);
            SeleniumUtils.waitForPageLoad();
        } catch (Exception e) {
            log.warn("Could not click Employees menu: {}", e.getMessage());
        }
        return new EmployeePage();
    }
    
    /**
     * Click Add Employee button.
     */
    public EmployeePage clickAddEmployee() {
        log.info("Clicking Add Employee button");
        try {
            click(addEmployeeBtn);
            SeleniumUtils.waitForPageLoad();
        } catch (Exception e) {
            log.warn("Could not click Add Employee: {}", e.getMessage());
        }
        return new EmployeePage();
    }

    
    /**
     * Click on user profile.
     */
    public void clickUserProfile() {
        log.info("Clicking user profile");
        try {
            click(userProfile);
        } catch (Exception e) {
            log.warn("User profile not found: {}", e.getMessage());
        }
    }
    
    /**
     * Perform logout.
     */
    public HomePage logout() {
        log.info("Performing logout");
        try {
            clickUserProfile();
            waitSeconds(1);
            click(logoutBtn);
            SeleniumUtils.waitForPageLoad();
        } catch (Exception e) {
            log.warn("Could not logout: {}", e.getMessage());
            // Try direct navigation
            driver.get(config.getAppUrl() + "logout");
        }
        return new HomePage();
    }
    
    /**
     * Get total employees count from dashboard.
     */
    public String getTotalEmployeesCount() {
        try {
            return getText(totalEmployees);
        } catch (Exception e) {
            log.warn("Could not get total employees: {}", e.getMessage());
            return "0";
        }
    }
    
    /**
     * Get total departments count from dashboard.
     */
    public String getTotalDepartmentsCount() {
        try {
            return getText(totalDepartments);
        } catch (Exception e) {
            log.warn("Could not get total departments: {}", e.getMessage());
            return "0";
        }
    }
    
    /**
     * Log dashboard information.
     */
    public void logDashboardInfo() {
        log.info("=== Dashboard Information ===");
        log.info("Title: {}", getDashboardTitle());
        log.info("URL: {}", getCurrentUrl());
        log.info("Total Employees: {}", getTotalEmployeesCount());
        log.info("Total Departments: {}", getTotalDepartmentsCount());
        log.info("============================");
    }
}
