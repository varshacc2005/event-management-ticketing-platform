# Day 2: Language Fundamentals

## Objective
Demonstrate Java language fundamentals—primitive data types, constants, 1D/2D arrays, operators, and type casting—through a practical event ticket pricing and seat inventory calculator.

## Concepts Covered
- **All 8 Primitive Data Types:** `byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean`.
- **Variables & Constants:** Local variables alongside `private static final` constants (`MAX_TICKETS_PER_ORDER`, `GST_RATE`, `CURRENCY`).
- **Arrays:** 1D array (`double[] tierPrices`) and 2D array (`int[][] seatGrid`) traversal.
- **Operators:** Arithmetic, relational, logical (`&&`), compound assignment (`-=`), ternary (`?:`), and bitwise (`|`, `&`) perk bitmasks.
- **Type Casting:** Implicit widening (`int` $\rightarrow$ `double`), explicit narrowing (`double` $\rightarrow$ `int`), and bounds checking before narrowing to `byte` to avoid silent overflow.

## Files Included
- [`Task-1/TicketPricingCalculator.java`](Task-1/TicketPricingCalculator.java) — Complete ticket pricing, seat grid counting, perk bitmask, and casting program.
- [`USAGE.md`](USAGE.md) — Compile and run instructions.

## Implementation Overview
`TicketPricingCalculator` models a single booking order (`3` VIP seats in Hall 3), checks availability against a `3x4` seat matrix, applies an early-bird discount and 18% GST, inspects VIP perks via bitwise flags, and verifies widening/narrowing casting bounds.

## Expected Output
Displays transaction metadata, seat availability count (`8`), order approval status (`APPROVED`), itemized INR subtotal/discount/GST/total, binary VIP perk bitmask (`111`), and explicit narrowing overflow protection for value `200`.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
