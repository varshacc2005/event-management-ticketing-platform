# Day 1: Java Platform Basics

## Objective
Understand the Java platform ecosystem (**JDK**, **JRE**, and **JVM**), JVM internal architecture, and the two-step compilation (`javac`) and execution (`java`) lifecycle through a live runtime inspection program.

## Concepts Covered
- **JDK (Java Development Kit):** Complete development toolkit containing `javac` (compiler), `javap` (disassembler), `javadoc`, and the JRE.
- **JRE (Java Runtime Environment):** Runtime libraries (Core APIs like `java.lang`, `java.util`) + JVM required to execute compiled bytecode.
- **JVM (Java Virtual Machine):** Platform-specific virtual machine providing *"Write Once, Run Anywhere"* via bytecode execution.
- **JVM Architecture:**
  1. **Class Loader Subsystem:** Loading (Bootstrap, Platform, Application class loaders), Linking (Verify, Prepare, Resolve), Initialization.
  2. **Runtime Data Areas:** Method Area, Heap, JVM Stacks, PC Registers, Native Method Stacks.
  3. **Execution Engine:** Interpreter, JIT (Just-In-Time) Compiler, Garbage Collector.
- **Compilation & Execution Flow:** `.java` source $\rightarrow$ `javac` $\rightarrow$ `.class` bytecode $\rightarrow$ `java` launcher $\rightarrow$ JVM execution.

## Files Included
- [`Task-1/PlatformInfoApp.java`](Task-1/PlatformInfoApp.java) — Inspects live Java version, JVM details, `ClassLoader` hierarchy, heap metrics, and CLI arguments.
- [`Task-1/CompilationFlowSimulator.java`](Task-1/CompilationFlowSimulator.java) — Helper class summarizing the `.java` to JVM execution stages.
- [`USAGE.md`](USAGE.md) — Exact `javac`, `java`, and `javap` commands.

## Implementation Overview
`PlatformInfoApp` queries `System.getProperty(...)`, `ClassLoader.getParent()`, and `Runtime.getRuntime()` to show real JVM environment values rather than static text, and delegates pipeline summary output to `CompilationFlowSimulator`.

## Expected Output
Prints detected JDK/JVM vendor & version, the three-tier classloader hierarchy (ending with `null` for the native Bootstrap loader), available processors and heap sizes in MB, the 5-step compilation/execution flow, and any CLI arguments supplied.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md) for full `javac`, `java`, and `javap` commands.
