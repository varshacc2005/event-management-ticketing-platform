import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Day 15 (Task 1) - Immutable Collections & Modern String APIs:
 * Demonstrates List.of(), Set.of(), Map.of(), Map.ofEntries(), List.copyOf()
 * vs Collections.unmodifiableList(), plus Java 11-17 String utility methods.
 */
public class ImmutableAndStringApisApp {

    public static void main(String[] args) {
        System.out.println("=== Day 15 / Task 1: Immutable Collections & Modern String APIs ===");

        // 1. Factory Immutable Collections (reject mutations and null elements)
        List<String> tiers = List.of("VIP", "STANDARD", "EARLY_BIRD");
        Set<String> allowedRoles = Set.of("ATTENDEE", "ORGANISER", "VOLUNTEER", "ADMIN");
        Map<String, Integer> tierCaps = Map.of(
                "VIP", 50,
                "STANDARD", 200,
                "EARLY_BIRD", 75
        );
        Map<String, String> errorCodes = Map.ofEntries(
                Map.entry("E01", "Event Sold Out"),
                Map.entry("E02", "Booking Limit Exceeded"),
                Map.entry("E03", "Duplicate Check-In")
        );

        System.out.println("Immutable Tiers : " + tiers);
        System.out.println("Allowed Roles   : " + allowedRoles);
        System.out.println("Tier Capacities : " + tierCaps);
        System.out.println("Error Codes     : " + errorCodes);

        try {
            tiers.add("BACKSTAGE");
        } catch (UnsupportedOperationException ex) {
            System.out.println("Mutation guard -> List.of() threw UnsupportedOperationException.");
        }

        try {
            List.of("Valid", null);
        } catch (NullPointerException ex) {
            System.out.println("Null guard     -> List.of() threw NullPointerException on null element.");
        }

        // 2. List.copyOf() vs Collections.unmodifiableList()
        List<String> backing = new ArrayList<>(List.of("Cloud Summit", "Tech Expo"));
        List<String> unmodifiableView = Collections.unmodifiableList(backing);
        List<String> trueSnapshot = List.copyOf(backing);

        backing.add("AI Workshop"); // Mutating backing list affects view, NOT List.copyOf snapshot
        System.out.println("\nunmodifiableList view (reflects backing change): " + unmodifiableView);
        System.out.println("List.copyOf snapshot (isolated from backing)     : " + trueSnapshot);

        // 3. Modern String Methods (Java 11-15)
        String messyInput = "   \u2005EventFlow Summit 2026\t\n  ";
        System.out.println("\n--- Modern String Methods ---");
        System.out.println("isBlank(\"   \\t\") : " + "   \t".isBlank());
        System.out.println("strip() vs trim(): '" + messyInput.strip() + "'");
        System.out.println("repeat() divider : " + "=".repeat(32));

        String multilineCsv = "EVT-101,Cloud Summit,2500\nEVT-102,Music Fest,1800\n  \nEVT-103,Java Lab,1200";
        List<String> cleanedLines = multilineCsv.lines()
                .map(String::strip)
                .filter(line -> !line.isBlank())
                .collect(Collectors.toList());
        System.out.println("lines() cleaned  : " + cleanedLines);

        String transformed = "  java streams  ".transform(s -> s.strip().toUpperCase().replace(' ', '_'));
        System.out.println("transform()      : " + transformed);
        System.out.print("indent(4):\n" + "Line A\nLine B".indent(4));
    }
}
