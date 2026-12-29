package com.varsha.assignment9;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderLoggingController {

    private static final Logger log = LoggerFactory.getLogger(OrderLoggingController.class);

    @PostMapping("/{orderId}")
    public ResponseEntity<String> processOrder(
            @PathVariable String orderId,
            @RequestParam int quantity) {

        log.info("Processing order request orderId={}", orderId);

        if (quantity <= 0) {
            log.warn("Validation failed for orderId={}: quantity must be positive", orderId);
            return ResponseEntity.badRequest().body("Invalid quantity");
        }

        try {
            // Simulated order processing
            return ResponseEntity.ok("Order processed: " + orderId);
        } catch (Exception ex) {
            log.error("Service failure while processing orderId={}: {}", orderId, ex.getMessage());
            return ResponseEntity.internalServerError().body("Order processing failed");
        }
    }
}
