# Day 19: Relational Database Concepts & CRUD Operations

## Objective
Understand core relational database concepts—tables, relationships (`1:1`, `1:N`, `M:N`), normalization (`1NF` through `3NF`), and when to choose an RDBMS—and practice essential SQL CRUD operations (`CREATE`, `INSERT`, `UPDATE`, `DELETE`) along with filtered `SELECT` queries (`WHERE`, `IN`, `BETWEEN`, `LIKE`).

## Concepts Covered
- **Relational Database Concepts:**
  - **Tables, Rows & Keys:** Modeling entities as relations with `PRIMARY KEY` (unique row identifier) and `FOREIGN KEY` (referential integrity link).
  - **Relationships:**
    - **One-to-One (`1:1`):** `attendees` ↔ `attendee_profiles` (enforced via `UNIQUE` foreign key).
    - **One-to-Many (`1:N`):** `venues` → `events`, `attendees` → `bookings`, `events` → `bookings`.
    - **Many-to-Many (`M:N`):** `events` ↔ `tags` resolved using the `event_tags` junction table with a composite primary key `(event_id, tag_id)`.
  - **Normalization (`1NF`–`3NF`):**
    - **1NF:** Atomic column values, no repeating groups or comma-separated lists.
    - **2NF:** Satisfies 1NF and eliminates partial dependencies on composite keys.
    - **3NF:** Satisfies 2NF and eliminates transitive dependencies (e.g., extracting `venues` from `events`).
  - **When to Use an RDBMS:** Strong ACID transactions, structured schemas, complex joins, and strict referential integrity (e.g., ticket inventory, bookings, financial ledgers) vs. NoSQL for unstructured documents or massive horizontal write scaling.
- **CRUD Operations & Filtering:**
  - `CREATE TABLE` with `CHECK`, `NOT NULL`, `UNIQUE`, and `FOREIGN KEY` constraints.
  - `INSERT INTO` (single and multi-row inserts).
  - `SELECT` with `WHERE`, `IN`, `BETWEEN`, and `LIKE` (`%` multi-char and `_` single-char wildcards).
  - `UPDATE` and `DELETE` scoped safely with `WHERE` clauses.

## Files Included
- [`Task-1/schema_and_normalization.sql`](Task-1/schema_and_normalization.sql) — 3NF relational schema for the Event Management & Ticketing domain (`venues`, `events`, `attendees`, `attendee_profiles`, `bookings`, `tags`, `event_tags`).
- [`Task-2/crud_operations.sql`](Task-2/crud_operations.sql) — Executable `CREATE`, `INSERT`, `SELECT` (`WHERE`, `IN`, `BETWEEN`, `LIKE`), `UPDATE`, and `DELETE` statements.
- [`run_day19_sql.py`](run_day19_sql.py) — Zero-dependency Python script (uses built-in `sqlite3`) to execute and verify both SQL tasks.
- [`NormalizationGuide.md`](NormalizationGuide.md) — Step-by-step `1NF` → `2NF` → `3NF` walkthrough and RDBMS vs. NoSQL decision guide.
- [`USAGE.md`](USAGE.md) — Commands to run and verify Day 19 SQL scripts locally.
