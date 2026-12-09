# Transactions, ACID Properties & Isolation Levels Guide

## 1. Transaction Control Commands
A **database transaction** groups one or more SQL statements into a single logical unit of work.

| Command | Purpose | Effect |
|---|---|---|
| `BEGIN [TRANSACTION]` | Starts a new transaction | Subsequent writes are buffered/isolated until `COMMIT` or `ROLLBACK` |
| `COMMIT` | Finalizes the transaction | Makes all changes permanent and visible to other sessions |
| `ROLLBACK` | Aborts the transaction | Discards all uncommitted changes since `BEGIN` |
| `SAVEPOINT <name>` | Sets a named checkpoint inside a transaction | Allows partial undo without aborting the entire transaction |
| `ROLLBACK TO SAVEPOINT <name>` | Reverts changes made after `<name>` | Keeps earlier work in the same transaction intact |
| `RELEASE SAVEPOINT <name>` | Removes the savepoint marker | Confirms the sub-unit of work within the active transaction |

---

## 2. ACID Properties (Event-Ticketing Example)

- **A — Atomicity (*All or Nothing*):**
  When a user buys 2 tickets, decrementing `events.available_seats`, inserting into `bookings`, and inserting into `payment_ledger` must all succeed together. If payment fails, `ROLLBACK` ensures no seats are lost and no orphan booking exists.
- **C — Consistency (*Valid State Transitions*):**
  Every committed transaction moves the database from one valid state to another, respecting all `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, and `CHECK` constraints (e.g., `available_seats >= 0` and `balance >= 0`).
- **I — Isolation (*Concurrent Safety*):**
  Concurrent checkouts must not interfere with each other. An uncommitted seat deduction by Session A must not be visible to Session B (preventing Dirty Reads), and two concurrent buyers must not oversell the last remaining seat.
- **D — Durability (*Crash Recovery*):**
  Once `COMMIT` succeeds, the booking persists even if the server crashes immediately afterward, backed by write-ahead logs (`WAL` / redo logs) and disk sync (`PRAGMA synchronous = FULL`).

---

## 3. Concurrency Anomalies & ANSI SQL Isolation Levels

### Common Concurrency Anomalies
1. **Dirty Read:** Session B reads uncommitted data written by Session A, which Session A later rolls back.
2. **Non-Repeatable Read:** Session B reads the same row twice within one transaction and gets different values because Session A committed an `UPDATE` in between.
3. **Phantom Read:** Session B runs the same `WHERE` query twice within one transaction and sees new or missing rows because Session A committed an `INSERT` or `DELETE` in between.

### Isolation Levels Comparison

| Isolation Level | Dirty Read | Non-Repeatable Read | Phantom Read | Notes |
|---|---|---|---|---|
| `READ UNCOMMITTED` | Possible | Possible | Possible | Highest concurrency, lowest safety |
| `READ COMMITTED` | Prevented | Possible | Possible | Default in **PostgreSQL**, **Oracle**, **SQL Server** |
| `REPEATABLE READ` | Prevented | Prevented | Possible* | Default in **MySQL (InnoDB)** (*InnoDB prevents phantoms via next-key locks) |
| `SERIALIZABLE` | Prevented | Prevented | Prevented | Default in **SQLite**; strictest consistency |

> **Practical Takeaway:** In ticketing and payment systems, seat inventory deductions should either run under `SERIALIZABLE` / `REPEATABLE READ` or use explicit row-level locking (`SELECT ... FOR UPDATE` in PostgreSQL/MySQL, or `BEGIN IMMEDIATE` in SQLite) to prevent double-booking race conditions.
