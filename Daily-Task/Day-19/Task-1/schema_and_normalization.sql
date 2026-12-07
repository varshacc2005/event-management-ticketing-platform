-- ============================================================================
-- Day 19 — Task 1: Relational Database Concepts & 3NF Schema Design
-- ============================================================================
-- Demonstrates:
--   1. Tables, Primary Keys, Foreign Keys, and Constraints
--   2. Relationships:
--        - 1:1  (attendees <-> attendee_profiles)
--        - 1:N  (venues -> events, attendees -> bookings, events -> bookings)
--        - M:N  (events <-> tags via event_tags junction table)
--   3. Normalization to 3NF (no repeating groups, no partial dependencies,
--      no transitive dependencies)
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS event_tags;
DROP TABLE IF EXISTS tags;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS attendee_profiles;
DROP TABLE IF EXISTS attendees;
DROP TABLE IF EXISTS events;
DROP TABLE IF EXISTS venues;

-- 1. VENUES (Parent in 1:N relationship with events)
--    Separated from events to eliminate transitive dependency:
--    event_id -> venue_id -> (venue_name, city, max_capacity)
CREATE TABLE venues (
    venue_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    venue_name    VARCHAR(120) NOT NULL,
    city          VARCHAR(80)  NOT NULL,
    max_capacity  INTEGER      NOT NULL CHECK (max_capacity > 0)
);

-- 2. EVENTS (Child of venues; 1:N with bookings; M:N with tags)
CREATE TABLE events (
    event_id         INTEGER PRIMARY KEY AUTOINCREMENT,
    venue_id         INTEGER      NOT NULL,
    title            VARCHAR(150) NOT NULL,
    category         VARCHAR(50)  NOT NULL,
    event_date       DATE         NOT NULL,
    ticket_price     DECIMAL(10, 2) NOT NULL CHECK (ticket_price >= 0),
    available_seats  INTEGER      NOT NULL CHECK (available_seats >= 0),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- 3. ATTENDEES (1:1 with attendee_profiles; 1:N with bookings)
CREATE TABLE attendees (
    attendee_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL UNIQUE,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 4. ATTENDEE_PROFILES (1:1 relationship enforced by UNIQUE FOREIGN KEY)
CREATE TABLE attendee_profiles (
    profile_id        INTEGER PRIMARY KEY AUTOINCREMENT,
    attendee_id       INTEGER NOT NULL UNIQUE,
    phone             VARCHAR(20),
    preferred_city    VARCHAR(80),
    loyalty_tier      VARCHAR(20) NOT NULL DEFAULT 'STANDARD'
                      CHECK (loyalty_tier IN ('STANDARD', 'SILVER', 'GOLD')),
    FOREIGN KEY (attendee_id) REFERENCES attendees(attendee_id)
        ON DELETE CASCADE
);

-- 5. BOOKINGS (1:N from attendees and 1:N from events)
CREATE TABLE bookings (
    booking_id     INTEGER PRIMARY KEY AUTOINCREMENT,
    attendee_id    INTEGER     NOT NULL,
    event_id       INTEGER     NOT NULL,
    ticket_count   INTEGER     NOT NULL CHECK (ticket_count BETWEEN 1 AND 4),
    total_amount   DECIMAL(10, 2) NOT NULL CHECK (total_amount >= 0),
    booking_status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED'
                   CHECK (booking_status IN ('CONFIRMED', 'PENDING', 'CANCELLED')),
    booked_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (attendee_id) REFERENCES attendees(attendee_id)
        ON DELETE RESTRICT,
    FOREIGN KEY (event_id) REFERENCES events(event_id)
        ON DELETE RESTRICT
);

-- 6. TAGS & EVENT_TAGS (M:N relationship resolved via junction table)
CREATE TABLE tags (
    tag_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    tag_name  VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE event_tags (
    event_id  INTEGER NOT NULL,
    tag_id    INTEGER NOT NULL,
    PRIMARY KEY (event_id, tag_id),
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    FOREIGN KEY (tag_id)   REFERENCES tags(tag_id)     ON DELETE CASCADE
);
