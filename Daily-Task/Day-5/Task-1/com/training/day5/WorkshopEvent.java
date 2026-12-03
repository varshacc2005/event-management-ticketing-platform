package com.training.day5;

/**
 * Workshop subclass with distinct pricing, material fee, and discount behavior.
 */
public class WorkshopEvent extends AbstractEvent {
    private final double labKitFee;

    public WorkshopEvent(String eventId, String title, double basePrice, double labKitFee) {
        super(eventId, title, basePrice);
        this.labKitFee = labKitFee;
    }

    @Override
    public String getEventCategory() {
        return "HANDS_ON_WORKSHOP";
    }

    // Overridden method: adds lab kit fee for certification tier
    @Override
    public double calculateTicketPrice(String tier) {
        if ("CERTIFIED".equalsIgnoreCase(tier)) {
            return basePrice + labKitFee;
        }
        return basePrice;
    }

    // Overloaded method: applies student discount rate directly
    public double calculateTicketPrice(String tier, double studentDiscountPercent) {
        double raw = calculateTicketPrice(tier);
        return raw * (1.0 - Math.max(0.0, Math.min(0.50, studentDiscountPercent)));
    }

    @Override
    public double calculateDiscountRate(int ticketQuantity) {
        return ticketQuantity >= 3 ? 0.10 : 0.0;
    }
}
