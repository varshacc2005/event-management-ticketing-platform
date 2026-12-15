# Day 25 — REST Design Principles

**Date:** 15.12.2026

## Topics Covered
1. **HTTP Methods Semantics:** `GET` (retrieve), `POST` (create), `PUT` (full replace), `PATCH` (partial update), `DELETE` (remove).
2. **HTTP Status Codes:**
   - `2xx` Success: `200 OK`, `201 Created`, `204 No Content`
   - `4xx` Client Error: `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`, `409 Conflict`
   - `5xx` Server Error: `500 Internal Server Error`, `503 Service Unavailable`
3. **Resource Naming Conventions:** Plural nouns (`/api/events`, `/api/events/{id}`), lowercase, hyphens, no verbs in URIs.
4. **Idempotency:** `GET`, `PUT`, `DELETE` are idempotent; `POST` (and typically `PATCH`) are non-idempotent.
5. **Statelessness:** Each request contains all information needed to process it; no server-side session state.

## Folder Structure
- `Task-1/` — Spring Boot REST API demonstrating HTTP methods, status codes, resource naming, and idempotency
- `USAGE.md` — Build and curl test commands
