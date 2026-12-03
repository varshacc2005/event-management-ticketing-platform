import java.util.List;

/**
 * Day 14 (Task 2) - Modern Java Features (JDK 17+):
 * Demonstrates records, sealed interfaces, pattern matching for instanceof,
 * switch expressions, var local type inference, and text blocks.
 *
 * Requires JDK 17+ (sealed classes finalized in Java 17).
 */
public class ModernJavaFeaturesApp {

    // 1. Sealed interface restricting permitted payment implementations
    public sealed interface PaymentMethod permits CardPayment, UpiPayment, WalletPayment {
    }

    // 2. Records with compact validation constructors
    public record CardPayment(String network, String last4Digits) implements PaymentMethod {
        public CardPayment {
            if (last4Digits == null || last4Digits.length() != 4) {
                throw new IllegalArgumentException("Card last 4 digits must be exact.");
            }
        }
    }

    public record UpiPayment(String upiId) implements PaymentMethod {
        public UpiPayment {
            if (upiId == null || !upiId.contains("@")) {
                throw new IllegalArgumentException("Invalid UPI ID.");
            }
        }
    }

    public record WalletPayment(String provider, double bonusDiscountPercent) implements PaymentMethod {
    }

    public record TicketOrder(String orderId, String eventTitle, String tier, int quantity,
                              double unitPrice, PaymentMethod paymentMethod) {
        public double netTotal() {
            double gross = quantity * unitPrice;
            // Switch expression for tier surcharge/discount
            double multiplier = switch (tier.toUpperCase()) {
                case "VIP" -> 1.00;
                case "EARLY_BIRD" -> 0.85;
                case "STANDARD" -> 0.95;
                default -> throw new IllegalArgumentException("Unsupported tier: " + tier);
            };
            return gross * multiplier;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Day 14 / Task 2: Modern Java (JDK 17+) Features ===");

        // 3. 'var' local variable type inference
        var orders = List.of(
                new TicketOrder("ORD-201", "Cloud Native Summit", "VIP", 2, 2500.0,
                        new CardPayment("VISA", "4242")),
                new TicketOrder("ORD-202", "Java 17 Deep Dive", "EARLY_BIRD", 3, 1000.0,
                        new UpiPayment("aarav@upi")),
                new TicketOrder("ORD-203", "Indie Music Night", "STANDARD", 1, 1500.0,
                        new WalletPayment("PayWallet", 5.0))
        );

        for (var order : orders) {
            String paymentSummary = describePayment(order.paymentMethod());

            // 4. Text block (""" ... """) with .formatted(...)
            String receipt = """
                    ----------------------------------------------------
                    Order ID   : %s
                    Event      : %s (%s x%d)
                    Net Total  : INR %.2f
                    Payment    : %s
                    ----------------------------------------------------
                    """.formatted(
                    order.orderId(),
                    order.eventTitle(),
                    order.tier(),
                    order.quantity(),
                    order.netTotal(),
                    paymentSummary
            );
            System.out.print(receipt);
        }
    }

    // 5. Pattern matching for instanceof (Java 16+) over sealed hierarchy
    private static String describePayment(PaymentMethod method) {
        if (method instanceof CardPayment card) {
            return card.network() + " Card ending in ****" + card.last4Digits();
        } else if (method instanceof UpiPayment upi) {
            return "UPI Handle (" + upi.upiId() + ")";
        } else if (method instanceof WalletPayment wallet) {
            return wallet.provider() + " Wallet (Bonus " + wallet.bonusDiscountPercent() + "%)";
        }
        throw new IllegalStateException("Unexpected payment type: " + method);
    }
}
