package com.qualityadda.automation.tests;

import com.qualityadda.automation.listeners.ExtentReportListener;
import com.qualityadda.automation.pages.EmployeePage;
import com.qualityadda.automation.pages.HomePage;
import com.qualityadda.automation.pages.LoginPage;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.Test;

/**
 * QualityAdda UI Test - Tests the UI functionality of QualityAdda website.
 * Performs UI actions on https://qualityadda.online/
 */
@Slf4j
public class QualityAddaUITest extends BaseTest {
    
    @Test(priority = 1, description = "Verify QualityAdda home page loads successfully")
    public void testHomePageLoads() {
        log.info("Testing home page load");
        ExtentReportListener.logInfo("Navigating to QualityAdda home page");

        LoginPage loginPage = new LoginPage();
        loginPage.open();
        loginPage.login("mohan", "mohan");
        loginPage.clickGoToDashboard();

        HomePage homePage = new HomePage();
        String hdrTitle = homePage.getHeadingText();
        log.info("Home page heading: {}", hdrTitle);

        // Use ExtentReportListener to verify and log pass/fail (soft assert - test continues)
        ExtentReportListener.verifyContains(hdrTitle, "Overview Dashboard", "Dashboard Heading");

        // Verify page loaded (soft assert - test continues)
        ExtentReportListener.verifyDisplayed(homePage.isPageLoaded(), "Home Page");

        // Log page info
        homePage.logPageInfo();
        homePage.takeScreenshot("HomePage");
        
        ExtentReportListener.logPass("Home page loaded successfully");
    }
    
    @Test(priority = 2, description = "Verify home page title and content")
    public void testHomePageContent() {
        log.info("Testing home page content");
        ExtentReportListener.logInfo("Verifying home page content");
        
        HomePage homePage = new HomePage();

        // Get page title
        String title = homePage.getPageTitle();
        log.info("Page title: {}", title);
        
        // Use ExtentReportListener to verify and log pass/fail (soft assert - test continues)
        ExtentReportListener.verify(title != null,
            "Page title is not null: " + title,
            "Page title should not be null");
        ExtentReportListener.verify(title != null && !title.isEmpty(),
            "Page title is not empty: " + title,
            "Page title should not be empty");

        ExtentReportListener.logPass("Home page content verified");
    }
    
    @Test(priority = 3, description = "Test navigation through the application")
    public void testNavigation() {
        log.info("Testing application navigation");
        ExtentReportListener.logInfo("Testing navigation through the application");
        
        HomePage homePage = new HomePage();

        // Try to navigate through the site
        String initialUrl = homePage.getCurrentUrl();
        log.info("Initial URL: {}", initialUrl);
        
        // Verify URL is valid (soft assert - test continues)
        ExtentReportListener.verify(initialUrl != null && !initialUrl.isEmpty(),
            "Current URL is valid: " + initialUrl,
            "Current URL should not be null or empty");

        // Take screenshot
        homePage.takeScreenshot("Navigation");
        
        ExtentReportListener.logPass("Navigation test completed");
    }
    
    @Test(priority = 4, description = "Test employee section visibility")
    public void testEmployeeSection() {
        log.info("Testing employee section");
        ExtentReportListener.logInfo("Checking employee section visibility");
        
        HomePage homePage = new HomePage();

        // Check if employee section is visible
        boolean hasEmployeeSection = homePage.isEmployeeSectionVisible();
        log.info("Employee section visible: {}", hasEmployeeSection);
        
        // Verify employee section is visible (use verify - doesn't fail test)
        ExtentReportListener.verifyDisplayed(hasEmployeeSection, "Employee Section");

        homePage.takeScreenshot("EmployeeSection");
        
        ExtentReportListener.logPass("Employee section check completed");
    }
    
    @Test(priority = 5, description = "Test form submission workflow")
    public void testFormSubmission() {
        log.info("Testing form submission workflow");
        ExtentReportListener.logInfo("Testing form submission on the page");
        
        HomePage homePage = new HomePage();

        // Wait for page to fully load
        waitSeconds(2);
        ExtentReportListener.logInfo("Page loaded, attempting form submission");

        // Click submit button if available
        homePage.clickSubmitButton();
        ExtentReportListener.logInfo("Submit button clicked (if available)");

        // Wait for any action
        waitSeconds(2);
        
        homePage.takeScreenshot("FormSubmission");
        
        ExtentReportListener.logPass("Form submission workflow completed");
    }
    
    @Test(priority = 6, description = "Test full page interaction")
    public void testFullPageInteraction() {
        log.info("Testing full page interaction");
        ExtentReportListener.logInfo("Performing full page interaction test");
        
        // Open home page
        HomePage homePage = new HomePage();
        ExtentReportListener.logInfo("Home page initialized");

        homePage.logPageInfo();
        
        // Try to click on add employee if available
        ExtentReportListener.logInfo("Attempting to click Add Employee button");
        EmployeePage employeePage = homePage.clickAddEmployee();
        
        // Wait for any page change
        waitSeconds(2);
        
        // Verify navigation occurred
        String currentUrl = homePage.getCurrentUrl();
        ExtentReportListener.verifyContains(currentUrl, "employee", "Page URL after Add Employee click");

        // Take final screenshot
        homePage.takeScreenshot("FullInteraction");
        
        ExtentReportListener.logPass("Full page interaction completed");
    }
}
