# Assignment 10 — SOLID and Design Patterns

## 1. Single Responsibility Principle (SRP) Refactoring
- **Violation:** A monolithic `StudentRegistrationManager` that validates input, saves to the database, and sends confirmation emails has **3 reasons to change** (validation rules, DB schema, email provider).
- **Refactored Design:**
```text
StudentRegistrationService (orchestration + DIP)
  ├── StudentValidator       (validation only)
  ├── StudentRepository      (database access only)
  ├── EmailNotifier          (email sending only)
  └── PricingStrategy        (Strategy interface: RegularPricing / ScholarshipPricing)
```

## 2. Appropriate Use Cases for Key Patterns
- **Factory:** Creating different `NotificationSender` instances (`EMAIL`, `SMS`) based on config without exposing `new` logic.
- **Adapter:** Wrapping a legacy third-party payment SDK to match our `PaymentGateway` interface.
- **Repository:** Abstracting `JpaRepository<Student, Long>` database operations from business logic.
- **Builder:** Constructing complex immutable DTOs or `ResponseEntity` / `JwtBuilder` objects step-by-step.

## 3. Why Over-Engineering Hurts Maintainability
Introducing a design pattern without a real need adds unnecessary interfaces, extra indirection, and boilerplate files—making the codebase harder to read, debug, and onboard new developers.
