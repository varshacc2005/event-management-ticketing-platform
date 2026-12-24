# Day 34 — Java Coding Standards & Logging Guide

## 1. Naming Standards
- **Classes / Interfaces / Enums / Records:** `PascalCase` (e.g., `EventController`, `BookingService`)
- **Methods / Variables:** `camelCase` (e.g., `createBooking`, `availableSeats`)
- **Constants:** `UPPER_SNAKE_CASE` (e.g., `MAX_PAGE_SIZE`)
- **Packages:** lowercase (e.g., `com.varsha.eventmanagementticketingplatform.event`)

## 2. Logging Practices (SLF4J)
- Use `private static final Logger log = LoggerFactory.getLogger(MyClass.class);`
- Use parameterized logging: `log.info("Booking created with id={}", bookingId);`
- **Never** log passwords, JWT tokens, or PII.
- Avoid `System.out.println` in production code.

## 3. JaCoCo Coverage Metrics
- **Instruction Coverage:** % of Java bytecode instructions executed.
- **Branch Coverage:** % of `if/else` and `switch` branches executed (most important for logic).
- **Line Coverage:** % of source lines executed.
- **Coverage vs Quality:** Aim for meaningful assertions on edge cases, not just 100% line coverage without assertions.
