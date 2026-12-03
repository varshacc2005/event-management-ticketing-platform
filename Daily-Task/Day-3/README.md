# Day 3: Control Flow

## Objective
Implement practical control-flow programs demonstrating conditional branching (`if`/`else`, `switch`) and iteration (`for`, `while`, enhanced `for-each`, `break`, and `continue`).

## Concepts Covered
- **`if` / `else if` / `else`:** Input boundary validation (`1 <= quantity <= 4`) and tiered membership discount logic.
- **`switch`:** Multi-branch ticket tier pricing (`VIP`, `STANDARD`, `EARLY_BIRD`, and `default` fallback).
- **`while` Loop:** Queue-driven seat assignment until requests or seats run out.
- **Classic `for` Loop:** Indexed counting of remaining unallocated seats.
- **Enhanced `for-each` Loop:** Clean manifest summary iteration.
- **`continue` & `break`:** Skipping `MAINT` / `VIP_HOLD` seats with `continue` and halting early at batch cap with `break`.

## Files Included
- [`Task-1/OrderDiscountEvaluator.java`](Task-1/OrderDiscountEvaluator.java) — Tier & membership pricing evaluator.
- [`Task-2/SeatAllocationLoopDemo.java`](Task-2/SeatAllocationLoopDemo.java) — Auditorium seat allocation & manifest processor.
- [`USAGE.md`](USAGE.md) — Compile and execution instructions.

## Implementation Overview
- **Task 1** validates order quantities, maps ticket tiers via `switch`, applies membership and bulk discounts via `if/else`, and rejects invalid inputs cleanly.
- **Task 2** walks an auditorium seat array while consuming an attendee queue, skipping unavailable seats via `continue` and enforcing a batch allocation stop via `break`.

## Expected Output
- **Task 1** prints `[APPROVED]` summaries with net INR totals for valid orders and `[REJECTED]` diagnostics for invalid quantity/tier inputs.
- **Task 2** traces skipped vs assigned seats, stops after 4 allocations, and prints the confirmed seat manifest.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
