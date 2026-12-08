-- ============================================================================
-- Day 20 — Task 1: Joins & Aggregations
-- ============================================================================
-- Demonstrates:
--   1. INNER JOIN, LEFT JOIN, RIGHT JOIN, FULL OUTER JOIN
--   2. GROUP BY and HAVING clauses
--   3. Aggregate functions: COUNT, SUM, AVG (plus MIN / MAX context)
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS attendees;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS venues;

-- ----------------------------------------------------------------------------
-- Schema Setup (Event Management & Ticketing Domain)
-- ----------------------------------------------------------------------------
CREATE TABLE venues (
    venue_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    venue_name    VARCHAR(120) NOT NULL,
    city          VARCHAR(80)  NOT NULL,
    max_capacity  INTEGER      NOT NULL CHECK (max_capacity > 0)
);

-- venue_id is nullable to represent virtual/online events with no physical venue
CREATE TABLE events (
    event_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    venue_id      INTEGER,
    title         VARCHAR(150) NOT NULL,
    category      VARCHAR(50)  NOT NULL,
    event_date    DATE         NOT NULL,
    ticket_price  DECIMAL(10, 2) NOT NULL CHECK (ticket_price >= 0),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL
);

CREATE TABLE attendees (
    attendee_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE
);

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

-- ----------------------------------------------------------------------------
-- Seed Data (includes unmatched rows to make JOIN differences clearly visible)
-- ----------------------------------------------------------------------------
-- Venue 4 ('Skyline Rooftop') intentionally has NO events
INSERT INTO venues (venue_name, city, max_capacity) VALUES
    ('Grand Symphony Hall', 'Bengaluru', 1200),
    ('TechExpo Arena',      'Hyderabad', 3000),
    ('Harbor Amphitheater', 'Mumbai',    2000),
    ('Skyline Rooftop',     'Pune',       250);

-- Event 5 ('Global AI Webinar') intentionally has venue_id = NULL (online event)
-- Event 4 ('Indie Acoustic Night') intentionally has NO bookings
INSERT INTO events (venue_id, title, category, event_date, ticket_price) VALUES
    (1, 'Spring Tech Summit',    'Conference', '2026-05-15', 1499.00),
    (2, 'Cloud Native Conf',     'Conference', '2026-06-10', 1999.00),
    (3, 'Summer Jazz Festival',  'Music',      '2026-07-04', 2499.00),
    (1, 'Indie Acoustic Night',  'Music',      '2026-07-20',  899.00),
    (NULL, 'Global AI Webinar',  'Webinar',    '2026-08-05',  499.00);

-- Attendee 5 ('Vikram Joshi') intentionally has NO bookings
INSERT INTO attendees (full_name, email) VALUES
    ('Aarav Sharma',  'aarav@example.com'),
    ('Diya Nair',     'diya@example.com'),
    ('Rohan Kulkarni','rohan@example.com'),
    ('Meera Iyer',    'meera@example.com'),
    ('Vikram Joshi',  'vikram@example.com');

INSERT INTO bookings (attendee_id, event_id, ticket_count, total_amount, booking_status) VALUES
    (1, 1, 2, 2998.00, 'CONFIRMED'),
    (2, 1, 1, 1499.00, 'CONFIRMED'),
    (3, 2, 3, 5997.00, 'CONFIRMED'),
    (1, 3, 2, 4998.00, 'CONFIRMED'),
    (4, 3, 1, 2499.00, 'PENDING'),
    (2, 5, 4, 1996.00, 'CONFIRMED'),
    (3, 1, 1, 1499.00, 'CANCELLED');

-- ============================================================================
-- SECTION 1: JOINS (INNER, LEFT, RIGHT, FULL OUTER)
-- ============================================================================

-- 1.1 INNER JOIN: Only venues that have events AND events that have a physical venue
SELECT v.venue_id, v.venue_name, v.city, e.event_id, e.title, e.category
FROM venues v
INNER JOIN events e ON v.venue_id = e.venue_id
ORDER BY v.venue_id, e.event_id;

-- 1.2 LEFT JOIN: All venues (including 'Skyline Rooftop' with NULL event columns)
SELECT v.venue_id, v.venue_name, v.city, e.event_id, e.title
FROM venues v
LEFT JOIN events e ON v.venue_id = e.venue_id
ORDER BY v.venue_id, e.event_id;

-- 1.3 RIGHT JOIN: All events (including 'Global AI Webinar' with NULL venue columns)
SELECT v.venue_id, v.venue_name, e.event_id, e.title, e.category
FROM venues v
RIGHT JOIN events e ON v.venue_id = e.venue_id
ORDER BY e.event_id;

-- 1.4 FULL OUTER JOIN: All venues AND all events (unmatched rows on both sides preserved)
SELECT v.venue_id, v.venue_name, e.event_id, e.title, e.category
FROM venues v
FULL OUTER JOIN events e ON v.venue_id = e.venue_id
ORDER BY COALESCE(v.venue_id, 999), COALESCE(e.event_id, 999);

-- ============================================================================
-- SECTION 2: AGGREGATIONS (COUNT, SUM, AVG) WITH GROUP BY & HAVING
-- ============================================================================

-- 2.1 Event Sales Summary (LEFT JOIN ensures events with 0 confirmed bookings appear)
SELECT
    e.event_id,
    e.title,
    e.category,
    COUNT(b.booking_id)                       AS confirmed_bookings,
    COALESCE(SUM(b.ticket_count), 0)          AS total_tickets_sold,
    ROUND(COALESCE(SUM(b.total_amount), 0), 2) AS total_revenue,
    ROUND(COALESCE(AVG(b.total_amount), 0), 2) AS avg_booking_value
FROM events e
LEFT JOIN bookings b
    ON e.event_id = b.event_id
   AND b.booking_status = 'CONFIRMED'
GROUP BY e.event_id, e.title, e.category
ORDER BY total_revenue DESC;

-- 2.2 Category Performance with HAVING (only categories with > 2 confirmed tickets)
SELECT
    e.category,
    COUNT(DISTINCT e.event_id)                AS event_count,
    COUNT(b.booking_id)                       AS booking_count,
    SUM(b.ticket_count)                       AS tickets_sold,
    ROUND(SUM(b.total_amount), 2)             AS category_revenue,
    ROUND(AVG(b.total_amount), 2)             AS avg_order_amount
FROM events e
INNER JOIN bookings b ON e.event_id = b.event_id
WHERE b.booking_status = 'CONFIRMED'
GROUP BY e.category
HAVING SUM(b.ticket_count) > 2
ORDER BY category_revenue DESC;

-- 2.3 Attendee Spend Report (including attendees with 0 bookings via LEFT JOIN,
--     then filtering high-value customers with HAVING)
SELECT
    a.attendee_id,
    a.full_name,
    COUNT(b.booking_id)                       AS confirmed_orders,
    COALESCE(SUM(b.ticket_count), 0)          AS total_tickets,
    ROUND(COALESCE(SUM(b.total_amount), 0), 2) AS total_spent
FROM attendees a
LEFT JOIN bookings b
    ON a.attendee_id = b.attendee_id
   AND b.booking_status = 'CONFIRMED'
GROUP BY a.attendee_id, a.full_name
HAVING COALESCE(SUM(b.total_amount), 0) >= 3000.00
ORDER BY total_spent DESC;
