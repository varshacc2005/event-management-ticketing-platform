-- ============================================================================
-- 09_transactions.sql
-- Task 12: Demonstrate transactions using COMMIT and ROLLBACK
-- ============================================================================

USE course_enrollment_db;

-- 1) Transaction with COMMIT: Enroll student 11 in course 6 and record payment
START TRANSACTION;

INSERT INTO Enrollment (student_id, course_id, enrollment_date)
VALUES (11, 6, '2026-02-01');

INSERT INTO Payment (enrollment_id, amount, payment_date, payment_status)
VALUES (LAST_INSERT_ID(), 4500.00, '2026-02-01', 'SUCCESS');

COMMIT;

-- Verify committed enrollment
SELECT * FROM Enrollment WHERE student_id = 11;

-- 2) Transaction with ROLLBACK: Attempt invalid/cancelled enrollment
START TRANSACTION;

INSERT INTO Enrollment (student_id, course_id, enrollment_date)
VALUES (10, 6, '2026-02-02');

-- Simulate a payment failure or cancellation -> roll back the enrollment
ROLLBACK;

-- Verify student 10 is NOT enrolled in course 6
SELECT * FROM Enrollment WHERE student_id = 10 AND course_id = 6;
