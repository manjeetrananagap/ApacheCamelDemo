package com.middleware.demo.camel;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.Exchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Route 3: Message Transformation - Protocol Bridge
 * 
 * This route demonstrates:
 * - Protocol bridging (REST to SOAP simulation)
 * - Message format transformation
 * - Header manipulation
 * - Custom message processing
 * - Integration between different communication protocols
 */
public class ProtocolBridgeRoute extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(ProtocolBridgeRoute.class);

    @Override
    public void configure() throws Exception {

        // Configure REST endpoint using Jetty
        restConfiguration()
            .component("jetty")
            .host("0.0.0.0")
            .port(8080)
            .bindingMode("json");

        // REST API endpoint
        rest("/api")
            .get("/orders/{id}")
                .routeId("rest-api-endpoint")
                .to("direct:rest-to-soap-bridge")
            .get("/health")
                .routeId("health-check")
                .to("direct:healthCheck");

        // Bridge between different protocols and formats
        from("direct:rest-to-soap-bridge")
            .routeId("rest-to-soap-bridge")
            .log("REST request received for order ID: ${header.id}")
            .setHeader("RequestTime", simple("${date:now:yyyy-MM-dd HH:mm:ss}"))

            // Transform REST to SOAP format
            .process(exchange -> {
                String orderId = exchange.getIn().getHeader("id", String.class);
                String soapRequest = createSoapRequest(orderId);
                exchange.getIn().setBody(soapRequest);
                exchange.getIn().setHeader("Content-Type", "text/xml");
                exchange.getIn().setHeader("SOAPAction", "getOrder");
                
                logger.info("Transformed REST request to SOAP format for order: {}", orderId);
            })

            // Simulate calling legacy SOAP service
            .to("direct:simulateSoapService")

            // Transform SOAP response back to JSON
            .process(exchange -> {
                String soapResponse = exchange.getIn().getBody(String.class);
                String jsonResponse = transformSoapToJson(soapResponse);
                exchange.getIn().setBody(jsonResponse);
                exchange.getIn().setHeader("Content-Type", "application/json");
                
                logger.info("Transformed SOAP response back to JSON format");
            })
            .log("Protocol bridge completed - Response: ${body}");

        // Simulate SOAP service response
        from("direct:simulateSoapService")
            .routeId("simulate-soap-service")
            .log("Calling legacy SOAP service...")
            .process(exchange -> {
                // Simulate SOAP service processing time
                Thread.sleep(500);
                
                String soapRequest = exchange.getIn().getBody(String.class);
                String orderId = extractOrderIdFromSoap(soapRequest);
                String soapResponse = createSoapResponse(orderId);
                
                exchange.getIn().setBody(soapResponse);
                logger.info("SOAP service simulation completed for order: {}", orderId);
            });

        // Health check endpoint
        from("direct:healthCheck")
            .routeId("health-check-route")
            .setBody(constant("{\"status\":\"UP\",\"service\":\"Apache Camel Demo\",\"timestamp\":\"${date:now:yyyy-MM-dd HH:mm:ss}\"}"))
            .setHeader("Content-Type", constant("application/json"));

        // Timer-based route to demonstrate periodic processing
        from("timer:demo-timer?period=30000&delay=10000")
            .routeId("periodic-demo-route")
            .log("🔄 Periodic demo execution - demonstrating timer-based integration")
            .setBody(constant("{\"orderId\":\"DEMO-${date:now:yyyyMMddHHmmss}\",\"status\":\"demo\",\"timestamp\":\"${date:now:yyyy-MM-dd HH:mm:ss}\"}"))
            .to("activemq:queue:demo-orders")
            .log("Demo order sent to queue for processing");
    }

    /**
     * Creates a SOAP request from the order ID
     */
    private String createSoapRequest(String orderId) {
        return String.format(
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
            "<soap:Header/>" +
            "<soap:Body>" +
            "<GetOrder xmlns=\"http://middleware.demo.com/orders\">" +
            "<OrderId>%s</OrderId>" +
            "</GetOrder>" +
            "</soap:Body>" +
            "</soap:Envelope>", orderId);
    }

    /**
     * Creates a SOAP response for the given order ID
     */
    private String createSoapResponse(String orderId) {
        return String.format(
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
            "<soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\">" +
            "<soap:Header/>" +
            "<soap:Body>" +
            "<GetOrderResponse xmlns=\"http://middleware.demo.com/orders\">" +
            "<Order>" +
            "<OrderId>%s</OrderId>" +
            "<CustomerName>Demo Customer</CustomerName>" +
            "<Product>Sample Product</Product>" +
            "<Quantity>2</Quantity>" +
            "<Price>99.99</Price>" +
            "<Status>Processing</Status>" +
            "<OrderDate>%s</OrderDate>" +
            "</Order>" +
            "</GetOrderResponse>" +
            "</soap:Body>" +
            "</soap:Envelope>", 
            orderId, 
            java.time.LocalDateTime.now().toString());
    }

    /**
     * Extracts order ID from SOAP request
     */
    private String extractOrderIdFromSoap(String soapRequest) {
        // Simple extraction for demo purposes
        int start = soapRequest.indexOf("<OrderId>") + 9;
        int end = soapRequest.indexOf("</OrderId>");
        return soapRequest.substring(start, end);
    }

    /**
     * Transforms SOAP response to JSON format
     */
    private String transformSoapToJson(String soapResponse) {
        // Simple transformation for demo purposes
        // In real implementation, you would use proper XML to JSON conversion
        try {
            String orderId = extractValueFromXml(soapResponse, "OrderId");
            String customerName = extractValueFromXml(soapResponse, "CustomerName");
            String product = extractValueFromXml(soapResponse, "Product");
            String quantity = extractValueFromXml(soapResponse, "Quantity");
            String price = extractValueFromXml(soapResponse, "Price");
            String status = extractValueFromXml(soapResponse, "Status");
            String orderDate = extractValueFromXml(soapResponse, "OrderDate");

            return String.format(
                "{" +
                "\"orderId\":\"%s\"," +
                "\"customerName\":\"%s\"," +
                "\"product\":\"%s\"," +
                "\"quantity\":%s," +
                "\"price\":%s," +
                "\"status\":\"%s\"," +
                "\"orderDate\":\"%s\"," +
                "\"transformedAt\":\"%s\"" +
                "}",
                orderId, customerName, product, quantity, price, status, orderDate,
                java.time.LocalDateTime.now().toString()
            );
        } catch (Exception e) {
            logger.error("Error transforming SOAP to JSON", e);
            return "{\"error\":\"Transformation failed\",\"message\":\"" + e.getMessage() + "\"}";
        }
    }

    /**
     * Helper method to extract values from XML
     */
    private String extractValueFromXml(String xml, String tagName) {
        String startTag = "<" + tagName + ">";
        String endTag = "</" + tagName + ">";
        int start = xml.indexOf(startTag);
        int end = xml.indexOf(endTag);
        
        if (start != -1 && end != -1) {
            return xml.substring(start + startTag.length(), end);
        }
        return "";
    }
}