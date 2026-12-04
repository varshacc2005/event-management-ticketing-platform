package com.training.day17;

import java.util.List;

/**
 * Day 17 (Task 2): IDE & Debugging Practice Application.
 *
 * Structured to practice:
 * - Line & Conditional Breakpoints (e.g., orderId == 103 or price < 0)
 * - Logpoints (logging ticket details without pausing execution)
 * - Step Over / Step Into / Step Out across calculateTotal -> applyDiscount
 * - Watch Variables & Call Stack inspection
 * - Hot Code Replace (editing discountRate while paused in debug mode)
 */
public class DebuggingWorkflowApp {

    record TicketOrder(int orderId, String eventName, int quantity, double unitPrice) {}

    public static void main(String[] args) {
        System.out.println("=== Day 17: IDE & Debugging Workflow Demo ===");

        List<TicketOrder> orders = List.of(
                new TicketOrder(101, "Tech Conference", 2, 1500.0),
                new TicketOrder(102, "Music Fest", 4, 800.0),
                new TicketOrder(103, "Workshop Pass", 1, -200.0), // Edge case for conditional breakpoint: order.unitPrice() < 0
                new TicketOrder(104, "VIP Gala", 3, 2500.0)
        );

        double grandTotal = 0.0;
        for (TicketOrder order : orders) {
            // Suggested Conditional Breakpoint: order.orderId() == 103 || order.unitPrice() < 0
            // Suggested Logpoint: "Processing order {order.orderId()} for {order.eventName()}"
            double orderTotal = processOrder(order);
            grandTotal += orderTotal;
            System.out.printf("Order #%d (%s): finalTotal=%.2f%n",
                    order.orderId(), order.eventName(), orderTotal);
        }

        System.out.printf("Grand Total across valid orders: %.2f%n", grandTotal);
    }

    private static double processOrder(TicketOrder order) {
        if (order.unitPrice() <= 0 || order.quantity() <= 0) {
            // Practice Step Out from here after inspecting call stack frames
            return 0.0;
        }
        double subtotal = calculateSubtotal(order.quantity(), order.unitPrice());
        return applyDiscount(subtotal);
    }

    private static double calculateSubtotal(int quantity, double unitPrice) {
        // Practice Step Into from processOrder() and inspect local variables
        return quantity * unitPrice;
    }

    private static double applyDiscount(double subtotal) {
        // Practice Hot Code Replace: change discountRate (e.g. 0.10 -> 0.15) while paused in debug mode
        double discountRate = (subtotal >= 5000.0) ? 0.10 : 0.0;
        double discount = subtotal * discountRate;
        return subtotal - discount;
    }
}
