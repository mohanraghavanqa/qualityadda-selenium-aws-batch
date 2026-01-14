package com.qualityadda.automation.aws;

import com.qualityadda.automation.config.ConfigManager;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AWS S3 Service - Handles S3 operations for verifying batch job outputs.
 * 
 * Used to:
 * - Verify CSV files are uploaded by batch job
 * - Download output files for validation
 * - List batch output files
 */
@Slf4j
public class AWSS3Service {
    
    private final S3Client s3Client;
    private final ConfigManager config;
    
    /**
     * Initialize S3 Service.
     */
    public AWSS3Service() {
        this.config = ConfigManager.getInstance();
        
        String region = config.getAwsRegion();
        log.info("Initializing AWS S3 client for region: {}", region);
        
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
        
        log.info("AWS S3 client initialized successfully");
    }
    
    /**
     * Check if a file exists in S3.
     * 
     * @param bucketName S3 bucket name
     * @param key S3 object key
     * @return true if object exists
     */
    public boolean doesObjectExist(String bucketName, String key) {
        log.debug("Checking if object exists: s3://{}/{}", bucketName, key);
        
        try {
            HeadObjectRequest request = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            s3Client.headObject(request);
            log.info("Object exists: s3://{}/{}", bucketName, key);
            return true;
            
        } catch (NoSuchKeyException e) {
            log.debug("Object does not exist: s3://{}/{}", bucketName, key);
            return false;
        } catch (S3Exception e) {
            log.error("Error checking object: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to check S3 object", e);
        }
    }
    
    /**
     * List objects in S3 bucket with prefix.
     * 
     * @param bucketName S3 bucket name
     * @param prefix Object key prefix
     * @return List of S3 object summaries
     */
    public List<S3Object> listObjects(String bucketName, String prefix) {
        log.info("Listing objects in s3://{}/{}", bucketName, prefix);
        
        try {
            ListObjectsV2Request request = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix(prefix)
                    .build();
            
            ListObjectsV2Response response = s3Client.listObjectsV2(request);
            List<S3Object> objects = response.contents();
            
            log.info("Found {} objects", objects.size());
            objects.forEach(obj -> 
                log.debug("  - {} ({})", obj.key(), obj.size())
            );
            
            return objects;
            
        } catch (S3Exception e) {
            log.error("Error listing objects: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to list S3 objects", e);
        }
    }
    
    /**
     * List batch output files from configured bucket.
     * 
     * @return List of output file keys
     */
    public List<String> listBatchOutputFiles() {
        String bucketName = config.getS3BucketName();
        String prefix = config.getS3OutputPrefix();
        
        return listObjects(bucketName, prefix).stream()
                .map(S3Object::key)
                .collect(Collectors.toList());
    }
    
    /**
     * Get the most recent batch output file.
     * 
     * @return Most recent S3 object or null
     */
    public S3Object getMostRecentOutputFile() {
        String bucketName = config.getS3BucketName();
        String prefix = config.getS3OutputPrefix();
        
        List<S3Object> objects = listObjects(bucketName, prefix);
        
        if (objects.isEmpty()) {
            log.warn("No output files found");
            return null;
        }
        
        return objects.stream()
                .max((a, b) -> a.lastModified().compareTo(b.lastModified()))
                .orElse(null);
    }
    
    /**
     * Download file from S3.
     * 
     * @param bucketName S3 bucket name
     * @param key S3 object key
     * @param localPath Local file path to save to
     * @return Downloaded file
     */
    public File downloadFile(String bucketName, String key, String localPath) {
        log.info("Downloading s3://{}/{} to {}", bucketName, key, localPath);
        
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(request);
            
            File localFile = new File(localPath);
            localFile.getParentFile().mkdirs();
            
            try (FileOutputStream fos = new FileOutputStream(localFile)) {
                fos.write(response.asByteArray());
            }
            
            log.info("Downloaded {} bytes to {}", response.asByteArray().length, localPath);
            return localFile;
            
        } catch (Exception e) {
            log.error("Error downloading file: {}", e.getMessage());
            throw new RuntimeException("Failed to download S3 object", e);
        }
    }
    
    /**
     * Get file content as string.
     * 
     * @param bucketName S3 bucket name
     * @param key S3 object key
     * @return File content as string
     */
    public String getFileContent(String bucketName, String key) {
        log.info("Getting content of s3://{}/{}", bucketName, key);
        
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(request);
            return response.asUtf8String();
            
        } catch (S3Exception e) {
            log.error("Error getting file content: {}", e.awsErrorDetails().errorMessage());
            throw new RuntimeException("Failed to get S3 object content", e);
        }
    }
    
    /**
     * Verify batch job created output file after given time.
     * 
     * @param afterTime Only consider files created after this time
     * @return true if new output file exists
     */
    public boolean verifyNewOutputExists(Instant afterTime) {
        String bucketName = config.getS3BucketName();
        String prefix = config.getS3OutputPrefix();
        
        log.info("Checking for output files created after: {}", afterTime);
        
        List<S3Object> objects = listObjects(bucketName, prefix);
        
        for (S3Object obj : objects) {
            if (obj.lastModified().isAfter(afterTime)) {
                log.info("Found new output file: {} (modified: {})", 
                        obj.key(), obj.lastModified());
                return true;
            }
        }
        
        log.warn("No new output files found after: {}", afterTime);
        return false;
    }
    
    /**
     * Log latest output file info.
     */
    public void logLatestOutputInfo() {
        S3Object latest = getMostRecentOutputFile();
        
        if (latest != null) {
            log.info("=== Latest Batch Output ===");
            log.info("Key: {}", latest.key());
            log.info("Size: {} bytes", latest.size());
            log.info("Last Modified: {}", latest.lastModified());
            log.info("===========================");
        } else {
            log.info("No batch output files found");
        }
    }
    
    /**
     * Close the S3 client.
     */
    public void close() {
        if (s3Client != null) {
            log.info("Closing AWS S3 client");
            s3Client.close();
        }
    }
}
