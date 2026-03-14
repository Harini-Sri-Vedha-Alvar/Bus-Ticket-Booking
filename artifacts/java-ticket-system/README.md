# Bus Ticket Booking System with Food Delivery
### Console-based Java Application | MySQL Database | JDBC Connector

---

## Prerequisites

1. **Java JDK 11 or higher** — [Download](https://adoptium.net/)
2. **Apache Maven 3.6+** — [Download](https://maven.apache.org/download.cgi)
3. **MySQL Server 8.0+** — [Download](https://dev.mysql.com/downloads/mysql/)
4. **VS Code** with the **Extension Pack for Java** installed

---

## Quick Setup

### Step 1 — Configure MySQL

Open MySQL and create the database (the app will create tables automatically):

```sql
CREATE DATABASE IF NOT EXISTS bus_ticket_system;
CREATE USER IF NOT EXISTS 'root'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON bus_ticket_system.* TO 'root'@'localhost';
FLUSH PRIVILEGES;
```

### Step 2 — Edit Database Config

Open `src/main/resources/db.properties` and set your MySQL credentials:

```properties
db.host=localhost
db.port=3306
db.name=bus_ticket_system
db.username=root
db.password=your_password_here
```

### Step 3 — Build the Project

Open a terminal in VS Code (`Ctrl+\``) and run:

```bash
mvn clean package
```

This downloads the **MySQL JDBC Connector JAR** automatically and builds a fat JAR.

### Step 4 — Run the Application

**Option A — Run from VS Code:**
- Press `F5` or click **Run > Start Debugging**
- Select "Run Bus Ticket System" from the launch config
- The integrated terminal will open (required for console input)

**Option B — Run from Terminal:**
```bash
java -jar target/bus-ticket-system-1.0.0.jar
```

**Option C — Run with Maven:**
```bash
mvn exec:java -Dexec.mainClass="com.ticketsystem.Main"
```

> **Important for VS Code:** Always use the **Integrated Terminal** (not the Debug Console) to run this app, since it reads keyboard input. The launch.json is already configured for this.

---

## Default Credentials

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | `admin`  | `admin123`|
| User  | `rahul`  | `rahul123`|
| User  | `priya`  | `priya123`|
| User  | `arjun`  | `arjun123`|

---

## Features

### User Features
| Feature | Description |
|---------|-------------|
| Register / Login | Secure account management |
| Search Routes | Find buses by source & destination |
| Seat Map | Visual O/X seat availability map |
| Book Ticket | Reserve seats and get a printed receipt |
| Pre-order Food | Order food from vendors at bus stops |
| My Bookings | View booking history with food order details |
| Cancel Booking | Release seat and cancel booking |
| My Profile | Update name, email, phone, and password |

### Admin Features
| Feature | Description |
|---------|-------------|
| Bus Management | Add, update, toggle status, remove buses |
| Route Management | Add routes, link stops, update prices |
| Stop Management | Manage bus stops with estimated arrival times |
| Vendor Management | Add vendors at stops, toggle open/closed |
| Menu Management | Add/update food items, toggle availability |
| All Bookings | View every booking with drill-down details |
| All Users | View registered user list |
| Revenue Report | Ticket + food revenue per route breakdown |

---

## Pre-loaded Demo Data

### Buses
| ID   | Bus Number   | Name                | Type         | Seats |
|------|-------------|---------------------|--------------|-------|
| B100 | TN01AB1234  | Tamil Nadu Express  | AC           | 40    |
| B101 | KA02CD5678  | Karnataka Volvo     | SLEEPER      | 30    |
| B102 | MH03EF9012  | Maharashtra Deluxe  | NON-AC       | 50    |
| B103 | AP04GH3456  | Andhra Pradesh Semi | SEMI-SLEEPER | 36    |

### Routes
| Route        | Bus  | Departure | Price   |
|--------------|------|-----------|---------|
| Chennai → Bangalore | B100 | 07:00 | Rs.450 |
| Bangalore → Hubli   | B101 | 14:00 | Rs.600 |
| Mumbai → Pune       | B102 | 07:00 | Rs.300 |
| Hyderabad → Vijayawada | B103 | 07:00 | Rs.380 |

### Food Vendors
| Vendor                  | Stop        | Cuisine          |
|-------------------------|-------------|------------------|
| Saravana Bhavan Express | Krishnagiri | South Indian     |
| MTR Meals Corner        | Bangalore   | North & South Indian |
| Mumbai Chaiwala         | Mumbai      | Snacks & Tea     |
| Pune Tiffin House       | Pune        | Maharashtrian    |
| Hyderabad Biryani Point | Hyderabad   | Hyderabadi       |

---

## MySQL JDBC Connectivity

The MySQL Connector/J JAR is managed by Maven in `pom.xml`:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.3.0</version>
</dependency>
```

Maven downloads it automatically from Maven Central — no manual JAR download needed.

---

## Project Structure

```
bus-ticket-system/
├── pom.xml                          Maven build + MySQL JAR dependency
├── src/main/
│   ├── java/com/ticketsystem/
│   │   ├── Main.java                Entry point — connects DB, seeds data, starts menu
│   │   ├── db/
│   │   │   ├── DatabaseManager.java  JDBC connection pool, schema creation, ID generation
│   │   │   └── SeedData.java         Demo data for first-run
│   │   ├── model/                   Plain Java objects (User, Bus, Route, Stop, etc.)
│   │   ├── service/                 Business logic + JDBC DAO (BusService, BookingService, ...)
│   │   └── ui/                      Console menus (MainMenu, AdminMenu, UserMenu)
│   └── resources/
│       └── db.properties            MySQL connection settings
├── .vscode/
│   ├── launch.json                  VS Code run configuration
│   └── settings.json                Java project settings
└── target/
    └── bus-ticket-system-1.0.0.jar  Fat JAR (after mvn package)
```

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| `Communications link failure` | MySQL is not running — start it first |
| `Access denied for user` | Check username/password in `db.properties` |
| `No suitable driver` | Run `mvn clean package` again to download the JDBC JAR |
| Input not working in VS Code | Use Integrated Terminal (`Ctrl+\``), not Debug Console |
| Cannot read from `db.properties` | Make sure you `mvn package` so resources are on classpath |
