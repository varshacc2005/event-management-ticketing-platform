package com.training.day18;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Day 18 (Task 2): Fixed Ticket Checkout Application.
 *
 * Applies verified fixes for all three defects diagnosed from Task 1 stack traces:
 * 1. Null-safe promo code normalization.
 * 2. Safe collection removal via List.removeIf() instead of mutating during for-each.
 * 3. Input validation before parsing with clear, non-crashing fallback/error handling.
 */
public class FixedTicketCheckoutApp {

    record TicketHold(String holdId, String promoCode, boolean expired) {}

    public static void main(String[] args) {
        System.out.println("=== Day 18: Verified Fixes After Stack Trace Analysis ===");

        // Fix 1: Null-safe promo code handling
        TicketHold noPromoHold = new TicketHold("HOLD-101", null, false);
        System.out.println("Scenario 1 (Null-safe promo): " + normalizePromoCode(noPromoHold));

        // Fix 2: Safe removal without ConcurrentModificationException
        List<TicketHold> holds = new ArrayList<>(List.of(
                new TicketHold("HOLD-201", "EARLY10", true),
                new TicketHold("HOLD-202", "VIP20", false),
                new TicketHold("HOLD-203", "STUDENT", true)
        ));
        purgeExpiredHolds(holds);
        System.out.println("Scenario 2 (Active holds remaining): " + holds);

        // Fix 3: Validated quantity parsing with explicit error reporting
        System.out.println("Scenario 3a (Valid quantity): " + processCheckoutBatch("ORD-301", "2"));
        System.out.println("Scenario 3b (Invalid quantity): " + processCheckoutBatch("ORD-302", "two"));
    }

    static String normalizePromoCode(TicketHold hold) {
        Objects.requireNonNull(hold, "hold must not be null");
        if (hold.promoCode() == null || hold.promoCode().isBlank()) {
            return "NONE";
        }
        return hold.promoCode().trim().toUpperCase();
    }

    static void purgeExpiredHolds(List<TicketHold> holds) {
        Objects.requireNonNull(holds, "holds must not be null");
        holds.removeIf(TicketHold::expired);
    }

    static String processCheckoutBatch(String orderId, String rawQuantity) {
        if (rawQuantity == null || !rawQuantity.trim().matches("\\d+")) {
            return "Order " + orderId + " rejected: invalid numeric quantity '" + rawQuantity + "'";
        }
        int qty = Integer.parseInt(rawQuantity.trim());
        if (qty <= 0) {
            return "Order " + orderId + " rejected: quantity must be positive";
        }
        return "Order " + orderId + " processed (quantity=" + qty + ")";
    }
}
