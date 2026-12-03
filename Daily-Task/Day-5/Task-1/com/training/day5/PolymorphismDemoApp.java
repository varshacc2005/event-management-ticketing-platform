package com.training.day5;

import java.util.List;

/**
 * Day 5 - Inheritance and Polymorphism:
 * Demonstrates abstract classes, interfaces, inheritance hierarchy,
 * runtime polymorphism (overriding), and compile-time polymorphism (overloading).
 */
public class PolymorphismDemoApp {

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("     DAY 5: INHERITANCE, INTERFACES & POLYMORPHISM  ");
        System.out.println("====================================================");

        ConcertEvent concert = new ConcertEvent(
                "EVT-101", "Electric Horizon Tour", 1500.0, "Arijit & Ensemble");
        WorkshopEvent workshop = new WorkshopEvent(
                "EVT-102", "Java Concurrency Bootcamp", 2000.0, 450.0);

        // 1. Runtime Polymorphism via AbstractEvent reference
        List<AbstractEvent> catalog = List.of(concert, workshop);
        System.out.println("--- Runtime Polymorphism (Overridden Methods) ---");
        for (AbstractEvent event : catalog) {
            event.printEventBanner();
            String sampleTier = (event instanceof ConcertEvent) ? "VIP" : "CERTIFIED";
            double singlePrice = event.calculateTicketPrice(sampleTier);
            double groupTotal = event.applyDiscount(singlePrice * 4, 4);
            System.out.printf("  Tier=%s | Unit=INR %.2f | 4-Ticket Discounted Total=INR %.2f%n",
                    sampleTier, singlePrice, groupTotal);
        }

        // 2. Interface Polymorphism via Discountable reference
        System.out.println("\n--- Interface Polymorphism (Discountable) ---");
        Discountable discountTarget = workshop;
        System.out.printf("Workshop 3-seat discount rate: %.0f%%%n",
                discountTarget.calculateDiscountRate(3) * 100);

        // 3. Compile-time Polymorphism (Method Overloading)
        System.out.println("\n--- Compile-Time Polymorphism (Method Overloading) ---");
        System.out.printf("Concert VIP (standard)         : INR %.2f%n",
                concert.calculateTicketPrice("VIP"));
        System.out.printf("Concert VIP + Backstage Pass   : INR %.2f%n",
                concert.calculateTicketPrice("VIP", true));
        System.out.printf("Workshop Certified (20%% off)   : INR %.2f%n",
                workshop.calculateTicketPrice("CERTIFIED", 0.20));
    }
}
