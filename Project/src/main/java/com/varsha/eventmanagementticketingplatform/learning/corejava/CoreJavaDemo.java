package com.varsha.eventmanagementticketingplatform.learning.corejava;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.*;

/**
 * Module 1 (Core Java Fundamentals) practical demonstrations tied to ticketing concepts.
 */
public final class CoreJavaDemo {

    private CoreJavaDemo() {}

    // --- Interfaces, Abstract Classes, Inheritance, Constructors & Polymorphism ---

    public interface PricingPolicy {
        BigDecimal calculatePrice(BigDecimal basePrice, int quantity);
        String policyName();
    }

    public static abstract class AbstractPricingPolicy implements PricingPolicy {
        private final String name;

        protected AbstractPricingPolicy(String name) {
            this.name = name;
        }

        @Override
        public String policyName() {
            return name;
        }

        protected void validateInputs(BigDecimal basePrice, int quantity) {
            if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) < 0) {
                throw new InvalidTicketOperationException("Base price cannot be negative");
            }
            if (quantity <= 0) {
                throw new InvalidTicketOperationException("Quantity must be positive");
            }
        }
    }

    public static class StandardPricingPolicy extends AbstractPricingPolicy {
        public StandardPricingPolicy() {
            super("STANDARD");
        }

        @Override
        public BigDecimal calculatePrice(BigDecimal basePrice, int quantity) {
            validateInputs(basePrice, quantity);
            return basePrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    public static class EarlyBirdPricingPolicy extends AbstractPricingPolicy {
        private final BigDecimal discountRate;

        public EarlyBirdPricingPolicy(BigDecimal discountRate) {
            super("EARLY_BIRD");
            this.discountRate = discountRate;
        }

        @Override
        public BigDecimal calculatePrice(BigDecimal basePrice, int quantity) {
            validateInputs(basePrice, quantity);
            BigDecimal gross = basePrice.multiply(BigDecimal.valueOf(quantity));
            return gross.subtract(gross.multiply(discountRate));
        }
    }

    // --- Custom Exceptions (Unchecked & Checked) ---

    public static class InvalidTicketOperationException extends RuntimeException {
        public InvalidTicketOperationException(String message) {
            super(message);
        }
    }

    public static class TicketExportException extends Exception {
        public TicketExportException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    // --- Try-with-resources ---

    public static String exportTicketCodes(List<String> ticketCodes) throws TicketExportException {
        try (StringWriter sw = new StringWriter();
             BufferedWriter writer = new BufferedWriter(sw)) {
            for (String code : ticketCodes) {
                writer.write(code);
                writer.newLine();
            }
            writer.flush();
            return sw.toString();
        } catch (IOException e) {
            throw new TicketExportException("Failed to export ticket codes", e);
        }
    }

    // --- Comparable & Comparator ---

    public static final class TicketRankItem implements Comparable<TicketRankItem> {
        private final String categoryName;
        private final BigDecimal price;

        public TicketRankItem(String categoryName, BigDecimal price) {
            this.categoryName = categoryName;
            this.price = price;
        }

        public String getCategoryName() { return categoryName; }
        public BigDecimal getPrice() { return price; }

        @Override
        public int compareTo(TicketRankItem other) {
            return this.price.compareTo(other.price);
        }
    }

    public static final Comparator<TicketRankItem> BY_NAME_ASC =
            Comparator.comparing(TicketRankItem::getCategoryName);

    // --- Collections: List, Set, Map, Queue ---

    public static Map<String, Object> demonstrateCollections() {
        List<String> arrayList = new ArrayList<>(List.of("VIP", "GENERAL"));
        LinkedList<String> linkedList = new LinkedList<>(arrayList);
        linkedList.addFirst("EARLY_BIRD");

        Set<String> uniqueTags = new HashSet<>(List.of("JAVA", "SPRING", "JAVA"));
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("VIP", 50);
        hashMap.put("GENERAL", 200);

        Map<String, Integer> sortedMap = new TreeMap<>(hashMap);

        Queue<String> checkInQueue = new ArrayDeque<>();
        checkInQueue.offer("TKT-101");
        checkInQueue.offer("TKT-102");
        String nextInLine = checkInQueue.poll();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("linkedListFirst", linkedList.get(0));
        summary.put("uniqueTagCount", uniqueTags.size());
        summary.put("treeMapFirstKey", ((TreeMap<String, Integer>) sortedMap).firstKey());
        summary.put("polledTicket", nextInLine);
        return summary;
    }

    // --- Generics, Bounded Types & Wildcards ---

    public static class NumericBox<T extends Number> {
        private final T value;

        public NumericBox(T value) {
            this.value = value;
        }

        public double asDouble() {
            return value.doubleValue();
        }
    }

    public static double sumNumbers(List<? extends Number> numbers) {
        double total = 0.0;
        for (Number n : numbers) {
            total += n.doubleValue();
        }
        return total;
    }

    public static void addDefaultIds(List<? super Integer> target) {
        target.add(101);
        target.add(102);
    }

    // --- Primitives, Operators, Type Casting & Control Flow ---

    public static int calculateDiscountedCents(double priceDollars, int discountPercent) {
        // Widening: int -> double; Narrowing: double -> int
        double discounted = priceDollars * (100 - discountPercent) / 100.0;
        return (int) Math.round(discounted * 100);
    }

    public static String classifyCapacity(int seats) {
        if (seats <= 0) {
            return "SOLD_OUT";
        } else if (seats <= 10) {
            return "LIMITED";
        }
        return "AVAILABLE";
    }
}
