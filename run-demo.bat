@echo off
echo ========================================
echo Apache Camel Middleware Integration Demo
echo ========================================
echo.

echo Checking Java version...
java -version
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 11 or higher
    pause
    exit /b 1
)

echo.
echo Checking Maven...
mvn -version
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven is not installed or not in PATH
    echo Please install Maven 3.6 or higher
    pause
    exit /b 1
)

echo.
echo Building the project...
mvn clean compile
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

echo.
echo Starting Apache Camel Demo...
echo.
echo Demo Features:
echo - File processing (place files in input/orders/)
echo - REST API (http://localhost:8080/api/orders/{id})
echo - Health check (http://localhost:8080/api/health)
echo - Service orchestration
echo - Protocol bridging
echo.
echo Press Ctrl+C to stop the demo
echo.

mvn exec:java -Dexec.mainClass="com.middleware.demo.camel.CamelIntegrationDemo"

echo.
echo Demo completed!
pause