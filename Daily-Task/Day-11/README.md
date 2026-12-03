# Day 11: Assessment 1 — Core Java Checkpoint

## Objective
Consolidate Core Java fundamentals—OOP encapsulation, type safety, custom checked & unchecked exceptions, and Java Collections—using a structured code-review refactoring from `VagueStudent` to `SpecificStudent` and `StudentService`.

## Concepts Covered
- **Fundamentals & Type Safety:** Replacing `Object` fields and unvalidated primitives with strongly typed validated attributes.
- **OOP Design:** Encapsulation, defensive copying (`List.copyOf`), `Comparable`, and `equals`/`hashCode`.
- **Exception Handling:** Checked `StudentNotFoundException` (`throws`/`try-catch`) and unchecked `InvalidStudentDataException` (`throw`).
- **Collections:** `HashMap<String, SpecificStudent>` for $O(1)$ lookups, `HashSet<String>` for email uniqueness, and `ArrayList` sorting via `Collections.sort`.

## Files Included
- [`Task-1/VagueStudent.java`](Task-1/VagueStudent.java) — Initial problematic starter model illustrating anti-patterns.
- [`Task-1/SpecificStudent.java`](Task-1/SpecificStudent.java) — Refactored, encapsulated domain model.
- [`Task-1/StudentNotFoundException.java`](Task-1/StudentNotFoundException.java) — Custom checked exception.
- [`Task-1/InvalidStudentDataException.java`](Task-1/InvalidStudentDataException.java) — Custom unchecked exception.
- [`Task-1/StudentService.java`](Task-1/StudentService.java) — Collection-backed service and executable checkpoint driver.
- [`ReviewTable.md`](ReviewTable.md) — Issue, Fix Applied, and Why Important table.
- [`USAGE.md`](USAGE.md)

## Implementation Overview
`StudentService` contrasts `VagueStudent`'s lack of validation with `SpecificStudent` registrations, prints a marks-sorted leaderboard, updates marks, and verifies checked `StudentNotFoundException` and unchecked duplicate-email / out-of-range-marks exceptions.

## Expected Output
Displays `VagueStudent` flaw summary, sorted student leaderboard with computed grades, updated `STU-02` record, and caught exception messages for `STU-999`, duplicate email, and marks `150`.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
