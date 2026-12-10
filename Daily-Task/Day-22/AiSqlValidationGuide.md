# AI SQL Generation & Validation Guide (GitHub Copilot)

## 1. Prompting Copilot for High-Signal SQL

AI assistants generate much better SQL when given **schema context, grain, and edge-case rules** upfront rather than a vague one-liner.

### Weak Prompt
> "Write a SQL query to get total revenue and feedback count for each event."

### High-Signal Prompt Template
```text
Using the SQLite schema below (events 1:N bookings, events 1:N feedback):
[paste CREATE TABLE statements]

Write a query that returns ONE ROW PER EVENT (including events with 0 bookings or 0 feedback) with:
- event_code, title
- confirmed_revenue: SUM of bookings.total_amount where status = 'CONFIRMED' (0.0 if none)
- feedback_count: total count of feedback rows (0 if none)

Avoid Cartesian product fan-out between bookings and feedback by pre-aggregating each child table in a CTE before joining to events.
```

---

## 2. Four Classic AI-Generated Join & Aggregation Bugs

| # | Bug Pattern | Why Copilot Generates It | Symptom in Output | Fix |
|---|---|---|---|---|
| **1** | **Cartesian Fan-out** (`LEFT JOIN bookings` + `LEFT JOIN feedback`) | Pattern-matches multi-table `LEFT JOIN` + `GROUP BY` | `SUM()` and `COUNT()` multiply by the row count of the other child table (`EVT-101`: \$4,500 becomes \$9,000; 2 reviews become 6) | Pre-aggregate each `1:N` child table in its own CTE (`WITH ...`) before joining |
| **2** | **`LEFT JOIN` + `WHERE child.col = ...`** | Puts filter conditions in `WHERE` by default | Silently drops parent rows with no matching child rows (`EVT-103`, `EVT-104` vanish) | Move child filter into `LEFT JOIN ... ON ... AND child.col = ...` |
| **3** | **`COUNT(*)` on `LEFT JOIN`** | `COUNT(*)` is the most common counting idiom | Returns `1` instead of `0` for `NULL`-padded outer-join rows | Use `COUNT(child.primary_key)` |
| **4** | **Missing `DISTINCT` on Joined Keys** | Counts foreign keys directly (`COUNT(b.attendee_id)`) | Repeat bookings by the same attendee inflate unique headcount (`3` instead of `2`) | Use `COUNT(DISTINCT b.attendee_id)` |

---

## 3. Five-Step AI SQL Validation Checklist

Before accepting any AI-generated `SELECT` query into production or a migration:

1. **Check the Output Grain:** What does one row represent (e.g., one `event_id`)? Verify every `JOIN` preserves that cardinality or aggregates to it first.
2. **Audit Every `1:N` Join Pair:** If two or more `1:N` child tables are joined to the same parent, **never** aggregate them in the same `FROM` block—split them into CTEs or correlated/derived subqueries.
3. **Verify `LEFT JOIN` Predicates:** Ensure no `WHERE` clause filters a right-hand table column (unless explicitly checking `IS NULL` for anti-joins).
4. **Test Zero-Row & `NULL` Edge Cases:** Include at least one parent row with `0` child rows and one with only `CANCELLED` rows in your test seed data; check `COUNT(col)` vs `COUNT(*)` and `COALESCE(..., 0)`.
5. **Cross-Check Against Single-Table Ground Truth:** Run `SELECT SUM(...) FROM child WHERE ...` independently on 1–2 sample IDs and confirm the joined report matches to the cent.
