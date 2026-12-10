-- ============================================================================
-- 10_pending_payments.sql
-- Task 13: Identify students with incomplete payments (PENDING or FAILED)
-- ============================================================================

USE course_enrollment_db;

-- Using JOIN
SELECT s.student_id,
       s.student_name,
       s.email,
       c.course_name,
       p.amount,
       p.payment_date,
       p.payment_status
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c     ON e.course_id = c.course_id
INNER JOIN Payment p    ON e.enrollment_id = p.enrollment_id
WHERE p.payment_status IN ('PENDING', 'FAILED')
ORDER BY s.student_id;

-- Alternative using Subquery
SELECT student_id, student_name, email, department
FROM Student
WHERE student_id IN (
    SELECT e.student_id
    FROM Enrollment e
    INNER JOIN Payment p ON e.enrollment_id = p.enrollment_id
    WHERE p.payment_status <> 'SUCCESS'
);
