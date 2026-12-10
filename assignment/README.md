# Java Functional Programming & Modern Java Assignments

This folder contains two separate Java assignments, their captured sample outputs, and a one-page explanation of the functional interfaces and stream operations used.

## Structure

```text
assignment/
├── README.md
├── EXPLANATION.md
├── assignment1/
│   ├── README.md
│   ├── Student.java
│   ├── StudentFilterApp.java
│   └── sample_output.txt
└── assignment2/
    ├── README.md
    ├── Student.java
    ├── StudentStreamReportApp.java
    └── sample_output.txt
```

## Assignment 1 — Functional Interfaces (`Predicate`, `Function`, `Consumer`)
- **README:** [`assignment1/README.md`](assignment1/README.md) (Question & Implementation Summary)
- **Source:** [`assignment1/Student.java`](assignment1/Student.java), [`assignment1/StudentFilterApp.java`](assignment1/StudentFilterApp.java)
- **Sample Output:** [`assignment1/sample_output.txt`](assignment1/sample_output.txt)
- **Run:**
  ```powershell
  javac assignment/assignment1/*.java
  java -cp assignment/assignment1 StudentFilterApp
  ```

## Assignment 2 — Modern Java (8–21) (`Stream`, `Optional`, `switch` expression, Text Blocks)
- **README:** [`assignment2/README.md`](assignment2/README.md) (Question & Implementation Summary)
- **Source:** [`assignment2/Student.java`](assignment2/Student.java), [`assignment2/StudentStreamReportApp.java`](assignment2/StudentStreamReportApp.java)
- **Sample Output:** [`assignment2/sample_output.txt`](assignment2/sample_output.txt)
- **Run:**
  ```powershell
  javac assignment/assignment2/*.java
  java -cp assignment/assignment2 StudentStreamReportApp
  ```

## Assignment 3 — Git Fundamentals and Collaboration
- **README & Terminal Output:** [`assignment3/README.md`](assignment3/README.md)
- **Project Source:** [`assignment3/student-record-app/`](assignment3/student-record-app/)

## Assignment 4 — Maven, IDE, and Debugging
- **Report & Debugging Analysis:** [`assignment4/README.md`](assignment4/README.md)
- **Project Source:** [`assignment4/student-grade-analyzer/`](assignment4/student-grade-analyzer/)
- **Captured Build & Test Output:** [`assignment4/test-output.txt`](assignment4/test-output.txt)

## Assignment 5 — SQL and Database
- **Report, Schema Diagram & Explanations:** [`assignment5/README.md`](assignment5/README.md)
- **SQL Script:** [`assignment5/student_course_db.sql`](assignment5/student_course_db.sql)
- **Python Runner:** [`assignment5/run_assignment5.py`](assignment5/run_assignment5.py)
- **Captured Query Outputs:** [`assignment5/query_outputs.txt`](assignment5/query_outputs.txt)

## Explanation
- See [`EXPLANATION.md`](EXPLANATION.md) for a concise one-page overview of `Predicate`, `Function`, `Consumer`, `Stream` pipelines, `Optional`, `switch` expressions, and text blocks.
