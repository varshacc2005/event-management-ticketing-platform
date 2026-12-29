# Assignment 9 — Logging and Monitoring

## 1. Log Levels Used
- **`INFO`**: Application startup, normal request flow.
- **`WARN`**: Client/validation failures (e.g., invalid input, missing fields).
- **`ERROR`**: Unexpected service/database failures.

## 2. Sample Sanitized Log Extract (with Correlation ID)
```text
2026-12-29T14:50:10.120+05:30  INFO [correlationId=7f3a9c12] c.v.a.OrderLoggingController : Application startup completed
2026-12-29T14:50:15.340+05:30  INFO [correlationId=9b21e401] c.v.a.OrderLoggingController : Processing order request orderId=ORD-101
2026-12-29T14:50:18.512+05:30  WARN [correlationId=4c88d119] c.v.a.OrderLoggingController : Validation failed for orderId=ORD-102: quantity must be positive
2026-12-29T14:50:22.890+05:30 ERROR [correlationId=1a55f702] c.v.a.OrderLoggingController : Service failure while processing orderId=ORD-103: Downstream timeout
```
*(No passwords, JWT tokens, or unnecessary personal information are logged.)*

## 3. Production Monitoring Checklist
- **Availability:** Health check endpoint (`/actuator/health`) returning `200 UP`; uptime alerts configured.
- **Latency:** Track p50/p95/p99 response times; alert when p95 exceeds SLA threshold (e.g., > 500 ms).
- **Errors:** Monitor HTTP `4xx` spikes and any `5xx` errors; alert on `5xx` rate > 1%.
- **Resource Use:** Monitor JVM heap/GC pauses, CPU %, disk space, and DB connection pool (`HikariPool`) saturation.
