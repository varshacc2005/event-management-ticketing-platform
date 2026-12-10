-- ============================================================================
-- Assignment 5 — SQL and Database
-- Student, Course, and Enrollment Schema, Queries, Joins, Reports & Transactions
-- Compatible with SQLite 3 (and standard ANSI SQL)
-- ============================================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

-- ----------------------------------------------------------------------------
-- 1. Table Definitions (Normalized to 3NF with PKs, FKs, and CHECKs)
-- ----------------------------------------------------------------------------
CREATE TABLE Student (
    student_id     INTEGER PRIMARY KEY,
    full_name      TEXT NOT NULL,
    email          TEXT NOT NULL UNIQUE,
    department     TEXT NOT NULL,
    admission_year INTEGER NOT NULL CHECK (admission_year >= 2020),
    cgpa           REAL NOT NULL CHECK (cgpa BETWEEN 0.0 AND 10.0)
);

CREATE TABLE Course (
    course_id   INTEGER PRIMARY KEY,
    course_code TEXT NOT NULL UNIQUE,
    course_name TEXT NOT NULL,
    department  TEXT NOT NULL,
    credits     INTEGER NOT NULL CHECK (credits BETWEEN 1 AND 6)
);

CREATE TABLE Enrollment (
    enrollment_id INTEGER PRIMARY KEY,
    student_id    INTEGER NOT NULL,
    course_id     INTEGER NOT NULL,
    enrolled_on   TEXT NOT NULL,
    score         REAL NOT NULL CHECK (score BETWEEN 0.0 AND 100.0),
    grade         TEXT NOT NULL CHECK (grade IN ('A+', 'A', 'B+', 'B', 'C', 'F')),
    UNIQUE (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES Student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES Course(course_id)  ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
-- 2. Seed Data: 12 Student Records, 6 Course Records, and Enrollments
-- ----------------------------------------------------------------------------
INSERT INTO Student (student_id, full_name, email, department, admission_year, cgpa) VALUES
    (1,  'Aarav Sharma',    'aarav.sharma@uni.edu',    'Computer Science',       2023, 8.95),
    (2,  'Ananya Nair',     'ananya.nair@uni.edu',     'Information Technology', 2023, 9.20),
    (3,  'Rohan Verma',     'rohan.verma@uni.edu',     'Computer Science',       2024, 7.80),
    (4,  'Meera Iyer',      'meera.iyer@uni.edu',      'Electronics',            2023, 8.40),
    (5,  'Karthik Menon',   'karthik.menon@uni.edu',   'Information Technology', 2024, 8.10),
    (6,  'Diya Krishnan',   'diya.krishnan@uni.edu',   'Computer Science',       2023, 9.45),
    (7,  'Vikram Patel',    'vikram.patel@uni.edu',    'Mechanical',             2022, 7.25),
    (8,  'Sneha Reddy',     'sneha.reddy@uni.edu',     'Electronics',            2024, 8.65),
    (9,  'Aditya Joshi',    'aditya.joshi@uni.edu',    'Computer Science',       2023, 9.10),
    (10, 'Pooja Kulkarni',  'pooja.kulkarni@uni.edu',  'Information Technology', 2024, 7.95),
    (11, 'Siddharth Rao',   'siddharth.rao@uni.edu',   'Mechanical',             2023, 6.85),
    (12, 'Neha Gupta',      'neha.gupta@uni.edu',      'Information Technology', 2024, 8.30);

INSERT INTO Course (course_id, course_code, course_name, department, credits) VALUES
    (101, 'CS301', 'Database Management Systems', 'Computer Science',       4),
    (102, 'CS302', 'Operating Systems',           'Computer Science',       4),
    (103, 'IT305', 'Cloud & DevOps Foundations',  'Information Technology', 3),
    (104, 'EC204', 'Digital Signal Processing',   'Electronics',            3),
    (105, 'CS401', 'Applied Machine Learning',    'Computer Science',       4),
    (106, 'ME310', 'Robotics & Automation',       'Mechanical',             3);

INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_on, score, grade) VALUES
    (1001, 1,  101, '2026-08-01', 91.0, 'A+'),
    (1002, 1,  103, '2026-08-02', 86.0, 'A'),
    (1003, 2,  101, '2026-08-01', 94.0, 'A+'),
    (1004, 2,  105, '2026-08-03', 89.5, 'A'),
    (1005, 3,  101, '2026-08-02', 74.0, 'B'),
    (1006, 4,  104, '2026-08-02', 82.0, 'A'),
    (1007, 5,  103, '2026-08-03', 79.5, 'B+'),
    (1008, 6,  101, '2026-08-01', 96.0, 'A+'),
    (1009, 6,  102, '2026-08-04', 92.0, 'A+'),
    (1010, 7,  104, '2026-08-04', 68.0, 'C'),
    (1011, 8,  104, '2026-08-05', 85.0, 'A'),
    (1012, 9,  102, '2026-08-05', 88.0, 'A'),
    (1013, 9,  105, '2026-08-06', 90.5, 'A+'),
    (1014, 10, 103, '2026-08-06', 76.0, 'B+'),
    (1015, 11, 102, '2026-08-07', 64.0, 'C');
-- Note: Student 12 (Neha Gupta) has 0 enrollments and Course 106 (ME310) has 0 enrollments
-- to demonstrate LEFT JOIN NULL-handling clearly.

-- ----------------------------------------------------------------------------
-- 3. SELECT Queries using WHERE, IN, BETWEEN, and LIKE
-- ----------------------------------------------------------------------------

-- Q1 (WHERE + IN): Students in Computer Science or Information Technology
SELECT student_id, full_name, department, cgpa
FROM Student
WHERE department IN ('Computer Science', 'Information Technology')
ORDER BY cgpa DESC;

-- Q2 (WHERE + BETWEEN): Students with CGPA between 8.00 and 9.50
SELECT student_id, full_name, department, cgpa
FROM Student
WHERE cgpa BETWEEN 8.00 AND 9.50
ORDER BY cgpa DESC;

-- Q3 (WHERE + LIKE): Students whose name starts with 'A'
SELECT student_id, full_name, email, department
FROM Student
WHERE full_name LIKE 'A%'
ORDER BY student_id;

-- ----------------------------------------------------------------------------
-- 4. INNER JOIN and LEFT JOIN Queries
-- ----------------------------------------------------------------------------

-- Q4 (INNER JOIN): Active student-course enrollments with scores and grades
SELECT
    s.student_id,
    s.full_name,
    c.course_code,
    c.course_name,
    e.score,
    e.grade
FROM Enrollment e
INNER JOIN Student s ON e.student_id = s.student_id
INNER JOIN Course  c ON e.course_id  = c.course_id
ORDER BY c.course_code, e.score DESC;

-- Q5 (LEFT JOIN): All students and their enrolled courses (including Neha Gupta with 0 courses)
SELECT
    s.student_id,
    s.full_name,
    COALESCE(c.course_code, 'NONE') AS course_code,
    COALESCE(c.course_name, 'Not Enrolled') AS course_name,
    e.grade
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course     c ON e.course_id  = c.course_id
ORDER BY s.student_id, c.course_code;

-- ----------------------------------------------------------------------------
-- 5. Course-wise Report using GROUP BY, HAVING, COUNT, and AVG
-- ----------------------------------------------------------------------------

-- Q6: Course-wise enrollment count and average score for courses with >= 2 students
SELECT
    c.course_code,
    c.course_name,
    COUNT(e.enrollment_id) AS enrolled_students,
    ROUND(AVG(e.score), 2) AS avg_score
FROM Course c
LEFT JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_code, c.course_name
HAVING COUNT(e.enrollment_id) >= 2
ORDER BY avg_score DESC;

-- ----------------------------------------------------------------------------
-- 6. Transaction Demonstration: COMMIT and ROLLBACK
-- ----------------------------------------------------------------------------

-- Q7a (COMMIT): Enroll Neha Gupta (student_id = 12) into ME310 (course_id = 106) and COMMIT
BEGIN TRANSACTION;
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_on, score, grade)
VALUES (1016, 12, 106, '2026-08-10', 87.5, 'A');
COMMIT;

-- Verify committed row persists
SELECT enrollment_id, student_id, course_id, score, grade
FROM Enrollment
WHERE enrollment_id = 1016;

-- Q7b (ROLLBACK): Attempt a test enrollment (1017), then ROLLBACK
BEGIN TRANSACTION;
INSERT INTO Enrollment (enrollment_id, student_id, course_id, enrolled_on, score, grade)
VALUES (1017, 12, 101, '2026-08-11', 90.0, 'A+');
ROLLBACK;

-- Verify rolled-back row does NOT exist (0 rows returned)
SELECT enrollment_id, student_id, course_id, score, grade
FROM Enrollment
WHERE enrollment_id = 1017;
