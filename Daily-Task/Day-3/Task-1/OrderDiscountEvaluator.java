/**
 * Day 3 (Task 1) - Control Flow (if/else and switch):
 * Evaluates event ticket tier pricing, membership discounts, and bulk order rules.
 */
public class OrderDiscountEvaluator {

    public static void main(String[] args) {
        System.out.println("=== Day 3 / Task 1: Order Discount Evaluator (if/else & switch) ===");

        evaluateOrder("VIP", "GOLD", 3);
        evaluateOrder("STANDARD", "SILVER", 4);
        evaluateOrder("EARLY_BIRD", "NONE", 1);
        evaluateOrder("VIP", "GOLD", 6);      // Exceeds max limit of 4
        evaluateOrder("UNKNOWN", "NONE", 2);  // Invalid tier handling
    }

    /**
     * Computes final ticket pricing using switch for tier lookup and if/else for validation & discounts.
     */
    public static void evaluateOrder(String tier, String membership, int quantity) {
        if (quantity <= 0 || quantity > 4) {
            System.out.println("[REJECTED] Tier=" + tier + ", Qty=" + quantity
                    + " -> Quantity must be between 1 and 4.");
            return;
        }

        double unitPrice;
        switch (tier.toUpperCase()) {
            case "VIP":
                unitPrice = 2500.0;
                break;
            case "STANDARD":
                unitPrice = 1200.0;
                break;
            case "EARLY_BIRD":
                unitPrice = 800.0;
                break;
            default:
                System.out.println("[REJECTED] Unknown ticket tier: " + tier);
                return;
        }

        double discountRate;
        if ("GOLD".equalsIgnoreCase(membership)) {
            discountRate = 0.20;
        } else if ("SILVER".equalsIgnoreCase(membership)) {
            discountRate = 0.10;
        } else {
            discountRate = 0.0;
        }

        // Additional bulk bonus for 3+ tickets
        if (quantity >= 3 && discountRate < 0.25) {
            discountRate += 0.05;
        }

        double gross = unitPrice * quantity;
        double netTotal = gross * (1.0 - discountRate);

        System.out.printf("[APPROVED] Tier=%-10s | Member=%-6s | Qty=%d | Discount=%.0f%% | Net=INR %.2f%n",
                tier, membership, quantity, discountRate * 100, netTotal);
    }
}
