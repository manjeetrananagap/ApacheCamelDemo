// Demo 4: Apache Camel - Routing, Transformation, and Orchestration
package com.middleware.demo.camel;

import org.apache.camel.builder.RouteBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Route 1: File-to-Queue Integration with Transformation
 * 
 * This route demonstrates:
 * - File monitoring and processing
 * - Content-based routing
 * - Data transformation (XML/JSON)
 * - Message enrichment
 * - Error handling
 */
public class FileToQueueRoute extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(FileToQueueRoute.class);

    @Override
    public void configure() throws Exception {
        
        // Configure error handling
        errorHandler(deadLetterChannel("direct:errorHandler")
            .maximumRedeliveries(3)
            .redeliveryDelay(1000));

        // Simple routing: File -> Transform -> Queue
        from("file:input/orders?noop=true&delay=5000")
            .routeId("file-to-queue-route")
            .log("Received file: ${header.CamelFileName}")
            
            // Content-based routing based on file extension
            .choice()
                .when(header("CamelFileName").endsWith(".xml"))
                    .log("Routing XML file to XML processor")
                    .to("direct:processXML")
                .when(header("CamelFileName").endsWith(".json"))
                    .log("Routing JSON file to JSON processor")
                    .to("direct:processJSON")
                .otherwise()
                    .log("Unsupported file format, routing to error handler")
                    .to("direct:errorHandler")
            .end();

        // XML Processing route
        from("direct:processXML")
            .routeId("xml-processing-route")
            .log("Processing XML file: ${header.CamelFileName}")
            .convertBodyTo(String.class)
            .process(new OrderEnrichmentProcessor())  // Enrich data
            .log("XML processing completed, sending to queue")
            .to("activemq:queue:orders");  // Send to message queue

        // JSON Processing route
        from("direct:processJSON")
            .routeId("json-processing-route")
            .log("Processing JSON file: ${header.CamelFileName}")
            .convertBodyTo(String.class)
            .process(new OrderEnrichmentProcessor())
            .log("JSON processing completed, sending to queue")
            .to("activemq:queue:orders");

        // Error handling route
        from("direct:errorHandler")
            .routeId("error-handling-route")
            .log("ERROR: Processing failed for file: ${header.CamelFileName}")
            .setHeader("ErrorTime", simple("${date:now:yyyy-MM-dd HH:mm:ss}"))
            .setHeader("ErrorReason", constant("Unsupported file format or processing error"))
            .to("file:output/errors?fileName=error-${date:now:yyyyMMdd-HHmmss}-${header.CamelFileName}")
            .log("Error file created in output/errors directory");
    }
}