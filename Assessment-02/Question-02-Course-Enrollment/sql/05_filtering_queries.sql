-- ============================================================================
-- 05_filtering_queries.sql
-- Task 3: Retrieve students by department (WHERE)
-- Task 4: Courses costing between 5,000 and 20,000 (BETWEEN)
-- ============================================================================

USE course_enrollment_db;

-- Task 3: Retrieve students from CSE department
SELECT student_id, student_name, email, department, semester
FROM Student
WHERE department = 'CSE';

-- Task 4: Courses costing between Rs. 5,000 and Rs. 20,000
SELECT course_id, course_name, instructor, fee
FROM Course
WHERE fee BETWEEN 5000.00 AND 20000.00
ORDER BY fee ASC;
