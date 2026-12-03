# Day 11 — Assessment 1 Code Review Table (`VagueStudent` vs `SpecificStudent` & `StudentService`)

| Issue Identified in Initial Code (`VagueStudent`) | Fix Applied (`SpecificStudent` & `StudentService`) | Why the Fix Is Important |
|---|---|---|
| `public` mutable fields (`id`, `name`, `email`, `marks`) allow arbitrary external tampering | Made fields `private` (and `studentId` `final`), exposing validated getters/setters | Protects object invariants through encapsulation and prevents corrupted state |
| Untyped `Object marks` permits non-numeric strings (e.g., `"ninety"`) at runtime | Changed `marks` to `int` with `0..100` bounds validation in `setMarks(int)` | Enforces compile-time type safety and domain validity |
| No input checks on `id`, `name`, or `email` | Added constructor and setter checks throwing `InvalidStudentDataException` | Fails fast when invalid data enters the system rather than failing silently later |
| `getCourses()` returns the internal `ArrayList`, allowing external mutation | Cloned input list in constructor and returned `List.copyOf(enrolledCourses)` | Prevents callers from bypassing service rules to alter student enrollments |
| Missing `equals()`, `hashCode()`, and sorting contract | Implemented `equals`/`hashCode` on `studentId` and `Comparable<SpecificStudent>` | Enables safe `Map`/`Set` storage and deterministic leaderboard sorting |
| No duplicate email/ID protection or missing-student error handling | Added `Map<String, SpecificStudent>`, `Set<String>` email uniqueness, and checked `StudentNotFoundException` | Ensures $O(1)$ unique lookups and forces callers to handle missing student lookups safely |
