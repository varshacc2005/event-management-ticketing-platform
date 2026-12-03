import java.util.Map;
import java.util.Optional;

/**
 * Day 13 (Task 1) - Optional Class Patterns:
 * Demonstrates null-safe lookups using Optional.ofNullable, map, flatMap,
 * filter, orElse, orElseGet, orElseThrow, and ifPresentOrElse.
 */
public class OptionalPatternsApp {

    public static class MembershipCard {
        private final String tier;
        private final int rewardPoints;

        public MembershipCard(String tier, int rewardPoints) {
            this.tier = tier;
            this.rewardPoints = rewardPoints;
        }

        public String getTier() {
            return tier;
        }

        public int getRewardPoints() {
            return rewardPoints;
        }
    }

    public static class CustomerProfile {
        private final String customerId;
        private final String fullName;
        private final MembershipCard membershipCard; // May be null

        public CustomerProfile(String customerId, String fullName, MembershipCard membershipCard) {
            this.customerId = customerId;
            this.fullName = fullName;
            this.membershipCard = membershipCard;
        }

        public String getCustomerId() {
            return customerId;
        }

        public String getFullName() {
            return fullName;
        }

        public Optional<MembershipCard> getMembershipCard() {
            return Optional.ofNullable(membershipCard);
        }
    }

    private static final Map<String, CustomerProfile> DIRECTORY = Map.of(
            "CUST-01", new CustomerProfile("CUST-01", "Aarav Sharma", new MembershipCard("GOLD", 1250)),
            "CUST-02", new CustomerProfile("CUST-02", "Diya Patel", null)
    );

    public static Optional<CustomerProfile> findCustomerById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(DIRECTORY.get(id));
    }

    public static void main(String[] args) {
        System.out.println("=== Day 13 / Task 1: Optional Patterns (Null Safety) ===");

        // 1. flatMap + map + orElse to traverse nested Optional safely
        String goldTier = findCustomerById("CUST-01")
                .flatMap(CustomerProfile::getMembershipCard)
                .filter(card -> card.getRewardPoints() >= 1000)
                .map(card -> card.getTier() + " (" + card.getRewardPoints() + " pts)")
                .orElse("STANDARD_GUEST");
        System.out.println("CUST-01 tier resolution: " + goldTier);

        // 2. Customer exists, but MembershipCard is null -> safely falls back via orElseGet
        String missingCardTier = findCustomerById("CUST-02")
                .flatMap(CustomerProfile::getMembershipCard)
                .map(MembershipCard::getTier)
                .orElseGet(() -> "NO_CARD_ISSUED");
        System.out.println("CUST-02 tier resolution: " + missingCardTier);

        // 3. ifPresentOrElse for clean branching without isPresent() + get()
        findCustomerById("CUST-99").ifPresentOrElse(
                c -> System.out.println("Found: " + c.getFullName()),
                () -> System.out.println("CUST-99 lookup: Customer not found (handled without null check).")
        );

        // 4. orElseThrow for mandatory lookups
        try {
            findCustomerById(null).orElseThrow(
                    () -> new IllegalArgumentException("Customer ID is mandatory for billing."));
        } catch (IllegalArgumentException ex) {
            System.out.println("Mandatory check caught: " + ex.getMessage());
        }
    }
}
