# Assignment 4 — Maven, IDE, and Debugging

## 1. Assignment & Student Details
- **Assignment Number:** Assignment 4 — Maven, IDE, and Debugging
- **Student Name:** Varsha C
- **Email:** `varshachandran365@gmail.com`
- **Environment:** OpenJDK 17.0.20.1 (Eclipse Adoptium), Apache Maven 3.9.9, Windows 10

---

## 2. Problem Statement
1. Create a Maven Java project using the standard directory structure (`src/main/java`, `src/main/resources`, `src/test/java`, `pom.xml`).
2. Add at least one external dependency and explain why the project requires it.
3. Run the Maven `compile`, `test`, and `package` lifecycle phases and capture the output.
4. Write a program containing a logical defect, use IDE breakpoints and variable inspection to identify it, and document the correction.
5. Inspect a self-created stack trace and identify the exception type, likely source, and next debugging step.

---

## 3. Approach
- Build a **Student Grade Analyzer** (`com.student.analyzer:student-grade-analyzer:1.0.0`) following Maven's standard layout.
- Integrate **Apache Commons Lang 3 (`commons-lang3:3.14.0`)** for robust whitespace normalization, blank checks, and name capitalization, alongside **JUnit 5 (`junit-jupiter:5.10.2`)** in `test` scope for automated regression testing.
- Implement `GradeCalculator` with a documented logical defect fix (integer division truncation and wrong denominator when dropping the lowest score) and verify it via unit tests.
- Implement `StackTraceDemo` to generate a realistic `ArrayIndexOutOfBoundsException` stack trace and analyze its frames systematically.

---

## 4. Implementation & Standard Directory Structure

```text
assignment/assignment4/
├── README.md
├── test-output.txt
└── student-grade-analyzer/
    ├── .gitignore
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/student/analyzer/
        │   │   ├── App.java
        │   │   ├── GradeCalculator.java
        │   │   └── StackTraceDemo.java
        │   └── resources/
        │       └── application.properties
        └── test/
            └── java/com/student/analyzer/
                └── GradeCalculatorTest.java
```

### External Dependency Justification (`pom.xml`)
- **`org.apache.commons:commons-lang3:3.14.0` (`compile` scope):**
  Required by `GradeCalculator.formatStudentName()` for null-safe `StringUtils.isBlank()`, `StringUtils.normalizeSpace()` (collapsing irregular multi-spaces like `"   varsha   c  "`), and `StringUtils.capitalize()`. Using a battle-tested utility avoids duplicating custom regex/null-guard boilerplate and ensures consistent handling of edge-case string inputs at compile and runtime.
- **`org.junit.jupiter:junit-jupiter:5.10.2` (`test` scope):**
  Provides the JUnit 5 testing framework (`@Test`, `assertEquals`, `assertThrows`) executed by `maven-surefire-plugin` during `mvn test`, without packaging test libraries into the final production JAR.

---

## 5. Build, Test & Execution Evidence

Full captured output from `mvn -B compile`, `mvn -B test`, `mvn -B package`, and `App` execution is stored in [`test-output.txt`](test-output.txt).

### Summary of Verified Phases
- **`mvn compile`:** Compiled 3 main source files (`App.java`, `GradeCalculator.java`, `StackTraceDemo.java`) and copied `application.properties` to `target/classes` (`BUILD SUCCESS`).
- **`mvn test`:** Executed 6 JUnit 5 tests in `GradeCalculatorTest` (`Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` — `BUILD SUCCESS`).
- **`mvn package`:** Packaged `target/student-grade-analyzer-1.0.0.jar` with `Main-Class: com.student.analyzer.App` in `MANIFEST.MF` (`BUILD SUCCESS`).
- **Application Run (`App`):**
  ```text
  === Student Grade Analyzer (Assignment 4) ===
  Student       : Varsha C
  Scores        : [40, 82, 89]
  Adjusted Avg  : 85.50
  Result        : PASS
  ```

---

## 6. Debugging Report

### Part A — Logical Defect Investigation (Breakpoints & Variable Inspection)
- **Symptom:** For `scores = [40, 82, 89]`, dropping the lowest score (`40`) should yield `(82 + 89) / 2 = 85.50`, but the initial implementation returned `57.00`.
- **Buggy Code (Before):**
  ```java
  int adjustedTotal = total - lowest;
  int average = adjustedTotal / scores.size(); // Defect 1 & 2
  return average;
  ```
- **Breakpoint & Watch Inspection:**
  1. Placed a **line breakpoint** on `int average = adjustedTotal / scores.size();` inside `GradeCalculator.calculateAverageExcludingLowest`.
  2. Inspected **Variables** in the debugger:
     - `total = 211`, `lowest = 40`, `adjustedTotal = 171`, `scores.size() = 3`.
     - Evaluated **Watch** expressions: `adjustedTotal / scores.size()` evaluated to `57` (integer division), whereas `(double) adjustedTotal / (scores.size() - 1)` evaluated to `85.5`.
- **Root Causes Identified:**
  1. **Wrong Denominator:** Dividing by `scores.size()` (`3`) instead of `scores.size() - 1` (`2`) after dropping one score.
  2. **Integer Division Truncation:** Performing `int / int` discarded the `.5` fractional remainder before widening to `double`.
- **Documented Correction (`GradeCalculator.java`):**
  ```java
  int adjustedTotal = total - lowest;
  int remainingCount = scores.size() - 1;
  return (double) adjustedTotal / remainingCount;
  ```
  Verified with `GradeCalculatorTest.calculateAverageExcludingLowest_preservesDecimalsAndUsesRemainingCount` (`assertEquals(85.5, avg, 0.001)`).

### Part B — Stack Trace Inspection (`StackTraceDemo`)
Captured self-created stack trace:
```text
java.lang.ArrayIndexOutOfBoundsException: Index 0 out of bounds for length 0
	at java.base/java.util.ImmutableCollections$ListN.get(ImmutableCollections.java:680)
	at com.student.analyzer.StackTraceDemo.extractFirstElement(StackTraceDemo.java:33)
	at com.student.analyzer.StackTraceDemo.loadTopScore(StackTraceDemo.java:28)
	at com.student.analyzer.StackTraceDemo.captureSampleStackTrace(StackTraceDemo.java:18)
	at com.student.analyzer.App.main(App.java:26)
```
- **Exception Type:** `java.lang.ArrayIndexOutOfBoundsException` with message `Index 0 out of bounds for length 0`.
- **Likely Source:** `StackTraceDemo.extractFirstElement(StackTraceDemo.java:33)` (the first application frame below the `java.base` JDK frame), which calls `list.get(0)` on an empty immutable list passed from `loadTopScore(List.of())`.
- **Next Debugging Step:** Set a breakpoint at `StackTraceDemo.java:33` (or a conditional breakpoint `list.isEmpty()`), inspect `list.size()` in the **Variables** pane, and add a guard (`if (list == null || list.isEmpty())`) returning `OptionalInt.empty()` or throwing a descriptive `IllegalArgumentException` before indexing element `0`.

---

## 7. Learning Reflection
Working through Assignment 4 reinforced how Maven standardizes project layout, dependency scopes (`compile` vs. `test`), and reproducible build lifecycles (`compile` -> `test` -> `package`). Using IDE breakpoints and watch expressions proved essential for catching silent logical bugs—like integer division and off-by-one denominators—that neither the compiler nor runtime exceptions flag. Finally, reading stack traces by separating JDK frames from application frames makes pinpointing the exact failing line and next debugging step fast and systematic.
