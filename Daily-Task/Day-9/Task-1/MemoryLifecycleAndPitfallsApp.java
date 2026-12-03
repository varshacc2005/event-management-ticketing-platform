import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Day 9 (Task 2) - Object Lifecycle, GC Basics & Common Memory Pitfalls:
 * Demonstrates reachability transitions, bounded cache design to avoid leaks,
 * and StringBuilder vs String loop allocations.
 *
 * NOTE: Garbage collection timing is controlled by the JVM and is non-deterministic.
 * System.gc() is only a hint, never a guarantee of immediate collection.
 */
public class MemoryLifecycleAndPitfallsApp {

    static class LargePayload {
        private final String label;
        private final byte[] buffer;

        LargePayload(String label, int sizeKb) {
            this.label = label;
            this.buffer = new byte[sizeKb * 1024];
        }

        public String getLabel() {
            return label;
        }

        public int getSizeKb() {
            return buffer.length / 1024;
        }
    }

    /**
     * Bounded LRU cache preventing unbounded static-map memory growth.
     */
    static class BoundedEventCache extends LinkedHashMap<String, LargePayload> {
        private final int maxEntries;

        BoundedEventCache(int maxEntries) {
            super(maxEntries, 0.75f, true);
            this.maxEntries = maxEntries;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, LargePayload> eldest) {
            return size() > maxEntries;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Day 9 / Task 2: Object Lifecycle & Memory Pitfalls ===");

        // 1. Object lifecycle: Creation -> Reachable -> Eligible for GC (unreachable)
        LargePayload sessionData = new LargePayload("Session-Cache-1", 256);
        WeakReference<LargePayload> weakMonitor = new WeakReference<>(sessionData);

        System.out.println("Created object: " + sessionData.getLabel()
                + " (" + sessionData.getSizeKb() + " KB)");
        System.out.println("WeakReference present while strongly reachable: " + (weakMonitor.get() != null));

        // Drop the strong reference; object becomes eligible for collection (timing up to JVM)
        sessionData = null;
        System.out.println("Strong reference cleared -> object is now eligible for GC (when JVM chooses to run GC).");

        // 2. Pitfall 1: Unbounded cache growth vs Bounded LRU cache
        BoundedEventCache safeCache = new BoundedEventCache(3);
        for (int i = 1; i <= 6; i++) {
            safeCache.put("EVT-" + i, new LargePayload("Payload-" + i, 64));
        }
        System.out.println("\nBounded LRU Cache (max=3) after 6 inserts -> retained keys: " + safeCache.keySet());

        // 3. Pitfall 2: Repeated String concatenation in loops creates intermediate objects
        long startBuilder = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append("T").append(i).append(",");
        }
        long builderMicros = (System.nanoTime() - startBuilder) / 1000;
        System.out.println("StringBuilder loop generated " + sb.length()
                + " chars in ~" + builderMicros + " us (avoids O(n^2) temporary String copies).");
    }
}
