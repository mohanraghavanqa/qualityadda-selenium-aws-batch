@echo off
REM ============================================
REM QualityAdda Selenium + AWS Batch Automation
REM Run All Tests
REM ============================================

echo.
echo ============================================
echo   QualityAdda Automation - Running Tests
echo ============================================
echo.

REM Check if Maven is installed
where mvn >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Maven is not installed or not in PATH
    echo Please install Maven and add it to your PATH
    pause
    exit /b 1
)

REM Check AWS credentials
echo Checking AWS credentials...
aws sts get-caller-identity >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo.
    echo [WARNING] AWS credentials not configured or expired!
    echo.
    echo Please login to AWS using one of these methods:
    echo   1. aws sso login --profile your-profile
    echo   2. aws configure
    echo.
    echo Then run this script again.
    echo.
    pause
    exit /b 1
)

echo [OK] AWS credentials valid
echo.

REM Run tests
echo Running Maven tests...
echo.

mvn clean test

echo.
echo ============================================
echo   Test Execution Completed!
echo ============================================
echo.
echo Check the following for results:
echo   - Reports: .\reports\
echo   - Screenshots: .\screenshots\
echo   - Logs: .\logs\
echo.
pause
