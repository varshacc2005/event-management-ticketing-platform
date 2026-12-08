# Day 20 Reference Guide: Joins, Aggregations, Views, Indexing & Constraints

## 1. SQL Join Types
| Join Type | Rows Returned | Typical Use Case in Ticketing Platform |
|---|---|---|
| `INNER JOIN` | Only matching rows from both tables | List confirmed bookings with valid event and attendee details |
| `LEFT JOIN` | All rows from left table + matches from right (`NULL` if none) | List all venues, including venues with `0` scheduled events |
| `RIGHT JOIN` | All rows from right table + matches from left (`NULL` if none) | List all events, including virtual/online events with no physical venue |
| `FULL OUTER JOIN` | All rows from both tables (`NULL` where unmatched) | Audit both unused venues and venue-less online events together |

## 2. Aggregations: `GROUP BY` vs `HAVING` vs `WHERE`
- **`WHERE`**: Filters individual rows **before** grouping (`WHERE b.booking_status = 'CONFIRMED'`).
- **`GROUP BY`**: Collapses rows sharing the same key(s) into summary groups.
- **Aggregate Functions**: `COUNT(*)`, `COUNT(col)`, `SUM(col)`, `AVG(col)`, `MIN(col)`, `MAX(col)`.
- **`HAVING`**: Filters summary groups **after** aggregation (`HAVING SUM(b.total_amount) >= 3000.00`).

## 3. Index Types
| Index Type | Description | Example |
|---|---|---|
| **B-Tree (Default)** | Balanced tree supporting `=`, `<`, `>`, `BETWEEN`, `ORDER BY`, and prefix `LIKE` | `CREATE INDEX idx_bookings_status ON bookings(booking_status);` |
| **Composite Index** | Multi-column B-Tree; follows the leftmost-prefix rule | `CREATE INDEX idx_bookings_event_status ON bookings(event_id, booking_status);` |
| **Unique Index** | Enforces uniqueness and speeds up lookups | `CREATE UNIQUE INDEX idx_attendees_email_lower ON attendees(LOWER(email));` |
| **Partial (Filtered) Index** | Indexes only rows matching a `WHERE` predicate, saving space | `CREATE INDEX idx_confirmed_bookings_event ON bookings(event_id, total_amount) WHERE booking_status = 'CONFIRMED';` |
| **Expression Index** | Indexes a computed expression (e.g., `LOWER(email)`) | `ON attendees(LOWER(email))` |
| **Hash / GIN / Full-Text** *(Engine-specific)* | Hash (`=`), GIN (JSONB/arrays in PostgreSQL), Full-Text (`FULLTEXT` in MySQL / `FTS5` in SQLite) | Used for specialized workloads beyond standard B-Tree |

## 4. Views
- A **View** (`CREATE VIEW`) is a saved virtual table defined by a `SELECT` query.
- **Benefits:** Simplifies complex multi-table joins, provides a consistent reporting interface (`v_event_revenue_summary`), and restricts direct column exposure.

## 5. Constraints & Cascading Referential Actions
- **`UNIQUE`**: Prevents duplicate values in a column or column combination (`UNIQUE (event_id, seat_code)`).
- **`CHECK`**: Enforces domain rules at write time (`CHECK (ticket_count BETWEEN 1 AND 6)`).
- **`FOREIGN KEY` Cascading Actions:**
  - `ON DELETE CASCADE`: Deleting a parent row automatically deletes dependent child rows (`events` → `bookings` → `tickets`).
  - `ON UPDATE CASCADE`: Updating a parent primary key propagates to child foreign keys.
  - `ON DELETE SET NULL`: Deleting a parent sets the child foreign key to `NULL` (`venues` → `events.venue_id`).
  - `ON DELETE RESTRICT`: Blocks deleting a parent row if any child rows reference it (`attendees` → `bookings`).
