# Day 6: Exception Handling

## Objective
Implement structured error recovery using `try`, `catch`, `finally`, `throw`, and `throws`, distinguishing custom **checked** exceptions from **unchecked** runtime exceptions.

## Concepts Covered
- **`try` / `catch` / `finally`:** Recovering from booking failures while guaranteeing audit logging in `finally`.
- **`throw` & `throws`:** Declaring checked domain failures in `processBooking(...)` and raising specific contextual exceptions.
- **Custom Checked Exceptions:** `InsufficientBalanceException` and `EventCapacityExceededException` (extending `Exception`).
- **Custom Unchecked Exception:** `InvalidTicketInputException` (extending `RuntimeException`) for invalid caller arguments.

## Files Included
- [`Task-1/InsufficientBalanceException.java`](Task-1/InsufficientBalanceException.java)
- [`Task-1/EventCapacityExceededException.java`](Task-1/EventCapacityExceededException.java)
- [`Task-1/InvalidTicketInputException.java`](Task-1/InvalidTicketInputException.java)
- [`Task-1/TicketBookingProcessor.java`](Task-1/TicketBookingProcessor.java)
- [`Task-1/ExceptionHandlingApp.java`](Task-1/ExceptionHandlingApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
`ExceptionHandlingApp` runs five booking scenarios through `TicketBookingProcessor`: valid bookings (`2` seats and `3` seats), invalid quantity (`0`), insufficient wallet funds (`1200` for `2000`), and over-capacity (`4` requested when `3` remain), displaying contextual recovery messages and `finally` inventory snapshots.

## Expected Output
Shows `[OK]` for valid bookings, specific `[CHECKED PAYMENT ERROR]`, `[CHECKED CAPACITY ERROR]`, and `[UNCHECKED INPUT ERROR]` handlers, and `[FINALLY AUDIT]` executing after every attempt.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
