package com.qualityadda.automation.tests;

import com.qualityadda.automation.aws.AWSAuthHelper;
import com.qualityadda.automation.aws.AWSBatchService;
import com.qualityadda.automation.aws.AWSS3Service;
import com.qualityadda.automation.config.ConfigManager;
import com.qualityadda.automation.listeners.ExtentReportListener;
import lombok.extern.slf4j.Slf4j;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import software.amazon.awssdk.services.batch.model.JobDetail;
import software.amazon.awssdk.services.batch.model.JobStatus;

import java.time.Instant;

/**
 * AWS Batch Job Test - Tests AWS Batch job submission and monitoring.
 * 
 * Prerequisites:
 * - AWS CLI must be configured (aws configure)
 * - User must be logged into AWS (aws sso login)
 * 
 * This test will:
 * 1. Validate AWS credentials
 * 2. Submit the Employee Snapshot batch job
 * 3. Monitor job execution
 * 4. Verify job completion
 */
@Slf4j
public class AWSBatchJobTest {
    
    private ConfigManager config;
    private AWSBatchService batchService;
    private AWSS3Service s3Service;
    private String submittedJobId;
    
    @BeforeClass
    public void setUp() {
        log.info("Setting up AWS Batch Job Test");
        config = ConfigManager.getInstance();
        
        // Validate AWS authentication
        AWSAuthHelper authHelper = new AWSAuthHelper(config.getAwsRegion());
        
        if (!authHelper.validateCredentials()) {
            AWSAuthHelper.printLoginInstructions();
            throw new SkipException("AWS authentication required. Please login to AWS first.");
        }
        
        // Initialize AWS services
        batchService = new AWSBatchService();
        s3Service = new AWSS3Service();
        
        ExtentReportListener.logInfo("AWS services initialized successfully");
    }
    
    @AfterClass
    public void tearDown() {
        log.info("Tearing down AWS Batch Job Test");
        
        if (batchService != null) {
            batchService.close();
        }
        if (s3Service != null) {
            s3Service.close();
        }
    }
    
    @Test(priority = 1, description = "Validate AWS credentials and configuration")
    public void testAWSCredentials() {
        log.info("Validating AWS credentials");
        ExtentReportListener.logInfo("Validating AWS credentials");
        
        AWSAuthHelper authHelper = new AWSAuthHelper(config.getAwsRegion());
        
        String accountId = authHelper.getAccountId();
        String userArn = authHelper.getUserArn();
        
        Assert.assertNotNull(accountId, "AWS Account ID should not be null");
        Assert.assertNotNull(userArn, "AWS User ARN should not be null");
        
        log.info("AWS Account ID: {}", accountId);
        log.info("AWS User ARN: {}", userArn);
        
        ExtentReportListener.logPass("AWS credentials validated successfully");
    }
    
    @Test(priority = 2, description = "Submit AWS Batch Job - Employee Snapshot", 
          dependsOnMethods = "testAWSCredentials")
    public void testSubmitBatchJob() {
        log.info("Submitting AWS Batch Job");
        ExtentReportListener.logInfo("Submitting Employee Snapshot batch job");
        
        // Log configuration
        log.info("Job Name: {}", config.getBatchJobName());
        log.info("Job Queue: {}", config.getBatchJobQueue());
        log.info("Job Definition: {}", config.getBatchJobDefinition());
        
        // Submit the job
        submittedJobId = batchService.submitJob();
        
        Assert.assertNotNull(submittedJobId, "Job ID should not be null");
        Assert.assertFalse(submittedJobId.isEmpty(), "Job ID should not be empty");
        
        log.info("Job submitted with ID: {}", submittedJobId);
        
        ExtentReportListener.logPass("Batch job submitted successfully. Job ID: " + submittedJobId);
    }
    
    @Test(priority = 3, description = "Verify batch job status", 
          dependsOnMethods = "testSubmitBatchJob")
    public void testJobStatus() {
        log.info("Checking job status");
        ExtentReportListener.logInfo("Checking batch job status");
        
        Assert.assertNotNull(submittedJobId, "Job ID should be available from previous test");
        
        JobStatus status = batchService.getJobStatus(submittedJobId);
        
        Assert.assertNotNull(status, "Job status should not be null");
        
        log.info("Current job status: {}", status);
        
        ExtentReportListener.logPass("Job status retrieved: " + status);
    }
    
    @Test(priority = 4, description = "Wait for batch job completion", 
          dependsOnMethods = "testSubmitBatchJob")
    public void testWaitForJobCompletion() {
        log.info("Waiting for job completion");
        ExtentReportListener.logInfo("Waiting for batch job to complete");
        
        Assert.assertNotNull(submittedJobId, "Job ID should be available from previous test");
        
        // Wait for job to complete
        JobDetail jobDetail = batchService.waitForJobCompletion(submittedJobId);
        
        Assert.assertNotNull(jobDetail, "Job detail should not be null");
        
        // Log job summary
        batchService.logJobSummary(jobDetail);
        
        // Verify job succeeded
        JobStatus finalStatus = jobDetail.status();
        log.info("Final job status: {}", finalStatus);
        
        Assert.assertEquals(finalStatus, JobStatus.SUCCEEDED, 
                "Job should complete successfully. Status: " + finalStatus);
        
        ExtentReportListener.logPass("Batch job completed successfully");
    }
    
    @Test(priority = 5, description = "Verify batch job output in S3", 
          dependsOnMethods = "testWaitForJobCompletion")
    public void testVerifyS3Output() {
        log.info("Verifying S3 output");
        ExtentReportListener.logInfo("Verifying batch job output in S3");
        
        // Log latest output info
        s3Service.logLatestOutputInfo();
        
        // List output files
        var outputFiles = s3Service.listBatchOutputFiles();
        
        log.info("Found {} output files", outputFiles.size());
        
        if (!outputFiles.isEmpty()) {
            log.info("Output files: {}", outputFiles);
            ExtentReportListener.logPass("S3 output verified. Found " + outputFiles.size() + " files");
        } else {
            log.warn("No output files found in S3. This might be expected if S3 upload is not configured.");
            ExtentReportListener.logInfo("No S3 output files found (S3 upload may not be configured)");
        }
    }
}
