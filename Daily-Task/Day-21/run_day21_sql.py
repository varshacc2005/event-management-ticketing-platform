"""Day 21 SQL Runner: executes Task-1 (Transactions: COMMIT, ROLLBACK, SAVEPOINT)
and Task-2 (ACID Properties & Isolation Levels), then verifies Atomicity,
Consistency, and Multi-Connection Isolation using Python's built-in sqlite3.
"""

from pathlib import Path
import sqlite3
import tempfile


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
    """Execute a SQL file with manual transaction control and print SELECT/PRAGMA results."""
    print(f"\n{'=' * 72}\n{title}\n{'=' * 72}")
    conn = sqlite3.connect(":memory:", isolation_level=None)
    sql_text = sql_path.read_text(encoding="utf-8")
    query_idx = 1
    for stmt in split_sql_statements(sql_text):
        cur = conn.execute(stmt)
        upper = stmt.lstrip().upper()
        if upper.startswith("SELECT") or (upper.startswith("PRAGMA") and cur.description):
            first_line = stmt.strip().splitlines()[0]
            print_rows(cur, f"Query {query_idx}: {first_line}")
            query_idx += 1
    return conn


def verify_atomicity_and_consistency(conn: sqlite3.Connection) -> None:
    """Verify failed mid-transaction CHECK constraint triggers full ROLLBACK."""
    print(f"\n{'=' * 72}\nACID Verification: Atomicity & Consistency\n{'=' * 72}")
    before_rows = conn.execute(
        "SELECT owner_name, balance FROM ticket_wallet ORDER BY wallet_id;"
    ).fetchall()

    conn.execute("BEGIN TRANSACTION;")
    try:
        # Step 1 succeeds: credit Platform Escrow
        conn.execute(
            "UPDATE ticket_wallet SET balance = balance + 10000.00 WHERE owner_name = 'Platform Escrow';"
        )
        # Step 2 fails: debiting 10000 from Aarav (balance 3500) violates CHECK (balance >= 0)
        conn.execute(
            "UPDATE ticket_wallet SET balance = balance - 10000.00 WHERE owner_name = 'Aarav';"
        )
        conn.execute("COMMIT;")
        raise AssertionError("Expected IntegrityError for negative balance, but transfer succeeded!")
    except sqlite3.IntegrityError as exc:
        conn.execute("ROLLBACK;")
        print(f"[PASS] CHECK constraint blocked overdraft -> rolled back ({exc})")

    after_rows = conn.execute(
        "SELECT owner_name, balance FROM ticket_wallet ORDER BY wallet_id;"
    ).fetchall()
    assert before_rows == after_rows, f"Atomicity violated! Before={before_rows}, After={after_rows}"
    print(f"[PASS] Atomicity preserved: balances unchanged -> {after_rows}")


def verify_isolation_between_connections() -> None:
    """Demonstrate Read Isolation & Snapshot Consistency across two concurrent connections."""
    print(f"\n{'=' * 72}\nIsolation Verification: Two Concurrent Connections (WAL Mode)\n{'=' * 72}")
    with tempfile.TemporaryDirectory() as tmp_dir:
        db_path = Path(tmp_dir) / "isolation_demo.db"
        conn_a = sqlite3.connect(db_path, isolation_level=None)
        conn_b = sqlite3.connect(db_path, isolation_level=None)
        try:
            conn_a.execute("PRAGMA journal_mode = WAL;")
            conn_a.execute(
                "CREATE TABLE seats (event_id INTEGER PRIMARY KEY, available_seats INTEGER NOT NULL);"
            )
            conn_a.execute("INSERT INTO seats VALUES (1, 10);")

            # Connection B starts a read transaction (snapshot sees 10 seats)
            conn_b.execute("BEGIN;")
            b_initial = conn_b.execute("SELECT available_seats FROM seats WHERE event_id = 1;").fetchone()[0]
            assert b_initial == 10

            # Connection A starts a write transaction and deducts 3 seats (uncommitted)
            conn_a.execute("BEGIN IMMEDIATE;")
            conn_a.execute("UPDATE seats SET available_seats = available_seats - 3 WHERE event_id = 1;")

            # Connection B must NOT see A's uncommitted write (No Dirty Read)
            b_during_uncommitted = conn_b.execute(
                "SELECT available_seats FROM seats WHERE event_id = 1;"
            ).fetchone()[0]
            assert b_during_uncommitted == 10
            print(f"[PASS] No Dirty Read: Conn B sees {b_during_uncommitted} while Conn A has uncommitted write (7)")

            # Connection A commits; Conn B is still inside its snapshot transaction (Repeatable Read)
            conn_a.execute("COMMIT;")
            b_in_snapshot = conn_b.execute(
                "SELECT available_seats FROM seats WHERE event_id = 1;"
            ).fetchone()[0]
            assert b_in_snapshot == 10
            print(f"[PASS] Snapshot Isolation: Conn B still sees {b_in_snapshot} inside its active transaction")

            # Once Conn B ends its transaction and starts a new read, it sees the committed value (7)
            conn_b.execute("COMMIT;")
            b_after_commit = conn_b.execute(
                "SELECT available_seats FROM seats WHERE event_id = 1;"
            ).fetchone()[0]
            assert b_after_commit == 7
            print(f"[PASS] Post-Commit Visibility: New read on Conn B sees committed value {b_after_commit}")
        finally:
            conn_a.close()
            conn_b.close()


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    conn1 = run_sql_file(
        base_dir / "Task-1" / "transactions_commit_rollback.sql",
        "Task 1: Transactions (BEGIN, COMMIT, ROLLBACK, SAVEPOINT)",
    )
    conn1.close()

    conn2 = run_sql_file(
        base_dir / "Task-2" / "acid_and_isolation_levels.sql",
        "Task 2: ACID Properties & Isolation Levels Reference",
    )
    try:
        verify_atomicity_and_consistency(conn2)
    finally:
        conn2.close()

    verify_isolation_between_connections()
    print("\nAll Day 21 SQL tasks, ACID checks, and isolation demos verified successfully.")


if __name__ == "__main__":
    main()
