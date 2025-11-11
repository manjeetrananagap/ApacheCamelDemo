package com.middleware.demo.camel;

import org.apache.camel.CamelContext;
import org.apache.camel.impl.DefaultCamelContext;
import org.apache.camel.component.jms.JmsComponent;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main Application - Apache Camel Integration Demo
 * 
 * This demo showcases middleware roles in integration using Apache Camel:
 * 1. Message Routing (File -> Queue)
 * 2. Data Transformation (XML/JSON)
 * 3. Service Orchestration (Multi-step workflow)
 * 4. Protocol Bridge (REST -> SOAP simulation)
 * 5. Message Enrichment and Processing
 * 
 * Perfect for Eclipse IDE demonstration on Windows
 */
public class CamelIntegrationDemo {
    
    private static final Logger logger = LoggerFactory.getLogger(CamelIntegrationDemo.class);
    
    public static void main(String[] args) {
        logger.info("🚀 Starting Apache Camel Integration Demo");
        
        try {
            // Create Camel context
            CamelContext context = new DefaultCamelContext();
            
            // Configure ActiveMQ for JMS messaging
            setupActiveMQ(context);
            
            // Add all routes
            context.addRoutes(new FileToQueueRoute());
            context.addRoutes(new OrderOrchestrationRoute());
            context.addRoutes(new ProtocolBridgeRoute());
            
            // Start the context
            context.start();
            
            // Display demo information
            displayDemoInfo();
            
            // Create sample files for demonstration
            createSampleFiles();
            
            logger.info("✅ Camel routes started successfully!");
            logger.info("📁 Place files in 'input/orders' directory to see file processing");
            logger.info("🌐 REST API available at: http://localhost:8080/api/orders/{id}");
            logger.info("🏥 Health check at: http://localhost:8080/api/health");
            
            // Keep application running for demo
            logger.info("⏰ Demo will run for 5 minutes. Press Ctrl+C to stop earlier.");
            Thread.sleep(300000); // Run for 5 minutes
            
            // Shutdown gracefully
            logger.info("🛑 Shutting down Camel context...");
            context.stop();
            logger.info("✅ Demo completed successfully!");
            
        } catch (Exception e) {
            logger.error("❌ Error running Camel demo", e);
            System.exit(1);
        }
    }
    
    /**
     * Configure embedded ActiveMQ for JMS messaging
     */
    private static void setupActiveMQ(CamelContext context) throws Exception {
        logger.info("🔧 Setting up embedded ActiveMQ...");
        
        // Create ActiveMQ connection factory
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory();
        connectionFactory.setBrokerURL("vm://localhost?broker.persistent=false");
        
        // Create JMS component
        JmsComponent jmsComponent = new JmsComponent();
        jmsComponent.setConnectionFactory(connectionFactory);
        
        // Add JMS component to Camel context
        context.addComponent("activemq", jmsComponent);
        
        logger.info("✅ ActiveMQ configured successfully");
    }
    
    /**
     * Display comprehensive demo information
     */
    private static void displayDemoInfo() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("🎯 APACHE CAMEL MIDDLEWARE INTEGRATION DEMO");
        System.out.println("=".repeat(80));
        System.out.println();
        
        System.out.println("📋 DEMO FEATURES:");
        System.out.println("  1. 📁 File Processing & Routing");
        System.out.println("     • Monitors 'input/orders' directory");
        System.out.println("     • Supports XML and JSON files");
        System.out.println("     • Content-based routing");
        System.out.println("     • Error handling for unsupported formats");
        System.out.println();
        
        System.out.println("  2. 🔄 Service Orchestration");
        System.out.println("     • Multi-step order processing workflow");
        System.out.println("     • Order validation → Payment → Inventory → Fulfillment");
        System.out.println("     • Error handling and compensation");
        System.out.println("     • Queue-based messaging");
        System.out.println();
        
        System.out.println("  3. 🌐 Protocol Bridge (REST ↔ SOAP)");
        System.out.println("     • REST API endpoints");
        System.out.println("     • SOAP service simulation");
        System.out.println("     • Message format transformation");
        System.out.println("     • Health check endpoint");
        System.out.println();
        
        System.out.println("  4. 🔧 Data Enrichment");
        System.out.println("     • Custom message processors");
        System.out.println("     • Loyalty information addition");
        System.out.println("     • Pricing and fulfillment data");
        System.out.println("     • Multiple format support (JSON/XML/Text)");
        System.out.println();
        
        System.out.println("  5. ⏰ Periodic Processing");
        System.out.println("     • Timer-based demo order generation");
        System.out.println("     • Automated workflow demonstration");
        System.out.println();
        
        System.out.println("🔗 ENDPOINTS:");
        System.out.println("  • REST API: http://localhost:8080/api/orders/{id}");
        System.out.println("  • Health Check: http://localhost:8080/api/health");
        System.out.println("  • File Input: ./input/orders/");
        System.out.println("  • Error Output: ./output/errors/");
        System.out.println();
        
        System.out.println("🧪 TESTING:");
        System.out.println("  • Copy sample files to input/orders directory");
        System.out.println("  • Use curl or browser to test REST endpoints");
        System.out.println("  • Monitor console logs for processing details");
        System.out.println("  • Check output/errors for failed processing");
        System.out.println();
        
        System.out.println("=".repeat(80));
        System.out.println();
    }
    
    /**
     * Create sample files for demonstration
     */
    private static void createSampleFiles() {
        logger.info("📝 Creating sample demonstration files...");
        
        try {
            // This will be handled by the separate sample files creation
            logger.info("✅ Sample files will be available in the project structure");
        } catch (Exception e) {
            logger.warn("⚠️  Could not create sample files: {}", e.getMessage());
        }
    }
}