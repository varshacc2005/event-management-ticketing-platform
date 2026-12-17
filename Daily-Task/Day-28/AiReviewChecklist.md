# Day 28 — AI Code Review Checklist (REST & Validation)

| Issue in AI-Generated Code | Why It Violates REST / Best Practices | Fix |
|---|---|---|
| `@PostMapping("/createEvent")` | Verbs in URI instead of plural nouns | `@PostMapping("/api/events")` |
| Returning `@Entity` directly | Exposes internal DB fields (e.g., `password`) | Return a `Response` DTO |
| Missing `@Valid` on `@RequestBody` | Invalid payloads reach the service/DB | Add `@Valid` + Bean Validation annotations |
| `200 OK` on `POST` creation | Should indicate resource creation | Return `201 Created` with `Location` header |
| Missing `@Transactional` on multi-step writes | Partial updates if an error occurs mid-way | Annotate service method with `@Transactional` |
