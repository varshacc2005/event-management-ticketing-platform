import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Day 10 - Driver comparing InitialDraftOrder flaws vs ReviewedOrder guarantees.
 */
public class OrderManagerApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("   DAY 10: AI BOILERPLATE REVIEW & VERIFIED OOP     ");
        System.out.println("====================================================");

        // 1. Demonstrate risks in unreviewed boilerplate draft
        InitialDraftOrder draft = new InitialDraftOrder("ORD-01", "invalid-email", -500.0);
        draft.getItemNames().add("Bypassed Item"); // External caller mutates internal state directly
        System.out.println("InitialDraftOrder allowed negative total (" + draft.totalAmount
                + ") and unvalidated email (" + draft.customerEmail + ").");

        // 2. Demonstrate manually verified ReviewedOrder
        OrderItem vipPass = new OrderItem("SKU-VIP", "VIP Summit Pass", 2, new BigDecimal("1999.50"));
        OrderItem workshopKit = new OrderItem("SKU-KIT", "Workshop Lab Kit", 1, new BigDecimal("499.00"));

        ReviewedOrder verifiedOrder = new ReviewedOrder(
                "ORD-1001", "Aarav.Sharma@example.com", List.of(vipPass, workshopKit));

        Map<String, ReviewedOrder> orderCatalog = new HashMap<>();
        orderCatalog.put(verifiedOrder.getOrderId(), verifiedOrder);

        System.out.println("\nVerified Order Created: " + orderCatalog.get("ORD-1001"));
        for (OrderItem item : verifiedOrder.getItems()) {
            System.out.println("  - " + item);
        }

        // Verify defensive unmodifiable list protection
        try {
            verifiedOrder.getItems().add(workshopKit);
        } catch (UnsupportedOperationException ex) {
            System.out.println("Defensive copy check -> Caught UnsupportedOperationException on getItems().add()");
        }

        // Verify constructor validation rejects negative pricing
        try {
            new OrderItem("SKU-BAD", "Invalid Pass", 1, new BigDecimal("-10.00"));
        } catch (IllegalArgumentException ex) {
            System.out.println("Validation check     -> Rejected negative price: " + ex.getMessage());
        }
    }
}
