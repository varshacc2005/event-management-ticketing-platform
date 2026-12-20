# Day 30 — JWT Authentication

**Date:** 20.12.2026

## Topics Covered
1. **JWT Token Structure:** `Header.Payload.Signature` (Base64Url-encoded JSON + HMAC-SHA256 signature).
2. **Login Flow:** `POST /api/auth/login` → validate credentials → issue signed JWT.
3. **Token Validation:** Verify signature, expiration (`exp`), and extract `sub` (username) and `roles`.
4. **Stateless Auth:** No `HttpSession` on server; every request carries `Authorization: Bearer <token>`.
5. **Refresh Tokens:** Short-lived access tokens (e.g., 15m) + longer-lived refresh tokens stored securely with rotation/revocation.

## Files
- [JwtService.java](Task-1/src/main/java/com/training/day30/JwtService.java)
