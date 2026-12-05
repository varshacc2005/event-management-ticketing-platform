# Day 18 — Stack Trace Interpretation & Copilot Debugging Analysis

## 1. How to Read a Java Stack Trace
1. **Read Top-to-Bottom for the Symptom, Bottom-to-Top for the Root Cause:**
   - Line 1 shows the exception class and message.
   - If there is a `Caused by:` block, jump to the **last `Caused by:`** first—that is the original failure.
2. **Filter Library Frames vs. Application Frames:**
   - Frames under `java.base/...` show *where the JDK threw* (e.g., `ArrayList$Itr.checkForComodification`).
   - Your first application frame (`com.training.day18.*`) shows *which line of your code triggered it*.
3. **Provide High-Signal Context to Copilot:**
   - Include: (a) the full stack trace, (b) the failing method, (c) sample input values, and (d) what you expected to happen.
   - Never paste API keys, passwords, or sensitive customer data into AI prompts.

---

## 2. Side-by-Side Stack Trace & Fix Analysis

| # | Exception & Key Stack Frame | What Copilot / AI Highlights | Root Cause | Verified Fix (`FixedTicketCheckoutApp`) |
|---|---|---|---|---|
| 1 | `NullPointerException` at `BuggyTicketCheckoutApp.java:45` (`normalizePromoCode`) | Java 17 Helpful NPE message explicitly states `TicketHold.promoCode()` returned `null` before `.trim()` | `promoCode` is optional (`null` when no promo is applied), but code assumed non-null | Check `hold.promoCode() == null \|\| hold.promoCode().isBlank()` and return `"NONE"` |
| 2 | `ConcurrentModificationException` at `ArrayList$Itr.checkForComodification` <- `BuggyTicketCheckoutApp.java:59` (`purgeExpiredHolds`) | Enhanced `for-each` uses an internal `Iterator`; calling `holds.remove(hold)` mutates `modCount` directly | Modifying an `ArrayList` structurally while iterating over it with `for-each` | Replace loop removal with `holds.removeIf(TicketHold::expired)` (or `Iterator.remove()`) |
| 3 | `IllegalStateException` at `BuggyTicketCheckoutApp.java:76` **Caused by:** `NumberFormatException` at `BuggyTicketCheckoutApp.java:81` (`parseQuantity`) | Top exception is only a wrapper; `Caused by:` reveals `Integer.parseInt("two")` failed | Unvalidated user input `"two"` passed directly to `Integer.parseInt()` | Validate input format (`\\d+`) and positive quantity before parsing, returning a clear rejection message |

---

## 3. Verification Checklist After Applying an AI Fix
- [ ] Does the fix address the **root cause** rather than wrapping it in an empty `try/catch`?
- [ ] Are boundary inputs (`null`, empty/blank strings, `0`, negative values) handled explicitly?
- [ ] Does the code compile cleanly and pass execution on **OpenJDK 17**?
