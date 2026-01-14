@echo off
REM ============================================
REM Check AWS Credentials
REM ============================================

echo.
echo Checking AWS Credentials...
echo.

aws sts get-caller-identity

if %ERRORLEVEL% equ 0 (
    echo.
    echo [SUCCESS] AWS credentials are valid!
    echo.
) else (
    echo.
    echo [ERROR] AWS credentials not configured or expired!
    echo.
    echo Please configure AWS credentials:
    echo.
    echo Option 1: AWS SSO Login
    echo   aws sso login --profile your-profile
    echo.
    echo Option 2: Configure Access Keys
    echo   aws configure
    echo.
    echo Option 3: Environment Variables
    echo   set AWS_ACCESS_KEY_ID=your-key
    echo   set AWS_SECRET_ACCESS_KEY=your-secret
    echo   set AWS_DEFAULT_REGION=us-east-1
    echo.
)

pause
