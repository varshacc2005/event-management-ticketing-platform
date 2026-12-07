-- ============================================================================
-- Day 19 — Task 2: CRUD Operations & Filtering (CREATE, INSERT, SELECT, UPDATE, DELETE)
-- ============================================================================
-- Covers:
--   - CREATE (demonstrated via a temporary/audit table + Task-1 schema)
--   - INSERT (single-row & multi-row inserts)
--   - SELECT with WHERE, IN, BETWEEN, LIKE
--   - UPDATE (conditional updates with WHERE)
--   - DELETE (conditional deletes with WHERE)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. CREATE: Create a lightweight promotional_codes table
-- ----------------------------------------------------------------------------
DROP TABLE IF EXISTS promo_codes;

CREATE TABLE promo_codes (
    promo_id          INTEGER PRIMARY KEY AUTOINCREMENT,
    code              VARCHAR(30) NOT NULL UNIQUE,
    discount_percent  INTEGER     NOT NULL CHECK (discount_percent BETWEEN 1 AND 90),
    is_active         BOOLEAN     NOT NULL DEFAULT 1
);

-- ----------------------------------------------------------------------------
-- 2. INSERT: Populate normalized tables
-- ----------------------------------------------------------------------------
INSERT INTO venues (venue_name, city, max_capacity) VALUES
    ('Grand Symphony Hall', 'Bengaluru', 1200),
    ('TechPark Convention Center', 'Hyderabad', 800),
    ('Marina Open Air Arena', 'Chennai', 2500);

INSERT INTO events (venue_id, title, category, event_date, ticket_price, available_seats) VALUES
    (1, 'Indie Music Fest 2026',      'CONCERT',    '2026-12-20', 1499.00, 350),
    (2, 'Java & Cloud Summit',        'CONFERENCE', '2026-12-22', 2499.00, 180),
    (1, 'Winter Jazz Night',          'CONCERT',    '2026-12-28', 1999.00, 120),
    (3, 'AI Builders Hackathon',      'WORKSHOP',   '2027-01-05',  499.00, 400),
    (2, 'Standup Comedy Special',     'COMEDY',     '2027-01-10',  899.00, 220);

INSERT INTO attendees (full_name, email) VALUES
    ('Aarav Sharma',   'aarav.sharma@example.com'),
    ('Priya Nair',     'priya.nair@example.org'),
    ('Rohan Verma',    'rohan.verma@example.com'),
    ('Sneha Kulkarni', 'sneha.k@techmail.in');

INSERT INTO attendee_profiles (attendee_id, phone, preferred_city, loyalty_tier) VALUES
    (1, '+91-9876543210', 'Bengaluru', 'GOLD'),
    (2, '+91-9123456780', 'Chennai',   'SILVER'),
    (3, '+91-9988776655', 'Hyderabad', 'STANDARD'),
    (4, '+91-9001122334', 'Bengaluru', 'GOLD');

INSERT INTO bookings (attendee_id, event_id, ticket_count, total_amount, booking_status) VALUES
    (1, 1, 2, 2998.00, 'CONFIRMED'),
    (2, 2, 1, 2499.00, 'CONFIRMED'),
    (3, 4, 3, 1497.00, 'PENDING'),
    (4, 3, 2, 3998.00, 'CONFIRMED'),
    (1, 5, 4, 3596.00, 'CANCELLED');

INSERT INTO tags (tag_name) VALUES ('Live'), ('Tech'), ('Weekend'), ('Family');

INSERT INTO event_tags (event_id, tag_id) VALUES
    (1, 1), (1, 3),
    (2, 2),
    (3, 1), (3, 3),
    (4, 2), (4, 3),
    (5, 3), (5, 4);

INSERT INTO promo_codes (code, discount_percent, is_active) VALUES
    ('EARLYBIRD15', 15, 1),
    ('WINTER20',    20, 1),
    ('LEGACY10',    10, 0);

-- ----------------------------------------------------------------------------
-- 3. SELECT with WHERE, IN, BETWEEN, LIKE
-- ----------------------------------------------------------------------------

-- 3a. WHERE: Events with more than 200 available seats
SELECT event_id, title, category, available_seats, ticket_price
FROM events
WHERE available_seats > 200 AND ticket_price < 1500.00;

-- 3b. IN: Events belonging to CONCERT or COMEDY categories
SELECT event_id, title, category, event_date, ticket_price
FROM events
WHERE category IN ('CONCERT', 'COMEDY');

-- 3c. BETWEEN: Events priced between 800 and 2000 (inclusive)
SELECT event_id, title, ticket_price, event_date
FROM events
WHERE ticket_price BETWEEN 800.00 AND 2000.00
ORDER BY ticket_price ASC;

-- 3d. LIKE: Attendees with '.com' emails or names starting with 'A'/'S'
SELECT attendee_id, full_name, email
FROM attendees
WHERE email LIKE '%.com'
   OR full_name LIKE 'S%';

-- 3e. LIKE with single-character wildcard '_' (5-letter category or pattern)
SELECT event_id, title, category
FROM events
WHERE title LIKE '%Summit%' OR title LIKE '%Fest ____';

-- ----------------------------------------------------------------------------
-- 4. UPDATE: Modify existing records safely with WHERE
-- ----------------------------------------------------------------------------

-- Confirm Rohan's pending booking and apply a 10% discount
UPDATE bookings
SET booking_status = 'CONFIRMED',
    total_amount   = ROUND(total_amount * 0.90, 2)
WHERE booking_id = 3 AND booking_status = 'PENDING';

-- Reduce available seats for event 4 after confirmation
UPDATE events
SET available_seats = available_seats - 3
WHERE event_id = 4 AND available_seats >= 3;

SELECT booking_id, attendee_id, event_id, ticket_count, total_amount, booking_status
FROM bookings
WHERE booking_id = 3;

-- ----------------------------------------------------------------------------
-- 5. DELETE: Remove cancelled bookings and inactive promo codes
-- ----------------------------------------------------------------------------

DELETE FROM bookings
WHERE booking_status = 'CANCELLED';

DELETE FROM promo_codes
WHERE is_active = 0;

SELECT booking_id, attendee_id, event_id, booking_status
FROM bookings
ORDER BY booking_id;

SELECT promo_id, code, discount_percent, is_active
FROM promo_codes;
