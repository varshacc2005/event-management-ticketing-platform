package com.training.day18;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Day 18 (Task 1): Buggy Ticket Checkout Application.
 *
 * Intentionally triggers three common Java runtime exceptions and captures
 * their real JVM stack traces so they can be inspected and analyzed with
 * AI debugging assistants (e.g., GitHub Copilot).
 */
public class BuggyTicketCheckoutApp {

    record TicketHold(String holdId, String promoCode, boolean expired) {}

    public static void main(String[] args) {
        System.out.println("=== Day 18: Stack Trace Generation for AI Debugging ===");

        runScenario("Scenario 1: Helpful NullPointerException", BuggyTicketCheckoutApp::triggerNullPointer);
        runScenario("Scenario 2: ConcurrentModificationException", BuggyTicketCheckoutApp::triggerConcurrentModification);
        runScenario("Scenario 3: Chained Exception (Caused by)", BuggyTicketCheckoutApp::triggerChainedException);
    }

    private static void runScenario(String title, Runnable scenario) {
        System.out.println("\n--- " + title + " ---");
        try {
            scenario.run();
        } catch (RuntimeException ex) {
            System.out.println(formatStackTrace(ex));
        }
    }

    // Bug 1: Calling a method on a nullable promoCode without a null check
    private static void triggerNullPointer() {
        TicketHold hold = new TicketHold("HOLD-101", null, false);
        String normalized = normalizePromoCode(hold);
        System.out.println("Normalized promo: " + normalized);
    }

    private static String normalizePromoCode(TicketHold hold) {
        // Java 17+ Helpful NullPointerException pinpoints `hold.promoCode()` as null
        return hold.promoCode().trim().toUpperCase();
    }

    // Bug 2: Modifying an ArrayList directly while iterating with an enhanced for-loop
    private static void triggerConcurrentModification() {
        List<TicketHold> holds = new ArrayList<>(List.of(
                new TicketHold("HOLD-201", "EARLY10", true),
                new TicketHold("HOLD-202", "VIP20", false),
                new TicketHold("HOLD-203", "STUDENT", true)
        ));
        purgeExpiredHolds(holds);
    }

    private static void purgeExpiredHolds(List<TicketHold> holds) {
        for (TicketHold hold : holds) {
            if (hold.expired()) {
                holds.remove(hold); // Triggers ConcurrentModificationException on next iteration
            }
        }
    }

    // Bug 3: Multi-frame chained exception where root cause is hidden under a wrapper exception
    private static void triggerChainedException() {
        processCheckoutBatch("ORD-301", "two");
    }

    private static void processCheckoutBatch(String orderId, String rawQuantity) {
        try {
            int qty = parseQuantity(rawQuantity);
            System.out.println("Order " + orderId + " quantity=" + qty);
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Checkout failed for order " + orderId, ex);
        }
    }

    private static int parseQuantity(String rawQuantity) {
        return Integer.parseInt(rawQuantity);
    }

    private static String formatStackTrace(Throwable throwable) {
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        return sw.toString().trim();
    }
}
