package com.training.day5;

/**
 * Abstract base class defining shared event state and polymorphic contracts.
 */
public abstract class AbstractEvent implements Discountable {
    private final String eventId;
    private final String title;
    protected final double basePrice;

    protected AbstractEvent(String eventId, String title, double basePrice) {
        if (eventId == null || eventId.isBlank() || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Event ID and title are required.");
        }
        if (basePrice < 0) {
            throw new IllegalArgumentException("Base price cannot be negative.");
        }
        this.eventId = eventId;
        this.title = title;
        this.basePrice = basePrice;
    }

    public String getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public abstract String getEventCategory();

    public abstract double calculateTicketPrice(String tier);

    public void printEventBanner() {
        System.out.printf("[%s] %s (%s) | Base Price: INR %.2f%n",
                eventId, title, getEventCategory(), basePrice);
    }
}
