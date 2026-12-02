# Explanation of Functional Interfaces and Stream Operations

## Overview
Both assignments model student records using a Java `record` (`Student(int studentId, String name, int marks)`) stored in an immutable `List<Student>` of 12 entries. Using a `record` automatically provides `final` fields, a canonical constructor (augmented with a compact validation constructor), accessor methods (`studentId()`, `name()`, `marks()`), `equals()`, `hashCode()`, and `toString()`.

---

## 1. Functional Interfaces (`java.util.function`) — Assignment 1
Functional interfaces have a single abstract method (SAM) and serve as target types for lambda expressions and method references in `StudentFilterApp`:

1. **`Predicate<Student>` (`boolean test(Student t)`)**
   - **Purpose:** Evaluates a boolean condition on an input object.
   - **Usage:** `Predicate<Student> hasPassed = student -> student.marks() >= 50;`
   - Calling `hasPassed.test(student)` separates filtering logic from iteration control, making the pass-threshold rule reusable and composable (e.g., via `.and()`, `.or()`, `.negate()`).

2. **`Function<Student, String>` (`String apply(Student t)`)**
   - **Purpose:** Transforms an input of type `T` into a result of type `R`.
   - **Usage:** `Function<Student, String> toDisplayString = student -> String.format(...);`
   - Calling `toDisplayString.apply(student)` decouples data representation from formatting logic, converting each passing `Student` into a uniformly aligned display row.

3. **`Consumer<String>` (`void accept(String t)`)**
   - **Purpose:** Performs a side-effecting action on an input without returning a value.
   - **Usage:** `Consumer<String> printResult = System.out::println;`
   - Using a method reference to `System.out::println`, `printResult.accept(display)` handles output delivery independently of how the string was produced.

---

## 2. Stream Operations & Modern Java Features — Assignment 2
In `StudentStreamReportApp`, the `Stream` API processes the `List<Student>` declaratively through pipelines composed of a **source** (`students.stream()`), zero or more lazy **intermediate operations**, and a **terminal operation**:

### Stream Pipelines Used
- **Passed Student Count:**
  - `students.stream().filter(s -> s.marks() >= 50).count()`
  - `filter(...)` (intermediate) retains only elements matching the `Predicate`.
  - `count()` (terminal) reduces the filtered stream to a `long` total (`8`).
- **Highest and Average Marks:**
  - `students.stream().mapToInt(Student::marks).max().orElse(0)`
  - `students.stream().mapToInt(Student::marks).average().orElse(0.0)`
  - `mapToInt(Student::marks)` (intermediate) unboxes each `Student` into a primitive `IntStream` to avoid boxing overhead and unlock numeric reductions.
  - `max()` and `average()` (terminal) return `OptionalInt` and `OptionalDouble`, safely defaulted via `.orElse(...)` in case the collection is empty.
- **Formatted Grade Table:**
  - `students.stream().map(...).collect(Collectors.joining(System.lineSeparator()))`
  - `map(...)` (intermediate) transforms each `Student` into a formatted table row, and `collect(Collectors.joining(...))` (terminal) concatenates all rows into a single multi-line string.

### Supporting Modern Java Constructs
- **`Optional<Student>` (`findStudentById`):** Returning `Optional<Student>` via `.filter(...).findFirst()` makes the possible absence of a matching student explicit in the type system. Chaining `.map(...).orElse(...)` and `.ifPresentOrElse(...)` handles both existing (`106`, `110`) and missing (`999`, `404`) IDs without `NullPointerException`.
- **`switch` Expression (`mapMarkToGrade`):** Arrow syntax (`case 10, 9 -> "A+";`) eliminates fall-through bugs and directly returns a grade value.
- **Text Block (`""" ... """`) with `.formatted(...)`:** Preserves multi-line report layout cleanly without manual `\n` concatenation or string escaping.
