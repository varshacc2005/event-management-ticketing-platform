# Event Management & Ticketing Platform

A backend REST API platform built with **Java 17**, **Spring Boot 4.0.10**, **Spring Security (JWT)**, **Spring Data JPA / Hibernate**, and **MySQL 8** for managing events, ticket categories, bookings, simulated payments, QR-payload tickets, volunteer check-ins, attendee feedback, and organiser analytics.

## Features

- **Authentication & RBAC**: JWT-based stateless authentication with BCrypt password hashing and four roles (`ADMIN`, `ORGANISER`, `ATTENDEE`, `VOLUNTEER`). Public registration always assigns `ATTENDEE`; only `ADMIN` can assign privileged roles.
- **Event Lifecycle**: Create, edit, view, approve/reject (`ADMIN`), publish, cancel, and complete events with enforced status transitions (`PENDING` -> `APPROVED` -> `PUBLISHED` -> `COMPLETED` / `CANCELLED`).
- **Ticket Categories**: Organiser-managed ticket categories per event with pricing, total/available inventory tracking, and cross-event validation.
- **Bookings**: Pessimistic locking (`PESSIMISTIC_WRITE`) on ticket categories to prevent overselling, server-side price calculation from DB values, 15-minute booking expiry, and paginated booking history.
- **Simulated Payments**: Transactional simulated payment (`SUCCESS` / `FAILED`). Success confirms the booking and generates tickets; failure cancels the booking and restores reserved inventory. Duplicate and expired payments are rejected.
- **Tickets & Check-In**: Unique `TKT-...` codes and QR payloads, read-only ticket verification, and single-use check-in restricted to `ADMIN`, event-owner `ORGANISER`, or assigned `VOLUNTEER`.
- **Volunteer Assignments**: Organisers can assign volunteers to their own events and view assignments.
- **Feedback**: Confirmed attendees can submit 1–5 star ratings and comments once per completed event.
- **Organiser Analytics**: Per-event and summary metrics (total events, total/confirmed bookings, revenue, average rating, feedback count).
- **OpenAPI / Swagger UI**: Interactive API documentation with JWT Bearer authentication support.

## Technology Stack

- Java 17
- Spring Boot 4.0.10 (`spring-boot-starter-webmvc`, `data-jpa`, `security`, `validation`)
- JJWT 0.12.6
- SpringDoc OpenAPI Starter WebMVC UI 3.0.3
- MySQL 8 (`mysql-connector-j`)
- Maven 3.9.9 (via `./mvnw`)
- JUnit 5 & Mockito

## Package Structure

```text
com.varsha.eventmanagementticketingplatform
├── analytics/   # Organiser analytics controller, DTOs, service
├── auth/        # Registration, login, auth DTOs
├── booking/     # Booking & BookingItem entities, repositories, services, controller
├── checkin/     # CheckIn & VolunteerAssignment entities, repositories, services, controllers
├── config/      # OpenAPI & Spring Security configuration
├── event/       # Event entity, status, repository, service, controller
├── exception/   # GlobalExceptionHandler & ApiErrorResponse
├── feedback/    # Feedback entity, repository, service, controller
├── payment/     # Simulated Payment entity, repository, service, controller
├── security/    # JwtService, JwtAuthenticationFilter, CustomUserDetailsService
├── ticket/      # Ticket & TicketCategory entities, repositories, services, controllers
└── user/        # User entity, Role enum, UserRepository, UserService, AdminUserController
```

## Database Setup

1. Ensure MySQL 8 is running on `localhost:3306`.
2. Create the database:
   ```sql
   CREATE DATABASE IF NOT EXISTS event_management_db;
   ```
3. Tables and indexes are managed automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

## Application Configuration

Secrets are kept out of Git-tracked `application.properties`. Provide them via environment variables or an untracked `src/main/resources/application-local.properties` file:

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
app.jwt.secret=YOUR_BASE64_ENCODED_256_BIT_SECRET
```

Supported environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `JWT_EXPIRATION`, `JPA_SHOW_SQL`.

## Running the Application

```bash
./mvnw.cmd spring-boot:run
```

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## Authentication & Roles

- **Public endpoints**: `/api/auth/register`, `/api/auth/login`, `/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**`.
- **Protected endpoints**: Require `Authorization: Bearer <token>`.
- **Roles**:
  - `ADMIN`: Approves/rejects events, manages user roles (`/api/admin/users/**`), can verify tickets and cancel/complete events.
  - `ORGANISER`: Creates/edits/publishes/cancels/completes own events, manages ticket categories, assigns volunteers, views own analytics.
  - `ATTENDEE`: Books tickets for published events, simulates payments, views own tickets/bookings/payments, submits feedback for completed events.
  - `VOLUNTEER`: Views assigned events and verifies/checks in tickets for assigned events only.

## API Endpoint Summary

| Domain | Method & Path | Description |
| :--- | :--- | :--- |
| Auth | `POST /api/auth/register` | Register new `ATTENDEE` |
| Auth | `POST /api/auth/login` | Authenticate and receive JWT |
| Admin | `GET /api/admin/users` | Paginated user list (`ADMIN`) |
| Admin | `PATCH /api/admin/users/{userId}/role` | Update user role (`ADMIN`) |
| Events | `POST /api/events` | Create event (`ORGANISER`) |
| Events | `PUT /api/events/{id}` | Update own pending/approved event (`ORGANISER`) |
| Events | `GET /api/events` | Paginated published events |
| Events | `GET /api/events/my` | Paginated organiser events (`ORGANISER`) |
| Events | `GET /api/events/{id}` | Event details |
| Events | `PATCH /api/events/{id}/approve` | Approve pending event (`ADMIN`) |
| Events | `PATCH /api/events/{id}/reject` | Reject pending event (`ADMIN`) |
| Events | `PATCH /api/events/{id}/publish` | Publish approved event (`ORGANISER`) |
| Events | `PATCH /api/events/{id}/cancel` | Cancel event (`ORGANISER` / `ADMIN`) |
| Events | `PATCH /api/events/{id}/complete` | Complete published event (`ORGANISER` / `ADMIN`) |
| Categories | `POST /api/events/{eventId}/categories` | Create ticket category (`ORGANISER`) |
| Categories | `PUT /api/events/{eventId}/categories/{categoryId}` | Update ticket category (`ORGANISER`) |
| Categories | `GET /api/events/{eventId}/categories` | List event ticket categories |
| Bookings | `POST /api/bookings` | Create booking (`ATTENDEE`) |
| Bookings | `GET /api/bookings/my` | Paginated booking history (`ATTENDEE`) |
| Bookings | `GET /api/bookings/{id}` | Booking details with items |
| Payments | `POST /api/payments/{bookingId}/simulate` | Simulate payment (`true` / `false`) |
| Payments | `GET /api/payments/my` | Paginated payment history (`ATTENDEE`) |
| Payments | `GET /api/payments/booking/{bookingId}` | Payment details by booking |
| Tickets | `GET /api/tickets/my` | Paginated tickets (`ATTENDEE`) |
| Volunteers | `POST /api/events/{eventId}/volunteers/{volunteerId}` | Assign volunteer (`ORGANISER`) |
| Volunteers | `GET /api/events/{eventId}/volunteers` | List event volunteers |
| Volunteers | `GET /api/volunteers/my-assignments` | List my volunteer assignments |
| Check-In | `GET /api/check-ins/verify?qrPayload=...` | Read-only ticket verification |
| Check-In | `POST /api/check-ins/verify` | Perform single-use check-in |
| Feedback | `POST /api/events/{eventId}/feedback` | Submit feedback (`ATTENDEE`) |
| Feedback | `GET /api/events/{eventId}/feedback` | Paginated event feedback |
| Analytics | `GET /api/analytics/organiser/events` | Per-event analytics (`ORGANISER`) |
| Analytics | `GET /api/analytics/organiser/summary` | Overall summary (`ORGANISER`) |

## Simulated Payment

Payments are simulated via `POST /api/payments/{bookingId}/simulate` with `{"successful": true}` or `{"successful": false}`. No external payment gateway is integrated.

## Postman Testing

Import `postman_collection.json` into Postman, configure `baseUrl` (default `http://localhost:8080`), and execute requests in the numbered order (`1` through `15`).

## Testing

Run all unit and integration tests:
```bash
./mvnw.cmd clean test
```

Build the executable JAR:
```bash
./mvnw.cmd clean package
```

## HCL Training Syllabus Mapping (Modules 1, 2, 4, 5, 6)

> Module 3 (Git) is intentionally excluded.

| Module | Topic Area | Where Covered in Project |
| :--- | :--- | :--- |
| **Module 1** | Core Java Fundamentals (OOP, exceptions, collections, generics, Comparable/Comparator, try-with-resources, JVM/heap/stack/GC) | `learning/corejava/CoreJavaDemo.java`, `HclModulesJavaTests.java`, `docs/HCL_MODULES_GUIDE.md` |
| **Module 2** | Modern Java 8–17 (lambdas, functional interfaces, streams, Collectors, Optional, `java.time`, `CompletableFuture`, `sealed` classes, `record`s, `switch` expressions, pattern matching) | `learning/modernjava/ModernJavaDemo.java`, production services & DTOs, `HclModulesJavaTests.java` |
| **Module 4** | Build Tools & Debugging (Maven structure, POM, lifecycle, `dev`/`prod` profiles, IntelliJ debugging walkthrough) | `pom.xml` (`<profiles>`), `docs/HCL_MODULES_GUIDE.md` |
| **Module 5** | SQL & Database (1NF–3NF, DDL/DML, joins, aggregations, views, indexes, FK/UNIQUE/CHECK/CASCADE, transactions, ACID, isolation levels) | MySQL entities, `BookingRepository.findBookingAggregatesByOrganiserAndStatus`, `docs/sql/module5_sql_practice.sql` |
| **Module 6** | Spring Boot & REST (IoC/DI, bean scopes & lifecycle, `application.properties` + `application-dev.yml`, profiles, REST semantics, `@Valid`, `@RestControllerAdvice`, `ProblemDetail`, Swagger/OpenAPI 3, JPA) | `learning/spring/SpringLifecycleAndScopeDemo.java`, `application-dev.yml`, `GlobalExceptionHandler.java`, `OpenApiConfig.java`, `WorkflowIntegrationTest.java` |
