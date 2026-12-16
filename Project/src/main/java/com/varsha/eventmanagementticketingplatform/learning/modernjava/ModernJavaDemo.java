package com.varsha.eventmanagementticketingplatform.learning.modernjava;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.Collectors;

/**
 * Module 2 (Modern Java 8-17) practical demonstrations compatible with Java 17.
 */
public final class ModernJavaDemo {

    private ModernJavaDemo() {}

    @FunctionalInterface
    public interface TicketFormatter {
        String format(String code, BigDecimal price);
    }

    // --- Sealed hierarchy + Records (Java 17) ---

    public sealed interface PaymentOutcome permits ApprovedOutcome, DeclinedOutcome {}

    public record ApprovedOutcome(String transactionRef, BigDecimal amount) implements PaymentOutcome {}

    public record DeclinedOutcome(String reason) implements PaymentOutcome {}

    public static String describeOutcome(PaymentOutcome outcome) {
        // Pattern matching for instanceof (Java 16/17)
        if (outcome instanceof ApprovedOutcome approved) {
            return "Approved %s for $%s".formatted(approved.transactionRef(), approved.amount());
        } else if (outcome instanceof DeclinedOutcome declined) {
            return "Declined: " + declined.reason();
        }
        return "Unknown";
    }

    // --- Switch Expression (Java 14+) ---

    public static String statusBadge(String bookingStatus) {
        return switch (bookingStatus) {
            case "CONFIRMED" -> "READY";
            case "PENDING" -> "AWAITING_PAYMENT";
            case "CANCELLED", "EXPIRED" -> "CLOSED";
            default -> "UNKNOWN";
        };
    }

    // --- Functional Interfaces, Lambdas, Method References, Streams & Collectors ---

    public static Map<Boolean, List<String>> partitionHighValueCategories(
            Map<String, BigDecimal> categoryPrices,
            BigDecimal threshold) {

        Predicate<Map.Entry<String, BigDecimal>> isHighValue =
                entry -> entry.getValue().compareTo(threshold) >= 0;
        Function<Map.Entry<String, BigDecimal>, String> toUpperName =
                entry -> entry.getKey().strip().toUpperCase();

        return categoryPrices.entrySet().stream()
                .collect(Collectors.partitioningBy(
                        isHighValue,
                        Collectors.mapping(toUpperName, Collectors.toList())
                ));
    }

    public static void applyToEach(List<String> items, Consumer<String> consumer, Supplier<String> prefixSupplier) {
        var prefix = prefixSupplier.get();
        items.stream()
                .map(item -> prefix + item)
                .forEach(consumer);
    }

    public static long parallelSumOfSoldTickets(List<Integer> counts) {
        // Safe parallel reduction using stateless sum()
        return counts.parallelStream()
                .mapToLong(Integer::longValue)
                .sum();
    }

    // --- Optional, Immutable Collections & Modern String Methods ---

    public static Optional<String> normalizeVenue(String rawVenue) {
        return Optional.ofNullable(rawVenue)
                .map(String::strip)
                .filter(s -> !s.isBlank());
    }

    public static List<String> parseMultilineNotes(String block) {
        return block.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .collect(Collectors.toUnmodifiableList());
    }

    // --- java.time API ---

    public static long hoursBetween(LocalDateTime start, LocalDateTime end) {
        return Duration.between(start, end).toHours();
    }

    public static int daysBetween(LocalDate start, LocalDate end) {
        return Period.between(start, end).getDays();
    }

    // --- Callable, Future & CompletableFuture ---

    public static String fetchCombinedReportWithFutures(int eventCount, BigDecimal revenue)
            throws ExecutionException, InterruptedException {

        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<String> eventTask = () -> "Events=" + eventCount;
            Future<String> eventFuture = executor.submit(eventTask);

            CompletableFuture<String> revenueFuture = CompletableFuture
                    .supplyAsync(() -> "Revenue=" + revenue, executor)
                    .exceptionally(ex -> "Revenue=0");

            return eventFuture.get() + ", " + revenueFuture.join();
        } finally {
            executor.shutdown();
        }
    }
}
