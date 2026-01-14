package com.qualityadda.automation.aws;

import com.qualityadda.automation.config.ConfigManager;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.batch.BatchClient;
import software.amazon.awssdk.services.batch.model.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;

/**
 * AWS Batch Service - Handles AWS Batch job submission and monitoring.
 * 
 * This service provides methods to:
 * - Submit batch jobs to AWS Batch
 * - Monitor job status
 * - Wait for job completion
 * - Retrieve job details and logs
 * 
 * Prerequisites:
 * - AWS CLI must be configured with valid credentials
 * - User must be logged into AWS (aws sso login or aws configure)
 */
@Slf4j
public class AWSBatchService {
    
    private final BatchClient batchClient;
    private final ConfigManager config;
    
    // Job status constants
    private static final Set<JobStatus> COMPLETED_STATUSES = Set.of(
            JobStatus.SUCCEEDED,
            JobStatus.FAILED
    );
    
    private static final Set<JobStatus> RUNNING_STATUSES = Set.of(
            JobStatus.SUBMITTED,
            JobStatus.PENDING,
            JobStatus.RUNNABLE,
            JobStatus.STARTING,
            JobStatus.RUNNING
    );
    
    /**
     * Initialize AWS Batch Service with default credentials.
     */
    public AWSBatchService() {
        this.config = ConfigManager.getInstance();
        
        String region = config.getAwsRegion();
        log.info("Initializing AWS Batch client for region: {}", region);
        
        this.batchClient = BatchClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
        
        log.info("AWS Batch client initialized successfully");
    }
    
    /**
     * Submit a batch job with default configuration.
     * Uses job queue, definition, and name from config.properties.
     * 
     * @return JobId of the submitted job
     */
    public String submitJob() {
        return submitJob(
                config.getBatchJobName(),
                config.getBatchJobQueue(),
                config.getBatchJobDefinition()
        );
    }
    
    /**
     * Submit a batch job with custom parameters.
     * 
     * @param jobName Name of the job
     * @param jobQueue Job queue ARN or name
     * @param jobDefinition Job definition ARN or name:revision
     * @return JobId of the submitted job
     */
    public String submitJob(String jobName, String jobQueue, String jobDefinition) {
        log.info("=== Submitting AWS Batch Job ===");
        log.info("Job Name: {}", jobName);
        log.info("Job Queue: {}", jobQueue);
        log.info("Job Definition: {}", jobDefinition);
        
        try {
            SubmitJobRequest submitRequest = SubmitJobRequest.builder()
                    .jobName(jobName)
                    .jobQueue(jobQueue)
                    .jobDefinition(jobDefinition)
                    .build();
            
            SubmitJobResponse response = batchClient.submitJob(submitRequest);
            
            String jobId = response.jobId();
            String jobArn = response.jobArn();
            
            log.info("✓ Job submitted successfully!");
            log.info("Job ID: {}", jobId);
            log.info("Job ARN: {}", jobArn);
            log.info("================================");
            
            return jobId;
            
        } catch (BatchException e) {
            log.error("Failed to submit batch job: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("AWS Batch job submission failed", e);
        }
    }
    
    /**
     * Get the current status of a batch job.
     * 
     * @param jobId The job ID to check
     * @return JobDetail containing job information
     */
    public JobDetail getJobDetail(String jobId) {
        log.debug("Getting job details for: {}", jobId);
        
        try {
            DescribeJobsRequest request = DescribeJobsRequest.builder()
                    .jobs(jobId)
                    .build();
            
            DescribeJobsResponse response = batchClient.describeJobs(request);
            
            if (response.jobs().isEmpty()) {
                log.error("Job not found: {}", jobId);
                throw new RuntimeException("Job not found: " + jobId);
            }
            
            return response.jobs().get(0);
            
        } catch (BatchException e) {
            log.error("Failed to get job details: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to get job details", e);
        }
    }
    
    /**
     * Get the status of a batch job.
     * 
     * @param jobId The job ID to check
     * @return JobStatus enum
     */
    public JobStatus getJobStatus(String jobId) {
        JobDetail jobDetail = getJobDetail(jobId);
        JobStatus status = jobDetail.status();
        log.info("Job {} status: {}", jobId, status);
        return status;
    }
    
    /**
     * Check if job has completed (succeeded or failed).
     * 
     * @param jobId The job ID to check
     * @return true if job has completed
     */
    public boolean isJobCompleted(String jobId) {
        JobStatus status = getJobStatus(jobId);
        return COMPLETED_STATUSES.contains(status);
    }
    
    /**
     * Check if job succeeded.
     * 
     * @param jobId The job ID to check
     * @return true if job succeeded
     */
    public boolean isJobSucceeded(String jobId) {
        return getJobStatus(jobId) == JobStatus.SUCCEEDED;
    }
    
    /**
     * Check if job failed.
     * 
     * @param jobId The job ID to check
     * @return true if job failed
     */
    public boolean isJobFailed(String jobId) {
        return getJobStatus(jobId) == JobStatus.FAILED;
    }
    
    /**
     * Wait for job to complete with default timeout.
     * 
     * @param jobId The job ID to wait for
     * @return Final JobDetail
     */
    public JobDetail waitForJobCompletion(String jobId) {
        int maxWaitMinutes = config.getJobMaxWaitMinutes();
        int pollingIntervalSeconds = config.getJobPollingIntervalSeconds();
        return waitForJobCompletion(jobId, maxWaitMinutes, pollingIntervalSeconds);
    }
    
    /**
     * Wait for job to complete with custom timeout.
     * 
     * @param jobId The job ID to wait for
     * @param maxWaitMinutes Maximum time to wait
     * @param pollingIntervalSeconds Polling interval
     * @return Final JobDetail
     */
    public JobDetail waitForJobCompletion(String jobId, int maxWaitMinutes, int pollingIntervalSeconds) {
        log.info("Waiting for job {} to complete (max {} minutes)", jobId, maxWaitMinutes);
        
        Instant startTime = Instant.now();
        Duration maxWait = Duration.ofMinutes(maxWaitMinutes);
        
        while (true) {
            JobDetail jobDetail = getJobDetail(jobId);
            JobStatus status = jobDetail.status();
            
            Duration elapsed = Duration.between(startTime, Instant.now());
            log.info("Job status: {} (elapsed: {} seconds)", status, elapsed.getSeconds());
            
            if (COMPLETED_STATUSES.contains(status)) {
                log.info("Job completed with status: {}", status);
                logJobSummary(jobDetail);
                return jobDetail;
            }
            
            if (elapsed.compareTo(maxWait) > 0) {
                log.error("Job {} timed out after {} minutes. Current status: {}", 
                        jobId, maxWaitMinutes, status);
                throw new RuntimeException("Job timed out: " + jobId);
            }
            
            try {
                log.debug("Sleeping for {} seconds before next poll...", pollingIntervalSeconds);
                Thread.sleep(pollingIntervalSeconds * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Wait interrupted", e);
            }
        }
    }
    
    /**
     * Log job summary information.
     */
    public void logJobSummary(JobDetail jobDetail) {
        log.info("=== AWS Batch Job Summary ===");
        log.info("Job Name: {}", jobDetail.jobName());
        log.info("Job ID: {}", jobDetail.jobId());
        log.info("Status: {}", jobDetail.status());
        log.info("Status Reason: {}", jobDetail.statusReason());
        
        if (jobDetail.startedAt() != null) {
            log.info("Started At: {}", Instant.ofEpochMilli(jobDetail.startedAt()));
        }
        if (jobDetail.stoppedAt() != null) {
            log.info("Stopped At: {}", Instant.ofEpochMilli(jobDetail.stoppedAt()));
        }
        if (jobDetail.startedAt() != null && jobDetail.stoppedAt() != null) {
            long durationSeconds = (jobDetail.stoppedAt() - jobDetail.startedAt()) / 1000;
            log.info("Duration: {} seconds", durationSeconds);
        }
        
        // Log container details if available
        if (jobDetail.container() != null) {
            ContainerDetail container = jobDetail.container();
            if (container.exitCode() != null) {
                log.info("Exit Code: {}", container.exitCode());
            }
            if (container.reason() != null) {
                log.info("Container Reason: {}", container.reason());
            }
            if (container.logStreamName() != null) {
                log.info("Log Stream: {}", container.logStreamName());
            }
        }
        
        log.info("=============================");
    }
    
    /**
     * Submit job and wait for completion.
     * Complete workflow method.
     * 
     * @return Final JobDetail
     */
    public JobDetail submitAndWaitForCompletion() {
        String jobId = submitJob();
        
        if (config.isJobWaitEnabled()) {
            return waitForJobCompletion(jobId);
        } else {
            log.info("Job wait disabled. Job submitted with ID: {}", jobId);
            return getJobDetail(jobId);
        }
    }
    
    /**
     * Cancel a running job.
     * 
     * @param jobId The job ID to cancel
     * @param reason Reason for cancellation
     */
    public void cancelJob(String jobId, String reason) {
        log.info("Cancelling job {} with reason: {}", jobId, reason);
        
        try {
            CancelJobRequest request = CancelJobRequest.builder()
                    .jobId(jobId)
                    .reason(reason)
                    .build();
            
            batchClient.cancelJob(request);
            log.info("Job {} cancelled successfully", jobId);
            
        } catch (BatchException e) {
            log.error("Failed to cancel job: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to cancel job", e);
        }
    }
    
    /**
     * Terminate a running job.
     * 
     * @param jobId The job ID to terminate
     * @param reason Reason for termination
     */
    public void terminateJob(String jobId, String reason) {
        log.info("Terminating job {} with reason: {}", jobId, reason);
        
        try {
            TerminateJobRequest request = TerminateJobRequest.builder()
                    .jobId(jobId)
                    .reason(reason)
                    .build();
            
            batchClient.terminateJob(request);
            log.info("Job {} terminated successfully", jobId);
            
        } catch (BatchException e) {
            log.error("Failed to terminate job: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to terminate job", e);
        }
    }
    
    /**
     * Close the batch client.
     */
    public void close() {
        if (batchClient != null) {
            log.info("Closing AWS Batch client");
            batchClient.close();
        }
    }
}
