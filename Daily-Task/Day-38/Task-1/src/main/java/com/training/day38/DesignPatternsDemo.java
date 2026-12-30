package com.training.day38;

import java.util.Map;

/**
 * Demonstrates SOLID (OCP, DIP) + Strategy & Builder patterns in Java/Spring style.
 */
public class DesignPatternsDemo {

    // Strategy interface (OCP + DIP)
    public interface DiscountStrategy {
        double apply(double amount);
    }

    public static class VipDiscount implements DiscountStrategy {
        public double apply(double amount) { return amount * 0.80; }
    }

    public static class StudentDiscount implements DiscountStrategy {
        public double apply(double amount) { return amount * 0.90; }
    }

    // Builder pattern
    public static class TicketSummary {
        private final String eventName;
        private final double finalPrice;

        private TicketSummary(Builder builder) {
            this.eventName = builder.eventName;
            this.finalPrice = builder.finalPrice;
        }

        public static class Builder {
            private String eventName;
            private double finalPrice;

            public Builder eventName(String eventName) { this.eventName = eventName; return this; }
            public Builder finalPrice(double finalPrice) { this.finalPrice = finalPrice; return this; }
            public TicketSummary build() { return new TicketSummary(this); }
        }

        @Override
        public String toString() {
            return "TicketSummary{event='" + eventName + "', price=" + finalPrice + "}";
        }
    }

    public static void main(String[] args) {
        Map<String, DiscountStrategy> strategies = Map.of(
                "VIP", new VipDiscount(),
                "STUDENT", new StudentDiscount()
        );

        double discounted = strategies.get("VIP").apply(1000.0);
        TicketSummary summary = new TicketSummary.Builder()
                .eventName("Spring Conf 2026")
                .finalPrice(discounted)
                .build();

        System.out.println(summary);
    }
}
