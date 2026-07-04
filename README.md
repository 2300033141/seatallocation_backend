# Cinema Seat Allocation System

A complete, production-ready full-stack web application named **CineAlloc** to manage seating configurations and booking allocations for a movie theatre. Built using modern Java 21, Spring Boot 3, and a high-aesthetic, glassmorphic dark-themed frontend with Vanilla HTML5, CSS3, and JavaScript.

---

## 🚀 Tech Stack
- **Backend:** Java 21, Spring Boot 3.3.1
- **Database:** MySQL 8.x
- **Build Tool:** Maven
- **ORM:** Spring Data JPA (Hibernate)
- **Frontend:** Vanilla HTML5, CSS3 (CSS Grid & Flexbox, Google Font Poppins), Vanilla JS
- **Design Pattern:** MVC (Model-View-Controller) / RESTful Service layer architecture

---

## 🛠️ Key Architectural Decisions & Business Logic

### 1. Concurrency Control & Double Booking Prevention
Under high reservation loads, multiple clients might attempt to book the exact same seats simultaneously.
- **Pessimistic Locking:** We implement `LockModeType.PESSIMISTIC_WRITE` on database rows during the booking selection step. 
- **Deadlock Avoidance:** To prevent deadlocks under concurrent requests, seat entities are fetched and sorted by their primary keys (`ID` ascending) before acquiring locks. This ensures all concurrent threads lock database rows in a consistent, identical sequence.

### 2. Atomic Seating Transactions
All reservation actions are wrapped in a `@Transactional` boundary in `BookingService.java`. If validation fails, or if a single selected seat becomes unavailable (`BOOKED` or `BLOCKED`) mid-checkout, the entire database transaction is immediately rolled back, leaving zero orphaned states.

### 3. Smart Contiguous Seat Search (Row Constraint)
The system contains a contiguous search algorithm:
- Search is confined to a single row (no wraps to the next row).
- Using a **sliding window search**, the service scans the row's seats ordered ascending by number.
- It finds a sequence of consecutive available seats matching the request count.
- If a preferred row is not provided, it scans rows sequentially from **A to H** and allocates the first matching contiguous block.

---

## 📂 Project Structure
```
c:\Users\gemba\OneDrive\Desktop\wipro_proj\
│   pom.xml                     # Maven Build Properties & Dependencies
│   schema.sql                  # Manual MySQL Database Schema Script
│   README.md                   # This instruction guide
└───src
    └───main
        ├───java
        │   └───com
        │       └───cinema
        │           │   CinemaApplication.java       # Spring Boot Application entrypoint
        │           ├───config
        │           │       DatabaseInitializer.java  # Auto-seeds 80 seats on startup
        │           ├───controller
        │           │       BookingController.java    # Booking API mappings
        │           │       SeatController.java       # Seating API mappings
        │           ├───dto
        │           │       BookingRequest.java       # Input validation model
        │           │       BookingResponse.java      # Output data representation
        │           │       OccupancyDTO.java         # Dashboard metrics
        │           │       SearchRequest.java        # Seat allocation query model
        │           │       SeatDTO.java              # Client seat payload
        │           ├───entity
        │           │       Booking.java              # JPA Entity for bookings
        │           │       Seat.java                 # JPA Entity for seats
        │           │       SeatStatus.java           # Enum (AVAILABLE, BOOKED, BLOCKED)
        │           └───exception
        │                   GlobalExceptionHandler.java # Custom centralized JSON error handler
        │                   ResourceNotFoundException.java
        │                   SeatAllocationException.java
        └───resources
            │   application.properties              # Database details & Port configurations
            └───static                              # Web UI component files
                    index.html                      # Homepage
                    seatmap.html                    # Seating charts and seat selectors
                    booking.html                    # Search & booking checkout forms
                    dashboard.html                  # Occupancy rates and logs
                    style.css                       # Modern glassmorphism dark theme
                    script.js                       # AJAX integration and UI logic
```

---

## 📋 Database Setup

1. Make sure **MySQL Server 8.x** is running on your local machine.
2. Log in to your MySQL terminal and run the following command to create the database:
   ```sql
   CREATE DATABASE cinema_db;
   ```
3. *(Optional)* Run the provided [schema.sql](file:///c:/Users/gemba/OneDrive/Desktop/wipro_proj/schema.sql) file to manually populate tables. 
   *(Note: The application has built-in DDL auto-generation and a `CommandLineRunner` seed initializer which will auto-generate tables and insert the 80 default seats (A1-H10) on startup if the tables are empty).*

---

## ⚙️ Configuration Setup
Open [application.properties](file:///c:/Users/gemba/OneDrive/Desktop/wipro_proj/src/main/resources/application.properties) and customize database credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cinema_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME (Default: root)
spring.datasource.password=YOUR_MYSQL_PASSWORD (Default: root)
```

---

## 🖥️ Running the Application

### Option A: From Terminal (Maven Command Line)
Navigate to the root directory `wipro_proj` and execute:
```bash
mvn clean compile
mvn spring-boot:run
```

### Option B: From IDE (IntelliJ IDEA or Eclipse)
1. Open the project root folder in your IDE.
2. Let the IDE import the Maven dependencies.
3. Locate `com.cinema.CinemaApplication.java`.
4. Right-click and choose **Run 'CinemaApplication'**.

Once started, the backend REST services and Web UI will be hosted at:
👉 **[http://localhost:8085](http://localhost:8085)**

---

## 🔌 API Mappings Summary

| Method | Endpoint | Description | Payload Example |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/seats` | Fetch layout configuration of all seats | *None* |
| **GET** | `/api/seats/available` | Get only open seats | *None* |
| **GET** | `/api/seats/occupancy` | Fetch dashboard percentages and counts | *None* |
| **POST** | `/api/seats/search` | Search contiguous seats in a single row | `{"count": 4, "preferredRow": "A"}` |
| **POST** | `/api/bookings` | Atomically reserve selected seats | See below |
| **PUT** | `/api/seats/reset` | Clear all bookings and restore seats to AVAILABLE | *None* |

### Booking Request Payload:
```json
{
  "customerName": "Jane Doe",
  "email": "jane.doe@example.com",
  "phone": "+1 555-019-2834",
  "movieName": "Dune: Part Two",
  "showDate": "2026-07-10",
  "showTime": "18:30:00",
  "seatNumbers": ["A1", "A2", "A3"]
}
```
