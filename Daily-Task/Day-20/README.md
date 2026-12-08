# Day 20: Joins, Aggregations, Views, Indexing & Constraints

## Objective
Master multi-table SQL querying using `INNER`, `LEFT`, `RIGHT`, and `FULL OUTER` joins combined with `GROUP BY`, `HAVING`, and aggregate functions (`COUNT`, `SUM`, `AVG`), and design production-grade schemas using **views**, **index types**, **constraints** (`FOREIGN KEY`, `UNIQUE`, `CHECK`), and **cascading referential actions**.

## Concepts Covered
- **Joins & Aggregations ([`Task-1/joins_and_aggregations.sql`](Task-1/joins_and_aggregations.sql)):**
  - `INNER JOIN`: Returns only rows with matching keys in both tables (`venues` ↔ `events`).
  - `LEFT JOIN`: Preserves all rows from the left table (`venues`), including venues with no scheduled events (`NULL` on the right).
  - `RIGHT JOIN`: Preserves all rows from the right table (`events`), including online/virtual events with `venue_id IS NULL`.
  - `FULL OUTER JOIN`: Preserves unmatched rows from both sides.
  - `GROUP BY` & `HAVING`: Grouping rows by event, category, or attendee, computing `COUNT`, `SUM`, and `AVG`, and filtering aggregated groups with `HAVING`.
- **Views, Indexing & Constraints ([`Task-2/views_indexing_constraints.sql`](Task-2/views_indexing_constraints.sql)):**
  - **Index Types:** Single-column B-Tree, composite B-Tree, unique expression index (`LOWER(email)`), and partial/filtered index (`WHERE booking_status = 'CONFIRMED'`), verified via `EXPLAIN QUERY PLAN`.
  - **Views:** `v_event_revenue_summary` and `v_attendee_booking_details` for reusable read-only reporting.
  - **Constraints:** `PRIMARY KEY`, `NOT NULL`, `UNIQUE` (column & composite), `CHECK` (range & enum validation), and `FOREIGN KEY`.
  - **Cascading Actions:** `ON DELETE SET NULL`, `ON UPDATE CASCADE`, `ON DELETE CASCADE`, and `ON DELETE RESTRICT`.

## Files Included
- [`Task-1/joins_and_aggregations.sql`](Task-1/joins_and_aggregations.sql) — Executable `INNER`, `LEFT`, `RIGHT`, `FULL OUTER` joins and `GROUP BY` / `HAVING` / `COUNT` / `SUM` / `AVG` queries.
- [`Task-2/views_indexing_constraints.sql`](Task-2/views_indexing_constraints.sql) — Schema with `UNIQUE`, `CHECK`, cascading `FOREIGN KEY`s, multiple index types, views, and `EXPLAIN QUERY PLAN`.
- [`run_day20_sql.py`](run_day20_sql.py) — Zero-dependency Python runner (uses built-in `sqlite3`) that executes both tasks and verifies constraint enforcement.
- [`IndexingAndConstraintsGuide.md`](IndexingAndConstraintsGuide.md) — Reference guide covering join types, index types across RDBMS engines, views, and cascading rules.
- [`USAGE.md`](USAGE.md) — Commands to run and verify Day 20 SQL scripts locally.
