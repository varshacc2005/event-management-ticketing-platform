package com.training.day5;

/**
 * Concert subclass demonstrating method overriding (runtime polymorphism)
 * and method overloading (compile-time polymorphism).
 */
public class ConcertEvent extends AbstractEvent {
    private final String headlinerArtist;

    public ConcertEvent(String eventId, String title, double basePrice, String headlinerArtist) {
        super(eventId, title, basePrice);
        this.headlinerArtist = headlinerArtist;
    }

    @Override
    public String getEventCategory() {
        return "LIVE_CONCERT (Artist: " + headlinerArtist + ")";
    }

    // Overridden method: tier-based concert pricing
    @Override
    public double calculateTicketPrice(String tier) {
        if ("VIP".equalsIgnoreCase(tier)) {
            return basePrice * 2.0;
        }
        if ("FAN_PIT".equalsIgnoreCase(tier)) {
            return basePrice * 1.5;
        }
        return basePrice;
    }

    // Overloaded method: same name, extra parameter for backstage pass add-on
    public double calculateTicketPrice(String tier, boolean includeBackstagePass) {
        double price = calculateTicketPrice(tier);
        return includeBackstagePass ? price + 1200.0 : price;
    }

    @Override
    public double calculateDiscountRate(int ticketQuantity) {
        return ticketQuantity >= 4 ? 0.15 : 0.0;
    }
}
