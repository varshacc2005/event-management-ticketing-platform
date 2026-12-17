# Day 28 — Spring Data JPA & AI Integration

**Date:** 17.12.2026

## Topics Covered
1. **Spring Data JPA:**
   - `JpaRepository` & derived query methods (`findByStatus`, `findByOrganiserId`)
   - Pagination & Sorting (`Pageable`, `Page<T>`, `Sort`)
   - Entity relationships (`@ManyToOne(fetch = FetchType.LAZY)`, `@OneToMany`)
   - `@Transactional` for atomic commit/rollback
   - Schema generation (`spring.jpa.hibernate.ddl-auto`)
2. **AI Integration (Copilot Code Review):**
   - Generating controllers, DTOs, and repository methods with AI
   - Reviewing AI output for REST design violations (verbs in URLs, wrong HTTP codes, exposing entities) and missing `@Valid` constraints

## Folder Structure
- `Task-1/` — `EventJpaRepository.java` & `EventTransactionalService.java`
- `AiReviewChecklist.md` — Common AI-generated REST/validation issues and fixes
- `USAGE.md` — Notes on running and reviewing
