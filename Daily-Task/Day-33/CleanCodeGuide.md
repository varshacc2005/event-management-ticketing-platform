# Day 33 — Best Coding Practices

1. **Separation of Concerns:** Keep HTTP mapping in Controllers, business rules in Services, and DB queries in Repositories.
2. **Meaningful Naming:** Use `calculateDiscountedTotal()` instead of `calc()`.
3. **Avoid Magic Values:** Replace `if (size > 100)` with `private static final int MAX_PAGE_SIZE = 100;`.
4. **Defensive Coding:** Validate inputs early (`if (quantity <= 0) throw new IllegalArgumentException(...)`) and use `Math.max(0, page)` for pagination bounds.
5. **Testable Code:** Use constructor injection (`private final`) so dependencies can be easily mocked in JUnit/Mockito.
