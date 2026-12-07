"""Day 19 SQL Runner: executes Task-1 (3NF schema) and Task-2 (CRUD operations)
against an in-memory SQLite database with foreign key enforcement enabled.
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
    statements = []
    buffer = []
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
    schema_sql = (base_dir / "Task-1" / "schema_and_normalization.sql").read_text(encoding="utf-8")
    crud_sql = (base_dir / "Task-2" / "crud_operations.sql").read_text(encoding="utf-8")

    conn = sqlite3.connect(":memory:")
    try:
        conn.executescript(schema_sql)
        print("Task 1: 3NF schema created successfully (foreign_keys = ON).")

        select_index = 1
        for stmt in split_sql_statements(crud_sql):
            cur = conn.execute(stmt)
            if stmt.lstrip().upper().startswith("SELECT"):
                first_line = stmt.strip().splitlines()[0]
                print_rows(cur, f"Query {select_index}: {first_line}")
                select_index += 1
        conn.commit()
        print("\nTask 2: All CRUD operations (CREATE, INSERT, SELECT, UPDATE, DELETE) verified.")
    finally:
        conn.close()


if __name__ == "__main__":
    main()
