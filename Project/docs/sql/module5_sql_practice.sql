-- ============================================================================
-- Module 5: SQL & Database Practice Script (MySQL 8 - event_management_db)
-- Safe for review: uses read-only queries on core tables and a separate
-- demo_audit_log table for DML/transaction/constraint demonstrations.
-- ============================================================================

USE event_management_db;

-- 1. DDL with Primary Key, Foreign Key, UNIQUE, CHECK, INDEX & CASCADE
CREATE TABLE IF NOT EXISTS demo_event_notes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id BIGINT NOT NULL,
    note_code VARCHAR(30) NOT NULL UNIQUE,
    priority INT NOT NULL,
    note_text VARCHAR(255) NOT NULL,
    CONSTRAINT fk_demo_note_event
        FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
    CONSTRAINT chk_demo_priority CHECK (priority BETWEEN 1 AND 5)
);

CREATE INDEX idx_demo_note_event ON demo_event_notes(event_id);

-- 2. DML: INSERT, UPDATE, DELETE (wrapped in a rollback-safe transaction)
START TRANSACTION;
-- Example INSERT / UPDATE / DELETE on demo table:
-- INSERT INTO demo_event_notes (event_id, note_code, priority, note_text)
-- VALUES (1, 'NOTE-001', 3, 'Verify stage lighting');
-- UPDATE demo_event_notes SET priority = 5 WHERE note_code = 'NOTE-001';
-- DELETE FROM demo_event_notes WHERE note_code = 'NOTE-001';
ROLLBACK;

-- 3. SELECT with WHERE, IN, BETWEEN, LIKE
SELECT id, title, venue, status, start_date
FROM events
WHERE status IN ('APPROVED', 'PUBLISHED')
  AND title LIKE '%Conf%'
  AND start_date BETWEEN '2026-01-01 00:00:00' AND '2028-12-31 23:59:59';

-- 4. JOINS: INNER, LEFT, RIGHT, and FULL OUTER JOIN (emulated via UNION in MySQL)
SELECT e.id AS event_id, e.title, b.booking_reference, b.status
FROM events e
INNER JOIN bookings b ON b.event_id = e.id;

SELECT e.id AS event_id, e.title, b.booking_reference
FROM events e
LEFT JOIN bookings b ON b.event_id = e.id;

SELECT e.id AS event_id, e.title, b.booking_reference
FROM events e
RIGHT JOIN bookings b ON b.event_id = e.id;

-- FULL OUTER JOIN equivalent in MySQL:
SELECT e.id AS event_id, b.id AS booking_id
FROM events e LEFT JOIN bookings b ON b.event_id = e.id
UNION
SELECT e.id AS event_id, b.id AS booking_id
FROM events e RIGHT JOIN bookings b ON b.event_id = e.id;

-- 5. Aggregations: COUNT, SUM, AVG, GROUP BY, HAVING
SELECT e.id AS event_id,
       e.title,
       COUNT(b.id) AS confirmed_bookings,
       SUM(b.total_amount) AS total_revenue
FROM events e
INNER JOIN bookings b ON b.event_id = e.id
WHERE b.status = 'CONFIRMED'
GROUP BY e.id, e.title
HAVING SUM(b.total_amount) > 0;

SELECT e.id AS event_id,
       e.title,
       COUNT(f.id) AS feedback_count,
       AVG(f.rating) AS average_rating
FROM events e
LEFT JOIN feedback f ON f.event_id = e.id
GROUP BY e.id, e.title;

-- 6. VIEW for organiser reporting
CREATE OR REPLACE VIEW v_event_revenue_summary AS
SELECT e.id AS event_id,
       e.title,
       e.status,
       COUNT(b.id) AS confirmed_count,
       COALESCE(SUM(b.total_amount), 0.00) AS total_revenue
FROM events e
LEFT JOIN bookings b ON b.event_id = e.id AND b.status = 'CONFIRMED'
GROUP BY e.id, e.title, e.status;

-- 7. Transaction Isolation Levels & ACID demonstration
-- Read current isolation level:
SELECT @@transaction_isolation;
-- Example for next transaction (REPEATABLE READ is MySQL default and used with PESSIMISTIC_WRITE):
SET TRANSACTION ISOLATION LEVEL REPEATABLE READ;
START TRANSACTION;
SELECT id, name, available_quantity FROM ticket_categories LIMIT 5;
COMMIT;
