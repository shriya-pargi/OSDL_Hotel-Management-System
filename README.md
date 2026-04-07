# 🏨 OCENIA Hotel Management System

A fully-featured, production-quality Hotel Management System built with **Java 17 + JavaFX 21 + SQLite**.

---

## 📁 Project Structure

```
ocenia-hotel/
├── pom.xml                          ← Maven build config
├── data/                            ← Auto-created: .dat files + hotel.db + bills
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java
        │   └── com/ocenia/hotel/
        │       ├── MainApp.java                    ← Entry point
        │       ├── model/
        │       │   ├── Room.java                   ← Abstract base (OOP: Abstraction)
        │       │   ├── StandardRoom.java            ← (Inheritance)
        │       │   ├── DeluxeRoom.java              ← (Inheritance + Polymorphism)
        │       │   ├── SuiteRoom.java               ← (Inheritance + Polymorphism)
        │       │   ├── Customer.java
        │       │   ├── Booking.java
        │       │   └── Bill.java
        │       ├── service/
        │       │   ├── RoomService.java
        │       │   ├── BookingService.java
        │       │   └── BillingService.java
        │       ├── repository/
        │       │   ├── DataStore.java              ← Serialization persistence
        │       │   └── DatabaseManager.java        ← SQLite JDBC persistence
        │       ├── ui/controllers/
        │       │   ├── MainController.java         ← Sidebar navigation + clock
        │       │   ├── DashboardController.java    ← Stats + room cards
        │       │   ├── RoomsController.java        ← CRUD + filter + search
        │       │   ├── CustomersController.java    ← Guest table
        │       │   ├── BookingController.java      ← Booking + price estimate
        │       │   ├── CheckoutController.java     ← Checkout + services + bill
        │       │   ├── BillingController.java      ← Revenue + bill history
        │       │   └── LogsController.java         ← Live system logs
        │       ├── threads/
        │       │   ├── AutoSaveThread.java         ← Saves every 60s
        │       │   ├── HousekeepingThread.java     ← DIRTY→CLEANING→AVAILABLE
        │       │   ├── ComplaintSimulatorThread.java ← Random complaints
        │       │   └── OverdueAlertThread.java     ← Overdue checkout alerts
        │       └── util/
        │           ├── Logger.java                 ← Thread-safe observable log
        │           └── Constants.java
        └── resources/com/ocenia/hotel/
            ├── fxml/
            │   ├── MainWindow.fxml
            │   ├── Dashboard.fxml
            │   ├── Rooms.fxml
            │   ├── Customers.fxml
            │   ├── Booking.fxml
            │   ├── Checkout.fxml
            │   ├── Billing.fxml
            │   └── Logs.fxml
            └── css/
                └── pastel-theme.css
```

---

## ✅ Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 17 or 21 |
| Maven | 3.8+ |
| Internet | Required for first Maven build (downloads deps) |

---

## 🚀 How to Run

### Option 1 — Maven (Recommended)

```bash
# 1. Navigate to project root
cd ocenia-hotel

# 2. Build and run
mvn javafx:run
```

### Option 2 — Build Fat JAR then run

```bash
# Build
mvn clean package -DskipTests

# Run (replace with actual JavaFX path if needed)
java --module-path /path/to/javafx-sdk/lib \
     --add-modules javafx.controls,javafx.fxml \
     -jar target/ocenia-hotel-1.0.0-shaded.jar
```

### Option 3 — IntelliJ IDEA

1. Open project (File → Open → select `ocenia-hotel/`)
2. Maven will auto-import dependencies
3. Run `MainApp.java` directly (right-click → Run)

---

## 🎨 Features at a Glance

| Feature | Description |
|---------|-------------|
| **Dashboard** | Live stats cards, room grid with color-coded status, occupancy progress bar, waiting queue |
| **Room Management** | Add Standard/Deluxe/Suite rooms, filter by status, search, mark dirty/resolve |
| **Customer View** | TableView of all current guests with overdue highlight |
| **Booking** | Book specific or auto-assign room, price estimator, booking history table |
| **Checkout** | Select occupied room, add Food/Laundry/Spa services, live bill preview, confirm + export TXT |
| **Billing** | Revenue summary, average bill, full bill history, per-bill TXT export |
| **System Logs** | Real-time scrolling log of all system events in a dark terminal view |

---

## 🧵 Background Threads

| Thread | Interval | Action |
|--------|----------|--------|
| AutoSaveThread | 60s | Serializes data + syncs SQLite |
| HousekeepingThread | 120s | DIRTY → CLEANING → AVAILABLE |
| ComplaintSimulatorThread | 180s | Random COMPLAINT on occupied room |
| OverdueAlertThread | 30s | Logs overdue checkout warnings |

---

## 💾 Data Persistence

All data is saved to the `data/` directory (auto-created on first run):

| File | Content |
|------|---------|
| `data/rooms.dat` | Serialized room list |
| `data/customers.dat` | Serialized customer list |
| `data/bookings.dat` | Serialized booking list |
| `data/bills.dat` | Serialized bill list |
| `data/revenue.dat` | Serialized total revenue |
| `data/hotel.db` | SQLite database (rooms, customers, bills) |
| `data/bill_INV*.txt` | Exported bill text files |

---

## 🧠 OOP Concepts Used

| Concept | Where |
|---------|-------|
| **Abstraction** | `Room` abstract class with abstract `calculatePrice()` |
| **Inheritance** | `StandardRoom`, `DeluxeRoom`, `SuiteRoom` extend `Room` |
| **Polymorphism** | Each subclass overrides `calculatePrice()` with different multipliers |
| **Encapsulation** | All model fields private with getters/setters |
| **Singleton** | `DataStore`, `DatabaseManager` |

---

## 🎨 UI Color Legend

| Color | Status |
|-------|--------|
| 🟢 Green | Available |
| 🟠 Orange | Occupied |
| 🟡 Yellow | Dirty |
| 🔵 Blue | Cleaning |
| 🔴 Red | Complaint |

---

## 📦 Maven Dependencies

- `org.openjfx:javafx-controls:21.0.2`
- `org.openjfx:javafx-fxml:21.0.2`
- `org.xerial:sqlite-jdbc:3.45.1.0`
- `com.itextpdf:itextpdf:5.5.13.3`

---

## 🐛 Troubleshooting

**"JavaFX runtime components are missing"**
→ Use `mvn javafx:run` instead of running the JAR directly, OR add `--add-modules` flags.

**Black screen / blank window**
→ Ensure Java 17+ is used: `java -version`

**SQLite errors on startup**
→ Delete `data/hotel.db` and restart — it will be recreated fresh.

**Data not persisting**
→ Check the `data/` folder exists in the same directory you run from.
