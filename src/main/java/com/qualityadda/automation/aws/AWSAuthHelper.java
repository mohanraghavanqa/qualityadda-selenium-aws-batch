package com.qualityadda.automation.aws;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.model.GetCallerIdentityResponse;
import software.amazon.awssdk.services.sts.model.StsException;

/**
 * AWS Authentication Helper - Validates AWS credentials and authentication.
 * 
 * IMPORTANT: Before running AWS Batch jobs, you MUST be logged into AWS.
 * 
 * Login Methods:
 * 1. AWS SSO: aws sso login --profile your-profile
 * 2. AWS Configure: aws configure (set access key and secret)
 * 3. Environment Variables: AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY
 * 4. IAM Role (EC2/ECS): Automatic role assumption
 */
@Slf4j
public class AWSAuthHelper {
    
    private final String region;
    
    public AWSAuthHelper(String region) {
        this.region = region;
    }
    
    /**
     * Check if AWS credentials are valid by calling STS GetCallerIdentity.
     * 
     * @return true if credentials are valid
     */
    public boolean validateCredentials() {
        log.info("Validating AWS credentials...");
        
        try (StsClient stsClient = StsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build()) {
            
            GetCallerIdentityResponse identity = stsClient.getCallerIdentity();
            
            log.info("=== AWS Credentials Valid ===");
            log.info("Account: {}", identity.account());
            log.info("User ARN: {}", identity.arn());
            log.info("User ID: {}", identity.userId());
            log.info("============================");
            
            return true;
            
        } catch (StsException e) {
            log.error("AWS credentials validation failed: {}", e.awsErrorDetails().errorMessage());
            log.error("Please ensure you are logged into AWS:");
            log.error("  1. AWS SSO: aws sso login");
            log.error("  2. AWS Configure: aws configure");
            log.error("  3. Environment: Set AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY");
            return false;
        } catch (Exception e) {
            log.error("Unexpected error validating AWS credentials: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get the current AWS account ID.
     * 
     * @return Account ID or null if not authenticated
     */
    public String getAccountId() {
        try (StsClient stsClient = StsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build()) {
            
            return stsClient.getCallerIdentity().account();
            
        } catch (Exception e) {
            log.error("Failed to get account ID: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Get the current AWS user ARN.
     * 
     * @return User ARN or null if not authenticated
     */
    public String getUserArn() {
        try (StsClient stsClient = StsClient.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build()) {
            
            return stsClient.getCallerIdentity().arn();
            
        } catch (Exception e) {
            log.error("Failed to get user ARN: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Print AWS login instructions.
     */
    public static void printLoginInstructions() {
        System.out.println("\n=== AWS Login Instructions ===");
        System.out.println("Before running AWS Batch jobs, you must be authenticated to AWS.");
        System.out.println();
        System.out.println("Option 1: AWS SSO Login");
        System.out.println("  aws sso login --profile your-profile");
        System.out.println();
        System.out.println("Option 2: AWS Configure (Access Keys)");
        System.out.println("  aws configure");
        System.out.println("  Enter your Access Key ID and Secret Access Key");
        System.out.println();
        // Option 3: Environment Variables (students can uncomment to display)
        // System.out.println("Option 3: Environment Variables");
        // System.out.println("  set AWS_ACCESS_KEY_ID=your-access-key");
        // System.out.println("  set AWS_SECRET_ACCESS_KEY=your-secret-key");
        // System.out.println("  set AWS_DEFAULT_REGION=us-east-1");
        // System.out.println();

        System.out.println("Option 3: AWS Profile");
        System.out.println("  set AWS_PROFILE=your-profile-name");
        System.out.println();
        System.out.println("After login, verify with:");
        System.out.println("  aws sts get-caller-identity");
        System.out.println("================================\n");
    }
    
    /**
     * Validate and throw exception if not authenticated.
     */
    public void requireAuthentication() {
        if (!validateCredentials()) {
            printLoginInstructions();
            throw new RuntimeException("AWS authentication required. Please login to AWS first.");
        }
    }
}
