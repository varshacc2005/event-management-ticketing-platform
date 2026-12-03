# Day 15: Immutable Collections, Modern String APIs & Stream Pipeline Review

## Objective
Use unmodifiable factory collections (`List.of`, `Set.of`, `Map.of`, `List.copyOf`), modern Java String utility methods, and critically validate functional Stream pipelines for correctness and readability.

## Concepts Covered
- **Immutable Collections:** `List.of()`, `Set.of()`, `Map.of()`, `Map.ofEntries()`, null-rejection behavior, `UnsupportedOperationException` on mutation, and `List.copyOf()` snapshot isolation vs `Collections.unmodifiableList()` live views.
- **Modern String Methods:** `isBlank()`, `strip()` (Unicode-aware), `repeat()`, `lines()`, `transform()`, and `indent()`.
- **Stream Pipeline Validation:** Removing side-effecting `forEach` accumulation, handling duplicate keys in `Collectors.toMap`, avoiding unsafe `Optional.get()`, and cross-checking stream output against an imperative baseline.

## Files Included
- [`Task-1/ImmutableAndStringApisApp.java`](Task-1/ImmutableAndStringApisApp.java)
- [`Task-2/StreamPipelineReviewApp.java`](Task-2/StreamPipelineReviewApp.java)
- [`ReviewTable.md`](ReviewTable.md)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
- **Task 1** exercises factory immutable collections, proves `List.copyOf()` does not reflect subsequent changes to the source `ArrayList`, and formats/cleans text with modern `String` methods.
- **Task 2** processes a booking dataset using pure, safe stream collectors and asserts parity against an imperative loop.

## Expected Output
- **Task 1** shows mutation/null exceptions caught, `unmodifiableList` vs `List.copyOf` divergence, and cleaned/transformed strings.
- **Task 2** outputs confirmed IDs, merged attendee totals (`Aarav=4000.0`), safe `"NONE"` fallback for empty workshop filter, category totals, and baseline parity confirmation.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
