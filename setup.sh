#!/bin/bash

echo "===================================="
echo "Hospital Management System Setup"
echo "===================================="
echo

echo "Setting up Backend..."
cd "$(dirname "$0")/backend"
echo "Current directory: $(pwd)"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "[ERROR] Maven is not installed or not in PATH."
    echo "Please install Maven from: https://maven.apache.org/download.cgi"
    echo
else
    echo "[INFO] Maven found. Building backend..."
    mvn clean install
    if [ $? -eq 0 ]; then
        echo "[SUCCESS] Backend built successfully."
    else
        echo "[ERROR] Backend build failed."
    fi
fi

echo

echo "Setting up Frontend..."
cd "$(dirname "$0")/frontend"
echo "Current directory: $(pwd)"

# Check if Node.js is installed
if ! command -v node &> /dev/null; then
    echo "[ERROR] Node.js is not installed or not in PATH."
    echo "Please install Node.js from: https://nodejs.org/"
    echo
    exit 1
fi

# Check if npm is installed
if ! command -v npm &> /dev/null; then
    echo "[ERROR] npm is not installed or not in PATH."
    echo "Please install Node.js (which includes npm) from: https://nodejs.org/"
    echo
    exit 1
fi

echo "[INFO] Node.js and npm found. Installing frontend dependencies..."
npm install
if [ $? -eq 0 ]; then
    echo "[SUCCESS] Frontend dependencies installed successfully."
else
    echo "[ERROR] Frontend dependency installation failed."
    exit 1
fi

echo
echo "===================================="
echo "Setup Complete!"
echo "===================================="
echo
echo "To run the application:"
echo
echo "1. Backend (if Maven is available):"
echo "   cd backend"
echo "   mvn spring-boot:run"
echo "   (Runs on http://localhost:8080)"
echo
echo "2. Frontend:"
echo "   cd frontend"
echo "   npm start"
echo "   (Runs on http://localhost:4200)"
echo
echo "Note: Make sure to start the backend first, then the frontend."
echo
