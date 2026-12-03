# Day 10: AI Integration & Critical Code Review

## Objective
Practice critically reviewing boilerplate POJO and collection code—distinguishing unreviewed draft patterns from manually verified, production-safe Java OOP implementations.

## Concepts Covered
- **POJO & Collection Boilerplate Review:** Identifying encapsulation leaks, missing validation, mutable collection exposure, and floating-point precision risks.
- **Manually Verified OOP Corrections:** Immutable value objects (`OrderItem`), defensive collection copies (`List.copyOf`), `BigDecimal` currency calculations, and `equals`/`hashCode` contracts.
- **Transparent Documentation:** Clearly separating illustrative draft patterns (`InitialDraftOrder`) from verified code (`ReviewedOrder`) in [`ReviewTable.md`](ReviewTable.md) without making false tool-usage claims.

## Files Included
- [`Task-1/InitialDraftOrder.java`](Task-1/InitialDraftOrder.java) — Baseline draft illustrating unreviewed boilerplate issues.
- [`Task-1/OrderItem.java`](Task-1/OrderItem.java) — Validated line-item model using `BigDecimal`.
- [`Task-1/ReviewedOrder.java`](Task-1/ReviewedOrder.java) — Refactored order aggregate with defensive copying.
- [`Task-1/OrderManagerApp.java`](Task-1/OrderManagerApp.java) — Runnable comparison verifying validation and immutability.
- [`ReviewTable.md`](ReviewTable.md) — Side-by-side issue, fix, and rationale review table.
- [`USAGE.md`](USAGE.md)

## Implementation Overview
`OrderManagerApp` first shows how `InitialDraftOrder` permits negative totals and external list tampering, then instantiates `ReviewedOrder` stored in a `HashMap`, verifying both `UnsupportedOperationException` on `getItems().add(...)` and `IllegalArgumentException` on negative prices.

## Expected Output
Demonstrates the flaws permitted by `InitialDraftOrder`, prints the verified `ORD-1001` summary (`Total=INR 4498.00`), and confirms defensive immutability and negative-price rejection.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
