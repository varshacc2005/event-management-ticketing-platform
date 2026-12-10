# Assessment 2 – Java Programming and SQL

This repository contains two independent projects for **Assessment 2** (100 marks total):
1. **Question 1 – Student Performance Analytics and Management System** (`Question-01-Student-Analytics/`, 50 marks, Core Java 21)
2. **Question 2 – Online Course Enrollment and Analytics Management System** (`Question-02-Course-Enrollment/`, 50 marks, MySQL 8)

> Both projects are independent (no JDBC, Spring Boot, or frontend required). See [REVIEW.md](REVIEW.md) for the requirement traceability matrix.

---

## Question 1 – Student Performance Analytics and Management System (Java 21)

### 1. Project Files & What Each File Does

| File | Use Case / Responsibility | What It Does |
| :--- | :--- | :--- |
| `model/Student.java` | Student Data Model | Immutable Java `record` storing `studentId`, `studentName`, `department`, `semester`, `subject1`, `subject2`, `subject3`. Calculates `totalMarks()` (out of 300) and `percentage()` (`total / 3.0`). |
| `repository/StudentRepository.java` | Data Storage & Protection | Stores students in an `ArrayList` and returns immutable snapshots via `List.copyOf(students)` so callers cannot modify the stored list. |
| `data/SampleData.java` | Initial Dataset | Provides 10 preloaded students (`S001`–`S010`) across `CSE`, `IT`, `ECE`, and `MECH`. |
| `util/InputValidator.java` | Input Validation | Validates non-empty ID/name/department, semester (`1–8`), and marks (`0–100`). |
| `service/StudentService.java` | Student Management & Search | Adds new students (preventing duplicate IDs), lists all students, and searches by ID using `Optional<Student>`. |
| `service/AnalyticsService.java` | Stream Analytics | Uses `Predicate` + Streams to filter >75%, `mapToDouble()` for class average, `max()` + `Comparator` for topper, `Comparator.reversed()` for ranking, and `Collectors.groupingBy()` for department grouping. |
| `service/ReportService.java` | Reporting (Sync & Async) | Generates department-wise summary tables (count, avg %, topper) synchronously and asynchronously using `CompletableFuture.supplyAsync()` on a `List.copyOf()` snapshot. |
| `ui/ConsoleMenu.java` | Console Interface | Displays the 11-option menu, reads and validates user input, and prints formatted tables. |
| `Main.java` | Application Entry Point | Wires repository, sample data, services, and starts `ConsoleMenu`. |
| `AnalyticsServiceTest.java` | Unit Tests | JUnit 5 tests verifying sample data, immutability, filtering, topper, grouping, `Optional` search, and `CompletableFuture` report. |

### 2. How to Run Question 1
```powershell
cd Question-01-Student-Analytics
mvn test
mvn compile exec:java -Dexec.mainClass="com.assessment.student.Main"
```

### 3. Sample Inputs & Outputs for Every Menu Option

#### Option 1 – Add Student
- **Input:**
  ```text
  Enter your choice: 1
  Enter Student ID (e.g., S011): S011
  Enter Student Name: Kiran
  Enter Department (e.g., CSE, IT, ECE): CSE
  Enter Semester (1-8): 5
  Enter Subject 1 Marks (0-100): 80
  Enter Subject 2 Marks (0-100): 85
  Enter Subject 3 Marks (0-100): 90
  ```
- **Output:**
  ```text
  Student added successfully.
  ```
  *(If you enter an existing ID like `S001`, it outputs: `A student with ID 'S001' already exists.`)*

#### Option 2 – Display All Students
- **Input:** `2`
- **Output:**
  ```text
  ID     Name         Dept.    Sem  Total / 300  Percentage
  ----------------------------------------------------------
  S001   Arun         CSE      5    270          90.00%
  S002   Priya        IT       5    255          85.00%
  S003   Rahul        ECE      4    210          70.00%
  S004   Divya        CSE      5    285          95.00%
  S005   Karthik      IT       4    225          75.00%
  S006   Meera        ECE      6    246          82.00%
  S007   Vikram       MECH     5    190          63.33%
  S008   Sneha        CSE      6    267          89.00%
  S009   Rohan        MECH     4    234          78.00%
  S010   Ananya       IT       6    273          91.00%
  ```

#### Option 3 – Search Student by ID
- **Input (Valid ID):** `3` → `S001`
- **Output:**
  ```text
  ID     Name         Dept.    Sem  Total / 300  Percentage
  ----------------------------------------------------------
  S001   Arun         CSE      5    270          90.00%
  ```
- **Input (Invalid ID):** `3` → `S999`
- **Output:**
  ```text
  No student found with ID: S999
  ```

#### Option 4 – Filter Students Above 75%
- **Input:** `4`
- **Output:**
  ```text
  --- Students Scoring Above 75% ---
  ID     Name         Dept.    Sem  Total / 300  Percentage
  ----------------------------------------------------------
  S001   Arun         CSE      5    270          90.00%
  S002   Priya        IT       5    255          85.00%
  S004   Divya        CSE      5    285          95.00%
  S006   Meera        ECE      6    246          82.00%
  S008   Sneha        CSE      6    267          89.00%
  S009   Rohan        MECH     4    234          78.00%
  S010   Ananya       IT       6    273          91.00%
  ```

#### Option 5 – Calculate Average Marks
- **Input:** `5`
- **Output:**
  ```text
  Class Average Percentage: 81.83%
  ```

#### Option 6 – Identify Class Topper
- **Input:** `6`
- **Output:**
  ```text
  --- Class Topper ---
  ID     Name         Dept.    Sem  Total / 300  Percentage
  ----------------------------------------------------------
  S004   Divya        CSE      5    285          95.00%
  ```

#### Option 7 – Display Student Rankings
- **Input:** `7`
- **Output:**
  ```text
  --- Student Rankings (By Total Marks) ---
  ID     Name         Dept.    Sem  Total / 300  Percentage
  ----------------------------------------------------------
  S004   Divya        CSE      5    285          95.00%
  S010   Ananya       IT       6    273          91.00%
  S001   Arun         CSE      5    270          90.00%
  S008   Sneha        CSE      6    267          89.00%
  S002   Priya        IT       5    255          85.00%
  S006   Meera        ECE      6    246          82.00%
  S009   Rohan        MECH     4    234          78.00%
  S005   Karthik      IT       4    225          75.00%
  S003   Rahul        ECE      4    210          70.00%
  S007   Vikram       MECH     5    190          63.33%
  ```

#### Option 8 – Group Students by Department
- **Input:** `8`
- **Output:** Displays `CSE (3)`, `ECE (2)`, `IT (3)`, `MECH (2)` with each department's students listed underneath.

#### Option 9 – Department Performance Report & Option 10 – Asynchronous Report
- **Input:** `9` (synchronous) or `10` (`CompletableFuture` background thread)
- **Output:**
  ```text
  === DEPARTMENT PERFORMANCE REPORT ===
  Dept       Students   Avg %          Topper
  ----------------------------------------------------
  CSE        3          91.33          Divya (95.0%)
  ECE        2          76.00          Meera (82.0%)
  IT         3          83.67          Ananya (91.0%)
  MECH       2          70.67          Rohan (78.0%)
  ```

#### Option 11 – Exit Application
- **Input:** `11`
- **Output:** `Exiting Student Performance Analytics System. Goodbye!`

---

## Question 2 – Online Course Enrollment and Analytics Management System (MySQL 8)

### 1. How to Run Question 2
Run the SQL scripts in `Question-02-Course-Enrollment/sql/` in numerical order (`01` through `10`) in MySQL Workbench or `mysql` CLI.

### 2. SQL Scripts, Use Cases, Inputs & Outputs

| Script | Use Case | What It Does | Verified Output |
| :--- | :--- | :--- | :--- |
| `01_create_database.sql` | Setup | Creates `course_enrollment_db` and selects it. | Database created. |
| `02_create_tables.sql` | Schema Design | Creates `Student`, `Course`, `Enrollment`, and `Payment` tables with `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, and `CHECK` constraints. | 4 tables created. |
| `03_insert_sample_data.sql` | Seed Data | Inserts **11 students**, **6 courses**, **16 enrollments**, and **16 payments** (Student 11 has 0 enrollments for `LEFT JOIN` testing). | Rows inserted. |
| `04_crud_operations.sql` | CRUD | Reads `Student` and `Course`, updates Student 3's semester from `4` to `6`, and verifies the update. | `3 \| Rahul Verma \| 6` |
| `05_filtering_queries.sql` | Filtering (`WHERE`, `BETWEEN`) | 1) Retrieves `CSE` students.<br>2) Retrieves courses costing ₹5,000–₹20,000. | 4 CSE students; 4 courses (`8500.00` to `18000.00`). |
| `06_join_queries.sql` | Joins (`INNER`, `LEFT`) | 1) Finds students enrolled in >1 course (`INNER JOIN` + `HAVING`).<br>2) Lists all students including those with 0 enrollments (`LEFT JOIN`). | 5 multi-course students; 17 rows including `Siddharth Menon \| NULL \| NULL`. |
| `07_analytics_queries.sql` | Aggregations | 1) Course-wise enrollment count.<br>2) Courses with >3 enrollments.<br>3) Total `SUCCESS` payment revenue (`SUM`). | `Core Java & Streams (5)`, `Database Systems & SQL (5)`; Total Revenue = `142000.00`. |
| `08_views_and_indexes.sql` | Views & Indexes | Creates `vw_student_course_payment_report` view and indexes on `Enrollment(student_id)`, `Enrollment(course_id)`, `Payment(payment_status)`. | 16-row payment report + `SHOW INDEX` output. |
| `09_transactions.sql` | ACID Transactions | 1) `COMMIT`s enrollment + payment for Student 11 in Course 6.<br>2) `ROLLBACK`s an enrollment for Student 10 in Course 6. | Student 11 enrollment persisted (`id=17`); Student 10/Course 6 reverted (0 rows). |
| `10_pending_payments.sql` | Incomplete Payments | Identifies students with `PENDING` or `FAILED` payments using both `JOIN` and a subquery. | 4 students: Priya (`PENDING`), Divya (`FAILED`), Meera (`PENDING`), Ananya (`PENDING`). |
