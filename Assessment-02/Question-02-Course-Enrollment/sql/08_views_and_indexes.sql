-- ============================================================================
-- 08_views_and_indexes.sql
-- Task 10: Student and course payment report (CREATE VIEW)
-- Task 11: Improve enrollment search (CREATE INDEX)
-- ============================================================================

USE course_enrollment_db;

-- Task 10: View combining student, course, enrollment, and payment details
CREATE OR REPLACE VIEW vw_student_course_payment_report AS
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       c.fee AS course_fee,
       e.enrollment_date,
       p.amount AS paid_amount,
       p.payment_date,
       p.payment_status
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c     ON e.course_id = c.course_id
LEFT JOIN Payment p     ON e.enrollment_id = p.enrollment_id;

-- Query the view
SELECT * FROM vw_student_course_payment_report
ORDER BY student_id, enrollment_date;

-- Task 11: Indexes to speed up enrollment and payment lookups
CREATE INDEX idx_enrollment_student ON Enrollment(student_id);
CREATE INDEX idx_enrollment_course  ON Enrollment(course_id);
CREATE INDEX idx_payment_status     ON Payment(payment_status);

-- Inspect indexes on Enrollment
SHOW INDEX FROM Enrollment;
