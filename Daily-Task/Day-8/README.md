# Day 8: Generics and Try-With-Resources

## Objective
Build type-safe reusable components using generic classes, generic methods, bounded types, and wildcards (PECS), and manage resource lifecycles safely using `try-with-resources`.

## Concepts Covered
- **Generic Classes:** `Repository<ID, T extends Identifiable<ID>>` supporting type-safe storage and lookup.
- **Generic Methods & Bounded Types:** `<T extends Comparable<T>> T findMax(List<T>)`.
- **Wildcards (PECS — Producer Extends, Consumer Super):**
  - `List<? extends Number>` for reading numeric subtypes (`Integer`, `Double`).
  - `List<? super Integer>` for safely inserting `Integer` values into `List<Number>`.
  - `List<?>` for type-agnostic printing.
- **Try-With-Resources (`AutoCloseable`):** Automatic closing of `BufferedWriter`/`BufferedReader` and custom `AuditSession` resources in reverse declaration order, including suppressed exception inspection (`getSuppressed()`).

## Files Included
- [`Task-1/GenericsRepositoryApp.java`](Task-1/GenericsRepositoryApp.java)
- [`Task-2/TryWithResourcesApp.java`](Task-2/TryWithResourcesApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
- **Task 1** implements a generic in-memory repository, bounded generic max finder, and wildcard producer/consumer methods.
- **Task 2** writes/reads an isolated temporary audit file with NIO streams and triggers a primary exception alongside a close-time exception on `AuditSession` to show `getSuppressed()`.

## Expected Output
- **Task 1** prints repository lookup, max priced ticket, wildcard numeric sums, and populated `List<Number>`.
- **Task 2** prints read lines from the temporary report, reverse `[CLOSE]` logs, the primary exception, and the suppressed `IOException`.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
