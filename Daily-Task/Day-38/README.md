# Day 38 — SOLID Principles & Key Design Patterns

**Date:** 30.12.2026

## 1. SOLID Principles (Java / Spring)
- **S — Single Responsibility:** `EventController` handles HTTP, `EventService` handles business logic, `EventRepository` handles DB access.
- **O — Open/Closed:** Add new `DiscountStrategy` implementations without modifying `PricingService`.
- **L — Liskov Substitution:** Any `NotificationSender` (`EmailSender`, `SmsSender`) can replace the interface without breaking callers.
- **I — Interface Segregation:** Split `UserDetailsService` / `PasswordEncoder` into focused interfaces instead of one giant interface.
- **D — Dependency Inversion:** `EventController` depends on `EventService` abstraction via constructor injection.

## 2. Key Design Patterns in Spring
| Pattern | When to Use | Spring Example |
|---|---|---|
| **Repository** | Abstract database CRUD & queries | `JpaRepository<Event, Long>` |
| **Factory** | Create objects without exposing instantiation logic | `BeanFactory` / `PasswordEncoderFactories` |
| **Singleton** | One shared stateless instance per container | Default `@Service` / `@Repository` bean scope |
| **Adapter** | Bridge incompatible interfaces | `UserDetails` / `HandlerAdapter` |
| **Strategy** | Swap algorithms at runtime | `DiscountStrategy` map injected by Spring |
| **Builder** | Construct complex objects step-by-step | `Jwts.builder()...compact()` / `ResponseEntity.ok()...` |

## Files
- [DesignPatternsDemo.java](Task-1/src/main/java/com/training/day38/DesignPatternsDemo.java)
