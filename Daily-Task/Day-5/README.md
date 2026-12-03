# Day 5: Inheritance and Polymorphism

## Objective
Demonstrate Java inheritance hierarchies, abstract classes, interface contracts, runtime polymorphism (method overriding), and compile-time polymorphism (method overloading).

## Concepts Covered
- **Interfaces (`Discountable`):** Defines discount behavior (`calculateDiscountRate`) and a `default` helper (`applyDiscount`).
- **Abstract Classes (`AbstractEvent`):** Shares `eventId`, `title`, and `basePrice` while enforcing `getEventCategory()` and `calculateTicketPrice(String)` in subclasses.
- **Inheritance Hierarchy:** `Discountable` $\leftarrow$ `AbstractEvent` $\leftarrow$ `ConcertEvent` & `WorkshopEvent`.
- **Method Overriding:** Subclasses provide specialized pricing and category labels invoked dynamically through `AbstractEvent` references.
- **Method Overloading:** `ConcertEvent.calculateTicketPrice(String, boolean)` and `WorkshopEvent.calculateTicketPrice(String, double)` extend behavior with different parameter lists.

## Files Included
- [`Task-1/com/training/day5/Discountable.java`](Task-1/com/training/day5/Discountable.java)
- [`Task-1/com/training/day5/AbstractEvent.java`](Task-1/com/training/day5/AbstractEvent.java)
- [`Task-1/com/training/day5/ConcertEvent.java`](Task-1/com/training/day5/ConcertEvent.java)
- [`Task-1/com/training/day5/WorkshopEvent.java`](Task-1/com/training/day5/WorkshopEvent.java)
- [`Task-1/com/training/day5/PolymorphismDemoApp.java`](Task-1/com/training/day5/PolymorphismDemoApp.java)
- [`USAGE.md`](USAGE.md)

## Implementation Overview
`PolymorphismDemoApp` stores `ConcertEvent` and `WorkshopEvent` in a polymorphic `List<AbstractEvent>`, calls overridden pricing and discount methods via base/interface references, and exercises overloaded methods on each concrete type.

## Expected Output
Displays dynamic category details, overridden tier prices, 4-ticket group totals via `Discountable`, and overloaded backstage/student-discount pricing.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
