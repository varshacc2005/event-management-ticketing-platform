# Day 24 — Usage Guide

## Task 1: Spring Core Concepts
```powershell
cd Task-1
mvn compile exec:java -Dexec.mainClass="com.training.day24.core.SpringCoreDemoApp"
```

## Task 2: Spring Boot Fundamentals
Run with default profile:
```powershell
cd Task-2
mvn spring-boot:run
```

Run with `dev` or `prod` profile:
```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
mvn spring-boot:run "-Dspring-boot.run.profiles=prod"
```
