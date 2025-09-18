#!/bin/bash

echo "Building Inventory Management System..."
echo

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven:"
    echo "  Ubuntu/Debian: sudo apt install maven"
    echo "  CentOS/RHEL: sudo yum install maven"
    echo "  macOS: brew install maven"
    echo
    exit 1
fi

echo "Maven found. Starting build process..."
echo

# Clean previous builds
echo "[1/3] Cleaning previous builds..."
mvn clean

# Compile and package
echo
echo "[2/3] Compiling and packaging..."
mvn package

# Check if build was successful
if [ -f "target/inventory-management.jar" ]; then
    echo
    echo "[3/3] Build completed successfully!"
    echo
    echo "JAR file created: target/inventory-management.jar"
    echo
    echo "To run the application:"
    echo "  java -jar target/inventory-management.jar"
    echo
    echo "Or double-click the JAR file if Java is properly configured."
    echo
    
    # Ask if user wants to run the application now
    read -p "Do you want to run the application now? (y/n): " choice
    if [[ $choice == [Yy]* ]]; then
        echo
        echo "Starting Inventory Management System..."
        java -jar target/inventory-management.jar
    fi
else
    echo
    echo "BUILD FAILED!"
    echo "Please check the error messages above."
    echo
    echo "Common fixes:"
    echo "1. Make sure you're in the correct directory with pom.xml"
    echo "2. Check internet connection (Maven needs to download dependencies)"
    echo "3. Verify Java JDK is installed: java -version"
    echo
fi

echo "Build process completed using Maven Daemon (mvnd) for faster builds!"