# Apache Camel Middleware Integration Demo

## 🎯 Overview

This project demonstrates **Middleware Roles in Integration** using Apache Camel as the integration framework. It showcases various enterprise integration patterns and middleware capabilities including message routing, data transformation, service orchestration, and protocol bridging.

## 🏗️ Architecture

The demo implements four main integration patterns:

### 1. **File-to-Queue Integration** (`FileToQueueRoute`)
- **Purpose**: Demonstrates file monitoring, content-based routing, and message transformation
- **Flow**: File System → Content Router → Data Transformer → Message Queue
- **Features**:
  - Monitors `input/orders` directory for new files
  - Content-based routing (XML vs JSON vs other formats)
  - Data enrichment through custom processors
  - Error handling for unsupported formats

### 2. **Service Orchestration** (`OrderOrchestrationRoute`)
- **Purpose**: Shows multi-step business process orchestration
- **Flow**: Queue → Validate → Payment → Inventory → Fulfillment → Completion
- **Features**:
  - Sequential service calls with error handling
  - Compensation logic for failed transactions
  - Service simulation with realistic processing times
  - Status tracking and monitoring

### 3. **Protocol Bridge** (`ProtocolBridgeRoute`)
- **Purpose**: Bridges different communication protocols and message formats
- **Flow**: REST API → SOAP Service → JSON Response
- **Features**:
  - REST endpoint exposure (`/api/orders/{id}`)
  - SOAP service simulation
  - Message format transformation (JSON ↔ XML)
  - Health check endpoint (`/api/health`)

### 4. **Data Enrichment** (`OrderEnrichmentProcessor`)
- **Purpose**: Demonstrates custom message processing and data enrichment
- **Features**:
  - Multi-format support (JSON, XML, Plain Text)
  - Customer loyalty information addition
  - Pricing and fulfillment data enhancement
  - Processing metadata injection

## 🚀 Quick Start Guide

### Prerequisites
- **Java 11** or higher
- **Maven 3.6+**
- **Eclipse IDE** (recommended for Windows development)
- **Git** (for version control)

### Eclipse IDE Setup (Windows)

1. **Clone the Repository**:
   ```bash
   git clone <repository-url>
   cd ApacheCamelDemo
   ```

2. **Import into Eclipse**:
   - Open Eclipse IDE
   - File → Import → Existing Maven Projects
   - Browse to the `ApacheCamelDemo` directory
   - Select the project and click Finish

3. **Build the Project**:
   - Right-click on project → Run As → Maven clean
   - Right-click on project → Run As → Maven install

4. **Run the Demo**:
   - Right-click on `CamelIntegrationDemo.java`
   - Run As → Java Application

### Command Line Setup

```bash
# Build the project
mvn clean compile

# Run the demo
mvn exec:java -Dexec.mainClass="com.middleware.demo.camel.CamelIntegrationDemo"

# Or using Maven Camel plugin
mvn camel:run
```

## 🧪 Testing the Demo

### 1. File Processing Test
```bash
# Copy sample files to trigger processing
cp input/orders/sample-order.json input/orders/test-order-1.json
cp input/orders/sample-order.xml input/orders/test-order-2.xml
cp input/orders/invalid-order.txt input/orders/test-error.txt
```

### 2. REST API Test
```bash
# Test order retrieval
curl http://localhost:8080/api/orders/ORD-12345

# Health check
curl http://localhost:8080/api/health
```

### 3. Monitor Logs
- Console output shows real-time processing
- Log file: `logs/camel-demo.log`
- Error files: `output/errors/`

## 📁 Project Structure

```
ApacheCamelDemo/
├── src/main/java/com/middleware/demo/camel/
│   ├── CamelIntegrationDemo.java          # Main application
│   ├── FileToQueueRoute.java              # File processing route
│   ├── OrderOrchestrationRoute.java       # Service orchestration
│   ├── ProtocolBridgeRoute.java           # REST/SOAP bridge
│   └── OrderEnrichmentProcessor.java      # Data enrichment
├── src/main/resources/
│   └── logback.xml                        # Logging configuration
├── input/orders/                          # Input directory
│   ├── sample-order.json                  # Sample JSON order
│   ├── sample-order.xml                   # Sample XML order
│   └── invalid-order.txt                  # Error test file
├── output/errors/                         # Error output directory
├── logs/                                  # Log files
├── .project                               # Eclipse project file
├── .classpath                             # Eclipse classpath
├── .settings/                             # Eclipse settings
├── pom.xml                                # Maven configuration
└── README.md                              # This file
```

## 🔧 Configuration

### Maven Dependencies
- **Apache Camel Core**: Integration framework
- **ActiveMQ**: JMS messaging (embedded)
- **Jetty**: HTTP server for REST endpoints
- **Jackson**: JSON/XML processing
- **Logback**: Logging framework

### Key Configuration Points
- **REST Port**: 8080 (configurable in `ProtocolBridgeRoute`)
- **File Polling**: 5-second intervals
- **JMS Broker**: Embedded ActiveMQ (vm://localhost)
- **Log Level**: INFO (DEBUG for demo classes)

## 🎭 Demo Scenarios

### Scenario 1: File Processing Workflow
1. Place JSON/XML files in `input/orders/`
2. Watch console for processing logs
3. Files are enriched and sent to message queue
4. Invalid files are moved to `output/errors/`

### Scenario 2: Service Orchestration
1. Orders from file processing enter orchestration
2. Sequential validation → payment → inventory → fulfillment
3. Success/failure routing with compensation
4. Completed orders logged with full trace

### Scenario 3: Protocol Integration
1. REST API calls trigger SOAP service simulation
2. Message format transformation (JSON ↔ XML)
3. Response enrichment and formatting
4. Health monitoring and status checks

### Scenario 4: Periodic Processing
1. Timer generates demo orders every 30 seconds
2. Automatic workflow demonstration
3. End-to-end processing visibility

## 🔍 Monitoring & Troubleshooting

### Log Analysis
- **Console**: Real-time processing events
- **File Logs**: Persistent logging in `logs/camel-demo.log`
- **Error Files**: Failed processing in `output/errors/`

### Common Issues
1. **Port 8080 in use**: Change port in `ProtocolBridgeRoute`
2. **File permissions**: Ensure read/write access to input/output directories
3. **Java version**: Requires Java 11+
4. **Maven dependencies**: Run `mvn clean install` to resolve

### Performance Monitoring
- Processing times logged for each step
- Queue depths visible in logs
- Error rates tracked in error directory

## 🎓 Learning Objectives

This demo teaches:
- **Enterprise Integration Patterns**: Practical implementation
- **Apache Camel Framework**: Core concepts and components
- **Middleware Architecture**: Service orchestration and routing
- **Message Transformation**: Multi-format data processing
- **Error Handling**: Robust integration patterns
- **Protocol Bridging**: REST/SOAP integration
- **Monitoring**: Logging and observability

## 🔗 Useful Resources

- [Apache Camel Documentation](https://camel.apache.org/manual/)
- [Enterprise Integration Patterns](https://www.enterpriseintegrationpatterns.com/)
- [Eclipse IDE for Java](https://www.eclipse.org/ide/)
- [Maven Getting Started](https://maven.apache.org/guides/getting-started/)

## 📝 Notes for Presentation

- **Demo Duration**: 5 minutes (configurable)
- **Windows Compatible**: Tested on Windows 10/11
- **Eclipse Ready**: Pre-configured project files
- **Self-Contained**: Embedded messaging and web server
- **Educational**: Comprehensive logging and documentation

---

**Perfect for showcasing middleware integration capabilities in Eclipse IDE on Windows! 🚀**