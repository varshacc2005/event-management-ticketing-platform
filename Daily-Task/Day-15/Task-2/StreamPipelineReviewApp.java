import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Day 15 (Task 2) - Stream Pipeline Correctness & Readability Review:
 * Contrasts problematic stream pipeline habits against clean, verified
 * functional pipelines (documented in ReviewTable.md).
 */
public class StreamPipelineReviewApp {

    public record Booking(String bookingId, String category, String attendee, double amount, boolean confirmed) {
    }

    public static void main(String[] args) {
        System.out.println("=== Day 15 / Task 2: Stream Pipeline Validation & Review ===");

        List<Booking> bookings = List.of(
                new Booking("B-01", "CONFERENCE", "Aarav", 2500.0, true),
                new Booking("B-02", "CONCERT", "Diya", 1800.0, true),
                new Booking("B-03", "CONFERENCE", "Aarav", 1500.0, true),
                new Booking("B-04", "WORKSHOP", "Rohan", 1200.0, false),
                new Booking("B-05", "CONCERT", "Sneha", 3200.0, true)
        );

        // 1. Fixed: Pure collection with Collectors.toList() instead of mutating external List inside forEach
        List<String> confirmedIds = bookings.stream()
                .filter(Booking::confirmed)
                .map(Booking::bookingId)
                .toList();
        System.out.println("Confirmed booking IDs (pure pipeline): " + confirmedIds);

        // 2. Fixed: Collectors.toMap with merge function (Double::sum) prevents IllegalStateException on duplicate keys
        Map<String, Double> spendByAttendee = bookings.stream()
                .filter(Booking::confirmed)
                .collect(Collectors.toMap(
                        Booking::attendee,
                        Booking::amount,
                        Double::sum
                ));
        System.out.println("Total confirmed spend per attendee   : " + spendByAttendee);

        // 3. Fixed: Safe Optional handling instead of calling .get() directly after .findFirst()
        Optional<Booking> highestWorkshop = bookings.stream()
                .filter(b -> "WORKSHOP".equals(b.category()) && b.confirmed())
                .max(Comparator.comparingDouble(Booking::amount));
        System.out.println("Highest confirmed workshop booking   : "
                + highestWorkshop.map(Booking::bookingId).orElse("NONE"));

        // 4. Verified grouping + summarizing revenue by category
        Map<String, Double> revenueByCategory = bookings.stream()
                .filter(Booking::confirmed)
                .collect(Collectors.groupingBy(
                        Booking::category,
                        Collectors.summingDouble(Booking::amount)
                ));
        System.out.println("Confirmed revenue by category        : " + revenueByCategory);

        // Verify parity against imperative baseline loop
        List<String> expectedIds = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.confirmed()) {
                expectedIds.add(b.bookingId());
            }
        }
        if (!expectedIds.equals(confirmedIds)) {
            throw new AssertionError("Stream output mismatch!");
        }
        System.out.println("Validation check passed: Stream output matches imperative baseline.");
    }
}
