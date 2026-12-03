import java.util.Objects;

/**
 * Domain model implementing Comparable<EventItem> for natural ordering by eventId.
 */
public class EventItem implements Comparable<EventItem> {
    private final String eventId;
    private final String title;
    private final double price;
    private final String category;

    public EventItem(String eventId, String title, double price, String category) {
        this.eventId = eventId;
        this.title = title;
        this.price = price;
        this.category = category;
    }

    public String getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public int compareTo(EventItem other) {
        return this.eventId.compareTo(other.eventId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventItem other)) return false;
        return Objects.equals(eventId, other.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }

    @Override
    public String toString() {
        return String.format("%s | %-24s | %-10s | INR %.2f", eventId, title, category, price);
    }
}
