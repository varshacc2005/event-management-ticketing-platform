# Relational Database Design: Normalization (1NF–3NF) & When to Use RDBMS

## 1. Normalization Walkthrough (1NF → 2NF → 3NF)

Consider an unnormalized flat spreadsheet `raw_ticket_bookings` storing everything in one table:

| booking_id | attendee_name | attendee_email | venue_name | venue_city | event_title | tags | ticket_price | ticket_count |
|---|---|---|---|---|---|---|---|---|
| 1 | Aarav Sharma | aarav@example.com | Grand Symphony Hall | Bengaluru | Indie Music Fest | Live, Weekend | 1499.00 | 2 |

### First Normal Form (1NF) — Atomic Values & No Repeating Groups
- **Problem in raw table:** `tags` stores comma-separated values (`Live, Weekend`).
- **Fix:** Every column must hold a single atomic value, and each row must be uniquely identifiable by a primary key. Multi-valued attributes (`tags`) are moved into a separate `tags` table and linked via `event_tags`.

### Second Normal Form (2NF) — No Partial Dependencies
- **Rule:** Must be in `1NF`, and every non-key attribute must depend on the **entire** primary key (relevant when a table has a composite key).
- **Example:** In an `event_tags(event_id, tag_id)` junction table, storing `event_title` would depend only on `event_id` (part of the composite key). Moving `event_title` into `events(event_id, ...)` and `tag_name` into `tags(tag_id, tag_name)` ensures full functional dependency.

### Third Normal Form (3NF) — No Transitive Dependencies
- **Rule:** Must be in `2NF`, and no non-key attribute may depend on another non-key attribute.
- **Problem if `venue_name` and `venue_city` live in `events`:**
  `event_id → venue_id → (venue_name, venue_city)` is a transitive dependency. Updating a venue's city would require updating every event row at that venue (update anomaly).
- **Fix:** Extract `venues(venue_id, venue_name, city, max_capacity)` and reference `venue_id` as a `FOREIGN KEY` in `events`.

---

## 2. Relationship Types Implemented in `Task-1/schema_and_normalization.sql`

| Relationship | Tables | How It Is Modeled |
|---|---|---|
| **1:1 (One-to-One)** | `attendees` ↔ `attendee_profiles` | `attendee_profiles.attendee_id` has both `UNIQUE` and `FOREIGN KEY` constraints. |
| **1:N (One-to-Many)** | `venues` → `events`, `events` → `bookings` | Child table stores `venue_id` / `event_id` as a `FOREIGN KEY`. |
| **M:N (Many-to-Many)** | `events` ↔ `tags` | Junction table `event_tags(event_id, tag_id)` with a composite `PRIMARY KEY`. |

---

## 3. When to Use an RDBMS

| Use RDBMS (MySQL, PostgreSQL, SQLite) When… | Consider NoSQL (MongoDB, Redis, DynamoDB) When… |
|---|---|
| Data is highly structured and relationships matter (users, orders, tickets). | Schema changes frequently or stores heterogeneous nested JSON documents. |
| You need **ACID** transactions (e.g., deducting `available_seats` + inserting a `booking` atomically). | Ultra-low-latency key-value caching or massive multi-region write throughput is primary. |
| Complex ad-hoc queries, aggregations, and multi-table `JOIN`s are required. | Access patterns are simple key lookups or append-only event streams. |
