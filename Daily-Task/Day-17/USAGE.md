# Day 17 — Usage Guide (Maven & IDE Debugging)

## Task 1: Maven Project Demo

### Option A — Using Maven (if installed)
```powershell
cd Daily-Task/Day-17/Task-1
mvn clean compile
mvn test
mvn package -Pprod
java -cp target/classes com.training.day17.MavenProjectDemoApp
```

### Option B — Using `javac` / `java` (OpenJDK 17)
From the repository root:
```powershell
New-Item -ItemType Directory -Force -Path Daily-Task/Day-17/Task-1/target/classes | Out-Null
Copy-Item Daily-Task/Day-17/Task-1/src/main/resources/application.properties Daily-Task/Day-17/Task-1/target/classes/
javac -d Daily-Task/Day-17/Task-1/target/classes Daily-Task/Day-17/Task-1/src/main/java/com/training/day17/MavenProjectDemoApp.java
java -cp Daily-Task/Day-17/Task-1/target/classes com.training.day17.MavenProjectDemoApp
```

---

## Task 2: IDE & Debugging Practice

### Run Normally
```powershell
javac -d Daily-Task/Day-17/Task-2/out Daily-Task/Day-17/Task-2/DebuggingWorkflowApp.java
java -cp Daily-Task/Day-17/Task-2/out com.training.day17.DebuggingWorkflowApp
```

### Debugging Walkthrough (IntelliJ IDEA / VS Code)
1. **Conditional Breakpoint:** Set a breakpoint on `double orderTotal = processOrder(order);` with condition `order.orderId() == 103 || order.unitPrice() < 0` to pause only on the invalid `Workshop Pass` order.
2. **Logpoint:** Add a logpoint on the same loop line: `"Processing order {order.orderId()} - {order.eventName()}"` to log without pausing.
3. **Step Into / Over / Out:** Pause on `processOrder(order)` for Order `#104`:
   - **Step Into** (`F7` / `F11`) to enter `processOrder` and then `calculateSubtotal`.
   - **Step Out** (`Shift+F8` / `Shift+F11`) to return to `processOrder`.
   - **Step Over** (`F8` / `F10`) to move line-by-line.
4. **Watch Variables & Call Stack:** Add `subtotal * 0.10` to **Watch** and inspect the **Call Stack** (`main` -> `processOrder` -> `applyDiscount`).
5. **Hot Code Replace:** While paused inside `applyDiscount`, change `0.10` to `0.15`, save/recompile (Build -> Recompile in IntelliJ, or auto-apply in VS Code), and observe the updated discount without restarting the JVM.
