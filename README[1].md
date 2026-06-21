# RailGo — Railway Reservation System

A Java Swing desktop application for searching, booking, and managing train tickets, with a separate admin panel for managing trains and viewing all reservations. Built for the **Software Construction & Development (SCD)** course — Phase 2 Final Submission.

---

## Student Info

| Field | Detail |
|---|---|
| **Name** | Zuhair Najeeb |
| **Roll Number** | L1F23BSSE0292 |
| **Program** | BS Software Engineering |
| **Institute** | University of Central Punjab (UCP) |
| **Course** | Software Construction & Development (SESD3242) |
| **Submission** | Phase 2 — Final Project |

---

## Project Description

RailGo is a desktop railway ticket reservation system that replaces manual, counter-based booking with a digital workflow. Passengers can register, log in, search trains by route and date, book tickets in different seat classes, and manage their own reservations. Administrators get a separate dashboard to add, update, delete, and search trains, and to view every ticket booked across the system.

The system is built entirely in **Java Swing** with a clean, layered architecture:

- **UI Layer** — `LoginFrame`, `RegisterFrame`, `PassengerDashboard`, `AdminDashboard`, `TicketReceiptFrame`
- **Service Layer** — `AuthService`, `TrainService`, `TicketService` (business logic & CRUD)
- **Storage Layer** — `FileStorage`, using Java object serialization to local `.dat` files (no external database, per project scope)

All seven required OOP concepts — **Encapsulation, Inheritance, Polymorphism, Abstraction, Constructors, Method Overloading, and Method Overriding** — are demonstrated across the model and service classes (e.g. `Passenger`/`Admin` extending an abstract `User`; `Train.SeatClass` enum overriding fare logic per constant; `Manageable`/`Printable` interfaces for CRUD and receipt abstraction).

---

## Features

- **Secure Login System** — separate authenticated access for Passengers and Admins, routed polymorphically from a single login form.
- **Passenger Registration** — sign-up form with full input validation (email, phone, CNIC formats).
- **Search Trains** — filter by source, destination, and travel date in real time.
- **Book Tickets** — choose seat class (Economy / Business / AC Sleeper) and quantity; fare is calculated automatically.
- **Manage My Tickets** — view booking history and cancel tickets, with seats released back instantly.
- **Booking Receipt** — a printable-style confirmation screen generated after every successful booking.
- **Admin Train Management (CRUD)** — add, update, delete, and search trains from one dashboard.
- **Admin Overview Dashboard** — at-a-glance stats: total trains, active tickets, registered passengers, seat availability, and revenue.
- **All Tickets & Passengers View** — admins can search and review every booking and every registered passenger.
- **Input Validation** — every form checks for empty fields, valid email/phone/CNIC formats, and positive numeric values.
- **Exception Handling** — invalid logins, overbooking attempts, and bad input are all caught and shown as clear error messages.
- **File-Based Persistence** — all data (trains, users, tickets) survives application restarts via Java serialization.

---

## Installation Steps

### Prerequisites
- **JDK 17** or later installed ([Adoptium Temurin](https://adoptium.net/) recommended)
- An IDE such as **IntelliJ IDEA** or **Eclipse** (or just a terminal with `javac`/`java` on the PATH)

### Option A — Run from an IDE (IntelliJ / Eclipse)
1. Clone or download this repository.
2. Open the project folder in your IDE as a new project.
3. Mark `src` as the **Sources Root** (IntelliJ: right-click `src` → *Mark Directory as* → *Sources Root*).
4. Locate `com.railwayreservation.Main` and run it.
5. The application window will open on the **Login** screen.

### Option B — Run from the command line
```bash
# 1. Navigate to the project's src folder
cd RailwayReservationSystem/src

# 2. Compile all source files into a build/ directory
javac -encoding UTF-8 -d ../build $(find . -name "*.java")

# 3. Run the application
cd ../build
java com.railwayreservation.Main
```

### Default Login Credentials
| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Passenger | *(register a new account from the Login screen)* | — |

> On first run, the system automatically seeds a default admin account and six sample trains so the app is usable immediately. All data is then saved to a `data/` folder created next to wherever the app is run from.

---

## Screenshots

### Login Screen
Passengers and admins sign in from the same screen; routing to the correct dashboard happens automatically based on the account type.

![Login Screen](screenshots/login_screen.png)

### Search & Book Trains (Passenger Dashboard)
Passengers filter trains by route and date, then book directly from the results table.

![Search and Book](screenshots/search_book_screen.png)

### Manage Trains (Admin Dashboard)
Admins add, update, delete, and search trains, with live seat availability shown per train.

![Admin Dashboard](screenshots/admin_dashboard_screen.png)

> *Note: the screenshots above are taken directly from the application's screens. If you run the project yourself, replace these with your own captures (e.g. Win + Shift + S) to reflect your local run.*

---

## Future Enhancements

- Migrate file-based storage to a relational database (MySQL/SQLite) for true multi-user concurrency.
- Add a visual seat-map selector instead of quantity-only seat booking.
- Integrate an online payment gateway for real fare collection.
- Send email/SMS notifications on booking confirmation and cancellation.
- Add PDF export for booking receipts.
- Role-based admin accounts (e.g. station-level vs. system-level admins).

---

## Tech Stack

- **Language:** Java 17
- **GUI Framework:** Java Swing
- **Persistence:** Java Object Serialization (file-based, no external database)
- **Architecture:** Layered (UI → Service → Storage), interface-driven CRUD via `Manageable`

---

## Project Structure

```
RailwayReservationSystem/
├── src/com/railwayreservation/
│   ├── Main.java
│   ├── model/        # User, Passenger, Admin, Train, Ticket, Printable, Manageable
│   ├── service/       # AuthService, TrainService, TicketService, FileStorage
│   └── ui/             # LoginFrame, RegisterFrame, PassengerDashboard, AdminDashboard, etc.
├── screenshots/
├── documentation/
└── README.md
```
