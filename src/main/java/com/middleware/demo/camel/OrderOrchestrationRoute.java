package com.middleware.demo.camel;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.Exchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Route 2: Service Orchestration - Multi-step Process
 * 
 * This route demonstrates:
 * - Service orchestration and workflow management
 * - Sequential processing steps
 * - Conditional routing based on validation results
 * - Integration with multiple external services
 * - Error handling and compensation
 */
public class OrderOrchestrationRoute extends RouteBuilder {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderOrchestrationRoute.class);

    @Override
    public void configure() throws Exception {

        // Configure global error handling
        errorHandler(deadLetterChannel("activemq:queue:failed-orders")
            .maximumRedeliveries(2)
            .redeliveryDelay(2000));

        // Orchestrated workflow: Order -> Validate -> Payment -> Inventory -> Fulfillment
        from("activemq:queue:orders")
            .routeId("order-orchestration-route")
            .log("Starting order orchestration for order: ${body}")
            .setHeader("OrderStartTime", simple("${date:now:yyyy-MM-dd HH:mm:ss}"))

            // Step 1: Validate order
            .to("direct:validateOrder")

            // Step 2: Process payment (only if validation passed)
            .to("direct:processPayment")

            // Step 3: Reserve inventory
            .to("direct:reserveInventory")

            // Step 4: Create shipment
            .to("direct:createShipment")

            .setHeader("OrderCompletedTime", simple("${date:now:yyyy-MM-dd HH:mm:ss}"))
            .log("Order orchestration completed successfully for: ${body}")
            .to("activemq:queue:completed-orders");

        // Validate Order service
        from("direct:validateOrder")
            .routeId("validate-order-route")
            .log("Step 1: Validating order...")
            .process(exchange -> {
                // Simulate order validation logic
                String orderBody = exchange.getIn().getBody(String.class);
                boolean isValid = orderBody != null && orderBody.contains("orderId");
                
                exchange.getIn().setHeader("OrderValid", isValid);
                exchange.getIn().setHeader("ValidationTime", System.currentTimeMillis());
                
                if (isValid) {
                    logger.info("Order validation successful");
                } else {
                    logger.warn("Order validation failed - missing orderId");
                }
            })
            .choice()
                .when(header("OrderValid").isEqualTo(true))
                    .log("✓ Order validation passed")
                .otherwise()
                    .log("✗ Order validation failed - routing to failed orders")
                    .to("activemq:queue:failed-orders")
                    .stop()
            .end();

        // Payment service
        from("direct:processPayment")
            .routeId("process-payment-route")
            .log("Step 2: Processing payment...")
            .setHeader("PaymentStartTime", simple("${date:now:HH:mm:ss}"))
            .process(exchange -> {
                // Simulate payment processing
                Thread.sleep(1000); // Simulate processing time
                exchange.getIn().setHeader("PaymentStatus", "SUCCESS");
                exchange.getIn().setHeader("TransactionId", "TXN-" + System.currentTimeMillis());
            })
            .log("✓ Payment processed successfully - Transaction ID: ${header.TransactionId}");

        // Inventory service
        from("direct:reserveInventory")
            .routeId("reserve-inventory-route")
            .log("Step 3: Reserving inventory...")
            .setHeader("InventoryStartTime", simple("${date:now:HH:mm:ss}"))
            .process(exchange -> {
                // Simulate inventory reservation
                Thread.sleep(800); // Simulate processing time
                exchange.getIn().setHeader("InventoryReserved", true);
                exchange.getIn().setHeader("ReservationId", "RES-" + System.currentTimeMillis());
            })
            .log("✓ Inventory reserved successfully - Reservation ID: ${header.ReservationId}");

        // Fulfillment service
        from("direct:createShipment")
            .routeId("create-shipment-route")
            .log("Step 4: Creating shipment...")
            .setHeader("ShipmentStartTime", simple("${date:now:HH:mm:ss}"))
            .process(exchange -> {
                // Simulate shipment creation
                Thread.sleep(1200); // Simulate processing time
                exchange.getIn().setHeader("ShipmentCreated", true);
                exchange.getIn().setHeader("TrackingNumber", "TRACK-" + System.currentTimeMillis());
            })
            .log("✓ Shipment created successfully - Tracking Number: ${header.TrackingNumber}");

        // Monitor completed orders
        from("activemq:queue:completed-orders")
            .routeId("completed-orders-monitor")
            .log("📦 ORDER COMPLETED: ${body}")
            .log("   Transaction ID: ${header.TransactionId}")
            .log("   Reservation ID: ${header.ReservationId}")
            .log("   Tracking Number: ${header.TrackingNumber}")
            .log("   Processing Time: ${header.OrderStartTime} - ${header.OrderCompletedTime}");

        // Monitor failed orders
        from("activemq:queue:failed-orders")
            .routeId("failed-orders-monitor")
            .log("❌ ORDER FAILED: ${body}")
            .to("file:output/errors?fileName=failed-order-${date:now:yyyyMMdd-HHmmss}.txt");
    }
}