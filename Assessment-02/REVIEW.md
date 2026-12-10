# Assessment 2 – Requirement Traceability Matrix

| Requirement | Implementation Location | Review / Verification Method |
| --- | --- | --- |
| Student Model (Record) | `Question-01-Student-Analytics/src/main/java/com/assessment/student/model/Student.java` | Inspect `Student` record & `totalMarks()`, `percentage()` |
| Minimum 10 students | `Question-01-Student-Analytics/src/main/java/com/assessment/student/data/SampleData.java` | Run app and select Option 2 (Display All Students) |
| Immutable collections (`List.copyOf`) | `Question-01-Student-Analytics/src/main/java/com/assessment/student/repository/StudentRepository.java` | Inspect `findAll()` & run `AnalyticsServiceTest` |
| `Predicate` & Streams (>75%) | `Question-01-Student-Analytics/src/main/java/com/assessment/student/service/AnalyticsService.java` | Run Option 4 (Filter Students Above 75%) |
| `mapToDouble()` average | `Question-01-Student-Analytics/src/main/java/com/assessment/student/service/AnalyticsService.java` | Run Option 5 (Calculate Average Marks) |
| `max()` & `Comparator` topper & ranking | `Question-01-Student-Analytics/src/main/java/com/assessment/student/service/AnalyticsService.java` | Run Options 6 & 7 |
| `Collectors.groupingBy()` | `Question-01-Student-Analytics/src/main/java/com/assessment/student/service/AnalyticsService.java` | Run Option 8 |
| `Optional` search by ID | `Question-01-Student-Analytics/src/main/java/com/assessment/student/service/StudentService.java` | Run Option 3 with valid & invalid IDs |
| `CompletableFuture` async report | `Question-01-Student-Analytics/src/main/java/com/assessment/student/service/ReportService.java` | Run Option 10 |
| 4 SQL tables + constraints | `Question-02-Course-Enrollment/sql/02_create_tables.sql` | Inspect `PRIMARY KEY`, `FOREIGN KEY`, `UNIQUE`, `CHECK` |
| Sample data (10+ students, 5+ courses, 15+ enrollments) | `Question-02-Course-Enrollment/sql/03_insert_sample_data.sql` | Execute script and verify row counts |
| `WHERE` & `BETWEEN` filtering | `Question-02-Course-Enrollment/sql/05_filtering_queries.sql` | Execute queries |
| `INNER JOIN` & `LEFT JOIN` | `Question-02-Course-Enrollment/sql/06_join_queries.sql` | Execute queries (includes student with 0 enrollments) |
| `GROUP BY`, `COUNT()`, `HAVING`, `SUM()` | `Question-02-Course-Enrollment/sql/07_analytics_queries.sql` | Execute analytics & revenue queries |
| `CREATE VIEW` & `CREATE INDEX` | `Question-02-Course-Enrollment/sql/08_views_and_indexes.sql` | Query `vw_student_course_payment_report` & `SHOW INDEX` |
| `COMMIT` & `ROLLBACK` transactions | `Question-02-Course-Enrollment/sql/09_transactions.sql` | Compare rows before/after `COMMIT` and `ROLLBACK` |
| Incomplete payments (`JOIN` / Subquery) | `Question-02-Course-Enrollment/sql/10_pending_payments.sql` | Execute query for `PENDING` / `FAILED` payments |
