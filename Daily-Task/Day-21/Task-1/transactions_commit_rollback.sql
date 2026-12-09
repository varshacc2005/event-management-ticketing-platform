-- ============================================================================
-- Day 21 - Task 1: Transactions (BEGIN, COMMIT, ROLLBACK, SAVEPOINT)
-- Domain: Event Management & Ticketing Platform
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS payment_ledger;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS attendees;

CREATE TABLE attendees (
    attendee_id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name   TEXT NOT NULL,
    email       TEXT NOT NULL UNIQUE
);

CREATE TABLE events (
    event_id        INTEGER PRIMARY KEY AUTOINCREMENT,
    title           TEXT NOT NULL,
    ticket_price    REAL NOT NULL CHECK (ticket_price >= 0),
    available_seats INTEGER NOT NULL CHECK (available_seats >= 0)
);

CREATE TABLE bookings (
    booking_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    attendee_id INTEGER NOT NULL,
    event_id    INTEGER NOT NULL,
    seat_count  INTEGER NOT NULL CHECK (seat_count > 0),
    total_paid  REAL NOT NULL CHECK (total_paid >= 0),
    status      TEXT NOT NULL CHECK (status IN ('CONFIRMED', 'CANCELLED')),
    FOREIGN KEY (attendee_id) REFERENCES attendees(attendee_id),
    FOREIGN KEY (event_id) REFERENCES events(event_id)
);

CREATE TABLE payment_ledger (
    payment_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id  INTEGER NOT NULL,
    amount      REAL NOT NULL CHECK (amount > 0),
    payment_ref TEXT NOT NULL UNIQUE,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
);

-- Seed initial data
INSERT INTO attendees (full_name, email) VALUES
    ('Aarav Sharma', 'aarav@example.com'),
    ('Meera Nair', 'meera@example.com');

INSERT INTO events (title, ticket_price, available_seats) VALUES
    ('Cloud & Java Summit', 1500.00, 10),
    ('Indie Music Night', 800.00, 3);

SELECT 'INITIAL STATE' AS stage, event_id, title, available_seats FROM events;

-- ----------------------------------------------------------------------------
-- 1. Successful Transaction (COMMIT)
--    Aarav books 2 seats for 'Cloud & Java Summit' (10 -> 8 seats).
--    Seat deduction, booking creation, and payment ledger entry commit together.
-- ----------------------------------------------------------------------------
BEGIN TRANSACTION;

UPDATE events
SET available_seats = available_seats - 2
WHERE event_id = 1;

INSERT INTO bookings (attendee_id, event_id, seat_count, total_paid, status)
VALUES (1, 1, 2, 3000.00, 'CONFIRMED');

INSERT INTO payment_ledger (booking_id, amount, payment_ref)
VALUES (last_insert_rowid(), 3000.00, 'PAY-2026-0001');

COMMIT;

SELECT 'AFTER COMMIT' AS stage, event_id, title, available_seats FROM events;
SELECT 'CONFIRMED BOOKINGS' AS stage, booking_id, attendee_id, event_id, seat_count, total_paid, status FROM bookings;

-- ----------------------------------------------------------------------------
-- 2. Failed / Cancelled Transaction (ROLLBACK)
--    Meera begins booking 2 seats for 'Indie Music Night' (3 -> 1),
--    but payment gateway times out, so we issue ROLLBACK.
--    All changes inside the transaction are undone atomically.
-- ----------------------------------------------------------------------------
BEGIN TRANSACTION;

UPDATE events
SET available_seats = available_seats - 2
WHERE event_id = 2;

INSERT INTO bookings (attendee_id, event_id, seat_count, total_paid, status)
VALUES (2, 2, 2, 1600.00, 'CONFIRMED');

-- Payment fails -> abort entire unit of work
ROLLBACK;

SELECT 'AFTER ROLLBACK' AS stage, event_id, title, available_seats FROM events;
SELECT 'BOOKINGS UNCHANGED' AS stage, COUNT(*) AS total_bookings FROM bookings;

-- ----------------------------------------------------------------------------
-- 3. Partial Rollback with SAVEPOINT
--    Meera books 1 seat for 'Indie Music Night' (3 -> 2), creates a SAVEPOINT,
--    then attempts an optional upgrade that is cancelled via ROLLBACK TO SAVEPOINT.
--    The base booking still commits cleanly.
-- ----------------------------------------------------------------------------
BEGIN TRANSACTION;

UPDATE events
SET available_seats = available_seats - 1
WHERE event_id = 2;

INSERT INTO bookings (attendee_id, event_id, seat_count, total_paid, status)
VALUES (2, 2, 1, 800.00, 'CONFIRMED');

SAVEPOINT before_extra_seat;

UPDATE events
SET available_seats = available_seats - 1
WHERE event_id = 2;

-- User decides not to add the extra seat
ROLLBACK TO SAVEPOINT before_extra_seat;
RELEASE SAVEPOINT before_extra_seat;

INSERT INTO payment_ledger (booking_id, amount, payment_ref)
VALUES (last_insert_rowid(), 800.00, 'PAY-2026-0002');

COMMIT;

SELECT 'AFTER SAVEPOINT COMMIT' AS stage, event_id, title, available_seats FROM events;
SELECT 'FINAL LEDGER' AS stage, payment_id, booking_id, amount, payment_ref FROM payment_ledger;
