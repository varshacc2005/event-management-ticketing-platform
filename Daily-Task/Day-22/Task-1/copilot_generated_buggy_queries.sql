-- ============================================================================
-- Day 22 - Task 1: Copilot-Generated SQL Queries (With Subtle Logical Bugs)
-- Domain: Event Management & Ticketing Platform (SQLite-compatible)
-- Purpose: Demonstrate 4 realistic AI-generated join & aggregation defects that
--          are syntactically valid yet produce wrong business numbers.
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

-- Seed Data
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
    -- EVT-101: 3 confirmed bookings (total 4500.00) by 2 distinct attendees (Aarav x2, Priya x1)
    (101, 1, 1, 2, 1000.00, 'CONFIRMED'),
    (102, 1, 1, 3, 1500.00, 'CONFIRMED'),
    (103, 1, 2, 4, 2000.00, 'CONFIRMED'),
    -- EVT-102: 1 confirmed (1200.00) + 1 cancelled (must be excluded from revenue)
    (104, 2, 3, 1, 1200.00, 'CONFIRMED'),
    (105, 2, 4, 1, 1200.00, 'CANCELLED'),
    -- EVT-103: 0 confirmed bookings (only 1 cancelled)
    (106, 3, 1, 2, 1600.00, 'CANCELLED');
    -- EVT-104: 0 bookings at all

INSERT INTO feedback (feedback_id, event_id, attendee_id, rating, comment) VALUES
    -- EVT-101: 2 reviews (avg 4.5)
    (201, 1, 1, 5, 'Well organized sessions'),
    (202, 1, 2, 4, 'Great speaker lineup'),
    -- EVT-103: 1 review (avg 5.0)
    (203, 3, 1, 5, 'Amazing sound quality');

-- ============================================================================
-- BUGGY QUERY 1 (Copilot Prompt: "Show total confirmed revenue and feedback
-- count for each event"):
-- DEFECT: Cartesian fan-out across two 1-to-many child tables (bookings x feedback).
--         For EVT-101: 3 bookings x 2 reviews = 6 intermediate rows!
--         SUM(total_amount) becomes 9000.00 (2x) and COUNT(feedback_id) becomes 6 (3x).
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COALESCE(SUM(b.total_amount), 0.0) AS confirmed_revenue,
    COUNT(f.feedback_id) AS feedback_count
FROM events e
LEFT JOIN bookings b ON e.event_id = b.event_id AND b.status = 'CONFIRMED'
LEFT JOIN feedback f ON e.event_id = f.event_id
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;

-- ============================================================================
-- BUGGY QUERY 2 (Copilot Prompt: "List all events and their confirmed revenue"):
-- DEFECT: Filtering child table in WHERE (b.status = 'CONFIRMED') silently
--         converts the LEFT JOIN into an INNER JOIN, dropping EVT-103 & EVT-104.
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COALESCE(SUM(b.total_amount), 0.0) AS confirmed_revenue
FROM events e
LEFT JOIN bookings b ON e.event_id = b.event_id
WHERE b.status = 'CONFIRMED'
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;

-- ============================================================================
-- BUGGY QUERY 3 (Copilot Prompt: "Count confirmed bookings per event, including
-- events with zero bookings"):
-- DEFECT: COUNT(*) counts the NULL-padded LEFT JOIN row as 1, so EVT-103 and
--         EVT-104 falsely report 1 confirmed booking instead of 0.
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COUNT(*) AS confirmed_booking_count
FROM events e
LEFT JOIN bookings b ON e.event_id = b.event_id AND b.status = 'CONFIRMED'
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;

-- ============================================================================
-- BUGGY QUERY 4 (Copilot Prompt: "How many unique attendees booked each event?"):
-- DEFECT: COUNT(b.attendee_id) without DISTINCT counts repeat bookings by the
--         same attendee (Aarav booked EVT-101 twice -> reports 3 instead of 2).
-- ============================================================================
SELECT
    e.event_code,
    e.title,
    COUNT(b.attendee_id) AS unique_attendees
FROM events e
LEFT JOIN bookings b ON e.event_id = b.event_id AND b.status = 'CONFIRMED'
GROUP BY e.event_id, e.event_code, e.title
ORDER BY e.event_id;
