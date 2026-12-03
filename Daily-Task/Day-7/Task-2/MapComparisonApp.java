import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Day 7 (Task 2) - HashMap vs TreeMap Comparison:
 * Demonstrates ordering, null-key rules, Map.Entry iteration, and TreeMap range views.
 */
public class MapComparisonApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("       DAY 7 / TASK 2: HASHMAP VS TREEMAP           ");
        System.out.println("====================================================");

        // 1. HashMap: O(1) average lookup, unordered keys, allows one null key
        Map<String, Integer> hashSeatMap = new HashMap<>();
        hashSeatMap.put("EVT-305", 120);
        hashSeatMap.put("EVT-101", 50);
        hashSeatMap.put("EVT-204", 85);
        hashSeatMap.put(null, 0); // Allowed in HashMap

        System.out.println("--- HashMap Iteration (Order Not Guaranteed, Allows null key) ---");
        for (Map.Entry<String, Integer> entry : hashSeatMap.entrySet()) {
            System.out.println("  " + entry.getKey() + " -> " + entry.getValue() + " seats");
        }

        // 2. TreeMap: O(log n) lookup, sorted keys, supports range queries, disallows null keys
        TreeMap<String, Integer> treeSeatMap = new TreeMap<>();
        treeSeatMap.put("EVT-305", 120);
        treeSeatMap.put("EVT-101", 50);
        treeSeatMap.put("EVT-204", 85);
        treeSeatMap.put("EVT-150", 40);

        System.out.println("\n--- TreeMap Iteration (Sorted by Key) ---");
        treeSeatMap.forEach((id, seats) -> System.out.println("  " + id + " -> " + seats + " seats"));

        System.out.println("\nTreeMap Range Query subMap(\"EVT-101\", \"EVT-300\"): "
                + treeSeatMap.subMap("EVT-101", "EVT-300"));
        System.out.println("First key: " + treeSeatMap.firstKey()
                + " | Last key: " + treeSeatMap.lastKey());

        try {
            treeSeatMap.put(null, 10);
        } catch (NullPointerException ex) {
            System.out.println("TreeMap null key check -> Caught expected NullPointerException");
        }
    }
}
