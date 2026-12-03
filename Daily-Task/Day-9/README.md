# Day 9: Java Memory Management

## Objective
Understand JVM **Stack** vs **Heap** memory, object reachability and lifecycle, garbage collection fundamentals, and common memory pitfalls with safe prevention patterns.

## Concepts Covered
- **Stack vs Heap:**
  - Each thread gets a JVM Stack holding method frames, primitive local variables, and object references.
  - Objects and arrays live on the shared Heap. Passing an object to a method copies the reference value, not the heap object.
- **Object Lifecycle & Garbage Collection Basics:**
  - Objects transition through Allocation $\rightarrow$ Reachable (via GC roots) $\rightarrow$ Unreachable (when strong references are cleared or go out of scope) $\rightarrow$ Eligible for GC.
  - Garbage collection execution timing and heap reclamation order are managed by the JVM's GC algorithm (e.g., G1GC) and are **non-deterministic**; `System.gc()` is only an advisory hint.
- **Common Memory Pitfalls & Mitigations:**
  1. Unbounded static caches retaining stale references $\rightarrow$ solved via bounded `LinkedHashMap` (LRU eviction).
  2. Repeated `String` concatenation in loops creating excess short-lived objects $\rightarrow$ solved via `StringBuilder`.
  3. Unclosed I/O/DB resources $\rightarrow$ mitigated with `try-with-resources` (covered on Day 8).

## Files Included
- [`Task-1/StackVsHeapDemo.java`](Task-1/StackVsHeapDemo.java)
- [`Task-1/MemoryLifecycleAndPitfallsApp.java`](Task-1/MemoryLifecycleAndPitfallsApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
- `StackVsHeapDemo` demonstrates stack frame isolation for primitives, shared heap mutation via aliases, and `==` reference identity.
- `MemoryLifecycleAndPitfallsApp` tracks strong vs `WeakReference` reachability, demonstrates a 3-entry bounded LRU cache preventing unbounded growth, and builds a 2,000-token log with `StringBuilder`.

## Expected Output
Shows pass-by-value behavior on primitives vs heap mutations, reference equality comparisons, LRU eviction retaining only the 3 newest keys (`EVT-4`, `EVT-5`, `EVT-6`), and `StringBuilder` execution timing.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
