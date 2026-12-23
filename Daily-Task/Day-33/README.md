# Day 33 — Integration Testing & Best Coding Practices

**Date:** 23.12.2026

## Topics Covered
1. **Integration Testing:**
   - `@SpringBootTest` & `@AutoConfigureMockMvc`
   - `MockMvc` for testing HTTP endpoints (`perform(get(...))`, `status().isOk()`, `jsonPath(...)`)
   - **Testcontainers basics:** `@Testcontainers`, `@Container` (e.g., `MySQLContainer`) for running real database containers in tests
2. **Best Coding Practices:**
   - Clean code fundamentals & separation of concerns
   - Meaningful naming & avoiding magic numbers/strings (use `static final` constants)
   - Defensive coding (null/bounds checks, `Objects.requireNonNull`, early returns)
   - Writing readable, testable code (constructor DI, small single-purpose methods)

## Files
- [EventControllerIntegrationTest.java](Task-1/src/test/java/com/training/day33/EventControllerIntegrationTest.java)
- [CleanCodeGuide.md](CleanCodeGuide.md)
