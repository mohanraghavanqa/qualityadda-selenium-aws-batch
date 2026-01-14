package com.qualityadda.automation;

import com.qualityadda.automation.aws.AWSAuthHelper;
import com.qualityadda.automation.aws.AWSBatchService;
import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.driver.DriverFactory;
import com.qualityadda.automation.pages.HomePage;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import software.amazon.awssdk.services.batch.model.JobDetail;
import software.amazon.awssdk.services.batch.model.JobStatus;

/**
 * Main Runner - Entry point for running the complete automation workflow.
 * 
 * This runner performs:
 * 1. Opens QualityAdda website and performs UI actions
 * 2. Logs into AWS (must be pre-configured)
 * 3. Submits AWS Batch job (Employee Snapshot)
 * 4. Waits for batch job completion
 * 
 * Usage:
 *   java -jar selenium-aws-batch-automation.jar
 *   
 * Prerequisites:
 *   - AWS CLI configured (aws configure)
 *   - AWS credentials valid (aws sso login or environment variables)
 *   - Chrome browser installed
 */
@Slf4j
public class MainRunner {
    
    private static ConfigManager config;
    private static WebDriver driver;
    private static AWSBatchService batchService;
    
    public static void main(String[] args) {
        log.info("╔══════════════════════════════════════════════════════════════╗");
        log.info("║     QualityAdda Selenium + AWS Batch Automation              ║");
        log.info("║     Employee Snapshot Batch Job Automation                   ║");
        log.info("╚══════════════════════════════════════════════════════════════╝");
        
        try {
            // Initialize configuration
            config = ConfigManager.getInstance();
            
            // Step 1: Validate AWS Authentication
            log.info("\n=== STEP 1: Validating AWS Authentication ===");
            validateAWSAuthentication();
            
            // Step 2: Perform UI Automation
            log.info("\n=== STEP 2: Performing UI Automation ===");
            performUIAutomation();
            
            // Step 3: Submit AWS Batch Job
            log.info("\n=== STEP 3: Submitting AWS Batch Job ===");
            String jobId = submitBatchJob();
            
            // Step 4: Wait for Job Completion
            log.info("\n=== STEP 4: Waiting for Job Completion ===");
            waitForJobCompletion(jobId);
            
            // Success
            log.info("\n╔══════════════════════════════════════════════════════════════╗");
            log.info("║                    AUTOMATION COMPLETED!                     ║");
            log.info("║              All steps executed successfully                 ║");
            log.info("╚══════════════════════════════════════════════════════════════╝");
            
        } catch (Exception e) {
            log.error("\n✗ AUTOMATION FAILED: {}", e.getMessage(), e);
            System.exit(1);
        } finally {
            cleanup();
        }
    }
    
    /**
     * Step 1: Validate AWS Authentication
     */
    private static void validateAWSAuthentication() {
        AWSAuthHelper authHelper = new AWSAuthHelper(config.getAwsRegion());
        
        if (!authHelper.validateCredentials()) {
            AWSAuthHelper.printLoginInstructions();
            throw new RuntimeException("AWS authentication failed. Please login to AWS first.");
        }
        
        log.info("✓ AWS authentication validated successfully");
    }
    
    /**
     * Step 2: Perform UI Automation on QualityAdda website
     */
    private static void performUIAutomation() {
        log.info("Opening browser and navigating to: {}", config.getAppUrl());
        
        // Initialize WebDriver
        driver = DriverFactory.initDriver();
        
        try {
            // Open home page
            HomePage homePage = new HomePage();
            //homePage.open();
            
            // Verify page loaded
            if (homePage.isPageLoaded()) {
                log.info("✓ QualityAdda home page loaded successfully");
            }
            
            // Log page information
            homePage.logPageInfo();
            
            // Perform UI actions
            log.info("Performing UI actions...");
            
            // Try to click submit button if available
            homePage.clickSubmitButton();
            
            // Wait for any action to complete
            Thread.sleep(2000);
            
            // Take screenshot
            String screenshotPath = homePage.takeScreenshot("MainRunner_UIComplete");
            log.info("Screenshot saved: {}", screenshotPath);
            
            log.info("✓ UI automation completed successfully");
            
        } catch (Exception e) {
            log.error("UI automation failed: {}", e.getMessage());
            throw new RuntimeException("UI automation failed", e);
        } finally {
            // Close browser
            DriverFactory.quitDriver();
            driver = null;
        }
    }
    
    /**
     * Step 3: Submit AWS Batch Job
     */
    private static String submitBatchJob() {
        log.info("Initializing AWS Batch service...");
        batchService = new AWSBatchService();
        
        log.info("Submitting batch job with configuration:");
        log.info("  Job Name: {}", config.getBatchJobName());
        log.info("  Job Queue: {}", config.getBatchJobQueue());
        log.info("  Job Definition: {}", config.getBatchJobDefinition());
        
        String jobId = batchService.submitJob();
        
        log.info("✓ Batch job submitted successfully");
        log.info("  Job ID: {}", jobId);
        
        return jobId;
    }
    
    /**
     * Step 4: Wait for Batch Job Completion
     */
    private static void waitForJobCompletion(String jobId) {
        log.info("Monitoring batch job: {}", jobId);
        log.info("Max wait time: {} minutes", config.getJobMaxWaitMinutes());
        log.info("Polling interval: {} seconds", config.getJobPollingIntervalSeconds());
        
        JobDetail jobDetail = batchService.waitForJobCompletion(jobId);
        
        // Log final job summary
        batchService.logJobSummary(jobDetail);
        
        JobStatus status = jobDetail.status();
        
        if (status == JobStatus.SUCCEEDED) {
            log.info("✓ Batch job completed successfully!");
        } else {
            log.error("✗ Batch job failed with status: {}", status);
            throw new RuntimeException("Batch job failed: " + status);
        }
    }
    
    /**
     * Cleanup resources
     */
    private static void cleanup() {
        log.info("Cleaning up resources...");
        
        if (driver != null) {
            try {
                DriverFactory.quitDriver();
            } catch (Exception e) {
                log.warn("Error closing browser: {}", e.getMessage());
            }
        }
        
        if (batchService != null) {
            try {
                batchService.close();
            } catch (Exception e) {
                log.warn("Error closing AWS client: {}", e.getMessage());
            }
        }
        
        log.info("Cleanup completed");
    }
}
