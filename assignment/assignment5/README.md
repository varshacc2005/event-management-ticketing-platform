# Assignment 5 — SQL and Database

## 1. Assignment & Student Details
- **Assignment Number:** Assignment 5 — SQL and Database
- **Student Name:** Varsha C
- **Email:** `varshachandran365@gmail.com`
- **Database Engine:** SQLite 3 (via Python `sqlite3` standard library; standard ANSI SQL compatible)

---

## 2. Problem Statement
1. Design `Student`, `Course`, and `Enrollment` tables with primary keys and foreign-key relationships.
2. Insert at least ten student records and five course records.
3. Write `SELECT` queries using `WHERE`, `IN`, `BETWEEN`, and `LIKE`.
4. Write `INNER JOIN` and `LEFT JOIN` queries to display student-course information.
5. Use `GROUP BY`, `HAVING`, `COUNT`, and `AVG` to produce a course-wise report.
6. Demonstrate a transaction using `COMMIT` and `ROLLBACK` in a test database.

---

## 3. Files Included
- [`student_course_db.sql`](student_course_db.sql) — Complete SQL script defining tables, seed data (12 students, 6 courses, 15 enrollments), `WHERE`/`IN`/`BETWEEN`/`LIKE` queries, `INNER JOIN`/`LEFT JOIN` queries, `GROUP BY`/`HAVING`/`COUNT`/`AVG` report, and `COMMIT`/`ROLLBACK` transaction demos.
- [`run_assignment5.py`](run_assignment5.py) — Zero-dependency Python runner that executes `student_course_db.sql`, validates all query assertions, and writes [`query_outputs.txt`](query_outputs.txt).
- [`query_outputs.txt`](query_outputs.txt) — Captured tabular outputs of all 8 queries executed against the test database.

### How to Run
```powershell
python assignment/assignment5/run_assignment5.py
```

---

## 4. Schema Diagram

```mermaid
erDiagram
    STUDENT ||--o{ ENROLLMENT : "enrolls in"
    COURSE  ||--o{ ENROLLMENT : "has"

    STUDENT {
        INTEGER student_id PK
        TEXT full_name
        TEXT email UK
        TEXT department
        INTEGER admission_year
        REAL cgpa
    }

    COURSE {
        INTEGER course_id PK
        TEXT course_code UK
        TEXT course_name
        TEXT department
        INTEGER credits
    }

    ENROLLMENT {
        INTEGER enrollment_id PK
        INTEGER student_id FK
        INTEGER course_id FK
        TEXT enrolled_on
        REAL score
        TEXT grade
    }
```

```text
+-------------------+         +----------------------+         +-------------------+
|      Student      |         |      Enrollment      |         |      Course       |
+-------------------+         +----------------------+         +-------------------+
| PK student_id     |<---+    | PK enrollment_id     |    +--->| PK course_id      |
|    full_name      |    +----| FK student_id        |    |    | UK course_code    |
| UK email          |         | FK course_id         |----+    |    course_name    |
|    department     |         |    enrolled_on       |         |    department     |
|    admission_year |         |    score             |         |    credits        |
|    cgpa           |         |    grade             |         +-------------------+
+-------------------+         | UK (student_id,      |
                              |     course_id)       |
                              +----------------------+
```

---

## 5. Normalization Explanation (1NF → 3NF)
- **First Normal Form (1NF):** Every column holds atomic values (`full_name`, `course_code`, `score`, `grade`) with no repeating groups or comma-separated course lists inside `Student`.
- **Second Normal Form (2NF):** The many-to-many relationship between `Student` and `Course` is decomposed into the junction table `Enrollment`. All non-key attributes in `Enrollment` (`enrolled_on`, `score`, `grade`) depend on the full enrollment rather than only `student_id` or `course_id`.
- **Third Normal Form (3NF):** There are no transitive dependencies—student attributes (`email`, `cgpa`) live strictly in `Student`, course attributes (`course_name`, `credits`) live strictly in `Course`, and `Enrollment` references them via foreign keys (`ON DELETE CASCADE`) with a `UNIQUE (student_id, course_id)` constraint to prevent duplicate enrollments.

---

## 6. Transaction Behavior (`COMMIT` & `ROLLBACK`)
- **Atomicity & Durability (`COMMIT`):** In Query 7a, `BEGIN TRANSACTION` inserts enrollment `1016` (Neha Gupta into `ME310`) and executes `COMMIT`, making the change permanent and visible in subsequent `SELECT` queries.
- **Undo / Atomicity (`ROLLBACK`):** In Query 7b, `BEGIN TRANSACTION` inserts test enrollment `1017` and then executes `ROLLBACK`. All uncommitted changes inside that transaction are discarded, so querying `enrollment_id = 1017` returns `0` rows and the database remains in its clean pre-transaction state.
