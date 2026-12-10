# Day 22: AI Integration — Generating SQL Queries with Copilot & Validating Joins and Aggregations

## Objective
Learn how to prompt AI coding assistants (such as GitHub Copilot) to generate complex SQL queries against a relational schema, and apply a structured **validation workflow** to catch subtle logical defects in AI-generated `JOIN`s and `GROUP BY` aggregations before shipping them.

## Concepts Covered
- **Prompting Copilot for Accurate SQL:**
  - Supplying exact table DDL, foreign-key cardinalities (`1:N`, `M:N`), target SQL dialect, desired output grain (one row per `event_id`), and `NULL`/zero-activity expectations.
- **Common AI-Generated SQL Defects ([`Task-1/copilot_generated_buggy_queries.sql`](Task-1/copilot_generated_buggy_queries.sql)):**
  1. **Cartesian Fan-out (Aggregation Inflation):** Joining two independent `1:N` child tables (`bookings` and `feedback`) directly to `events` multiplies intermediate rows, inflating `SUM(total_amount)` (2x) and `COUNT(feedback_id)` (3x).
  2. **`LEFT JOIN` Neutralized by `WHERE`:** Filtering a right-side column (`WHERE b.status = 'CONFIRMED'`) drops `NULL`-padded rows, silently turning a `LEFT JOIN` into an `INNER JOIN`.
  3. **`COUNT(*)` vs `COUNT(col)` on Outer Joins:** `COUNT(*)` counts `NULL`-padded rows from a `LEFT JOIN` as `1` instead of `0`.
  4. **Missing `DISTINCT` on Joined Keys:** Counting `b.attendee_id` without `DISTINCT` double-counts attendees who placed multiple bookings.
- **Validated & Corrected Patterns ([`Task-2/validated_corrected_queries.sql`](Task-2/validated_corrected_queries.sql)):**
  - Pre-aggregating independent `1:N` child tables in **CTEs** (`WITH ...`) before joining.
  - Placing child-table filters in the `LEFT JOIN ... ON` clause and wrapping nullable sums with `COALESCE(..., 0.0)`.
  - Using `COUNT(b.booking_id)` and `COUNT(DISTINCT b.attendee_id)` to match the intended business grain.

## Files Included
- [`Task-1/copilot_generated_buggy_queries.sql`](Task-1/copilot_generated_buggy_queries.sql) — Schema, seed data, and 4 realistic Copilot-generated queries containing join/aggregation bugs.
- [`Task-2/validated_corrected_queries.sql`](Task-2/validated_corrected_queries.sql) — Validated, production-safe queries verified against ground-truth totals.
- [`run_day22_sql.py`](run_day22_sql.py) — Zero-dependency Python runner (`sqlite3`) that runs both scripts and asserts that all 4 corrected queries match ground truth while demonstrating the exact buggy outputs.
- [`AiSqlValidationGuide.md`](AiSqlValidationGuide.md) — Copilot SQL prompt templates, root-cause breakdowns, and a repeatable 5-step validation checklist.
- [`USAGE.md`](USAGE.md) — Commands to run and verify Day 22 scripts locally.
