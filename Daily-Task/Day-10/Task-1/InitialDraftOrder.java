import java.util.ArrayList;
import java.util.List;

/**
 * Day 10 - Illustrative Initial Boilerplate Draft (Before Code Review):
 * Intentionally demonstrates common defects found in unreviewed boilerplate suggestions:
 * 1. Public mutable fields breaking encapsulation.
 * 2. Missing constructor validation (allows null ID, negative totals).
 * 3. Direct exposure of internal mutable List reference.
 * 4. Missing equals()/hashCode() for collection lookups.
 * 5. Floating-point double used for currency instead of BigDecimal.
 *
 * Retained for side-by-side comparison with ReviewedOrder.java in ReviewTable.md.
 */
public class InitialDraftOrder {
    public String orderId;
    public String customerEmail;
    public List<String> itemNames = new ArrayList<>();
    public double totalAmount;

    public InitialDraftOrder(String orderId, String customerEmail, double totalAmount) {
        this.orderId = orderId;
        this.customerEmail = customerEmail;
        this.totalAmount = totalAmount;
    }

    public List<String> getItemNames() {
        return itemNames; // Leaks internal mutable list!
    }
}
