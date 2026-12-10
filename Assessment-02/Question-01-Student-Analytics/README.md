# Question 1 – Student Performance Analytics and Management System

A Core Java 21 menu-driven console application for managing student academic records and generating analytics using modern Java features.

## Features
- Immutable `Student` record with `totalMarks()` and `percentage()`
- In-memory `StudentRepository` returning immutable `List.copyOf()` snapshots
- 10 preloaded sample students (`SampleData`)
- Stream-based analytics (`AnalyticsService`): `Predicate` filtering (>75%), `mapToDouble()` average, `max()` topper, `Comparator` ranking, and `Collectors.groupingBy()`
- `Optional`-based student search (`StudentService`)
- Asynchronous department-wise report generation using `CompletableFuture` (`ReportService`)
- JUnit 5 unit tests (`AnalyticsServiceTest`)

## How to Run
```bash
mvn test
mvn compile exec:java -Dexec.mainClass="com.assessment.student.Main"
```
