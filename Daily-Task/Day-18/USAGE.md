# Day 18 — Usage Guide (AI Debugging & Stack Trace Interpretation)

## Task 1: Generate Real JVM Stack Traces
From the repository root:
```powershell
javac -d Daily-Task/Day-18/Task-1/out Daily-Task/Day-18/Task-1/BuggyTicketCheckoutApp.java
java -cp Daily-Task/Day-18/Task-1/out com.training.day18.BuggyTicketCheckoutApp
```

## Task 2: Run the Verified Fixes
From the repository root:
```powershell
javac -d Daily-Task/Day-18/Task-2/out Daily-Task/Day-18/Task-2/FixedTicketCheckoutApp.java
java -cp Daily-Task/Day-18/Task-2/out com.training.day18.FixedTicketCheckoutApp
```

---

## Copilot Debugging Walkthrough (VS Code / IntelliJ IDEA)
1. **Run `BuggyTicketCheckoutApp`** and copy one of the three stack traces from the terminal.
2. **Open Copilot Chat** and paste the stack trace with context:
   - *Prompt Example:*
     > "Explain the root cause of this Java 17 stack trace in `BuggyTicketCheckoutApp.java` and suggest a safe fix without swallowing the error."
3. **Inspect Application Frames First:**
   - In Scenario 2 (`ConcurrentModificationException`), skip the `java.base/java.util.ArrayList$Itr` frames and look at `BuggyTicketCheckoutApp.purgeExpiredHolds(BuggyTicketCheckoutApp.java:59)`.
   - In Scenario 3, scroll down to the `Caused by:` section (`NumberFormatException` at `BuggyTicketCheckoutApp.java:81`) instead of only reading the top `IllegalStateException`.
4. **Verify the AI Suggestion:**
   - Compare Copilot's suggested fix against [`Task-2/FixedTicketCheckoutApp.java`](Task-2/FixedTicketCheckoutApp.java).
   - Confirm edge cases (`null`, blank strings, non-numeric quantities, empty lists) are handled and re-run `FixedTicketCheckoutApp` to verify clean execution.
