# Java Developer Training Portfolio (Days 1–20)

This folder contains structured, executable Java & SQL implementations and documentation for every syllabus topic from **Day 1 to Day 20** (verified on **OpenJDK 17** and **Python 3 / SQLite**).

> **Note:** Previous project-milestone logs remain preserved in [`../Daily task/`](../Daily%20task/).

## Syllabus Index

| Day | Topic | Main Implementation(s) | Documentation |
|---|---|---|---|
| **Day 1** | Java Platform Basics (JDK, JRE, JVM) | [`PlatformInfoApp.java`](Day-1/Task-1/PlatformInfoApp.java), [`CompilationFlowSimulator.java`](Day-1/Task-1/CompilationFlowSimulator.java) | [`README.md`](Day-1/README.md) · [`USAGE.md`](Day-1/USAGE.md) |
| **Day 2** | Language Fundamentals | [`TicketPricingCalculator.java`](Day-2/Task-1/TicketPricingCalculator.java) | [`README.md`](Day-2/README.md) · [`USAGE.md`](Day-2/USAGE.md) |
| **Day 3** | Control Flow | [`OrderDiscountEvaluator.java`](Day-3/Task-1/OrderDiscountEvaluator.java), [`SeatAllocationLoopDemo.java`](Day-3/Task-2/SeatAllocationLoopDemo.java) | [`README.md`](Day-3/README.md) · [`USAGE.md`](Day-3/USAGE.md) |
| **Day 4** | OOP Concepts & Packages | [`OopEncapsulationApp.java`](Day-4/Task-1/com/training/day4/app/OopEncapsulationApp.java) (+ `model` package) | [`README.md`](Day-4/README.md) · [`USAGE.md`](Day-4/USAGE.md) |
| **Day 5** | Inheritance & Polymorphism | [`PolymorphismDemoApp.java`](Day-5/Task-1/com/training/day5/PolymorphismDemoApp.java) (+ `AbstractEvent`, `Discountable`) | [`README.md`](Day-5/README.md) · [`USAGE.md`](Day-5/USAGE.md) |
| **Day 6** | Exception Handling | [`ExceptionHandlingApp.java`](Day-6/Task-1/ExceptionHandlingApp.java) (+ custom checked/unchecked exceptions) | [`README.md`](Day-6/README.md) · [`USAGE.md`](Day-6/USAGE.md) |
| **Day 7** | Collections Framework | [`EventCatalogCollectionsApp.java`](Day-7/Task-1/EventCatalogCollectionsApp.java), [`MapComparisonApp.java`](Day-7/Task-2/MapComparisonApp.java) | [`README.md`](Day-7/README.md) · [`USAGE.md`](Day-7/USAGE.md) |
| **Day 8** | Generics & Try-With-Resources | [`GenericsRepositoryApp.java`](Day-8/Task-1/GenericsRepositoryApp.java), [`TryWithResourcesApp.java`](Day-8/Task-2/TryWithResourcesApp.java) | [`README.md`](Day-8/README.md) · [`USAGE.md`](Day-8/USAGE.md) |
| **Day 9** | Memory Management | [`StackVsHeapDemo.java`](Day-9/Task-1/StackVsHeapDemo.java), [`MemoryLifecycleAndPitfallsApp.java`](Day-9/Task-1/MemoryLifecycleAndPitfallsApp.java) | [`README.md`](Day-9/README.md) · [`USAGE.md`](Day-9/USAGE.md) |
| **Day 10** | AI Integration & Code Review | [`OrderManagerApp.java`](Day-10/Task-1/OrderManagerApp.java), [`InitialDraftOrder.java`](Day-10/Task-1/InitialDraftOrder.java), [`ReviewedOrder.java`](Day-10/Task-1/ReviewedOrder.java) | [`README.md`](Day-10/README.md) · [`ReviewTable.md`](Day-10/ReviewTable.md) · [`USAGE.md`](Day-10/USAGE.md) |
| **Day 11** | Assessment 1 — Core Java Checkpoint | [`StudentService.java`](Day-11/Task-1/StudentService.java), [`SpecificStudent.java`](Day-11/Task-1/SpecificStudent.java), [`VagueStudent.java`](Day-11/Task-1/VagueStudent.java) | [`README.md`](Day-11/README.md) · [`ReviewTable.md`](Day-11/ReviewTable.md) · [`USAGE.md`](Day-11/USAGE.md) |
| **Day 12** | Functional Programming & Streams API | [`ProductFilterEngine.java`](Day-12/Task-1/ProductFilterEngine.java), [`Product.java`](Day-12/Task-1/Product.java) | [`README.md`](Day-12/README.md) · [`USAGE.md`](Day-12/USAGE.md) |
| **Day 13** | `Optional` & `java.time` API | [`OptionalPatternsApp.java`](Day-13/Task-1/OptionalPatternsApp.java), [`EventSchedulerTimeApp.java`](Day-13/Task-2/EventSchedulerTimeApp.java) | [`README.md`](Day-13/README.md) · [`USAGE.md`](Day-13/USAGE.md) |
| **Day 14** | Concurrency & Modern Java (JDK 17+) | [`AsyncTicketBookingApp.java`](Day-14/Task-1/AsyncTicketBookingApp.java), [`ModernJavaFeaturesApp.java`](Day-14/Task-2/ModernJavaFeaturesApp.java) | [`README.md`](Day-14/README.md) · [`USAGE.md`](Day-14/USAGE.md) |
| **Day 15** | Immutable Collections, String APIs & Review | [`ImmutableAndStringApisApp.java`](Day-15/Task-1/ImmutableAndStringApisApp.java), [`StreamPipelineReviewApp.java`](Day-15/Task-2/StreamPipelineReviewApp.java) | [`README.md`](Day-15/README.md) · [`ReviewTable.md`](Day-15/ReviewTable.md) · [`USAGE.md`](Day-15/USAGE.md) |
| **Day 16** | Version Control — Git | [`git-fundamentals-demo.ps1`](Day-16/Task-1/git-fundamentals-demo.ps1), [`git-branch-merge-rebase-demo.ps1`](Day-16/Task-2/git-branch-merge-rebase-demo.ps1) | [`README.md`](Day-16/README.md) · [`USAGE.md`](Day-16/USAGE.md) |
| **Day 17** | Maven & IDE Debugging | [`pom.xml`](Day-17/Task-1/pom.xml), [`MavenProjectDemoApp.java`](Day-17/Task-1/src/main/java/com/training/day17/MavenProjectDemoApp.java), [`DebuggingWorkflowApp.java`](Day-17/Task-2/DebuggingWorkflowApp.java) | [`README.md`](Day-17/README.md) · [`USAGE.md`](Day-17/USAGE.md) |
| **Day 18** | AI Debugging & Stack Traces | [`BuggyTicketCheckoutApp.java`](Day-18/Task-1/BuggyTicketCheckoutApp.java), [`FixedTicketCheckoutApp.java`](Day-18/Task-2/FixedTicketCheckoutApp.java) | [`README.md`](Day-18/README.md) · [`StackTraceAnalysis.md`](Day-18/StackTraceAnalysis.md) · [`USAGE.md`](Day-18/USAGE.md) |
| **Day 19** | Relational DB Concepts & CRUD Operations | [`schema_and_normalization.sql`](Day-19/Task-1/schema_and_normalization.sql), [`crud_operations.sql`](Day-19/Task-2/crud_operations.sql), [`run_day19_sql.py`](Day-19/run_day19_sql.py) | [`README.md`](Day-19/README.md) · [`NormalizationGuide.md`](Day-19/NormalizationGuide.md) · [`USAGE.md`](Day-19/USAGE.md) |
| **Day 20** | Joins, Aggregations, Views, Indexing & Constraints | [`joins_and_aggregations.sql`](Day-20/Task-1/joins_and_aggregations.sql), [`views_indexing_constraints.sql`](Day-20/Task-2/views_indexing_constraints.sql), [`run_day20_sql.py`](Day-20/run_day20_sql.py) | [`README.md`](Day-20/README.md) · [`IndexingAndConstraintsGuide.md`](Day-20/IndexingAndConstraintsGuide.md) · [`USAGE.md`](Day-20/USAGE.md) |
