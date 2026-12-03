package com.training.day5;

/**
 * Contract for entities that support group/bulk ticket discounts.
 */
public interface Discountable {

    double calculateDiscountRate(int ticketQuantity);

    default double applyDiscount(double grossAmount, int ticketQuantity) {
        double rate = calculateDiscountRate(ticketQuantity);
        return grossAmount * (1.0 - rate);
    }
}
