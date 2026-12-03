# Day 13: `Optional` and `java.time` API

## Objective
Eliminate `NullPointerException` risks using `Optional` pipelines and perform clean, immutable date/time modeling, formatting, and calculations with the `java.time` API.

## Concepts Covered
- **`Optional<T>` Patterns:** `Optional.ofNullable`, `Optional.empty()`, `map`, `flatMap`, `filter`, `orElse`, `orElseGet`, `orElseThrow`, and `ifPresentOrElse`.
- **Avoiding `null`:** Returning `Optional` from lookups and nested optional properties instead of null references.
- **`java.time` API:** `LocalDate`, `LocalTime`, `LocalDateTime`, `Period` (calendar months/days), `Duration` (hours/minutes), `ChronoUnit.DAYS`, `DateTimeFormatter`, and `DateTimeParseException` handling.

## Files Included
- [`Task-1/OptionalPatternsApp.java`](Task-1/OptionalPatternsApp.java)
- [`Task-2/EventSchedulerTimeApp.java`](Task-2/EventSchedulerTimeApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
- **Task 1** resolves nested customer membership tiers via `flatMap` + `filter`, handles missing cards and unknown customer IDs gracefully, and enforces mandatory IDs via `orElseThrow`.
- **Task 2** formats event schedules, computes lead time (`Period` and total `ChronoUnit.DAYS`), measures gate/event `Duration`, and validates user-supplied date strings safely.

## Expected Output
- **Task 1** prints resolved membership tiers (`GOLD (1250 pts)`, `NO_CARD_ISSUED`), missing-customer message, and caught mandatory-ID exception.
- **Task 2** prints formatted timestamps, lead time (`2 month(s) and 17 day(s)` / `78 days`), durations (`45 minutes`, `6h 30m`), and `DateTimeParseException` handling.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
