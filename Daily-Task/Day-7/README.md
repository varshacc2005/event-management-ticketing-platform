# Day 7: Java Collections Framework

## Objective
Apply core Java Collections (`List`, `Set`, `Map`, `Queue`), object ordering (`Comparable` and `Comparator`), safe iteration patterns, and structural comparisons (`ArrayList` vs `LinkedList`, `HashMap` vs `TreeMap`).

## Concepts Covered
- **`List` (`ArrayList` vs `LinkedList`):** Random-access indexed list vs doubly-linked queue/deque ends.
- **`Set` (`HashSet` vs `TreeSet`):** Unordered deduplication vs naturally sorted unique elements.
- **`Queue` (`ArrayDeque`):** FIFO waitlist operations (`offer`, `poll`, `peek`).
- **`Comparable` & `Comparator`:** Natural `eventId` sorting (`EventItem.compareTo`) vs custom price-descending sorting.
- **Iteration Patterns:** `forEach`, `Map.Entry`, and safe removal via `Iterator.remove()`.
- **`HashMap` vs `TreeMap`:** Hash-based $O(1)$ lookup with `null` key support vs Red-Black tree $O(\log n)$ sorted keys and `subMap(...)` range views.

## Files Included
- [`Task-1/EventItem.java`](Task-1/EventItem.java)
- [`Task-1/EventCatalogCollectionsApp.java`](Task-1/EventCatalogCollectionsApp.java)
- [`Task-2/MapComparisonApp.java`](Task-2/MapComparisonApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
- **Task 1** manages event items across `ArrayList`, `LinkedList`, `HashSet`, `TreeSet`, and `ArrayDeque`, exercising `Comparable`, `Comparator`, and safe `Iterator` removal.
- **Task 2** contrasts `HashMap` and `TreeMap` behavior including ordering, `subMap` range queries, and `null`-key rejection in `TreeMap`.

## Expected Output
- **Task 1** prints sorted event catalogs, deduplicated/sorted tag sets, filtered list count after `Iterator.remove()`, and FIFO waitlist promotions.
- **Task 2** prints unordered vs sorted map entries, a `subMap` slice, and `TreeMap`'s caught `NullPointerException` for a `null` key.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
