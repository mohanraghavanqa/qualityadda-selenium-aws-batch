# 🚀 QualityAdda Selenium + AWS Batch Automation

A comprehensive automation project that combines **Selenium WebDriver** for UI testing with **AWS Batch** job submission and monitoring. This project automates the workflow of interacting with the QualityAdda website and triggering the Employee Snapshot batch job.

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [AWS Setup](#aws-setup)
- [Running the Automation](#running-the-automation)
- [Test Reports](#test-reports)
- [Troubleshooting](#troubleshooting)

---

## 🎯 Overview

This automation project performs the following workflow:

1. **UI Automation**: Opens https://qualityadda.online/ and performs UI actions
2. **AWS Authentication**: Validates AWS credentials
3. **Batch Job Submission**: Submits the Employee Snapshot batch job
4. **Job Monitoring**: Monitors and waits for batch job completion
5. **Verification**: Verifies the job completed successfully

### AWS Batch Job Details

| Property | Value |
|----------|-------|
| **Job Queue** | `qualityadda-batch-queue` |
| **Job Definition** | `qualityadda-batch-job-def:2` |
| **Job Name** | `EmpJob` |

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Automation Workflow                       │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│   ┌───────────────┐     ┌───────────────┐                   │
│   │   Selenium    │     │   AWS SDK     │                   │
│   │   WebDriver   │     │   (Java)      │                   │
│   └───────┬───────┘     └───────┬───────┘                   │
│           │                     │                            │
│           ▼                     ▼                            │
│   ┌───────────────┐     ┌───────────────┐                   │
│   │  QualityAdda  │     │   AWS Batch   │                   │
│   │   Website     │     │    Service    │                   │
│   └───────────────┘     └───────┬───────┘                   │
│                                 │                            │
│                                 ▼                            │
│                         ┌───────────────┐                   │
│                         │ Docker        │                   │
│                         │ Container     │                   │
│                         └───────┬───────┘                   │
│                                 │                            │
│                                 ▼                            │
│                         ┌───────────────┐                   │
│                         │ Employee      │                   │
│                         │ Snapshot Job  │                   │
│                         └───────┬───────┘                   │
│                                 │                            │
│                                 ▼                            │
│                         ┌───────────────┐                   │
│                         │   CSV → S3    │                   │
│                         └───────────────┘                   │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

---

## ✅ Prerequisites

### 1. Java Development Kit (JDK 17+)

```powershell
# Verify Java installation
java -version
```

### 2. Apache Maven (3.8+)

```powershell
# Verify Maven installation
mvn -version
```

### 3. Google Chrome Browser

Download from: https://www.google.com/chrome/

### 4. AWS CLI (v2)

```powershell
# Install AWS CLI
msiexec.exe /i https://awscli.amazonaws.com/AWSCLIV2.msi

# Verify installation
aws --version
```

### 5. AWS Credentials Configuration

```powershell
# Option 1: Configure with access keys
aws configure

# Option 2: SSO Login
aws sso login --profile your-profile

# Verify credentials
aws sts get-caller-identity
```

---

## 📁 Project Structure

```
qualityadda-selenium-aws-batch/
├── pom.xml                          # Maven configuration
├── testng.xml                       # TestNG suite configuration
├── README.md                        # This file
│
├── src/main/java/com/qualityadda/automation/
│   ├── MainRunner.java              # Main entry point
│   │
│   ├── config/
│   │   └── ConfigManager.java       # Configuration management
│   │
│   ├── driver/
│   │   └── DriverFactory.java       # WebDriver factory
│   │
│   ├── pages/                       # Page Object Model
│   │   ├── BasePage.java
│   │   ├── HomePage.java
│   │   ├── LoginPage.java
│   │   ├── DashboardPage.java
│   │   └── EmployeePage.java
│   │
│   ├── aws/                         # AWS Integration
│   │   ├── AWSBatchService.java     # Batch job operations
│   │   ├── AWSAuthHelper.java       # Authentication helper
│   │   └── AWSS3Service.java        # S3 operations
│   │
│   ├── utils/
│   │   └── SeleniumUtils.java       # Selenium utilities
│   │
│   ├── listeners/
│   │   ├── TestListener.java        # TestNG listener
│   │   └── ExtentReportListener.java # Report generation
│   │
│   └── tests/                       # Test classes
│       ├── BaseTest.java
│       ├── QualityAddaUITest.java
│       ├── AWSBatchJobTest.java
│       └── EndToEndAutomationTest.java
│
└── src/main/resources/
    ├── config.properties            # Configuration file
    └── log4j2.xml                   # Logging configuration
```

---

## ⚙️ Configuration

Edit `src/main/resources/config.properties`:

```properties
# Application URL
app.url=https://qualityadda.online/

# Browser Configuration
browser.type=chrome
browser.headless=false

# AWS Configuration
aws.region=us-east-1

# AWS Batch Job Configuration
aws.batch.job.queue=qualityadda-batch-queue
aws.batch.job.definition=qualityadda-batch-job-def:2
aws.batch.job.name=EmpJob

# Job Monitoring
aws.batch.job.wait.enabled=true
aws.batch.job.polling.interval.seconds=30
aws.batch.job.max.wait.minutes=30
```

---

## 🔐 AWS Setup

### Step 1: Login to AWS

**Option A: Using AWS SSO**
```powershell
aws sso login --profile your-profile
set AWS_PROFILE=your-profile
```

**Option B: Using Access Keys**
```powershell
aws configure
# Enter your AWS Access Key ID
# Enter your AWS Secret Access Key
# Enter your default region (us-east-1)
```

**Option C: Using Environment Variables**
```powershell
set AWS_ACCESS_KEY_ID=your-access-key
set AWS_SECRET_ACCESS_KEY=your-secret-key
set AWS_DEFAULT_REGION=us-east-1
```

### Step 2: Verify Authentication

```powershell
aws sts get-caller-identity
```

Expected output:
```json
{
    "UserId": "AIDAXXXXXXXXXXXXXXXXX",
    "Account": "123456789012",
    "Arn": "arn:aws:iam::123456789012:user/your-username"
}
```

### Step 3: Verify Batch Job Access

```powershell
# List job queues
aws batch describe-job-queues --job-queues qualityadda-batch-queue

# Describe job definition
aws batch describe-job-definitions --job-definition-name qualityadda-batch-job-def
```

---

## 🚀 Running the Automation

### Method 1: Maven Command Line

```powershell
# Navigate to project directory
cd C:\Automation\qualityadda-selenium-aws-batch

# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=EndToEndAutomationTest

# Run only UI tests
mvn test -Dtest=QualityAddaUITest

# Run only AWS Batch tests
mvn test -Dtest=AWSBatchJobTest
```

### Method 2: Run Main Class

```powershell
# Build the project
mvn clean package -DskipTests

# Run the main class
java -jar target/selenium-aws-batch-automation-1.0.0.jar
```

### Method 3: Run TestNG Suite

```powershell
mvn test -DsuiteXmlFile=testng.xml
```

---

## 📊 Test Reports

After running tests, reports are generated in:

| Report Type | Location |
|-------------|----------|
| **Extent Reports** | `./reports/QualityAdda_Automation_Report_*.html` |
| **TestNG Reports** | `./target/surefire-reports/` |
| **Screenshots** | `./screenshots/` |
| **Logs** | `./logs/` |

### View Extent Report

Open the HTML file in your browser:
```powershell
start .\reports\QualityAdda_Automation_Report_*.html
```

---

## 🔧 Troubleshooting

### Issue 1: AWS Authentication Failed

**Error**: `AWS credentials validation failed`

**Solution**:
```powershell
# Re-configure AWS credentials
aws configure

# Or re-login with SSO
aws sso login

# Verify credentials
aws sts get-caller-identity
```

### Issue 2: Chrome Driver Issues

**Error**: `SessionNotCreatedException`

**Solution**:
- WebDriverManager handles this automatically
- Ensure Chrome browser is installed and up to date
- Try running in headless mode by setting `browser.headless=true`

### Issue 3: Batch Job Not Found

**Error**: `Job queue not found`

**Solution**:
```powershell
# Verify job queue exists
aws batch describe-job-queues

# Verify job definition
aws batch describe-job-definitions
```

### Issue 4: Job Timeout

**Error**: `Job timed out after 30 minutes`

**Solution**:
- Increase `aws.batch.job.max.wait.minutes` in config.properties
- Check AWS CloudWatch logs for the batch job
- Verify the batch job container is running correctly

---

## 📚 Understanding AWS Batch

### What is a Batch Job?

A **Batch Job** is a program that:
- Runs without user interaction
- Processes large amounts of data
- Performs a specific task
- Exits after completion

### Employee Snapshot Batch Job Flow

```
AWS Batch Trigger
       │
       ▼
Docker Container Starts
       │
       ▼
Spring Boot App Runs
       │
       ▼
Read from MySQL
       │
       ▼
Generate CSV Report
       │
       ▼
Upload to S3
       │
       ▼
Container Exits (SUCCESS)
```

### Why Batch Jobs?

| Normal Application | Batch Job |
|-------------------|-----------|
| Runs continuously | Runs once |
| Handles user requests | No user interaction |
| Needs UI/API | No UI required |
| Must be fast | Can be slow |
| Always running | Exits after work |

---

## 👨‍🏫 Learning Resources

- [Selenium WebDriver Documentation](https://www.selenium.dev/documentation/)
- [AWS Batch User Guide](https://docs.aws.amazon.com/batch/latest/userguide/)
- [TestNG Documentation](https://testng.org/doc/)
- [Page Object Model Pattern](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)

---

## 📝 License

This project is for educational purposes as part of QualityAdda training.

---

## 🤝 Support

For questions or issues, contact the QualityAdda training team.
