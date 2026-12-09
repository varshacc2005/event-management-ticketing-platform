# Day 21 — Usage Guide (Transactions, ACID & Isolation Levels)

## Option 1: Run with the Included Python Runner (Recommended, Zero Setup)
Python 3 includes `sqlite3` out of the box. From the repository root:
```powershell
python Daily-Task/Day-21/run_day21_sql.py
```
This executes:
1. [`Task-1/transactions_commit_rollback.sql`](Task-1/transactions_commit_rollback.sql) — demonstrates `COMMIT`, `ROLLBACK`, and `SAVEPOINT` / `ROLLBACK TO SAVEPOINT`.
2. [`Task-2/acid_and_isolation_levels.sql`](Task-2/acid_and_isolation_levels.sql) — demonstrates atomic transfers, durability pragmas, and outputs the ANSI isolation levels matrix.
3. **ACID & Isolation Checks** — verifies that a mid-transaction `CHECK (balance >= 0)` failure triggers a clean `ROLLBACK` (Atomicity), and demonstrates snapshot isolation without dirty reads across two concurrent `sqlite3` connections in `WAL` mode.

## Option 2: Run Directly with SQLite CLI (if installed)
```powershell
sqlite3 :memory: ".read Daily-Task/Day-21/Task-1/transactions_commit_rollback.sql"
sqlite3 :memory: ".read Daily-Task/Day-21/Task-2/acid_and_isolation_levels.sql"
```
