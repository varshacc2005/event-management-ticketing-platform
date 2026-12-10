-- ============================================================================
-- 06_join_queries.sql
-- Task 5: Students enrolled in multiple courses (INNER JOIN, GROUP BY, HAVING)
-- Task 6: Include students without enrollments (LEFT JOIN)
-- ============================================================================

USE course_enrollment_db;

-- Task 5: Students enrolled in more than one course
SELECT s.student_id,
       s.student_name,
       s.department,
       COUNT(DISTINCT e.course_id) AS total_courses
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
GROUP BY s.student_id, s.student_name, s.department
HAVING COUNT(DISTINCT e.course_id) > 1
ORDER BY total_courses DESC;

-- Task 6: All students including those without any enrollments
SELECT s.student_id,
       s.student_name,
       s.department,
       c.course_name,
       e.enrollment_date
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
LEFT JOIN Course c
    ON e.course_id = c.course_id
ORDER BY s.student_id;
