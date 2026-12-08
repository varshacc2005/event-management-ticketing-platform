# Day 20 — Usage Guide (Joins, Aggregations, Views, Indexing & Constraints)

## Option 1: Run with the Included Python Runner (Recommended, Zero Setup)
Python 3 includes `sqlite3` (3.45+) out of the box, which natively supports `RIGHT JOIN` and `FULL OUTER JOIN`. From the repository root:
```powershell
python Daily-Task/Day-20/run_day20_sql.py
```
This executes:
1. [`Task-1/joins_and_aggregations.sql`](Task-1/joins_and_aggregations.sql) — prints results for `INNER`, `LEFT`, `RIGHT`, `FULL OUTER` joins and `GROUP BY` / `HAVING` / `COUNT` / `SUM` / `AVG` queries.
2. [`Task-2/views_indexing_constraints.sql`](Task-2/views_indexing_constraints.sql) — creates views, indexes, and cascading foreign keys, verifies `EXPLAIN QUERY PLAN`, demonstrates `ON DELETE SET NULL` and `ON DELETE CASCADE`, and tests `CHECK`, `UNIQUE`, and `ON DELETE RESTRICT` constraint failures.

## Option 2: Run Directly with SQLite CLI (if installed)
```powershell
sqlite3 :memory: ".read Daily-Task/Day-20/Task-1/joins_and_aggregations.sql"
sqlite3 :memory: ".read Daily-Task/Day-20/Task-2/views_indexing_constraints.sql"
```
