@echo off
echo ====================================
echo Hospital Management System Setup
echo ====================================
echo.

echo Setting up Backend...
cd /d "%~dp0backend"
echo Current directory: %cd%

REM Check if Maven is installed
where mvn >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Maven is not installed or not in PATH.
    echo Please install Maven from: https://maven.apache.org/download.cgi
    echo.
    goto :frontend_setup
)

echo [INFO] Maven found. Building backend...
mvn clean install
if %errorlevel% neq 0 (
    echo [ERROR] Backend build failed.
    goto :frontend_setup
)

echo [SUCCESS] Backend built successfully.
echo.

:frontend_setup
echo Setting up Frontend...
cd /d "%~dp0frontend"
echo Current directory: %cd%

REM Check if Node.js is installed
where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] Node.js is not installed or not in PATH.
    echo Please install Node.js from: https://nodejs.org/
    echo.
    goto :end
)

REM Check if npm is installed
where npm >nul 2>&1
if %errorlevel% neq 0 (
    echo [ERROR] npm is not installed or not in PATH.
    echo Please install Node.js (which includes npm) from: https://nodejs.org/
    echo.
    goto :end
)

echo [INFO] Node.js and npm found. Installing frontend dependencies...
call npm install
if %errorlevel% neq 0 (
    echo [ERROR] Frontend dependency installation failed.
    goto :end
)

echo [SUCCESS] Frontend dependencies installed successfully.
echo.

:end
echo ====================================
echo Setup Complete!
echo ====================================
echo.
echo To run the application:
echo.
echo 1. Backend (if Maven is available):
echo    cd backend
echo    mvn spring-boot:run
echo    (Runs on http://localhost:8080)
echo.
echo 2. Frontend:
echo    cd frontend
echo    npm start
echo    (Runs on http://localhost:4200)
echo.
echo Note: Make sure to start the backend first, then the frontend.
echo.
pause
