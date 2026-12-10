# Day 22 — Usage Guide (AI-Generated SQL & Join/Aggregation Validation)

## Option 1: Run with the Included Python Runner (Recommended, Zero Setup)
Python 3 includes `sqlite3` out of the box. From the repository root:
```powershell
python Daily-Task/Day-22/run_day22_sql.py
```
This executes:
1. [`Task-1/copilot_generated_buggy_queries.sql`](Task-1/copilot_generated_buggy_queries.sql) — runs the 4 Copilot-generated queries and prints their flawed results (Cartesian inflation, dropped zero-booking events, `COUNT(*)` off-by-one, and duplicate attendee counts).
2. [`Task-2/validated_corrected_queries.sql`](Task-2/validated_corrected_queries.sql) — runs the 4 validated queries using pre-aggregated CTEs, `ON`-clause filtering, `COUNT(col)`, and `COUNT(DISTINCT col)`.
3. **Ground-Truth Assertions** — verifies that every corrected query matches independent single-table totals.

## Option 2: Run Directly with SQLite CLI (if installed)
```powershell
sqlite3 :memory: ".read Daily-Task/Day-22/Task-1/copilot_generated_buggy_queries.sql"
sqlite3 :memory: ".read Daily-Task/Day-22/Task-2/validated_corrected_queries.sql"
```
