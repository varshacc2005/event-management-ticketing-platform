-- ============================================================================
-- 03_insert_sample_data.sql
-- Task 2: Insert sample records (10+ students, 5+ courses, 15+ enrollments,
--         and corresponding payment records)
-- ============================================================================

USE course_enrollment_db;

INSERT INTO Student (student_name, email, department, semester) VALUES
('Arun Kumar',    'arun@univ.edu',    'CSE',  5),
('Priya Sharma',  'priya@univ.edu',   'IT',   5),
('Rahul Verma',   'rahul@univ.edu',   'ECE',  4),
('Divya Nair',    'divya@univ.edu',   'CSE',  5),
('Karthik Raj',   'karthik@univ.edu', 'IT',   4),
('Meera Iyer',    'meera@univ.edu',   'ECE',  6),
('Vikram Singh',  'vikram@univ.edu',  'MECH', 5),
('Sneha Patel',   'sneha@univ.edu',   'CSE',  6),
('Rohan Das',     'rohan@univ.edu',   'MECH', 4),
('Ananya Rao',    'ananya@univ.edu',  'IT',   6),
('Siddharth Menon','siddharth@univ.edu','CSE', 3);

INSERT INTO Course (course_name, instructor, fee) VALUES
('Core Java & Streams',      'Dr. Ramesh',  12000.00),
('Database Systems & SQL',   'Prof. Kavita', 8500.00),
('Data Structures',          'Dr. Suresh',  15000.00),
('Cloud Fundamentals',       'Prof. Anita', 18000.00),
('Python for Data Science',  'Dr. Manoj',   22000.00),
('Git & DevOps Basics',      'Prof. Deepa',  4500.00);

INSERT INTO Enrollment (student_id, course_id, enrollment_date) VALUES
(1, 1, '2026-01-10'),
(1, 2, '2026-01-12'),
(2, 1, '2026-01-11'),
(2, 3, '2026-01-14'),
(3, 2, '2026-01-15'),
(4, 1, '2026-01-16'),
(4, 2, '2026-01-17'),
(4, 4, '2026-01-18'),
(5, 3, '2026-01-19'),
(6, 1, '2026-01-20'),
(6, 5, '2026-01-21'),
(7, 2, '2026-01-22'),
(8, 1, '2026-01-23'),
(8, 3, '2026-01-24'),
(9, 4, '2026-01-25'),
(10, 2, '2026-01-26');
-- Note: Student 11 (Siddharth Menon) intentionally has no enrollments for LEFT JOIN testing.

INSERT INTO Payment (enrollment_id, amount, payment_date, payment_status) VALUES
(1,  12000.00, '2026-01-10', 'SUCCESS'),
(2,   8500.00, '2026-01-12', 'SUCCESS'),
(3,  12000.00, '2026-01-11', 'SUCCESS'),
(4,  15000.00, '2026-01-14', 'PENDING'),
(5,   8500.00, '2026-01-15', 'SUCCESS'),
(6,  12000.00, '2026-01-16', 'SUCCESS'),
(7,   8500.00, '2026-01-17', 'SUCCESS'),
(8,  18000.00, '2026-01-18', 'FAILED'),
(9,  15000.00, '2026-01-19', 'SUCCESS'),
(10, 12000.00, '2026-01-20', 'SUCCESS'),
(11, 22000.00, '2026-01-21', 'PENDING'),
(12,  8500.00, '2026-01-22', 'SUCCESS'),
(13, 12000.00, '2026-01-23', 'SUCCESS'),
(14, 15000.00, '2026-01-24', 'SUCCESS'),
(15, 18000.00, '2026-01-25', 'SUCCESS'),
(16,  8500.00, '2026-01-26', 'PENDING');
