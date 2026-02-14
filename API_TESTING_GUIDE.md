# API Testing Guide 🧪

Complete guide for testing the Travel Booking Management System API.

## Quick Start

1. **Start PostgreSQL** on `localhost:5432`
2. **Run the application**: `mvn spring-boot:run`
3. **Open Swagger UI**: http://localhost:8080/swagger-ui.html

## Test Scenarios

### Scenario 1: Customer Books a Flight ✈️

#### Step 1: Register as Customer
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "Alice Johnson",
  "email": "alice@example.com",
  "password": "alice123",
  "role": "CUSTOMER"
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "userId": "generated-uuid",
    "name": "Alice Johnson",
    "email": "alice@example.com",
    "role": "CUSTOMER",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "createdAt": "2026-02-14T10:30:00"
  }
}
```

**Save the token for subsequent requests!**

#### Step 2: Search Available Flights
```bash
GET http://localhost:8080/api/flights/search?source=New%20York&minSeats=1
Authorization: Bearer <your-token-here>
```

**Expected Response** (200 OK):
```json
{
  "success": true,
  "message": "Flights retrieved successfully",
  "data": {
    "content": [
      {
        "id": "flight-uuid",
        "flightNumber": "BA001",
        "source": "New York",
        "destination": "London",
        "departureTime": "2026-02-19T10:00:00",
        "arrivalTime": "2026-02-19T22:00:00",
        "availableSeats": 150,
        "price": 899.99
      }
    ],
    "totalElements": 1,
    "totalPages": 1
  }
}
```

**Copy the `id` of the flight you want to book!**

#### Step 3: Create Booking
```bash
POST http://localhost:8080/api/bookings
Authorization: Bearer <your-token-here>
Content-Type: application/json

{
  "inventoryType": "FLIGHT",
  "inventoryId": "flight-uuid-from-step-2"
}
```

**Expected Response - Success** (201 Created):
```json
{
  "success": true,
  "message": "Booking created successfully",
  "data": {
    "id": "booking-uuid",
    "userId": "alice-user-uuid",
    "userName": "Alice Johnson",
    "inventoryType": "FLIGHT",
    "inventoryId": "flight-uuid",
    "status": "CONFIRMED",
    "totalAmount": 899.99,
    "bookingDate": "2026-02-14T10:35:00",
    "confirmedAt": "2026-02-14T10:35:02",
    "cancelledAt": null
  }
}
```

**Expected Response - Payment Failed** (402 Payment Required):
```json
{
  "timestamp": "2026-02-14T10:35:00",
  "status": 402,
  "error": "Payment Failed",
  "message": "Payment processing failed. Booking has been cancelled.",
  "path": "/api/bookings"
}
```

> **Note**: Payment has 80% success rate. If it fails, try again!

#### Step 4: View My Bookings
```bash
GET http://localhost:8080/api/bookings/my-bookings
Authorization: Bearer <your-token-here>
```

#### Step 5: Get Payment Details
```bash
GET http://localhost:8080/api/payments/booking/{booking-id}
Authorization: Bearer <your-token-here>
```

#### Step 6: Cancel Booking
```bash
PUT http://localhost:8080/api/bookings/{booking-id}/cancel
Authorization: Bearer <your-token-here>
```

---

### Scenario 2: Admin Manages Inventory 🔧

#### Step 1: Login as Admin
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "admin@travel.com",
  "password": "admin123"
}
```

#### Step 2: Create New Flight
```bash
POST http://localhost:8080/api/flights
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "flightNumber": "UA501",
  "source": "San Francisco",
  "destination": "Tokyo",
  "departureTime": "2026-03-01T18:00:00",
  "arrivalTime": "2026-03-02T22:00:00",
  "availableSeats": 200,
  "price": 1299.99
}
```

**Expected Response** (201 Created):
```json
{
  "success": true,
  "message": "Flight created successfully",
  "data": {
    "id": "generated-flight-uuid",
    "flightNumber": "UA501",
    "source": "San Francisco",
    "destination": "Tokyo",
    "departureTime": "2026-03-01T18:00:00",
    "arrivalTime": "2026-03-02T22:00:00",
    "availableSeats": 200,
    "price": 1299.99
  }
}
```

#### Step 3: Update Flight
```bash
PUT http://localhost:8080/api/flights/{flight-id}
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "flightNumber": "UA501",
  "source": "San Francisco",
  "destination": "Tokyo",
  "departureTime": "2026-03-01T18:00:00",
  "arrivalTime": "2026-03-02T22:00:00",
  "availableSeats": 180,
  "price": 1199.99
}
```

#### Step 4: Create New Hotel
```bash
POST http://localhost:8080/api/hotels
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "name": "Singapore Marina Bay Hotel",
  "location": "Singapore",
  "availableRooms": 100,
  "pricePerNight": 450.00
}
```

#### Step 5: View All Bookings (Admin Only)
```bash
GET http://localhost:8080/api/bookings?page=0&size=10
Authorization: Bearer <admin-token>
```

---

### Scenario 3: Testing Race Conditions 🏃‍♂️💨

This tests pessimistic locking to prevent overbooking.

#### Setup
1. Create a flight with only 1 available seat (as admin)
2. Create two customer accounts

#### Test
1. Open Swagger UI in two browser tabs
2. Login as Customer 1 in tab 1 → Get token
3. Login as Customer 2 in tab 2 → Get token
4. Both customers try to book the same flight **simultaneously**

**Expected Result:**
- One booking should succeed (status: CONFIRMED)
- Other booking should fail (message: "No seats available")

**Why?** Pessimistic locking ensures only one transaction can access the flight record at a time.

---

### Scenario 4: Testing Transaction Rollback 🔄

#### Setup
Keep trying to book a flight until payment fails

#### What Happens
1. Booking is created with PENDING status
2. Payment processing starts
3. Payment fails (20% chance)
4. Exception is thrown
5. **Transaction is rolled back**
6. Booking is NOT saved to database
7. Flight available seats remain unchanged

#### Verify Rollback
```bash
# Before booking: Check available seats
GET http://localhost:8080/api/flights/{flight-id}
# Response: "availableSeats": 150

# Try booking (if payment fails)
POST http://localhost:8080/api/bookings
# Response: 402 Payment Failed

# After failed booking: Check available seats again
GET http://localhost:8080/api/flights/{flight-id}
# Response: "availableSeats": 150  ← UNCHANGED!
```

---

## Error Scenarios to Test

### 1. Validation Errors
```bash
POST http://localhost:8080/api/auth/register
{
  "name": "",
  "email": "invalid-email",
  "password": "123"
}
```
**Expected**: 400 Bad Request with validation errors

### 2. Duplicate Registration
```bash
POST http://localhost:8080/api/auth/register
{
  "name": "Test User",
  "email": "customer@travel.com",  # Already exists
  "password": "test123",
  "role": "CUSTOMER"
}
```
**Expected**: 409 Conflict

### 3. Invalid Credentials
```bash
POST http://localhost:8080/api/auth/login
{
  "email": "customer@travel.com",
  "password": "wrongpassword"
}
```
**Expected**: 401 Unauthorized

### 4. Unauthorized Access
```bash
GET http://localhost:8080/api/flights
# No Authorization header
```
**Expected**: 403 Forbidden

### 5. Insufficient Inventory
```bash
# Book a flight with 0 available seats
POST http://localhost:8080/api/bookings
{
  "inventoryType": "FLIGHT",
  "inventoryId": "flight-with-zero-seats"
}
```
**Expected**: 400 Bad Request - "No seats available"

### 6. Admin-Only Endpoint as Customer
```bash
POST http://localhost:8080/api/flights
Authorization: Bearer <customer-token>
{
  "flightNumber": "TEST",
  ...
}
```
**Expected**: 403 Forbidden

---

## Using cURL

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "test123",
    "role": "CUSTOMER"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@travel.com",
    "password": "customer123"
  }'
```

### Search Flights
```bash
curl -X GET "http://localhost:8080/api/flights/search?source=New%20York" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Create Booking
```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "inventoryType": "FLIGHT",
    "inventoryId": "FLIGHT_UUID_HERE"
  }'
```

---

## Using Postman

1. **Import Collection**: Create new collection "Travel Booking API"
2. **Set Environment Variable**: Create variable `baseUrl` = `http://localhost:8080`
3. **Set Authorization**: After login, save token to environment variable `token`
4. **Use Token**: In Authorization tab, select "Bearer Token" and use `{{token}}`

---

## Performance Testing

### Concurrent Bookings
Use tools like Apache JMeter or Gatling to simulate multiple users booking simultaneously.

**Test Case**: 100 users trying to book the same flight with 50 seats
**Expected**: Exactly 50 bookings succeed, 50 fail with "insufficient inventory"

---

## Tips for Successful Testing

1. **Always check response status codes**
2. **Save tokens after login/register**
3. **Use Swagger UI for interactive testing**
4. **Check database to verify transaction rollbacks**
5. **Test payment failures by booking multiple times**
6. **Verify inventory count changes after bookings**
7. **Test role-based access by switching tokens**

---

## Database Verification

Connect to PostgreSQL and run:

```sql
-- View all users
SELECT * FROM users;

-- View all flights with available seats
SELECT flight_number, source, destination, available_seats 
FROM flights 
WHERE available_seats > 0;

-- View all confirmed bookings
SELECT * FROM bookings WHERE status = 'CONFIRMED';

-- View payments with their status
SELECT p.id, b.inventory_type, p.amount, p.payment_status 
FROM payments p 
JOIN bookings b ON p.booking_id = b.id;
```

---

Happy Testing! 🚀
