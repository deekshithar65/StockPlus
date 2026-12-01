#!/bin/bash
# Test Script for StockPulse Application

echo "=== StockPulse Application Test Script ==="

# Check if Maven is available
if ! command -v mvn &> /dev/null; then
    echo "Maven is not installed or not in PATH"
    exit 1
fi

echo "Maven is available"

# Navigate to backend directory
cd StockPulse/backend

# Clean and compile
echo "Cleaning and compiling backend..."
mvn clean compile

if [ $? -eq 0 ]; then
    echo "✅ Backend compiled successfully"
else
    echo "❌ Backend compilation failed"
    exit 1
fi

# Check if Node.js is available for frontend
if command -v node &> /dev/null; then
    echo "Node.js is available"
    cd ../frontend
    # Check if package.json exists
    if [ -f "package.json" ]; then
        echo "Frontend package.json found"
    else
        echo "Frontend package.json not found"
    fi
else
    echo "Node.js is not available"
fi

echo "=== Test Script Completed ==="