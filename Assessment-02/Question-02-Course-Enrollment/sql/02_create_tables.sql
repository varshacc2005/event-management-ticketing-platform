-- ============================================================================
-- 02_create_tables.sql
-- Task 1: Create four tables (Student, Course, Enrollment, Payment)
--         with PRIMARY KEY, FOREIGN KEY, UNIQUE, and CHECK constraints
-- ============================================================================

USE course_enrollment_db;

CREATE TABLE IF NOT EXISTS Student (
    student_id   INT PRIMARY KEY AUTO_INCREMENT,
    student_name VARCHAR(100) NOT NULL,
    email        VARCHAR(120) NOT NULL UNIQUE,
    department   VARCHAR(50)  NOT NULL,
    semester     INT          NOT NULL CHECK (semester BETWEEN 1 AND 8)
);

CREATE TABLE IF NOT EXISTS Course (
    course_id   INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(120)   NOT NULL UNIQUE,
    instructor  VARCHAR(100)   NOT NULL,
    fee         DECIMAL(10, 2) NOT NULL CHECK (fee > 0)
);

CREATE TABLE IF NOT EXISTS Enrollment (
    enrollment_id   INT PRIMARY KEY AUTO_INCREMENT,
    student_id      INT  NOT NULL,
    course_id       INT  NOT NULL,
    enrollment_date DATE NOT NULL,
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES Student(student_id),
    CONSTRAINT fk_enrollment_course  FOREIGN KEY (course_id)  REFERENCES Course(course_id)
);

CREATE TABLE IF NOT EXISTS Payment (
    payment_id     INT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id  INT            NOT NULL,
    amount         DECIMAL(10, 2) NOT NULL CHECK (amount >= 0),
    payment_date   DATE           NOT NULL,
    payment_status VARCHAR(20)    NOT NULL CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED')),
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES Enrollment(enrollment_id)
);
