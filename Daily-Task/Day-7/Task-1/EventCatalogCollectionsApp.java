import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.TreeSet;

/**
 * Day 7 (Task 1) - Collections Framework:
 * Demonstrates ArrayList vs LinkedList, HashSet vs TreeSet, Queue (ArrayDeque),
 * Comparable vs Comparator, and safe Iterator removal.
 */
public class EventCatalogCollectionsApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("  DAY 7 / TASK 1: COLLECTIONS, COMPARABLE & QUEUE   ");
        System.out.println("====================================================");

        // 1. ArrayList (fast random access) vs LinkedList (fast head/tail insertion)
        List<EventItem> eventList = new ArrayList<>();
        eventList.add(new EventItem("EVT-103", "Spring Boot Workshop", 1200.0, "Workshop"));
        eventList.add(new EventItem("EVT-101", "Cloud Native Summit", 2500.0, "Conference"));
        eventList.add(new EventItem("EVT-102", "Indie Music Night", 1800.0, "Concert"));

        LinkedList<String> recentAuditLog = new LinkedList<>();
        recentAuditLog.addFirst("Loaded EVT-103");
        recentAuditLog.addLast("Appended EVT-101 & EVT-102");
        System.out.println("ArrayList random access index(1): " + eventList.get(1).getTitle());
        System.out.println("LinkedList head/tail audit log  : " + recentAuditLog);

        // 2. Comparable (natural order by eventId) vs Comparator (price / title)
        Collections.sort(eventList); // Uses EventItem.compareTo()
        System.out.println("\n--- Sorted by Natural Order (Comparable: eventId) ---");
        eventList.forEach(System.out::println);

        eventList.sort(Comparator.comparingDouble(EventItem::getPrice).reversed());
        System.out.println("\n--- Sorted by Price Descending (Comparator) ---");
        eventList.forEach(System.out::println);

        // 3. Set: HashSet (deduplication) vs TreeSet (sorted unique tags)
        Set<String> rawTags = new HashSet<>(List.of("Java", "Cloud", "Music", "Java", "Cloud"));
        Set<String> sortedTags = new TreeSet<>(rawTags);
        System.out.println("\nHashSet deduplicated tags : " + rawTags);
        System.out.println("TreeSet sorted unique tags: " + sortedTags);

        // 4. Iterator pattern with safe removal (avoids ConcurrentModificationException)
        List<EventItem> mutableCatalog = new ArrayList<>(eventList);
        Iterator<EventItem> it = mutableCatalog.iterator();
        while (it.hasNext()) {
            if ("Concert".equals(it.next().getCategory())) {
                it.remove(); // Safe removal during iteration
            }
        }
        System.out.println("\nAfter safe Iterator.remove() of Concert category: " + mutableCatalog.size() + " event(s)");

        // 5. Queue (ArrayDeque FIFO waitlist)
        Queue<String> waitlist = new ArrayDeque<>();
        waitlist.offer("Aarav");
        waitlist.offer("Diya");
        waitlist.offer("Rohan");
        System.out.println("\nWaitlist Queue (FIFO): " + waitlist);
        System.out.println("Promoted next attendee (poll): " + waitlist.poll());
        System.out.println("Next in line (peek)           : " + waitlist.peek());
    }
}
