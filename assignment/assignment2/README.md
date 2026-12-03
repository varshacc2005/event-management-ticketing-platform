# Assignment 2 — Modern Java (8–21): `Stream`, `Optional`, `switch` Expression, and Text Blocks

## Question / Problem Statement

Write a modern Java application (Java 8–21) to generate a student performance report from a collection of student records using:

1. **Java `record`**: Model student data (`studentId`, `name`, `marks`) with validation.
2. **Stream API**:
   - Count the number of passed students (`marks >= 50`).
   - Compute the highest mark and average mark across all students.
   - Transform all student records into formatted table rows with grade and pass/fail status.
3. **`Optional<Student>`**: Safely search for a student by ID and handle both found and not-found cases without `NullPointerException`.
4. **`switch` Expression**: Map numeric marks (`0`–`100`) to letter grades (`A+`, `A`, `B`, `C`, `D`, `F`).
5. **Text Blocks (`""" ... """`)**: Build and format the final multi-line report cleanly.

---

## What We Have Done

### Files Implemented
- [`Student.java`](Student.java) — Java `record` (`int studentId`, `String name`, `int marks`) with a compact constructor enforcing positive IDs, non-blank names, and marks between `0` and `100`.
- [`StudentStreamReportApp.java`](StudentStreamReportApp.java) — Main application operating on an immutable `List.of(...)` of **12** student records (`ID` `101`–`112`):
  - **Stream Pipelines**:
    - `passedCount`: `students.stream().filter(student -> student.marks() >= PASS_MARK).count()` (`8` passed, `4` failed).
    - `highestMark`: `students.stream().mapToInt(Student::marks).max().orElse(0)` (`95`).
    - `averageMark`: `students.stream().mapToInt(Student::marks).average().orElse(0.0)` (`62.83`).
    - `gradeRows`: `students.stream().map(...).collect(Collectors.joining(System.lineSeparator()))` generating formatted table rows with grade and `PASS`/`FAIL` status.
  - **`switch` Expression (`mapMarkToGrade`)**: Maps `marks / 10` using arrow syntax (`10, 9 -> "A+"`, `8 -> "A"`, `7 -> "B"`, `6 -> "C"`, `5 -> "D"`, `default -> "F"`).
  - **`Optional` Search (`findStudentById` & `formatSearchResult`)**: Uses `.filter(...).findFirst()`, `.map(...).orElse(...)` (for IDs `106` and `999`), and `.ifPresentOrElse(...)` (for IDs `110` and `404`).
  - **Text Block Report**: Uses a Java text block (`""" ... """`) with `.formatted(...)` to render the complete performance summary, student grade table, and search results.
- [`sample_output.txt`](sample_output.txt) — Captured console output from running `StudentStreamReportApp`.

### How to Compile & Run

```powershell
javac assignment/assignment2/*.java
java -cp assignment/assignment2 StudentStreamReportApp
```

### Expected Output (`sample_output.txt`)

```text
====================================================================
             STUDENT PERFORMANCE REPORT (MODERN JAVA)
====================================================================
Total Students  : 12
Passed (>= 50)  : 8
Failed (< 50)   : 4
Highest Mark    : 95
Average Mark    : 62.83
--------------------------------------------------------------------
| ID   | Name               | Marks | Grade | Status |
--------------------------------------------------------------------
| 101  | Aarav Sharma       |    92 | A+    | PASS   |
| 102  | Diya Patel         |    45 | F     | FAIL   |
| 103  | Rohan Verma        |    78 | B     | PASS   |
| 104  | Sneha Iyer         |    50 | D     | PASS   |
| 105  | Vikram Nair        |    38 | F     | FAIL   |
| 106  | Ananya Gupta       |    86 | A     | PASS   |
| 107  | Karthik Rao        |    64 | C     | PASS   |
| 108  | Meera Krishnan     |    49 | F     | FAIL   |
| 109  | Siddharth Joshi    |    73 | B     | PASS   |
| 110  | Pooja Deshmukh     |    95 | A+    | PASS   |
| 111  | Nikhil Menon       |    55 | D     | PASS   |
| 112  | Tanvi Kulkarni     |    29 | F     | FAIL   |
--------------------------------------------------------------------
Optional Search Results:
  - Search ID 106 : Found -> Ananya Gupta (Marks: 86, Grade: A)
  - Search ID 999 : No student found with ID 999
====================================================================

Direct Optional check -> Found top scorer: Pooja Deshmukh (95, Grade A+)
Direct Optional check -> No student exists with ID 404 (handled safely).
```
