-- ============================================================================
-- 07_analytics_queries.sql
-- Task 7: Course-wise enrollment report (GROUP BY, COUNT)
-- Task 8: Courses with more than three enrollments (HAVING)
-- Task 9: Successful payment revenue (SUM)
-- ============================================================================

USE course_enrollment_db;

-- Task 7: Course-wise enrollment report (includes courses with 0 enrollments)
SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY total_enrollments DESC;

-- Task 8: Courses with more than 3 enrollments
SELECT c.course_id,
       c.course_name,
       COUNT(e.enrollment_id) AS total_enrollments
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY total_enrollments DESC;

-- Task 9: Total revenue from successful payments
SELECT SUM(amount) AS total_successful_revenue
FROM Payment
WHERE payment_status = 'SUCCESS';
