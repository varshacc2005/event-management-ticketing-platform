# EventFlow Frontend — Web Application Guide

A modern, responsive, zero-configuration Single-Page Application (SPA) frontend for the **Event Management & Ticketing Platform**, bridging the Core Java backend domain logic and the MySQL 8.0 3NF database schema into an interactive web experience.

---

## 1. Key Features & Role-Based Workflows

### 1. Attendee Flow
- **Discovery Catalog:** Search by title, venue, or artist; filter by Category (`CONCERT`, `CONFERENCE`, `WORKSHOP`, `SEMINAR`) and view real-time capacity percentage bars.
- **Interactive Ticket Booking:** View event details (headliners, speakers, session tracks, venue details) and select from available ticket tiers (VIP, Standard, Early Bird, etc.).
- **Ticket Limit Enforcement:** Strictly enforces the **Maximum 4 tickets per attendee per event** rule.
- **Dynamic Digital Passes:** Generates high-resolution digital passes with unique Ticket Codes (`TKT-2026-XXXX`) and verifiable SVG QR code tokens, with printable layout support.
- **Waitlist Auto-Promotion Engine:** When a tier is sold out, booking automatically shifts to **FIFO Waitlist Queue**. If any attendee cancels their ticket, the system automatically polls the queue and issues the released ticket to the next waitlisted attendee with a live alert notification.

### 2. Organizer Studio
- **Event Creation Wizard:** Publish events with specialized category attributes and dynamic multi-tier capacity and pricing setup.
- **Real-Time Revenue Analytics:** Track gross ticket revenue, total capacity utilization, and tier sales.
- **Attendee Manifest CSV Export:** One-click download of the complete attendee roster and check-in status.

### 3. Volunteer Gate Scanner Portal
- **Gate Pass Validation:** Validate ticket codes or QR tokens against active tickets.
- **Duplicate Prevention:** Immediately flags tickets already scanned with previous timestamp and volunteer identity.
- **Gate Attendance Metrics:** Real-time turnout rate and live arrival stream.

### 4. Admin Platform Overview
- **System KPIs:** Platform gross turnover, total catalog events, and registered user distribution across roles.
- **Relational Schema Health Monitor:** Live audit of record counts across the 9 database tables (`users`, `venues`, `events`, `ticket_tiers`, `registrations`, `tickets`, `checkins`, `waitlist`, `feedback`).

---

## 2. Quick Role Switcher & Demo Data
The top navigation bar includes an instant **Role Switcher** dropdown:
- **Attendee:** Aarav Sharma (`USR-1010`)
- **Organiser:** Elena Rostova (`USR-1005`)
- **Volunteer:** Pooja Hegde (`USR-1025`)
- **Admin:** Alexander Wright (`USR-1001`)

Click the **Reset Demo Data** button (`fa-rotate-right` icon) in the header at any time to restore the complete 20+ row seed dataset matching `Project/database/seed.sql`.

---

## 3. How to Launch and View

### Option A: Direct Browser Launch (No server required)
Simply double-click `frontend/index.html` or open it directly in any modern browser:
```text
file:///c:/Users/Lenovo/Desktop/event-management-ticketing-platform/frontend/index.html
```

### Option B: Using Node / npx serve
```bash
npx serve frontend -p 3000
```
Then visit `http://localhost:3000` in your browser.

### Option C: Using Python
```bash
python -m http.server 8000 --directory frontend
```
Then visit `http://localhost:8000` in your browser.
