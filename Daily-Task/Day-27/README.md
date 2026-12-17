# Day 27 — RESTful API Development

**Date:** 17.12.2026

## Topics Covered
1. **Controllers & Request Mapping:** `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`.
2. **Request / Response DTOs:** Separating API contracts (`EventRequest`, `EventResponse`) from internal entities.
3. **Path Variables & Query Parameters:** `@PathVariable` (`/api/events/{id}`) and `@RequestParam` (`/api/events?city=Bangalore&page=0`).
4. **Content Negotiation:** `produces` / `consumes` (`application/json`, `application/xml`) using `Accept` and `Content-Type` headers.

## Folder Structure
- `Task-1/` — `EventCatalogController.java` demonstrating DTOs, path variables, query params, and content negotiation
- `USAGE.md` — `curl` examples
