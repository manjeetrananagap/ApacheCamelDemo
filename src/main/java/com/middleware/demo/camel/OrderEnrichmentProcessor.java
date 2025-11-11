package com.middleware.demo.camel;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Custom Processor for Data Enrichment
 * 
 * This processor demonstrates:
 * - Custom message processing logic
 * - Data enrichment and transformation
 * - Header manipulation
 * - JSON processing
 * - Business logic integration
 */
public class OrderEnrichmentProcessor implements Processor {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderEnrichmentProcessor.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void process(Exchange exchange) throws Exception {
        String body = exchange.getIn().getBody(String.class);
        logger.info("Starting order enrichment process");

        try {
            // Enrich order with additional data
            String enrichedOrder = enrichOrderData(body);

            // Set enriched body
            exchange.getIn().setBody(enrichedOrder);
            
            // Add processing headers
            exchange.getIn().setHeader("Enriched", true);
            exchange.getIn().setHeader("ProcessedTime", System.currentTimeMillis());
            exchange.getIn().setHeader("ProcessedBy", "OrderEnrichmentProcessor");
            exchange.getIn().setHeader("EnrichmentVersion", "1.0");
            
            logger.info("Order enrichment completed successfully");
            
        } catch (Exception e) {
            logger.error("Error during order enrichment", e);
            
            // Set error headers
            exchange.getIn().setHeader("EnrichmentError", true);
            exchange.getIn().setHeader("ErrorMessage", e.getMessage());
            
            // Keep original body if enrichment fails
            exchange.getIn().setBody(body);
        }
    }

    /**
     * Enriches order data with additional information
     */
    private String enrichOrderData(String order) {
        try {
            // Check if the order is in JSON format
            if (order.trim().startsWith("{")) {
                return enrichJsonOrder(order);
            } else if (order.trim().startsWith("<")) {
                return enrichXmlOrder(order);
            } else {
                // Plain text order
                return enrichPlainTextOrder(order);
            }
        } catch (Exception e) {
            logger.warn("Failed to enrich order data, returning original: {}", e.getMessage());
            return order;
        }
    }

    /**
     * Enriches JSON format orders
     */
    private String enrichJsonOrder(String jsonOrder) throws Exception {
        ObjectNode orderNode = (ObjectNode) objectMapper.readTree(jsonOrder);
        
        // Add enrichment data
        orderNode.put("enrichedAt", java.time.LocalDateTime.now().toString());
        orderNode.put("processingId", "PROC-" + System.currentTimeMillis());
        
        // Add customer loyalty information (simulated)
        if (orderNode.has("customerId")) {
            ObjectNode loyaltyInfo = objectMapper.createObjectNode();
            loyaltyInfo.put("loyaltyLevel", "Gold");
            loyaltyInfo.put("loyaltyPoints", 1250);
            loyaltyInfo.put("discountEligible", true);
            orderNode.set("loyaltyInfo", loyaltyInfo);
        }
        
        // Add pricing information
        if (orderNode.has("items")) {
            orderNode.put("taxRate", 0.08);
            orderNode.put("shippingCost", 9.99);
            orderNode.put("processingFee", 2.50);
        }
        
        // Add fulfillment information
        ObjectNode fulfillmentInfo = objectMapper.createObjectNode();
        fulfillmentInfo.put("estimatedDelivery", java.time.LocalDate.now().plusDays(3).toString());
        fulfillmentInfo.put("warehouse", "WH-CENTRAL");
        fulfillmentInfo.put("carrier", "FastShip Express");
        orderNode.set("fulfillmentInfo", fulfillmentInfo);
        
        logger.debug("JSON order enriched with loyalty, pricing, and fulfillment information");
        return objectMapper.writeValueAsString(orderNode);
    }

    /**
     * Enriches XML format orders
     */
    private String enrichXmlOrder(String xmlOrder) {
        // For demo purposes, we'll add XML enrichment as comments and additional elements
        StringBuilder enrichedXml = new StringBuilder();
        
        // Add processing instruction
        enrichedXml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        enrichedXml.append("<!-- Order enriched by OrderEnrichmentProcessor at ")
                   .append(java.time.LocalDateTime.now())
                   .append(" -->\n");
        
        // Add the original XML with enrichment wrapper
        enrichedXml.append("<enrichedOrder>\n");
        enrichedXml.append("  <processingInfo>\n");
        enrichedXml.append("    <enrichedAt>").append(java.time.LocalDateTime.now()).append("</enrichedAt>\n");
        enrichedXml.append("    <processingId>PROC-").append(System.currentTimeMillis()).append("</processingId>\n");
        enrichedXml.append("    <loyaltyLevel>Gold</loyaltyLevel>\n");
        enrichedXml.append("    <discountApplied>5.00</discountApplied>\n");
        enrichedXml.append("  </processingInfo>\n");
        enrichedXml.append("  <originalOrder>\n");
        enrichedXml.append(xmlOrder);
        enrichedXml.append("\n  </originalOrder>\n");
        enrichedXml.append("</enrichedOrder>");
        
        logger.debug("XML order enriched with processing information");
        return enrichedXml.toString();
    }

    /**
     * Enriches plain text orders
     */
    private String enrichPlainTextOrder(String textOrder) {
        StringBuilder enrichedOrder = new StringBuilder();
        
        enrichedOrder.append("=== ORDER ENRICHMENT INFO ===\n");
        enrichedOrder.append("Processed At: ").append(java.time.LocalDateTime.now()).append("\n");
        enrichedOrder.append("Processing ID: PROC-").append(System.currentTimeMillis()).append("\n");
        enrichedOrder.append("Loyalty Level: Gold\n");
        enrichedOrder.append("Discount Applied: $5.00\n");
        enrichedOrder.append("Estimated Delivery: ").append(java.time.LocalDate.now().plusDays(3)).append("\n");
        enrichedOrder.append("==============================\n\n");
        enrichedOrder.append("=== ORIGINAL ORDER ===\n");
        enrichedOrder.append(textOrder);
        enrichedOrder.append("\n======================");
        
        logger.debug("Plain text order enriched with processing information");
        return enrichedOrder.toString();
    }

    /**
     * Simulates calling external services for data enrichment
     * In a real implementation, this would make actual service calls
     */
    private void callExternalEnrichmentServices(String orderId) {
        // Simulate service calls
        logger.debug("Calling customer service for order: {}", orderId);
        logger.debug("Calling inventory service for order: {}", orderId);
        logger.debug("Calling pricing service for order: {}", orderId);
        logger.debug("Calling loyalty service for order: {}", orderId);
    }
}