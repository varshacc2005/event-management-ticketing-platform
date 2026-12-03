# Day 4: Object-Oriented Programming (OOP) Concepts

## Objective
Demonstrate core OOP principles—classes, objects, constructors (`this` and `super`), encapsulation, access modifiers (`private`, `protected`, package-private, `public`), and multi-package project organization.

## Concepts Covered
- **Classes & Objects:** Modeling `Person`, `EventOrganizer`, and `VenueHall` domain entities.
- **Constructors & Chaining:** `this(...)` constructor delegation in `EventOrganizer` and `super(...)` parent initialization to `Person`.
- **Encapsulation:** `private` fields (`bookedSeats`, `internalId`, `organizationName`) guarded by validated setters and `reserveSeats(int)`.
- **Access Modifiers & Packages:** Separating models (`com.training.day4.model`) from the application driver (`com.training.day4.app`), demonstrating `protected` and package-private (`auditTag`, `internalStatusSummary()`) boundaries.

## Files Included
- [`Task-1/com/training/day4/model/Person.java`](Task-1/com/training/day4/model/Person.java) — Base entity with validation and `protected` fields.
- [`Task-1/com/training/day4/model/EventOrganizer.java`](Task-1/com/training/day4/model/EventOrganizer.java) — Subclass showing `this(...)`, `super(...)`, and method overriding.
- [`Task-1/com/training/day4/model/VenueHall.java`](Task-1/com/training/day4/model/VenueHall.java) — Encapsulated seat inventory with boundary checks.
- [`Task-1/com/training/day4/app/OopEncapsulationApp.java`](Task-1/com/training/day4/app/OopEncapsulationApp.java) — Cross-package driver verifying encapsulation guards.
- [`USAGE.md`](USAGE.md) — Compile and execution instructions.

## Implementation Overview
`OopEncapsulationApp` instantiates organizers using both overloaded constructors and exercises `VenueHall.reserveSeats(...)` with valid (`40`), negative (`-5`), and over-capacity (`80`) requests to prove invariants hold across package boundaries.

## Expected Output
Logs organizer event scheduling, shows `[ENCAPSULATION GUARD]` rejections for `-5` and `80` seats, prints `60` available seats, and displays formatted organizer profiles.

## Compilation and Execution Instructions
See [`USAGE.md`](USAGE.md).
