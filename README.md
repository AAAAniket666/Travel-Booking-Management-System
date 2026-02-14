# 🌍 Travel Booking Management System

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.2-brightgreen?style=for-the-badge&logo=spring)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue?style=for-the-badge&logo=postgresql)
![JWT](https://img.shields.io/badge/JWT-Auth-red?style=for-the-badge&logo=jsonwebtokens)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apache-maven)

**Production-ready enterprise travel booking system with JWT authentication, transaction management, and role-based access control**

[Features](#-features) • [Quick Start](#-quick-start) • [API Docs](#-api-documentation) • [Architecture](#-architecture)

</div>

---

## 🎯 What's This?

A complete backend REST API for managing travel bookings (Flights & Hotels) with:
- ✅ **Secure Authentication** - JWT tokens with role-based access (Admin/Agent/Customer)
- ✅ **Smart Booking System** - Prevents overbooking using pessimistic locking
- ✅ **Transaction Management** - Auto-rollback on payment failure (ACID compliance)
- ✅ **Clean Architecture** - Layered design (Controller → Service → Repository)
- ✅ **Production Ready** - Exception handling, validation, API documentation

## ⚡ Quick Start

### Prerequisites
```bash
☑️ Java 17+
☑️ PostgreSQL
☑️ Maven 3.6+
```

### Setup (3 Steps)

**1. Clone & Navigate**
```bash
git clone https://github.com/AAAAniket666/Travel-Booking-Management-System.git
cd Travel-Booking-Management-System
```

**2. Create Database**
```sql
CREATE DATABASE travel_booking_db;
```

**3. Configure & Run**
```bash
# Update database credentials in src/main/resources/application.yml
# Change username & password to match your PostgreSQL

mvn clean install
mvn spring-boot:run
```

**🎉 Done!** Access Swagger UI at: **http://localhost:8080/swagger-ui.html**

---

## 🚀 Features

<table>
<tr>
<td width="50%">

### 👥 User Management
- 3 role types: `ADMIN`, `AGENT`, `CUSTOMER`
- BCrypt password encryption
- JWT token authentication (24h expiry)
- Role-based endpoint authorization

### ✈️ Flight Management
- CRUD operations (Admin only)
- Search with filters (source, destination, date)
- Real-time seat availability
- Automatic seat reduction on booking

</td>
<td width="50%">

### 🏨 Hotel Management
- CRUD operations (Admin only)
- Location-based search
- Room availability tracking
- Price per night management

### 📝 Booking System
- Create bookings for flights/hotels
- Pessimistic locking (no double-booking)
- Payment simulation (80% success rate)
- Cancel bookings (restores inventory)

</td>
</tr>
</table>

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    REST Controllers                      │
│  (AuthController, FlightController, BookingController)  │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│                    Service Layer                         │
│    (Business Logic, Transactions, Validations)          │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│                  Repository Layer                        │
│         (Spring Data JPA, Custom Queries)               │
└───────────────────────┬─────────────────────────────────┘
                        │
┌───────────────────────▼─────────────────────────────────┐
│                  PostgreSQL Database                     │
│    (Users, Flights, Hotels, Bookings, Payments)        │
└─────────────────────────────────────────────────────────┘
```

**Key Patterns:**
- 🎯 **DTO Pattern** - Separates API contracts from entities
- 🔒 **Pessimistic Locking** - Prevents race conditions in bookings
- 🔄 **Transaction Management** - REPEATABLE_READ isolation with auto-rollback
- 🛡️ **JWT Security** - Stateless authentication with Spring Security

---

## 📚 API Documentation

### Authentication Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `POST` | `/api/auth/register` | Register new user | Public |
| `POST` | `/api/auth/login` | Login & get JWT token | Public |

### Flight Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `GET` | `/api/flights/search` | Search flights | All authenticated |
| `GET` | `/api/flights/{id}` | Get flight details | All authenticated |
| `POST` | `/api/flights` | Create flight | Admin only |
| `PUT` | `/api/flights/{id}` | Update flight | Admin only |
| `DELETE` | `/api/flights/{id}` | Delete flight | Admin only |

### Hotel Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `GET` | `/api/hotels/search` | Search hotels | All authenticated |
| `GET` | `/api/hotels/{id}` | Get hotel details | All authenticated |
| `POST` | `/api/hotels` | Create hotel | Admin only |
| `PUT` | `/api/hotels/{id}` | Update hotel | Admin only |
| `DELETE` | `/api/hotels/{id}` | Delete hotel | Admin only |

### Booking Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `POST` | `/api/bookings` | Create booking | Authenticated |
| `GET` | `/api/bookings` | Get user bookings | Authenticated |
| `DELETE` | `/api/bookings/{id}` | Cancel booking | Authenticated |

### Payment Endpoints
| Method | Endpoint | Description | Access |
|--------|----------|-------------|--------|
| `GET` | `/api/payments/booking/{bookingId}` | Get payment details | Authenticated |

**📖 Interactive API Docs:** http://localhost:8080/swagger-ui.html

---

## 🧪 Testing

### Pre-loaded Test Accounts

```json
// Admin User
{"email": "admin@travel.com", "password": "admin123"}

// Travel Agent
{"email": "agent@travel.com", "password": "agent123"}

// Customer
{"email": "customer@travel.com", "password": "customer123"}
```

### Quick Test Flow

**1. Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"customer@travel.com","password":"customer123"}'
```

**2. Copy the JWT token from response**

**3. Search Flights**
```bash
curl -X GET "http://localhost:8080/api/flights/search?source=New%20York" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**4. Create Booking**
```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{"inventoryType":"FLIGHT","inventoryId":"FLIGHT_ID_FROM_SEARCH"}'
```

**📝 Complete Testing Guide:** See [API_TESTING_GUIDE.md](API_TESTING_GUIDE.md)

---

## 🛠️ Technology Stack

| Category | Technology |
|----------|-----------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.2 |
| **Security** | Spring Security + JWT (io.jsonwebtoken) |
| **Database** | PostgreSQL + Spring Data JPA |
| **Build Tool** | Maven |
| **Validation** | Jakarta Bean Validation |
| **API Docs** | SpringDoc OpenAPI 3.0 (Swagger) |
| **Utilities** | Lombok, ModelMapper |

---

## 💾 Database Schema

### Core Tables
- **users** - User accounts with roles
- **flights** - Flight inventory with seats
- **hotels** - Hotel inventory with rooms
- **bookings** - User bookings (linked to flights/hotels)
- **payments** - Payment records with status

### Key Features
- ✅ UUID primary keys for better scalability
- ✅ Indexed columns for search performance (email, flightNumber, location)
- ✅ Foreign key constraints for data integrity
- ✅ Optimistic locking (version field) for updates
- ✅ Pessimistic locking for booking operations

**📊 Schema Details:** See [database-schema.sql](database-schema.sql)

---

## 🔐 Security Features

| Feature | Implementation |
|---------|---------------|
| **Password Security** | BCrypt hashing with salt |
| **Authentication** | JWT tokens (HS256 signing) |
| **Authorization** | Role-based with @PreAuthorize |
| **Session Management** | Stateless (no server sessions) |
| **Token Expiry** | 24 hours (configurable) |

---

## 🎓 Learning Highlights

This project demonstrates:

### 1. Transaction Management
```java
@Transactional(isolation = Isolation.REPEATABLE_READ)
public BookingResponseDTO createBooking(BookingRequestDTO request) {
    // Acquires pessimistic lock
    Flight flight = flightRepository.findByIdWithLock(id);
    
    // Creates pending booking
    Booking booking = createPendingBooking();
    
    // Processes payment (80% success simulation)
    PaymentResponseDTO payment = paymentService.processPayment();
    
    if (payment.getStatus() == PaymentStatus.SUCCESS) {
        booking.setStatus(BookingStatus.CONFIRMED);
        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        // ✅ Changes committed
    } else {
        throw new PaymentFailedException();
        // ❌ Automatic rollback - booking NOT saved
    }
}
```

### 2. Concurrency Control
- **Pessimistic Locking** prevents double-booking when multiple users try to book the same seat
- **Optimistic Locking** (version field) for general entity updates
- **Transaction Isolation** ensures data consistency

### 3. Clean Code Practices
- DTOs for API contracts (Java Records for immutability)
- Global exception handling with @ControllerAdvice
- Service layer for business logic
- Repository layer for data access
- Comprehensive inline documentation

---

## 📁 Project Structure

```
src/main/java/com/travel/booking/
├── config/              # Security, OpenAPI configuration
├── controller/          # REST endpoints
├── dto/                 # Request/Response objects (Java Records)
├── entity/             # JPA entities
├── exception/          # Custom exceptions + Global handler
├── mapper/             # Entity ↔ DTO conversions
├── repository/         # Database access layer
├── security/           # JWT utilities & filters
├── service/            # Business logic layer
└── TravelBookingSystemApplication.java
```

---

## 🐛 Troubleshooting

<details>
<summary><b>Cannot connect to database</b></summary>

- Ensure PostgreSQL is running
- Check credentials in `application.yml`
- Verify database exists: `psql -U postgres -c "\l"`
</details>

<details>
<summary><b>Port 8080 already in use</b></summary>

Change port in `application.yml`:
```yaml
server:
  port: 8081
```
</details>

<details>
<summary><b>BUILD FAILURE</b></summary>

- Verify Java 17+ is installed: `java -version`
- Clear Maven cache: `mvn clean install -U`
</details>

<details>
<summary><b>JWT Authentication failed</b></summary>

- Ensure token is copied completely
- Don't add "Bearer" prefix in Swagger (automatic)
- Check token hasn't expired (24h validity)
</details>

---

## 📖 Additional Documentation

- 📘 [QUICK_START.md](QUICK_START.md) - 5-minute setup guide
- 📗 [API_TESTING_GUIDE.md](API_TESTING_GUIDE.md) - Complete testing scenarios
- 📕 [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Implementation details & statistics

---

## 🤝 Contributing

Feel free to fork, improve, and submit pull requests!

---

## 📄 License

This project is open source and available for educational purposes.

---

## 👨‍💻 Author

**Aniket**
- GitHub: [@AAAAniket666](https://github.com/AAAAniket666)

---

<div align="center">

### ⭐ Star this repo if you find it helpful!

**Made with ❤️ using Spring Boot**

</div>
