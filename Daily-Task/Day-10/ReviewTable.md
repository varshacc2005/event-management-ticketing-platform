# Day 10 — Code Review Table (Boilerplate Draft vs. Verified OOP Code)

> **Transparency Note:** `InitialDraftOrder.java` is a curated baseline draft illustrating common defects found in unreviewed boilerplate/autocomplete suggestions. Every correction in `OrderItem.java` and `ReviewedOrder.java` was manually designed, verified, compiled, and tested.

| # | Issue Identified in Initial Draft (`InitialDraftOrder`) | Manually Verified Correction (`ReviewedOrder` / `OrderItem`) | Why the Fix Is Important |
|---|---|---|---|
| 1 | `public` mutable fields (`orderId`, `customerEmail`, `totalAmount`) | Made all fields `private final` and exposed controlled read accessors | Enforces encapsulation and prevents external code from corrupting object state |
| 2 | Constructor accepts `null`/blank IDs, malformed emails, and negative totals (`-500.0`) | Added fail-fast validation throwing `IllegalArgumentException` in constructors | Prevents invalid domain objects from entering collections or business calculations |
| 3 | `getItemNames()` returns the internal mutable `ArrayList` directly | Constructor copies input (`new ArrayList<>(initialItems)`) and `getItems()` returns `List.copyOf(items)` | Blocks external callers from silently mutating internal collections |
| 4 | Stored `totalAmount` as `double` independent of items | Replaced with `BigDecimal` per `OrderItem` and derived `calculateTotal()` dynamically | Eliminates IEEE-754 floating-point rounding drift and keeps totals consistent with items |
| 5 | Missing `equals()` and `hashCode()` | Implemented `equals()` and `hashCode()` using business key (`orderId` / `sku`) | Ensures reliable behavior in `HashMap`, `HashSet`, and equality checks |
