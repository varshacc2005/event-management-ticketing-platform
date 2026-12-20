# Day 31 — AI Integration: Reviewing Copilot-Generated Security Code

**Date:** 20.12.2026

## Topics Covered
1. Reviewing Copilot/AI-generated `SecurityFilterChain` and JWT filters.
2. Identifying common AI security flaws:
   - Hardcoded JWT secrets in source code
   - `.anyRequest().permitAll()` leaving endpoints unprotected
   - Missing `SessionCreationPolicy.STATELESS`
   - Returning `NoOpPasswordEncoder` instead of `BCryptPasswordEncoder`
   - Missing token expiration or signature verification

## Files
- [SecurityReviewExercises.md](SecurityReviewExercises.md)
