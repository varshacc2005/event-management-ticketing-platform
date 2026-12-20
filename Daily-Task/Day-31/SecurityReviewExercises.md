# Day 31 — AI Security Review Exercises

| # | AI-Generated Flaw | Risk | Fix |
|---|---|---|---|
| 1 | `private String secret = "mysecret123";` | Hardcoded weak secret in Git | Load 256-bit secret from `${JWT_SECRET}` env var |
| 2 | `.anyRequest().permitAll()` | Unauthenticated access to all APIs | Use `.anyRequest().authenticated()` |
| 3 | `NoOpPasswordEncoder.getInstance()` | Plaintext passwords in DB | Use `new BCryptPasswordEncoder()` |
| 4 | Missing `SessionCreationPolicy.STATELESS` | Server creates `HttpSession` (defeats JWT) | Set `SessionCreationPolicy.STATELESS` |
| 5 | `Jwts.parser().parseClaimsJwt(token)` | Accepts unsigned (`alg: none`) tokens | Use `.verifyWith(key).parseSignedClaims(token)` |
