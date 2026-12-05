# Day 18: AI Integration — Debugging Assistance & Interpreting Stack Traces

## Objective
Learn how to use AI coding assistants (such as GitHub Copilot) to accelerate root-cause analysis when debugging Java applications, how to read and interpret multi-frame JVM stack traces, and how to critically verify AI-suggested fixes before committing them.

## Concepts Covered
- **Anatomy of a Java Stack Trace:**
  - **Exception Type & Message:** Identifying the failure class and Java 17+ Helpful `NullPointerException` diagnostics.
  - **Call Stack Frames:** Distinguishing JDK/library frames (`java.base/...`) from your application frames (`com.training.day18.*`).
  - **Exception Chaining (`Caused by:`):** Locating the true root cause at the bottom of a wrapped exception chain rather than stopping at the top-level wrapper.
- **Using GitHub Copilot for Debugging Assistance:**
  - Crafting high-signal debugging prompts (full stack trace + failing method + sample input + expected behavior).
  - Using `/explain` to trace why an exception occurred (e.g., `ArrayList$Itr.checkForComodification`).
  - Using `/fix` or inline chat to generate candidate fixes, then validating edge cases (`null`, blank strings, negative numbers, concurrent mutation).
- **Critical Verification Discipline:**
  - Never apply an AI-generated patch blindly; reproduce the defect first, apply the minimal fix, and re-run to verify.

## Files Included
- [`Task-1/BuggyTicketCheckoutApp.java`](Task-1/BuggyTicketCheckoutApp.java) — Reproduces three realistic runtime bugs (`NullPointerException`, `ConcurrentModificationException`, and a chained `IllegalStateException` caused by `NumberFormatException`) and prints their full JVM stack traces.
- [`Task-2/FixedTicketCheckoutApp.java`](Task-2/FixedTicketCheckoutApp.java) — Verified, production-safe fixes for all three scenarios.
- [`StackTraceAnalysis.md`](StackTraceAnalysis.md) — Step-by-step stack trace breakdown, Copilot prompt templates, and side-by-side root cause/fix analysis.
- [`USAGE.md`](USAGE.md) — Commands to compile, run, and practice Copilot-assisted stack trace debugging.
