# Day 37 — Structured Logging & Monitoring Awareness

**Date:** 29.12.2026

## Topics Covered
1. **Structured Logging (SLF4J + Logback):**
   - **Log Levels:** `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`
   - **Appenders:** `ConsoleAppender` (stdout) and `RollingFileAppender` (rotated log files)
   - **What to log:** Request IDs (`correlationId`), key business events, latencies, error stack traces
   - **What NOT to log:** Passwords, JWT tokens, API keys, credit cards, unnecessary PII
2. **Monitoring Awareness (Spring Boot Actuator):**
   - Health endpoint: `GET /actuator/health` (`UP` / `DOWN`)
   - Metrics endpoint: `GET /actuator/metrics`
   - Production metrics that matter: Availability, Latency (p95/p99), Error rate (`5xx`), JVM Heap/GC, DB connection pool (`HikariPool`)

## Files
- [logback-spring.xml](Task-1/src/main/resources/logback-spring.xml) — Logback configuration with Console & RollingFile appenders
