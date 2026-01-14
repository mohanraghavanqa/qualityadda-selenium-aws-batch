@echo off
REM ============================================
REM QualityAdda Selenium + AWS Batch Automation
REM Submit AWS Batch Job Only (No UI)
REM ============================================

echo.
echo ============================================
echo   Submitting AWS Batch Job
echo ============================================
echo.

REM Check AWS credentials
echo Checking AWS credentials...
aws sts get-caller-identity
if %ERRORLEVEL% neq 0 (
    echo.
    echo [ERROR] AWS credentials not valid!
    echo Please login to AWS first:
    echo   aws sso login
    echo   or
    echo   aws configure
    pause
    exit /b 1
)

echo.
echo [OK] AWS credentials valid
echo.

REM Submit batch job using AWS CLI
echo Submitting batch job...
echo   Queue: qualityadda-batch-queue
echo   Definition: qualityadda-batch-job-def:2
echo   Name: EmpJob
echo.

aws batch submit-job ^
    --job-name EmpJob ^
    --job-queue qualityadda-batch-queue ^
    --job-definition qualityadda-batch-job-def:2

echo.
if %ERRORLEVEL% equ 0 (
    echo [SUCCESS] Batch job submitted!
    echo.
    echo To monitor the job, run:
    echo   aws batch describe-jobs --jobs JOB_ID
) else (
    echo [ERROR] Failed to submit batch job
)

echo.
pause
