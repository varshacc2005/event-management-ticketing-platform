# Day 25 — Usage Guide

## Run the Spring Boot REST Demo
```powershell
cd Task-1
mvn spring-boot:run
```

## Sample `curl` Requests
```powershell
# GET all events (200 OK)
curl -i http://localhost:8080/api/events

# POST create event (201 Created)
curl -i -X POST http://localhost:8080/api/events -H "Content-Type: application/json" -d '{"name":"Tech Summit","capacity":200}'

# PUT full replace (200 OK, idempotent)
curl -i -X PUT http://localhost:8080/api/events/1 -H "Content-Type: application/json" -d '{"name":"Tech Summit 2026","capacity":250}'

# PATCH partial update (200 OK)
curl -i -X PATCH http://localhost:8080/api/events/1 -H "Content-Type: application/json" -d '{"capacity":300}'

# DELETE event (204 No Content, idempotent)
curl -i -X DELETE http://localhost:8080/api/events/1
```
