# Day 34 — Coding Standards & Code Coverage (JaCoCo)

**Date:** 24.12.2026

## Topics Covered
1. **Java Coding Standards:**
   - Naming conventions (`PascalCase` classes, `camelCase` methods/fields, `UPPER_SNAKE_CASE` constants, lowercase packages)
   - Feature-based folder structure (`controller/`, `service/`, `repository/`, `entity/`, `dto/`, `exception/`)
   - Consistent exception handling (`@RestControllerAdvice` + `ProblemDetail`)
   - Logging practices (SLF4J `Logger` instead of `System.out.println`, never log passwords/tokens)
2. **Code Coverage (JaCoCo):**
   - Setting up `jacoco-maven-plugin` in `pom.xml`
   - Interpreting metrics: Instruction, Line, and Branch coverage
   - Coverage vs Quality (high coverage ≠ bug-free; meaningful assertions matter)

## Files
- [CodingStandardsGuide.md](CodingStandardsGuide.md)
- [pom.xml](Task-1/pom.xml) (JaCoCo Maven plugin setup)
