# Day 15 — Stream Pipeline Code Review Table

> **Review Scope:** Evaluates common defects found in auto-generated or hurried stream pipelines and documents the verified fixes implemented in [`Task-2/StreamPipelineReviewApp.java`](Task-2/StreamPipelineReviewApp.java).

| # | Flawed Stream Pattern | Verified Correction Applied | Why the Fix Is Important |
|---|---|---|---|
| 1 | Mutating an external `ArrayList` inside `.forEach(list::add)` | Replaced with pure `.map(...).toList()` collector | Eliminates side effects and prevents race conditions if refactored to parallel streams |
| 2 | `Collectors.toMap(Booking::attendee, Booking::amount)` without a merge function | Added `Double::sum` merge function (`toMap(..., ..., Double::sum)`) | Prevents `IllegalStateException: Duplicate key` when `"Aarav"` has multiple confirmed bookings |
| 3 | Calling `.max(...).get()` or `.findFirst().get()` without presence check | Returned `Optional<Booking>` and resolved safely with `.map(...).orElse("NONE")` | Prevents `NoSuchElementException` when a filtered category has zero matching records |
| 4 | Mixing filtering and aggregation in one unreadable multi-level lambda | Split into clean `filter(Booking::confirmed)` + `Collectors.groupingBy(..., Collectors.summingDouble(...))` | Improves readability and makes each pipeline stage easy to test and audit |
