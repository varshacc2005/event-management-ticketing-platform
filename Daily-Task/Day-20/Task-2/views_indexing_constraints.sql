-- ============================================================================
-- Day 20 — Task 2: Views, Indexing & Constraints (with Cascading)
-- ============================================================================
-- Demonstrates:
--   1. Constraints: PRIMARY KEY, NOT NULL, UNIQUE, CHECK, FOREIGN KEY
--   2. Cascading Referential Actions: ON DELETE CASCADE, ON UPDATE CASCADE,
--      ON DELETE SET NULL, ON DELETE RESTRICT
--   3. Index Types: Single-column, Composite, Unique, Partial, Expression
--      + EXPLAIN QUERY PLAN verification
--   4. Views: Reusable virtual tables for reporting and abstraction
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP VIEW IF EXISTS v_attendee_booking_details;
DROP VIEW IF EXISTS v_event_revenue_summary;
DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS attendees;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS venues;

-- ----------------------------------------------------------------------------
-- 1. TABLES WITH CONSTRAINTS & CASCADING FOREIGN KEYS
-- ----------------------------------------------------------------------------
CREATE TABLE venues (
    venue_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    venue_name    VARCHAR(120) NOT NULL,
    city          VARCHAR(80)  NOT NULL,
    max_capacity  INTEGER      NOT NULL CHECK (max_capacity > 0),
    CONSTRAINT uq_venue_name_city UNIQUE (venue_name, city)
);

-- ON DELETE SET NULL: deleting a venue keeps the event record (venue_id -> NULL)
-- ON UPDATE CASCADE: updating venue_id propagates to events
CREATE TABLE events (
    event_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    venue_id      INTEGER,
    title         VARCHAR(150) NOT NULL,
    category      VARCHAR(50)  NOT NULL CHECK (category IN ('Conference', 'Music', 'Workshop', 'Webinar')),
    event_date    DATE         NOT NULL,
    ticket_price  DECIMAL(10, 2) NOT NULL CHECK (ticket_price >= 0),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

CREATE TABLE attendees (
    attendee_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    age           INTEGER      NOT NULL CHECK (age >= 13)
);

-- ON DELETE RESTRICT on attendee_id: cannot delete an attendee who has bookings
-- ON DELETE CASCADE on event_id: deleting an event removes its bookings
CREATE TABLE bookings (
    booking_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    attendee_id    INTEGER     NOT NULL,
    event_id       INTEGER     NOT NULL,
    ticket_count   INTEGER     NOT NULL CHECK (ticket_count BETWEEN 1 AND 6),
    total_amount   DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED'
                   CHECK (booking_status IN ('CONFIRMED', 'PENDING', 'CANCELLED')),
    FOREIGN KEY (attendee_id) REFERENCES attendees(attendee_id) ON DELETE RESTRICT,
    FOREIGN KEY (event_id)    REFERENCES events(event_id)       ON DELETE CASCADE
);

-- Composite UNIQUE constraint + ON DELETE CASCADE from bookings
CREATE TABLE tickets (
    ticket_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id  INTEGER     NOT NULL,
    event_id    INTEGER     NOT NULL,
    seat_code   VARCHAR(10) NOT NULL,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (event_id)   REFERENCES events(event_id)     ON DELETE CASCADE,
    CONSTRAINT uq_event_seat UNIQUE (event_id, seat_code)
);

-- ----------------------------------------------------------------------------
-- 2. INDEXES (Single-Column, Composite, Unique, Partial, Expression)
-- ----------------------------------------------------------------------------
-- Single-column B-Tree index for status filtering
CREATE INDEX idx_bookings_status ON bookings(booking_status);

-- Composite B-Tree index for event + status lookups
CREATE INDEX idx_bookings_event_status ON bookings(event_id, booking_status);

-- Unique index enforcing case-insensitive email uniqueness (expression index)
CREATE UNIQUE INDEX idx_attendees_email_lower ON attendees(LOWER(email));

-- Partial (filtered) index covering only active CONFIRMED bookings
CREATE INDEX idx_confirmed_bookings_event
    ON bookings(event_id, total_amount)
    WHERE booking_status = 'CONFIRMED';

-- ----------------------------------------------------------------------------
-- 3. SEED DATA
-- ----------------------------------------------------------------------------
INSERT INTO venues (venue_name, city, max_capacity) VALUES
    ('Grand Symphony Hall', 'Bengaluru', 1200),
    ('Harbor Amphitheater', 'Mumbai',    2000),
    ('Temporary Pop-Up',    'Delhi',      150);

INSERT INTO events (venue_id, title, category, event_date, ticket_price) VALUES
    (1, 'Spring Tech Summit',   'Conference', '2026-05-15', 1499.00),
    (2, 'Summer Jazz Festival', 'Music',      '2026-07-04', 2499.00),
    (3, 'Pop-Up Design Jam',    'Workshop',   '2026-08-12',  799.00);

INSERT INTO attendees (full_name, email, age) VALUES
    ('Aarav Sharma',   'aarav@example.com', 26),
    ('Diya Nair',      'diya@example.com',  29),
    ('Rohan Kulkarni', 'rohan@example.com', 24);

INSERT INTO bookings (attendee_id, event_id, ticket_count, total_amount, booking_status) VALUES
    (1, 1, 2, 2998.00, 'CONFIRMED'),
    (2, 1, 1, 1499.00, 'CONFIRMED'),
    (3, 2, 2, 4998.00, 'CONFIRMED'),
    (1, 3, 1,  799.00, 'CONFIRMED');

INSERT INTO tickets (booking_id, event_id, seat_code) VALUES
    (1, 1, 'A10'),
    (1, 1, 'A11'),
    (2, 1, 'B05'),
    (3, 2, 'VIP1'),
    (3, 2, 'VIP2'),
    (4, 3, 'W01');

-- ----------------------------------------------------------------------------
-- 4. VIEWS
-- ----------------------------------------------------------------------------
CREATE VIEW v_event_revenue_summary AS
SELECT
    e.event_id,
    e.title,
    e.category,
    COALESCE(v.venue_name, 'Online / TBD')    AS venue_name,
    COUNT(b.booking_id)                       AS confirmed_bookings,
    COALESCE(SUM(b.ticket_count), 0)          AS tickets_sold,
    ROUND(COALESCE(SUM(b.total_amount), 0), 2) AS total_revenue
FROM events e
LEFT JOIN venues v ON e.venue_id = v.venue_id
LEFT JOIN bookings b
    ON e.event_id = b.event_id
   AND b.booking_status = 'CONFIRMED'
GROUP BY e.event_id, e.title, e.category, v.venue_name;

CREATE VIEW v_attendee_booking_details AS
SELECT
    b.booking_id,
    a.full_name,
    a.email,
    e.title AS event_title,
    COALESCE(v.city, 'Online') AS city,
    b.ticket_count,
    b.total_amount,
    b.booking_status
FROM bookings b
INNER JOIN attendees a ON b.attendee_id = a.attendee_id
INNER JOIN events e    ON b.event_id = e.event_id
LEFT  JOIN venues v    ON e.venue_id = v.venue_id;

-- Query the views
SELECT * FROM v_event_revenue_summary ORDER BY total_revenue DESC;
SELECT * FROM v_attendee_booking_details ORDER BY booking_id;

-- Verify index usage via EXPLAIN QUERY PLAN
EXPLAIN QUERY PLAN
SELECT event_id, total_amount
FROM bookings
WHERE event_id = 1 AND booking_status = 'CONFIRMED';

-- ----------------------------------------------------------------------------
-- 5. CASCADING BEHAVIOR DEMONSTRATION
-- ----------------------------------------------------------------------------
-- A) ON DELETE SET NULL: Deleting 'Temporary Pop-Up' (venue_id = 3) sets
--    'Pop-Up Design Jam' venue_id to NULL instead of deleting the event.
DELETE FROM venues WHERE venue_id = 3;
SELECT event_id, title, venue_id FROM events WHERE event_id = 3;

-- B) ON DELETE CASCADE: Deleting 'Pop-Up Design Jam' (event_id = 3)
--    automatically deletes its booking (booking_id = 4) and ticket (W01).
DELETE FROM events WHERE event_id = 3;
SELECT booking_id, event_id FROM bookings ORDER BY booking_id;
SELECT ticket_id, booking_id, event_id, seat_code FROM tickets ORDER BY ticket_id;
