@echo off
REM ============================================
REM QualityAdda Selenium + AWS Batch Automation
REM Run End-to-End Test Only
REM ============================================

echo.
echo ============================================
echo   Running End-to-End Automation Test
echo ============================================
echo.

REM Check AWS credentials
aws sts get-caller-identity >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [ERROR] AWS credentials not valid. Please login to AWS first.
    pause
    exit /b 1
)

echo [OK] AWS credentials valid
echo.

mvn test -Dtest=EndToEndAutomationTest

echo.
echo Test completed! Check reports folder for results.
pause
