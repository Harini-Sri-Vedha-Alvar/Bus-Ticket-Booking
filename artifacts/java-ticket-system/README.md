# Bus Ticket Booking System with Food Delivery

A feature-rich console-based Java application for bus ticket booking with food ordering at bus stops.

## Features

### User Features
- Register / Login
- Search bus routes by source and destination
- View available seats with a visual seat map (O=Available, X=Booked)
- Book tickets and get a printed receipt
- Pre-order food from vendors at bus stops along your route
- View booking history and details
- Cancel bookings
- Update profile and change password

### Admin Features
- Manage Buses (add, update, toggle status, remove)
- Manage Routes (add, update, link stops, remove)
- Manage Bus Stops (add, update)
- Manage Food Vendors (add, update, open/close)
- Manage Menus (add items, update, toggle availability)
- View all bookings with detailed breakdown
- View all registered users
- Revenue report (ticket + food, per route)

## How to Run

```bash
cd artifacts/java-ticket-system
bash run.sh
```

The `run.sh` script will compile if needed, then launch the app.

## Default Credentials

| Role  | Username | Password   |
|-------|----------|------------|
| Admin | admin    | admin123   |
| User  | rahul    | rahul123   |
| User  | priya    | priya123   |

## Pre-loaded Demo Data

- **3 buses**: Tamil Nadu Express (AC), Karnataka Volvo (Sleeper), Maharashtra Deluxe (Non-AC)
- **3 routes**: Chennai→Bangalore, Bangalore→Hubli, Mumbai→Pune
- **6 bus stops** with estimated arrival times
- **4 food vendors** at stops (Saravana Bhavan, MTR Meals Corner, Mumbai Chaiwala, Pune Tiffin House)
- **20+ menu items** across all vendors (veg, non-veg, beverages, snacks)

## Data Persistence

All data (users, buses, routes, bookings, vendors) is stored in a local `data/` directory using Java object serialization. Data persists between sessions.

## Project Structure

```
src/main/java/com/ticketsystem/
├── Main.java                    - Entry point
├── model/                       - Data models
│   ├── User.java
│   ├── Bus.java
│   ├── Route.java
│   ├── Stop.java
│   ├── FoodVendor.java
│   ├── FoodItem.java
│   ├── Booking.java
│   └── FoodOrder.java
├── service/                     - Business logic
│   ├── UserService.java
│   ├── BusService.java
│   ├── BookingService.java
│   └── FoodService.java
├── data/
│   └── DataStore.java           - File-based persistence
├── ui/                          - Console menus
│   ├── MainMenu.java
│   ├── AdminMenu.java
│   └── UserMenu.java
└── util/
    ├── ConsoleUtils.java        - Colored output helpers
    └── IdGenerator.java         - ID generation
```
