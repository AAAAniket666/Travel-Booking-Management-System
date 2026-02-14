# 🚀 Quick Start Guide

Get the Travel Booking System up and running in 5 minutes!

## ⚡ Quick Setup

### Step 1: Check Prerequisites (1 minute)
```bash
# Check Java version (need 17+)
java -version

# Check PostgreSQL (need any recent version)
psql --version

# Check Maven
mvn -version
```

### Step 2: Create Database (30 seconds)
```bash
# Connect to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE travel_booking_db;

# Exit
\q
```

### Step 3: Configure Database Connection (30 seconds)
Open `src/main/resources/application.yml` and update:
```yaml
spring:
  datasource:
    username: postgres        # Your PostgreSQL username
    password: your_password   # Your PostgreSQL password
```

### Step 4: Build & Run (2 minutes)
```bash
# Navigate to project directory
cd c:\SpringBoot_Workplace\travel-booking-management-system

# Build (first time only)
mvn clean install

# Run
mvn spring-boot:run
```

Wait for: `Started TravelBookingSystemApplication in X seconds`

### Step 5: Test the API (1 minute)
Open your browser: **http://localhost:8080/swagger-ui.html**

## 🎯 First API Call

### 1. Register a User
In Swagger UI:
1. Find **Authentication** section
2. Click **POST /api/auth/register**
3. Click **Try it out**
4. Use this JSON:
```json
{
  "name": "Test User",
  "email": "test@example.com",
  "password": "test123",
  "role": "CUSTOMER"
}
```
5. Click **Execute**
6. **Copy the token from the response!**

### 2. Authorize in Swagger
1. Click the **Authorize** button (top right)
2. Paste your token
3. Click **Authorize**
4. Click **Close**

### 3. Search Flights
1. Find **Flights** section
2. Click **GET /api/flights/search**
3. Click **Try it out**
4. Enter `source`: New York
5. Click **Execute**
6. See the flight results!

### 4. Make a Booking
1. Copy a `flight id` from the search results
2. Find **Bookings** section
3. Click **POST /api/bookings**
4. Click **Try it out**
5. Use this JSON (replace the id):
```json
{
  "inventoryType": "FLIGHT",
  "inventoryId": "paste-flight-id-here"
}
```
6. Click **Execute**
7. Check if payment succeeded! (80% chance)

## 🔑 Pre-loaded Users

Try logging in with these accounts:

```json
// Admin User
{
  "email": "admin@travel.com",
  "password": "admin123"
}

// Agent User
{
  "email": "agent@travel.com",
  "password": "agent123"
}

// Customer User
{
  "email": "customer@travel.com",
  "password": "customer123"
}
```

## 📊 What's Already Loaded?

The system automatically loads sample data:
- ✅ 3 sample users (admin, agent, customer)
- ✅ 5 sample flights
- ✅ 6 sample hotels

## 🐛 Troubleshooting

### Problem: "Cannot connect to database"
**Solution**: 
- Make sure PostgreSQL is running
- Check username/password in application.yml
- Verify database exists: `psql -U postgres -c "\l"`

### Problem: "Port 8080 already in use"
**Solution**: 
- Stop other applications on port 8080
- Or change port in application.yml:
```yaml
server:
  port: 8081
```

### Problem: "BUILD FAILURE"
**Solution**:
- Make sure you have Java 17 or higher
- Try: `mvn clean install -U` (force update dependencies)

### Problem: "Authentication failed"
**Solution**:
- Make sure you copied the full token
- Token should start with: `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
- Don't add "Bearer" in Swagger (it's automatic)

## 📝 Common Tasks

### View Database Tables
```sql
psql -U postgres -d travel_booking_db

-- See all users
SELECT * FROM users;

-- See all flights
SELECT * FROM flights;

-- See all bookings
SELECT * FROM bookings;

-- Exit
\q
```

### Restart Fresh (Clear all data)
```sql
psql -U postgres

DROP DATABASE travel_booking_db;
CREATE DATABASE travel_booking_db;

\q
```

Then restart the application - sample data will reload!

### Run in Development Mode
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

This uses `application-dev.yml` which:
- Recreates database schema on each start
- Shows more detailed logs
- Includes full stack traces

## 🎬 Demo Scenario

Want to show off the project? Follow this script:

1. **Open Swagger**: Show the API documentation
2. **Register**: Create a new customer account
3. **Search Flights**: Demo the search functionality
4. **Create Booking**: Show the booking process
5. **Check Flight**: Show that available seats decreased
6. **View Bookings**: Show user's booking history
7. **Cancel Booking**: Show cancellation restores seats
8. **Payment Failure**: Keep booking until payment fails - show rollback!

## 📖 Next Steps

After getting it running:
1. Read [README.md](README.md) for complete documentation
2. Try [API_TESTING_GUIDE.md](API_TESTING_GUIDE.md) for more test scenarios
3. Review [database-schema.sql](database-schema.sql) for database structure
4. Check [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) for implementation details

## ⚠️ Important Notes

1. **Payment Success Rate**: Payments succeed 80% of the time (simulated)
2. **Transaction Rollback**: When payment fails, booking is NOT saved
3. **Concurrency**: Try booking the same flight simultaneously - only one succeeds!
4. **JWT Expiration**: Tokens expire after 24 hours
5. **Sample Data**: Loaded automatically on first startup

## 🎉 You're Ready!

The application is running and ready to use. Enjoy exploring the Travel Booking System!

---

**Need Help?**
- Check the detailed [README.md](README.md)
- Review inline code comments
- Check the Swagger UI for API details
