# Day 14: Concurrency Essentials & Modern Java (JDK 17+) Features

## Objective
Implement asynchronous workflows using `Callable`, `Future`, and `CompletableFuture`, and build a type-safe order receipt system using Modern Java features (`record`, `sealed` hierarchies, pattern matching `instanceof`, `switch` expressions, `var`, and text blocks).

## Required Java Version
- **Requires JDK 17+** (verified on OpenJDK `17.0.20.1`). `sealed` interfaces and records are finalized standard features in Java 17. *(Note: `switch` pattern matching `case CardPayment c -> ...` is a Java 21 feature, so `instanceof` pattern matching is used here for clean JDK 17 compatibility.)*

## Concepts Covered
- **Concurrency (`Task-1`):**
  - `ExecutorService` thread pool + `Callable<T>` + `Future<T>` with timeout (`get(2, TimeUnit.SECONDS)`) and `finally` shutdown.
  - `CompletableFuture.supplyAsync(...)`, `thenCombine(...)`, `allOf(...)`, and error recovery with `exceptionally(...)`.
- **Modern Java (`Task-2`):**
  - `record` types with compact constructors (`CardPayment`, `UpiPayment`, `WalletPayment`, `TicketOrder`).
  - `sealed interface PaymentMethod permits ...` restricting subtype hierarchies.
  - `switch` expression returning tier multipliers.
  - Pattern matching for `instanceof` (`if (method instanceof CardPayment card)`).
  - `var` local variable type inference and formatted text blocks (`""" ... """`).

## Files Included
- [`Task-1/AsyncTicketBookingApp.java`](Task-1/AsyncTicketBookingApp.java)
- [`Task-2/ModernJavaFeaturesApp.java`](Task-2/ModernJavaFeaturesApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
- **Task 1** simulates parallel seat reservation and GST lookup via `Callable`/`Future`, then composes async payment and QR generation via `CompletableFuture` while recovering gracefully from a simulated SMTP failure.
- **Task 2** models sealed payment methods and ticket orders as `record`s, calculates totals with a `switch` expression, inspects subtypes with `instanceof` pattern matching, and prints formatted text-block receipts.

## Expected Output
- **Task 1** prints reserved seat/thread info, GST rate, combined `CompletableFuture` pass confirmation, and fallback SMS recovery message.
- **Task 2** prints three formatted order receipts with computed net totals and decoded payment summaries.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
