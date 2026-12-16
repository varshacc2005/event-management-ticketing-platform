# Day 26 — Usage Guide

## Run the Application
```powershell
cd Task-1
mvn spring-boot:run
```

## OpenAPI / Swagger UI
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI 3.0 JSON spec: `http://localhost:8080/v3/api-docs`

## Test Validation & Error Handling
```powershell
# Valid request (201 Created)
curl -i -X POST http://localhost:8080/api/events -H "Content-Type: application/json" -d '{"name":"Spring Summit","capacity":100,"organizerEmail":"org@example.com"}'

# Invalid request -> 400 Bad Request with ProblemDetail
curl -i -X POST http://localhost:8080/api/events -H "Content-Type: application/json" -d '{"name":"","capacity":0,"organizerEmail":"bad-email"}'

# Missing resource -> 404 Not Found with ProblemDetail
curl -i http://localhost:8080/api/events/999
```
