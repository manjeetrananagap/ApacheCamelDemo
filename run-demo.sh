#!/bin/bash

echo "========================================"
echo "Apache Camel Middleware Integration Demo"
echo "========================================"
echo

echo "Checking Java version..."
java -version
if [ $? -ne 0 ]; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 11 or higher"
    exit 1
fi

echo
echo "Checking Maven..."
mvn -version
if [ $? -ne 0 ]; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven 3.6 or higher"
    exit 1
fi

echo
echo "Building the project..."
mvn clean compile
if [ $? -ne 0 ]; then
    echo "ERROR: Build failed"
    exit 1
fi

echo
echo "Starting Apache Camel Demo..."
echo
echo "Demo Features:"
echo "- File processing (place files in input/orders/)"
echo "- REST API (http://localhost:8080/api/orders/{id})"
echo "- Health check (http://localhost:8080/api/health)"
echo "- Service orchestration"
echo "- Protocol bridging"
echo
echo "Press Ctrl+C to stop the demo"
echo

mvn exec:java -Dexec.mainClass="com.middleware.demo.camel.CamelIntegrationDemo"

echo
echo "Demo completed!"