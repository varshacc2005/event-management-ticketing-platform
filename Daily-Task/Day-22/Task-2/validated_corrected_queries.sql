-- ============================================================================
-- Day 22 - Task 2: Validated & Corrected SQL Queries
-- Domain: Event Management & Ticketing Platform (SQLite-compatible)
-- Purpose: Fix all 4 AI-generated join & aggregation defects using pre-aggregated
--          CTEs, proper LEFT JOIN predicate placement, COUNT(col), and DISTINCT.
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS feedback;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS attendees;
DROP TABLE IF EXISTS events;

CREATE TABLE events (
    event_id INTEGER PRIMARY KEY,
    event_code TEXT NOT NULL UNIQUE,
    title TEXT NOT NULL,
    ticket_price REAL NOT NULL CHECK (ticket_price >= 0)
);

CREATE TABLE attendees (
    attendee_id INTEGER PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE
);

CREATE TABLE bookings (
    booking_id INTEGER PRIMARY KEY,
    event_id INTEGER NOT NULL,
    attendee_id INTEGER NOT NULL,
    seat_count INTEGER NOT NULL CHECK (seat_count > 0),
    total_amount REAL NOT NULL CHECK (total_amount >= 0),
    status TEXT NOT NULL CHECK (status IN ('CONFIRMED', 'CANCELLED')),
    FOREIGN KEY (event_id) REFERENCES events(event_id),
    FOREIGN KEY (attendee_id) REFERENCES attendees(attendee_id)
);

CREATE TABLE feedback (
    feedback_id INTEGER PRIMARY KEY,
    event_id INTEGER NOT NULL,
    attendee_id INTEGER NOT NULL,
    rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT,
    FOREIGN KEY (event_id) REFERENCES events(event_id),
    FOREIGN KEY (attendee_id) REFERENCES attendees(attendee_id)
);

INSERT INTO events (event_id, event_code, title, ticket_price) VALUES
    (1, 'EVT-101', 'Cloud Native Summit', 500.00),
    (2, 'EVT-102', 'AI Engineering Workshop', 1200.00),
    (3, 'EVT-103', 'Indie Music Fest', 800.00),
    (4, 'EVT-104', 'Open Source Hackathon', 0.00);

INSERT INTO attendees (attendee_id, full_name, email) VALUES
    (1, 'Aarav Sharma', 'aarav@example.com'),
    (2, 'Priya Nair', 'priya@example.com'),
    (3, 'Rohan Verma', 'rohan@example.com'),
    (4, 'Meera Iyer', 'meera@example.com');

INSERT INTO bookings (booking_id, event_id, attendee_id, seat_count, total_amount, status) VALUES
    (101, 1, 1, 2, 1000.00, 'CONFIRMED'),
    (102, 1, 1, 3, 1500.00, 'CONFIRMED'),
    (103, 1, 2, 4, 2000.00, 'CONFIRMED'),
    (104, 2, 3, 1, 1200.00, 'CONFIRMED'),
    (105, 2, 4, 1, 1200.00, 'CANCELLED'),
    (106, 3, 1, 2, 1600.00, 'CANCELLED');

INSERT INTO feedback (feedback_id, event_id, attendee_id, rating, comment) VALUES
    (201, 1, 1, 5, 'Well organized sessions'),
    (202, 1, 2, 4, 'Great speaker lineup'),
    (203, 3, 1, 5, 'Amazing sound quality');

-- ============================================================================
-- FIXED QUERY 1: Pre-aggregate each 1-to-many child table in isolated CTEs
-- before joining to events. Eliminates Cartesian fan-out completely.
-- ============================================================================
WITH booking_summary AS (
    SELECT
        event_id,
        SUM(total_amount) AS confirmed_revenue
    FROM bookings
    WHERE status = 'CONFIRMED'
    GROUP BY event_id
),
feedback_summary AS (
    SELECT
        event_id,
        COUNT(feedback_id) AS feedback_count
    FROM feedback
    GROUP BY event_id
)
SELECT
    e.event_code,
    e.title,
    COALESCE(bs.confirmed_revenue, 0.0) AS confirmed_revenue,
    COALESCE(fs.feedback_count, 0) AS feedback_count
FROM events e
LEFT JOIN booking_summary bs ON e.event_id = bs.event_id
LEFT JOIN feedback_summary fs ON e.event_id = fs.event_id
ORDER BY e.event_id;

-- ============================================================================
-- FIXED QUERY 2: Place child-table filter (b.status = 'CONFIRMED') in the
-- LEFT JOIN ... ON clause so events with zero confirmed bookings are preserved.
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COALESCE(SUM(b.total_amount), 0.0) AS confirmed_revenue
FROM events e
LEFT JOIN bookings b
    ON e.event_id = b.event_id
   AND b.status = 'CONFIRMED'
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;

-- ============================================================================
-- FIXED QUERY 3: Use COUNT(b.booking_id) instead of COUNT(*) so NULL-padded
-- LEFT JOIN rows count as 0 rather than 1.
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COUNT(b.booking_id) AS confirmed_booking_count
FROM events e
LEFT JOIN bookings b
    ON e.event_id = b.event_id
   AND b.status = 'CONFIRMED'
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;

-- ============================================================================
-- FIXED QUERY 4: Use COUNT(DISTINCT b.attendee_id) to count unique attendees
-- per event without double-counting repeat bookings.
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COUNT(DISTINCT b.attendee_id) AS unique_attendees
FROM events e
LEFT JOIN bookings b
    ON e.event_id = b.event_id
   AND b.status = 'CONFIRMED'
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;
