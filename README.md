# Event Management & Ticketing Platform

A full-stack, enterprise-grade **Event Management & Ticketing Platform** built across three cohesive modules:
1. **Assessment 1 (Core Java Backend Logic):** Object-Oriented Domain Architecture, Custom Exception Hierarchies (`EventSoldOutException`, `InvalidBookingException`), Interface Contracts, and In-Memory Java Collections (`List`, `Set`, `Map`, `Queue`).
2. **Assessment 2 (Relational Database Architecture):** Production-grade MySQL 8.0 database normalized to 3NF across 9 tables, reporting views, indexing, 10 complex business queries, and atomic multi-table transactions (`COMMIT` / `ROLLBACK`).
3. **Assessment 3 / Module 3 (Interactive Web Frontend):** Zero-configuration Single-Page Application (SPA) with role-based dashboards (Attendee, Organizer, Volunteer, Admin), digital QR passes, FIFO waitlist auto-promotion, gate scanner, and local state persistence.

---

## 1. Project Folder Structure

```text
event-management-ticketing-platform/
├── bin/                             # Compiled Java bytecodes (.class files)
│   └── com/eventplatform/
├── frontend/                        # [MODULE 3] Single-Page Application (Web Frontend)
│   ├── index.html                   # Responsive SPA layout, modals & role navigation
│   ├── README.md                    # Frontend user guide & technical manual
│   ├── css/
│   │   └── styles.css               # Perforated ticket passes, glassmorphism, scanner & print media
│   └── js/
│       ├── data.js                  # In-memory & LocalStorage state matching MySQL seed.sql
│       ├── auth.js                  # Session state & 4-role switcher (Attendee, Organiser, Volunteer, Admin)
│       ├── booking.js               # Capacity checks, 4-ticket ceiling rule & ticket generation
│       ├── waitlist.js              # FIFO waitlist queue engine & cancellation auto-promotion
│       ├── scanner.js               # Volunteer gate validator, duplicate pass alert & turnout stats
│       ├── analytics.js             # Organizer KPIs, admin platform overview & CSV manifest export
│       └── app.js                   # UI controller, routing, reactive filters & SVG QR generator
├── Daily task/                      # Complete 15-Day Progress Documentation
│   ├── day1/day1.md                 # Day 1: Setup & GitHub repo initialization
│   ├── day2/day2.md                 # Day 2: Initial single-class domain modeling
│   ├── day3/day3.md                 # Day 3: Class hierarchy, interfaces & custom exceptions
│   ├── day4/day4.md                 # Day 4: Collections, waitlist engine & console application
│   ├── day5/day5.md                 # Day 5: Auth module architecture & user models
│   ├── day6/day6.md                 # Day 6: Auth service, collections & console app
│   ├── day7/day7.md                 # Day 7: Testing, debugging & documentation
│   ├── day8/day8.md                 # Day 8: Database design, 3NF schema & seed data
│   ├── day9/day9.md                 # Day 9: Business queries, joins, aggregations & indexes
│   ├── day10/day10.md               # Day 10: Multi-table transactions, ACID, AI validation & viva
│   ├── day11/day11.md               # Day 11: Frontend UI/UX architecture, navigation & event catalog
│   ├── day12/day12.md               # Day 12: Event details, multi-tier booking & digital QR passes
│   ├── day13/day13.md               # Day 13: FIFO waitlist queue engine & cancellation auto-promotion
│   ├── day14/day14.md               # Day 14: Role portals (Organizer studio, volunteer scanner, admin)
│   └── day15/day15.md               # Day 15: Full-stack integration, testing & project completion
└── Project/                         # Core Project Files
    ├── database/                    # [ASSESSMENT 2] Relational Database (MySQL 8.0)
    │   ├── schema.sql               # 3NF Schema: 9 tables, constraints, indexes & view
    │   ├── seed.sql                 # Sample data (20+ rows per table)
    │   ├── queries.sql              # 10 business queries, CRUD, joins & EXPLAIN plans
    │   ├── README.md                # Comprehensive database guide
    │   ├── SQL_VIVA.md              # ACID, isolation levels, transactions & viva Q&As
    │   └── AI_SQL_VALIDATION.md     # Critical evaluation of AI-generated SQL error
    └── src/                         # Modular Java Package Architecture (com.eventplatform.*)
```

---

## 2. 15-Day Milestone Roadmap

| Day | Module / Focus | Description | Status |
|---|---|---|---|
| **Day 1** | Core Setup | Environment setup, Git repository initialization, and workspace structure. | Completed |
| **Day 2** | Domain Modeling | Single-class event domain modeling and core business attributes. | Completed |
| **Day 3** | OOP & Contracts | Class hierarchy (`Event`, `ConcertEvent`, `ConferenceEvent`), `Bookable` interface, custom exceptions. | Completed |
| **Day 4** | Collections & CLI | `List`, `Set`, `Map`, `Queue` waitlist auto-promotion engine and interactive CLI. | Completed |
| **Day 5** | Auth Architecture | Module 1 authentication domain models (`AuthUser`, `Admin`, `Organiser`, `AuthAttendee`, `Volunteer`). | Completed |
| **Day 6** | Auth Services | `AuthService` implementation, email indexing, password hashing, and login console loop. | Completed |
| **Day 7** | Quality & Viva | Windows character encoding fixes, validation edge cases, and Module 1 documentation. | Completed |
| **Day 8** | Database Design | 3NF relational schema across 9 tables, foreign keys, constraints, and 20+ seed rows per table. | Completed |
| **Day 9** | SQL Queries & Tuning | 10 business questions, `INNER`/`LEFT`/`RIGHT`/`FULL JOIN` emulation, `GROUP BY`, and `EXPLAIN`. | Completed |
| **Day 10** | Transactions & ACID | Multi-table atomic `COMMIT` & `ROLLBACK`, ACID viva guide, and AI query Cartesian fix. | Completed |
| **Day 11** | Frontend UI & Catalog | Frontend scaffolding, responsive Tailwind UI, role switcher, and event catalog discovery. | Completed |
| **Day 12** | Booking & QR Passes | Event details modal, ticket tier selector, 4-ticket ceiling rule, checkout, and QR boarding passes. | Completed |
| **Day 13** | Waitlist Engine | Sold-out handling, FIFO waitlist queue enqueuing, cancellation flow, and live auto-promotion. | Completed |
| **Day 14** | Role-Based Portals | Organizer Studio (wizard & CSV manifest), Volunteer Scanner (validation & duplicates), Admin KPIs. | Completed |
| **Day 15** | Full-Stack Integration | Bidirectional LocalStorage persistence, seed reset button, cross-browser testing, and review. | Completed |

---

## 3. How to Launch and Run

### A. Launching the Web Frontend (Module 3)

The frontend is a standalone, client-side Single-Page Application with zero required build steps:

#### Option 1: Direct File Launch
Double-click `frontend/index.html` or open it directly in your browser:
```text
frontend/index.html
```

#### Option 2: Using Node / npx
```bash
npx serve frontend -p 3000
```
Open `http://localhost:3000` in your browser.

#### Option 3: Using Python HTTP Server
```bash
python -m http.server 8000 --directory frontend
```
Open `http://localhost:8000` in your browser.

---

### B. Launching the Core Java CLI (Assessment 1)

#### Step 1: Compile the Java Application
```bash
javac -d bin Project/src/com/eventplatform/model/*.java Project/src/com/eventplatform/exception/*.java Project/src/com/eventplatform/service/*.java Project/src/com/eventplatform/app/*.java
```

#### Step 2: Run Execution Modes

- **Automated Technical Feature Showcase:**
  ```bash
  java -cp bin com.eventplatform.app.MainConsoleApp --demo
  ```

- **Interactive Terminal Menu System:**
  ```bash
  java -cp bin com.eventplatform.app.MainConsoleApp
  ```

---

### C. Running Database Scripts (Assessment 2)

Connect to your local MySQL 8.0 instance and execute:
```sql
SOURCE Project/database/schema.sql;
SOURCE Project/database/seed.sql;
SOURCE Project/database/queries.sql;
```

---

## 4. Frontend Key Highlights
- **Instant Role Switcher:** Dropdown in the header allows testing all four personas (`ATTENDEE`, `ORGANISER`, `VOLUNTEER`, `ADMIN`) on the fly.
- **Strict Business Rules:** Prevents any attendee from booking more than 4 tickets per event.
- **FIFO Waitlist Queue & Auto-Promotion:** When an attendee cancels a ticket, the released capacity is immediately auto-allocated to the #1 waitlisted attendee with real-time celebratory toast alerts.
- **Volunteer Gate Scanner:** Verifies tickets, blocks duplicate scans with prior scan timestamps, and tracks live turnout metrics.
- **Manifest Export:** Organizers can export full attendee rosters as `.csv` files.
- **One-Click Reset:** "Reset Demo Data" restores all tables to the ground-truth relational dataset from `seed.sql`.
