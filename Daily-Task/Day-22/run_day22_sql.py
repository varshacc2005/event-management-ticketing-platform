"""Day 22 SQL Runner: executes Task-1 (Copilot-generated buggy queries) and
Task-2 (validated & corrected queries) against an in-memory SQLite database,
then asserts that every corrected query matches independent ground-truth totals.
"""

from pathlib import Path
import sqlite3


def print_rows(headers: list[str], rows: list[tuple], query_label: str) -> None:
    """Print query results as a formatted ASCII table."""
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


def run_sql_file(sql_path: Path, title: str) -> tuple[sqlite3.Connection, list[list[tuple]]]:
    """Execute a SQL file in an in-memory SQLite DB and return SELECT/WITH result sets."""
    print(f"\n{'=' * 72}\n{title}\n{'=' * 72}")
    conn = sqlite3.connect(":memory:")
    sql_text = sql_path.read_text(encoding="utf-8")
    results: list[list[tuple]] = []
    query_idx = 1
    for stmt in split_sql_statements(sql_text):
        cur = conn.execute(stmt)
        upper = stmt.lstrip().upper()
        if upper.startswith("SELECT") or upper.startswith("WITH"):
            rows = cur.fetchall()
            headers = [desc[0] for desc in cur.description] if cur.description else []
            first_line = stmt.strip().splitlines()[0]
            print_rows(headers, rows, f"Query {query_idx}: {first_line}")
            results.append(rows)
            query_idx += 1
    conn.commit()
    return conn, results


def verify_against_ground_truth(
    buggy_results: list[list[tuple]],
    fixed_results: list[list[tuple]],
) -> None:
    """Verify buggy queries fail as documented and fixed queries match ground truth."""
    print(f"\n{'=' * 72}\nAI SQL Validation Checks (Buggy vs. Ground Truth)\n{'=' * 72}")

    # Ground truth for EVT-101..EVT-104
    expected_q1 = [
        ("EVT-101", "Cloud Native Summit", 4500.0, 2),
        ("EVT-102", "AI Engineering Workshop", 1200.0, 0),
        ("EVT-103", "Indie Music Fest", 0.0, 1),
        ("EVT-104", "Open Source Hackathon", 0.0, 0),
    ]
    expected_q2 = [
        ("EVT-101", "Cloud Native Summit", 4500.0),
        ("EVT-102", "AI Engineering Workshop", 1200.0),
        ("EVT-103", "Indie Music Fest", 0.0),
        ("EVT-104", "Open Source Hackathon", 0.0),
    ]
    expected_q3 = [
        ("EVT-101", "Cloud Native Summit", 3),
        ("EVT-102", "AI Engineering Workshop", 1),
        ("EVT-103", "Indie Music Fest", 0),
        ("EVT-104", "Open Source Hackathon", 0),
    ]
    expected_q4 = [
        ("EVT-101", "Cloud Native Summit", 2),
        ("EVT-102", "AI Engineering Workshop", 1),
        ("EVT-103", "Indie Music Fest", 0),
        ("EVT-104", "Open Source Hackathon", 0),
    ]

    # 1. Cartesian fan-out check
    assert buggy_results[0][0] == ("EVT-101", "Cloud Native Summit", 9000.0, 6), (
        f"Expected Cartesian inflation on EVT-101, got {buggy_results[0][0]}"
    )
    assert fixed_results[0] == expected_q1, f"Q1 mismatch: {fixed_results[0]}"
    print("[PASS] Query 1: CTE pre-aggregation eliminated 2x/3x Cartesian fan-out")

    # 2. LEFT JOIN + WHERE filter check
    assert len(buggy_results[1]) == 2, (
        f"Expected WHERE filter to drop 2 zero-booking events, got {len(buggy_results[1])}"
    )
    assert fixed_results[1] == expected_q2, f"Q2 mismatch: {fixed_results[1]}"
    print("[PASS] Query 2: Moving status filter to ON preserved all 4 events")

    # 3. COUNT(*) vs COUNT(col) check
    assert buggy_results[2][2][2] == 1 and buggy_results[2][3][2] == 1, (
        f"Expected COUNT(*) to misreport 1 for zero-booking events, got {buggy_results[2]}"
    )
    assert fixed_results[2] == expected_q3, f"Q3 mismatch: {fixed_results[2]}"
    print("[PASS] Query 3: COUNT(b.booking_id) accurately reported 0 for empty events")

    # 4. COUNT(DISTINCT attendee_id) check
    assert buggy_results[3][0][2] == 3, (
        f"Expected missing DISTINCT to inflate EVT-101 attendees to 3, got {buggy_results[3][0]}"
    )
    assert fixed_results[3] == expected_q4, f"Q4 mismatch: {fixed_results[3]}"
    print("[PASS] Query 4: COUNT(DISTINCT b.attendee_id) accurately reported 2 unique attendees")


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    conn1, buggy_results = run_sql_file(
        base_dir / "Task-1" / "copilot_generated_buggy_queries.sql",
        "Task 1: Copilot-Generated SQL Queries (Buggy Join & Aggregation Patterns)",
    )
    conn1.close()

    conn2, fixed_results = run_sql_file(
        base_dir / "Task-2" / "validated_corrected_queries.sql",
        "Task 2: Validated & Corrected SQL Queries (CTEs, ON-filters, COUNT(col), DISTINCT)",
    )
    conn2.close()

    verify_against_ground_truth(buggy_results, fixed_results)
    print("\nAll Day 22 AI SQL validation checks passed successfully.")


if __name__ == "__main__":
    main()
