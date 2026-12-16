# HCL Training Syllabus — Practical Guide (Modules 1, 2, 4, 5, 6)

> Note: Module 3 (Git) is intentionally excluded per training scope.

---

## Module 1: Core Java Fundamentals
- **JVM / JRE / JDK & Execution Flow**:
  - `.java` source -> `javac` compiles to `.class` bytecode -> **JVM** ClassLoader loads bytecode -> Bytecode Verifier -> Interpreter / JIT Compiler executes on OS.
  - **JDK** = compiler (`javac`) + tools + **JRE**; **JRE** = **JVM** + standard libraries (`java.base`, etc.).
- **Heap, Stack & Garbage Collection**:
  - **Stack**: stores method frames, local primitives, and object references (LIFO, thread-private).
  - **Heap**: stores objects (`new Event()`, `new Booking()`) shared across threads, managed by Garbage Collector (G1GC in Java 17) via reachability analysis from GC roots.
- **Code Examples**: See `CoreJavaDemo.java` and `HclModulesJavaTests.java`.

## Module 2: Modern Java (8–17)
- Implemented in production services (Streams, `Optional`, `LocalDateTime`, `record` DTOs, method references) and `ModernJavaDemo.java` (`Predicate`, `Function`, `Consumer`, `Supplier`, `Collectors.partitioningBy`, parallel streams, `Callable`/`Future`/`CompletableFuture`, `sealed` interfaces, `switch` expressions, pattern matching for `instanceof`, immutable collections, text blocks, `var`).

## Module 4: Build Tools (Maven) & IntelliJ IDEA Debugging
- **Maven Structure & Lifecycle**:
  - Standard layout: `src/main/java`, `src/main/resources`, `src/test/java`.
  - Lifecycle phases: `validate` -> `compile` -> `test` -> `package` -> `verify` -> `install`.
  - Profiles in `pom.xml`: `dev` (default) and `prod` (`.\mvnw.cmd clean package -Pprod`).
- **IntelliJ IDEA Debugging Walkthrough (Practical Exercises)**:
  1. **Line & Conditional Breakpoints**: Set a breakpoint in `BookingService.createBooking` on `if (category.getAvailableQuantity() < quantity)` with condition `quantity > 2`.
  2. **Step Over (`F8`), Step Into (`F7`), Step Out (`Shift+F8`)**: Step into `categoryRepository.findByIdForUpdate(categoryId)` to observe pessimistic locking, then Step Out back to `createBooking`.
  3. **Watches & Variable Inspection**: Add watch `category.getAvailableQuantity()` and `total` during loop iterations.
  4. **Call Stack**: Inspect the Frames pane from `DispatcherServlet` -> `JwtAuthenticationFilter` -> `BookingController` -> `BookingService`.
  5. **Logpoints**: Right-click a breakpoint in `PaymentService.simulatePayment` -> uncheck *Suspend* -> enable *Evaluate and log*: `"Simulating payment for booking " + bookingId`.
  6. **Hot Code Replace**: Modify a log/message string in a controller while running in Debug mode and press `Ctrl+F9` (Build Project) to reload without restarting.
  7. **Interpreting Stack Traces**: Read bottom-up for the root `Caused by:` line and locate the first `com.varsha.eventmanagementticketingplatform.*` frame.

## Module 5: SQL & Database
- **Normalization (1NF–3NF)**:
  - **1NF**: Atomic columns (no comma-separated ticket lists; `booking_items` separates line items).
  - **2NF**: Every non-key column depends on the whole primary key (`id` surrogate PKs on all tables).
  - **3NF**: No transitive dependencies (`bookings` stores `event_id` FK rather than duplicating event title/venue; `booking_items` stores `unit_price` as a historical snapshot at purchase time).
- **ACID & Isolation**:
  - `@Transactional` ensures atomicity and rollback on runtime exceptions.
  - MySQL `REPEATABLE_READ` + `PESSIMISTIC_WRITE` (`SELECT ... FOR UPDATE`) prevents lost updates and overselling.
- **SQL Script**: See `docs/sql/module5_sql_practice.sql` and `BookingRepository.findBookingAggregatesByOrganiserAndStatus`.

## Module 6: Spring Boot & REST API Development
- **IoC, Beans, Scopes & Lifecycle**: Demonstrated in `SpringLifecycleAndScopeDemo.java` (`@PostConstruct`, `@PreDestroy`, `singleton` vs `prototype`) and tested in `WorkflowIntegrationTest.java`.
- **Properties, YAML & Profiles**: `application.properties` + `application-dev.yml` (`dev` profile) + `application-local.properties` (secrets).
- **REST & Problem Details**: `GlobalExceptionHandler` provides structured `ApiErrorResponse` and RFC 7807 `ProblemDetail` (`ResourceNotFoundException`).
- **Swagger / OpenAPI 3.0**: Configured in `OpenApiConfig.java`, accessible at `/swagger-ui/index.html` and `/v3/api-docs`.
