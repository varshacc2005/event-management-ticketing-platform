# Assignment 7 — Spring Security and JWT

## 1. Login-to-Protected-Request Flow
```text
1. Client ──► POST /api/auth/login (test credentials)
2. AuthController ──► AuthenticationManager ──► UserDetailsService + BCryptPasswordEncoder
3. Validated ──► JwtUtil generates signed JWT (sub, role, iat, exp)
4. Client ◄── 200 OK { "token": "<JWT>" }

5. Client ──► GET /api/admin/dashboard (Header: Authorization: Bearer <JWT>)
6. JwtAuthFilter ──► Validates signature & expiry ──► Sets SecurityContextHolder
7. FilterSecurityInterceptor ──► Checks role == ADMIN
8. AdminController ◄── 200 OK (or 401/403 if invalid/unauthorized)
```

## 2. Endpoints Configured
- **Public:** `POST /api/auth/login` (`permitAll()`)
- **Protected (`STUDENT` or `ADMIN`):** `GET /api/student/profile` (`hasAnyRole("STUDENT", "ADMIN")`)
- **Protected (`ADMIN` only):** `GET /api/admin/dashboard` (`hasRole("ADMIN")`)

## 3. Token Expiry, Signature Validation & Refresh-Token Risks
- **Token Expiry (`exp`):** Limits the window of exposure if an access token is leaked (typically 15–60 minutes).
- **Signature Validation:** Verifies the HMAC/RSA signature using the server's secret key so attackers cannot tamper with `sub` or `role` claims.
- **Refresh-Token Risks:** Long-lived refresh tokens can be abused if stolen. Mitigations: store hashed refresh tokens in DB, rotate on every use, and revoke on logout/compromise.

## 4. Sample Security Configuration Review (5 Weaknesses)
1. **Hardcoded JWT secret** in code → **Fix:** Externalize via `${JWT_SECRET}` environment variable.
2. **`.anyRequest().permitAll()`** → **Fix:** Default-deny with `.anyRequest().authenticated()`.
3. **`NoOpPasswordEncoder`** → **Fix:** Use `BCryptPasswordEncoder`.
4. **Missing `SessionCreationPolicy.STATELESS`** → **Fix:** Enforce stateless sessions for JWT APIs.
5. **No role checks on admin routes** → **Fix:** Add `.requestMatchers("/api/admin/**").hasRole("ADMIN")`.

## 5. Endpoint Test Evidence (Test Credentials Only)
```powershell
# 1. Login as test student (student@test.com / TestPass123!)
curl -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"student@test.com","password":"TestPass123!"}'
# -> 200 OK { "token": "<JWT>" }

# 2. Access student endpoint with STUDENT token
curl -i http://localhost:8080/api/student/profile -H "Authorization: Bearer <JWT>"
# -> 200 OK

# 3. Access admin endpoint with STUDENT token
curl -i http://localhost:8080/api/admin/dashboard -H "Authorization: Bearer <JWT>"
# -> 403 Forbidden
```
