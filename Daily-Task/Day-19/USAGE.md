# Day 19 — Usage Guide (Relational Database Concepts & CRUD Operations)

## Option 1: Run with the Included Python Runner (Recommended, Zero Setup)
Python 3 includes `sqlite3` out of the box. From the repository root:
```powershell
python Daily-Task/Day-19/run_day19_sql.py
```
This executes:
1. [`Task-1/schema_and_normalization.sql`](Task-1/schema_and_normalization.sql) to create the 3NF schema with foreign-key enforcement (`PRAGMA foreign_keys = ON;`).
2. [`Task-2/crud_operations.sql`](Task-2/crud_operations.sql) to run `CREATE`, `INSERT`, `SELECT` (`WHERE`, `IN`, `BETWEEN`, `LIKE`), `UPDATE`, and `DELETE`, printing each query result table.

## Option 2: Run Directly with SQLite CLI (if installed)
```powershell
sqlite3 :memory: ".read Daily-Task/Day-19/Task-1/schema_and_normalization.sql" ".read Daily-Task/Day-19/Task-2/crud_operations.sql"
```
