-- ============================================================================
-- 04_crud_operations.sql
-- Purpose: Demonstrate basic CRUD operations (SELECT, INSERT, UPDATE, DELETE)
-- ============================================================================

USE course_enrollment_db;

-- Read all students
SELECT * FROM Student;

-- Read all courses
SELECT * FROM Course;

-- Update a student's semester
UPDATE Student
SET semester = 6
WHERE student_id = 3;

-- Verify update
SELECT student_id, student_name, semester
FROM Student
WHERE student_id = 3;
