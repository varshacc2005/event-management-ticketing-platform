# Day 17: Maven & IDE Debugging Fundamentals

## Objective
Understand Apache Maven's standard project layout, POM configuration, dependency management, build lifecycle, and environment profiles, alongside practical IDE debugging workflows.

## Concepts Covered
- **Maven (`Task-1`):**
  - **Project Structure:** Standard layout (`src/main/java`, `src/main/resources`, `src/test/java`, `target/`).
  - **POM (`pom.xml`):** Project coordinates (`groupId`, `artifactId`, `version`, `packaging`), `<properties>`, and `<build>` plugins (`maven-compiler-plugin`, `maven-surefire-plugin`).
  - **Dependencies & Scopes:** `compile` (default, available everywhere) vs `test` (e.g., JUnit 5, only for test compilation/execution).
  - **Lifecycle Phases:** `clean`, `validate`, `compile`, `test`, `package`, `verify`, `install`, `deploy`.
  - **Profiles:** `<profiles>` (`dev` active by default, `prod` activated via `-Pprod`).
- **IDE & Debugging (`Task-2`):**
  - **Breakpoints:** Line breakpoints, **Conditional Breakpoints** (pause only when an expression evaluates to `true`, e.g., `order.unitPrice() < 0`), and **Logpoints** (print trace messages without suspending execution).
  - **Stepping Controls:** **Step Over** (next line in current frame), **Step Into** (enter called method), and **Step Out** (finish current method and return to caller).
  - **State Inspection:** **Watch Variables** (evaluate expressions live) and **Call Stack** (inspect frames from `main` -> `processOrder` -> `calculateSubtotal`).
  - **Hot Code Replace (HCR):** Modify method body logic (e.g., `discountRate`) while debugging and reload bytecode into the running JVM without restarting.

## Files Included
- [`Task-1/pom.xml`](Task-1/pom.xml) — Maven POM with GAV coordinates, properties, dependencies, plugins, and `dev`/`prod` profiles.
- [`Task-1/src/main/java/com/training/day17/MavenProjectDemoApp.java`](Task-1/src/main/java/com/training/day17/MavenProjectDemoApp.java) — Loads `application.properties` and prints Maven lifecycle phases.
- [`Task-1/src/main/resources/application.properties`](Task-1/src/main/resources/application.properties) — Sample resource file on the classpath.
- [`Task-2/DebuggingWorkflowApp.java`](Task-2/DebuggingWorkflowApp.java) — Practice app for breakpoints, conditional breakpoints, logpoints, stepping, watches, call stack, and hot code replace.
- [`USAGE.md`](USAGE.md) — Commands and step-by-step IDE debugging walkthrough.
