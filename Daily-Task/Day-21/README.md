# Day 21: Transactions (`COMMIT`, `ROLLBACK`), ACID Properties & Isolation Levels

## Objective
Understand how relational databases guarantee data integrity across multi-step operations using **transactions** (`BEGIN`, `COMMIT`, `ROLLBACK`, `SAVEPOINT`), apply the **ACID** properties in an event-ticketing workflow, and build awareness of **isolation levels** and concurrency anomalies.

## Concepts Covered
- **Transactions (`COMMIT`, `ROLLBACK`, `SAVEPOINT`) ([`Task-1/transactions_commit_rollback.sql`](Task-1/transactions_commit_rollback.sql)):**
  - `BEGIN TRANSACTION ... COMMIT`: Atomically deducts `available_seats`, inserts a `CONFIRMED` booking, and records a `payment_ledger` entry.
  - `BEGIN TRANSACTION ... ROLLBACK`: Undoes partial seat deductions and booking inserts when payment fails or an error occurs.
  - `SAVEPOINT` & `ROLLBACK TO SAVEPOINT`: Rolls back an optional step (extra seat upgrade) while keeping the base booking intact before `COMMIT`.
- **ACID Properties & Isolation Levels ([`Task-2/acid_and_isolation_levels.sql`](Task-2/acid_and_isolation_levels.sql)):**
  - **Atomicity:** All-or-nothing execution across debit/credit and seat-booking steps.
  - **Consistency:** `CHECK` constraints (`available_seats >= 0`, `balance >= 0`) and `FOREIGN KEY`s prevent invalid database states.
  - **Isolation:** Concurrent transaction separation (`READ UNCOMMITTED`, `READ COMMITTED`, `REPEATABLE READ`, `SERIALIZABLE`) and anomaly prevention (Dirty Read, Non-Repeatable Read, Phantom Read).
  - **Durability:** `COMMIT` with `PRAGMA synchronous = FULL` / Write-Ahead Logging (`WAL`) persists changes safely.

## Files Included
- [`Task-1/transactions_commit_rollback.sql`](Task-1/transactions_commit_rollback.sql) — Executable `COMMIT`, `ROLLBACK`, and `SAVEPOINT` scenarios for ticket bookings.
- [`Task-2/acid_and_isolation_levels.sql`](Task-2/acid_and_isolation_levels.sql) — Atomic wallet transfer, durability pragmas, and ANSI SQL isolation levels reference matrix.
- [`run_day21_sql.py`](run_day21_sql.py) — Zero-dependency Python runner (`sqlite3`) that executes both SQL scripts, verifies `CHECK`-triggered `ROLLBACK` atomicity, and demonstrates multi-connection isolation in `WAL` mode.
- [`TransactionsAndAcidGuide.md`](TransactionsAndAcidGuide.md) — Reference guide covering transaction lifecycle, ACID properties, concurrency anomalies, and RDBMS isolation defaults.
- [`USAGE.md`](USAGE.md) — Commands to run and verify Day 21 scripts locally.
