"""Day 20 SQL Runner: executes Task-1 (Joins & Aggregations) and
Task-2 (Views, Indexing & Constraints) against an in-memory SQLite database,
then verifies constraint enforcement (CHECK, UNIQUE, ON DELETE RESTRICT).
"""

from pathlib import Path
import sqlite3


def print_rows(cursor: sqlite3.Cursor, query_label: str) -> None:
    """Print query results as a formatted ASCII table."""
    rows = cursor.fetchall()
    headers = [desc[0] for desc in cursor.description] if cursor.description else []
    print(f"\n--- {query_label} ---")
    if not headers:
        print("(no result set)")
        return
    widths = [
        max(len(str(h)), *(len(str(r[i])) for r in rows)) if rows else len(str(h))
        for i, h in enumerate(headers)
    ]
    sep = " | "
    print(sep.join(str(h).ljust(widths[i]) for i, h in enumerate(headers)))
    print("-+-".join("-" * w for w in widths))
    for row in rows:
        print(sep.join(str(row[i]).ljust(widths[i]) for i in range(len(headers))))
    print(f"({len(rows)} row(s))")


def split_sql_statements(sql_text: str) -> list[str]:
    """Split SQL text into individual non-empty statements."""
    statements: list[str] = []
    buffer: list[str] = []
    for line in sql_text.splitlines():
        stripped = line.strip()
        if not stripped or stripped.startswith("--"):
            continue
        buffer.append(line)
        if stripped.endswith(";"):
            statements.append("\n".join(buffer))
            buffer.clear()
    if buffer:
        statements.append("\n".join(buffer))
    return statements


def run_sql_file(sql_path: Path, title: str) -> sqlite3.Connection:
    """Execute a SQL file in a fresh in-memory SQLite DB and print SELECT/EXPLAIN results."""
    print(f"\n{'=' * 72}\n{title}\n{'=' * 72}")
    conn = sqlite3.connect(":memory:")
    sql_text = sql_path.read_text(encoding="utf-8")
    query_idx = 1
    for stmt in split_sql_statements(sql_text):
        cur = conn.execute(stmt)
        upper = stmt.lstrip().upper()
        if upper.startswith("SELECT") or upper.startswith("EXPLAIN"):
            first_line = stmt.strip().splitlines()[0]
            print_rows(cur, f"Query {query_idx}: {first_line}")
            query_idx += 1
    conn.commit()
    return conn


def verify_constraint_failures(conn: sqlite3.Connection) -> None:
    """Verify CHECK, UNIQUE, and ON DELETE RESTRICT raise IntegrityError."""
    print(f"\n{'=' * 72}\nConstraint Enforcement Checks\n{'=' * 72}")
    checks = [
        (
            "CHECK constraint (age < 13)",
            "INSERT INTO attendees (full_name, email, age) VALUES ('Minor User', 'minor@example.com', 10);",
        ),
        (
            "UNIQUE index (case-insensitive duplicate email)",
            "INSERT INTO attendees (full_name, email, age) VALUES ('Dup User', 'AARAV@EXAMPLE.COM', 25);",
        ),
        (
            "Composite UNIQUE constraint (duplicate seat_code for same event)",
            "INSERT INTO tickets (booking_id, event_id, seat_code) VALUES (1, 1, 'A10');",
        ),
        (
            "FOREIGN KEY ON DELETE RESTRICT (delete attendee with existing bookings)",
            "DELETE FROM attendees WHERE attendee_id = 1;",
        ),
    ]
    for label, sql in checks:
        try:
            conn.execute(sql)
            raise AssertionError(f"Expected IntegrityError for {label}, but statement succeeded!")
        except sqlite3.IntegrityError as exc:
            print(f"[PASS] {label} -> blocked ({exc})")


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    conn1 = run_sql_file(
        base_dir / "Task-1" / "joins_and_aggregations.sql",
        "Task 1: Joins (INNER, LEFT, RIGHT, FULL) & Aggregations (GROUP BY, HAVING, COUNT, SUM, AVG)",
    )
    conn1.close()

    conn2 = run_sql_file(
        base_dir / "Task-2" / "views_indexing_constraints.sql",
        "Task 2: Views, Indexing & Constraints (with Cascading)",
    )
    try:
        verify_constraint_failures(conn2)
    finally:
        conn2.close()

    print("\nAll Day 20 SQL tasks and constraint checks verified successfully.")


if __name__ == "__main__":
    main()
