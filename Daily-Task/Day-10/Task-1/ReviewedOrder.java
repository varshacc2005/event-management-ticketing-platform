import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Day 10 - Manually Reviewed & Verified OOP Order Model:
 * Applies encapsulation, defensive collection copies, input validation,
 * derived totals using BigDecimal, and proper equals/hashCode contracts.
 */
public final class ReviewedOrder {
    private final String orderId;
    private final String customerEmail;
    private final List<OrderItem> items;

    public ReviewedOrder(String orderId, String customerEmail, List<OrderItem> initialItems) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be blank.");
        }
        if (customerEmail == null || !customerEmail.contains("@")) {
            throw new IllegalArgumentException("Valid customer email is required.");
        }
        if (initialItems == null || initialItems.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }
        this.orderId = orderId.trim();
        this.customerEmail = customerEmail.trim().toLowerCase();
        // Defensive copy prevents external mutation after construction
        this.items = new ArrayList<>(initialItems);
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    /**
     * Returns an unmodifiable snapshot so callers cannot mutate internal state.
     */
    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    public void addItem(OrderItem item) {
        Objects.requireNonNull(item, "OrderItem cannot be null.");
        items.add(item);
    }

    public BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReviewedOrder other)) return false;
        return Objects.equals(orderId, other.orderId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId);
    }

    @Override
    public String toString() {
        return String.format("Order[%s | %s | Items=%d | Total=INR %s]",
                orderId, customerEmail, items.size(), calculateTotal());
    }
}
