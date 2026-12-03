# Assignment 1 — Functional Interfaces (`Predicate`, `Function`, `Consumer`)

## Question / Problem Statement

Write a Java program that stores at least 10 student records (ID, name, and marks) in a collection and processes them using Java's built-in functional interfaces from `java.util.function`:

1. **`Predicate<T>`**: Filter students who scored **50 or above** (`PASS_MARK = 50`).
2. **`Function<T, R>`**: Convert each passing student record into a formatted display string.
3. **`Consumer<T>`**: Print each resulting display string to standard output.

---

## What We Have Done

### Files Implemented
- [`Student.java`](Student.java) — Java `record` representing a student (`int studentId`, `String name`, `int marks`) with a compact constructor validating:
  - `studentId > 0`
  - `name` is non-null and not blank
  - `marks` is within `0` to `100`
- [`StudentFilterApp.java`](StudentFilterApp.java) — Main application that creates an immutable `List<Student>` of **12** student records (`ID` `101`–`112`) and processes them using:
  - `Predicate<Student> hasPassed = student -> student.marks() >= PASS_MARK;` (`PASS_MARK = 50`)
  - `Function<Student, String> toDisplayString` using `String.format(...)` to format ID, name, marks, and `Status: PASS`
  - `Consumer<String> printResult = System.out::println;` to print headers, passing student rows, and the final pass summary (`Passed count: 8 / 12`)
- [`sample_output.txt`](sample_output.txt) — Captured console output from running `StudentFilterApp`.

### How to Compile & Run

```powershell
javac assignment/assignment1/*.java
java -cp assignment/assignment1 StudentFilterApp
```

### Expected Output (`sample_output.txt`)

```text
=== Assignment 1: Functional Interfaces (Predicate, Function, Consumer) ===
Total students in collection: 12
Students scoring 50 or above:
------------------------------------------------------------------
ID: 101  | Name: Aarav Sharma       | Marks:  92 | Status: PASS
ID: 103  | Name: Rohan Verma        | Marks:  78 | Status: PASS
ID: 104  | Name: Sneha Iyer         | Marks:  50 | Status: PASS
ID: 106  | Name: Ananya Gupta       | Marks:  86 | Status: PASS
ID: 107  | Name: Karthik Rao        | Marks:  64 | Status: PASS
ID: 109  | Name: Siddharth Joshi    | Marks:  73 | Status: PASS
ID: 110  | Name: Pooja Deshmukh     | Marks:  95 | Status: PASS
ID: 111  | Name: Nikhil Menon       | Marks:  55 | Status: PASS
------------------------------------------------------------------
Passed count: 8 / 12
```
