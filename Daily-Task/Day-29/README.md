# Day 29 — Authentication & Authorization (Spring Security)

**Date:** 20.12.2026

## Topics Covered
1. **Authentication vs Authorization:** Verifying *who you are* (401 Unauthorized) vs *what you can access* (403 Forbidden).
2. **Spring Security Filter Chain:** `SecurityFilterChain` bean, `UsernamePasswordAuthenticationFilter`, `OncePerRequestFilter`.
3. **Security Configuration:** `HttpSecurity` with stateless session management (`SessionCreationPolicy.STATELESS`), `BCryptPasswordEncoder`, and `@EnableMethodSecurity`.

## Files
- [SecurityConfig.java](Task-1/src/main/java/com/training/day29/SecurityConfig.java)
