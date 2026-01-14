package com.qualityadda.automation.tests;

import com.qualityadda.automation.aws.AWSAuthHelper;
import com.qualityadda.automation.aws.AWSBatchService;
import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.driver.DriverFactory;
import com.qualityadda.automation.listeners.ExtentReportListener;
import com.qualityadda.automation.pages.DashboardPage;
import com.qualityadda.automation.pages.EmployeePage;
import com.qualityadda.automation.pages.HomePage;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import software.amazon.awssdk.services.batch.model.JobDetail;
import software.amazon.awssdk.services.batch.model.JobStatus;

/**
 * End-to-End Automation Test
 * 
 * This test performs the complete workflow:
 * 1. Open QualityAdda website
 * 2. Perform UI actions and submit data
 * 3. Login to AWS
 * 4. Submit AWS Batch job (Employee Snapshot)
 * 5. Wait for batch job completion
 * 6. Verify results
 * 
 * Prerequisites:
 * - AWS CLI configured and user logged in
 * - QualityAdda website accessible
 */
@Slf4j
public class EndToEndAutomationTest {
    
    private WebDriver driver;
    private ConfigManager config;
    private AWSBatchService batchService;
    private String batchJobId;
    
    @BeforeClass
    public void setUp() {
        log.info("========================================");
        log.info("Starting End-to-End Automation Test");
        log.info("========================================");
        
        config = ConfigManager.getInstance();
        
        // Initialize WebDriver
        driver = DriverFactory.initDriver();
        
        // Validate AWS authentication
        AWSAuthHelper authHelper = new AWSAuthHelper(config.getAwsRegion());
        if (!authHelper.validateCredentials()) {
            AWSAuthHelper.printLoginInstructions();
            throw new SkipException("AWS authentication required. Please login to AWS first.");
        }
        
        // Initialize AWS Batch service
        batchService = new AWSBatchService();
        
        log.info("Setup completed successfully");
    }
    
    @AfterClass
    public void tearDown() {
        log.info("========================================");
        log.info("End-to-End Test Cleanup");
        log.info("========================================");
        
        // Close browser
        DriverFactory.quitDriver();
        
        // Close AWS clients
        if (batchService != null) {
            batchService.close();
        }
        
        log.info("Cleanup completed");
    }
    
    // ============================================
    // STEP 1: UI Automation - Open QualityAdda
    // ============================================
    
    @Test(priority = 1, description = "Step 1: Open QualityAdda website")
    public void step1_OpenQualityAddaWebsite() {
        log.info("=== STEP 1: Opening QualityAdda Website ===");
        ExtentReportListener.logInfo("Opening QualityAdda website: " + config.getAppUrl());
        
        HomePage homePage = new HomePage();

        
        // Verify page loaded
        Assert.assertTrue(homePage.isPageLoaded(), "QualityAdda home page should load");
        
        // Log page info
        homePage.logPageInfo();
        
        // Take screenshot
        homePage.takeScreenshot("Step1_HomePage");
        
        ExtentReportListener.logPass("QualityAdda website opened successfully");
    }
    
    // ============================================
    // STEP 2: UI Automation - Perform Actions
    // ============================================
    
    @Test(priority = 2, description = "Step 2: Perform UI actions on the website",
          dependsOnMethods = "step1_OpenQualityAddaWebsite")
    public void step2_PerformUIActions() {
        log.info("=== STEP 2: Performing UI Actions ===");
        ExtentReportListener.logInfo("Performing UI actions on QualityAdda");
        
        HomePage homePage = new HomePage();
        
        // Navigate through the site
        String currentUrl = homePage.getCurrentUrl();
        log.info("Current URL: {}", currentUrl);
        
        // Try to interact with employee section
        if (homePage.isEmployeeSectionVisible()) {
            log.info("Employee section is visible");
            EmployeePage employeePage = homePage.clickAddEmployee();
            employeePage.logPageInfo();
        }
        
        // Take screenshot
        homePage.takeScreenshot("Step2_UIActions");
        
        ExtentReportListener.logPass("UI actions performed successfully");
    }
    
    // ============================================
    // STEP 3: UI Automation - Submit Form
    // ============================================
    
    @Test(priority = 3, description = "Step 3: Submit form/data on the website",
          dependsOnMethods = "step2_PerformUIActions")
    public void step3_SubmitOnWebsite() {
        log.info("=== STEP 3: Submitting on Website ===");
        ExtentReportListener.logInfo("Submitting data on QualityAdda website");
        
        HomePage homePage = new HomePage();
        
        // Click submit button if available
        homePage.clickSubmitButton();
        
        // Wait for submission
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Take screenshot
        homePage.takeScreenshot("Step3_Submit");
        
        log.info("Website submission completed");
        ExtentReportListener.logPass("Form submitted on website");
    }
    
    // ============================================
    // STEP 4: AWS - Submit Batch Job
    // ============================================
    
    @Test(priority = 4, description = "Step 4: Submit AWS Batch Job",
          dependsOnMethods = "step3_SubmitOnWebsite")
    public void step4_SubmitAWSBatchJob() {
        log.info("=== STEP 4: Submitting AWS Batch Job ===");
        ExtentReportListener.logInfo("Submitting AWS Batch Job");
        
        log.info("Job Configuration:");
        log.info("  Queue: {}", config.getBatchJobQueue());
        log.info("  Definition: {}", config.getBatchJobDefinition());
        log.info("  Name: {}", config.getBatchJobName());
        
        // Submit the batch job
        batchJobId = batchService.submitJob();
        
        Assert.assertNotNull(batchJobId, "Batch Job ID should not be null");
        Assert.assertFalse(batchJobId.isEmpty(), "Batch Job ID should not be empty");
        
        log.info("Batch Job submitted with ID: {}", batchJobId);
        
        ExtentReportListener.logPass("AWS Batch Job submitted. Job ID: " + batchJobId);
    }
    
    // ============================================
    // STEP 5: AWS - Monitor Batch Job
    // ============================================
    
    @Test(priority = 5, description = "Step 5: Monitor AWS Batch Job execution",
          dependsOnMethods = "step4_SubmitAWSBatchJob")
    public void step5_MonitorBatchJob() {
        log.info("=== STEP 5: Monitoring AWS Batch Job ===");
        ExtentReportListener.logInfo("Monitoring batch job: " + batchJobId);
        
        Assert.assertNotNull(batchJobId, "Batch Job ID should be available");
        
        // Check initial status
        JobStatus initialStatus = batchService.getJobStatus(batchJobId);
        log.info("Initial job status: {}", initialStatus);
        
        ExtentReportListener.logInfo("Initial job status: " + initialStatus);
    }
    
    // ============================================
    // STEP 6: AWS - Wait for Completion
    // ============================================
    
    @Test(priority = 6, description = "Step 6: Wait for AWS Batch Job completion",
          dependsOnMethods = "step5_MonitorBatchJob")
    public void step6_WaitForBatchJobCompletion() {
        log.info("=== STEP 6: Waiting for Batch Job Completion ===");
        ExtentReportListener.logInfo("Waiting for batch job to complete");
        
        Assert.assertNotNull(batchJobId, "Batch Job ID should be available");
        
        // Wait for job to complete
        JobDetail jobDetail = batchService.waitForJobCompletion(batchJobId);
        
        // Log job summary
        batchService.logJobSummary(jobDetail);
        
        // Verify job succeeded
        JobStatus finalStatus = jobDetail.status();
        
        Assert.assertEquals(finalStatus, JobStatus.SUCCEEDED, 
                "Batch job should complete successfully. Actual status: " + finalStatus);
        
        log.info("Batch job completed with status: {}", finalStatus);
        
        ExtentReportListener.logPass("Batch job completed successfully");
    }
    
    // ============================================
    // STEP 7: Final Verification
    // ============================================
    
    @Test(priority = 7, description = "Step 7: Final verification and summary",
          dependsOnMethods = "step6_WaitForBatchJobCompletion")
    public void step7_FinalVerification() {
        log.info("=== STEP 7: Final Verification ===");
        ExtentReportListener.logInfo("Performing final verification");
        
        log.info("========================================");
        log.info("END-TO-END TEST SUMMARY");
        log.info("========================================");
        log.info("✓ QualityAdda website opened successfully");
        log.info("✓ UI actions performed");
        log.info("✓ Form submitted on website");
        log.info("✓ AWS Batch job submitted: {}", batchJobId);
        log.info("✓ Batch job completed successfully");
        log.info("========================================");
        
        ExtentReportListener.logPass("End-to-End automation completed successfully!");
    }
}
