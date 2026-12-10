"""Assignment 5 SQL Runner: executes student_course_db.sql against an
in-memory SQLite database, captures all query outputs to query_outputs.txt,
and verifies row counts, joins, aggregations, and COMMIT/ROLLBACK behavior.
"""

from pathlib import Path
import sqlite3


def format_table(headers: list[str], rows: list[tuple]) -> list[str]:
    """Format query results as an ASCII table."""
    if not headers:
        return ["(no result set)"]
    widths = [
        max(len(str(h)), *(len(str(r[i])) for r in rows)) if rows else len(str(h))
        for i, h in enumerate(headers)
    ]
    sep = " | "
    lines = [
        sep.join(str(h).ljust(widths[i]) for i, h in enumerate(headers)),
        "-+-".join("-" * w for w in widths),
    ]
    for row in rows:
        lines.append(sep.join(str(row[i]).ljust(widths[i]) for i in range(len(headers))))
    lines.append(f"({len(rows)} row(s))")
    return lines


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


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    sql_path = base_dir / "student_course_db.sql"
    output_path = base_dir / "query_outputs.txt"

    conn = sqlite3.connect(":memory:", isolation_level=None)
    sql_text = sql_path.read_text(encoding="utf-8")

    output_lines: list[str] = [
        "========================================================================",
        "Assignment 5 — SQL & Database Query Outputs (SQLite 3)",
        "========================================================================",
    ]

    results: list[list[tuple]] = []
    query_idx = 1
    for stmt in split_sql_statements(sql_text):
        cur = conn.execute(stmt)
        upper = stmt.lstrip().upper()
        if upper.startswith("SELECT"):
            rows = cur.fetchall()
            headers = [desc[0] for desc in cur.description] if cur.description else []
            first_line = stmt.strip().splitlines()[0]
            output_lines.append(f"\n--- Query {query_idx}: {first_line} ---")
            output_lines.extend(format_table(headers, rows))
            results.append(rows)
            query_idx += 1

    conn.close()

    # Assertions verifying Assignment 5 requirements
    assert len(results) == 8, f"Expected 8 SELECT outputs, got {len(results)}"
    assert len(results[0]) == 8, "Q1 (WHERE + IN) should return 8 CS/IT students"
    assert len(results[1]) == 8, "Q2 (WHERE + BETWEEN) should return 8 students with CGPA 8.0-9.5"
    assert len(results[2]) == 3, "Q3 (WHERE + LIKE 'A%') should return 3 students"
    assert len(results[3]) == 15, "Q4 (INNER JOIN) should return 15 active enrollments"
    assert len(results[4]) == 16, "Q5 (LEFT JOIN) should include all 15 enrollments + Neha Gupta"
    assert len(results[5]) == 5, "Q6 (GROUP BY + HAVING >= 2) should return 5 courses"
    assert len(results[6]) == 1 and results[6][0][0] == 1016, "Q7a (COMMIT) must persist row 1016"
    assert len(results[7]) == 0, "Q7b (ROLLBACK) must discard row 1017"

    output_lines.append("\n[PASS] All Assignment 5 queries and COMMIT/ROLLBACK checks verified.")
    rendered = "\n".join(output_lines) + "\n"
    output_path.write_text(rendered, encoding="utf-8")
    print(rendered)


if __name__ == "__main__":
    main()
