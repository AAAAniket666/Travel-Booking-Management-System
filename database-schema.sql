-- =====================================================
-- Travel Booking Management System - Database Schema
-- =====================================================
-- This file documents the database structure
-- JPA will auto-generate these tables based on entities
-- =====================================================

-- =====================================================
-- TABLE: users
-- Purpose: Store user accounts with role-based access
-- =====================================================
CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,  -- BCrypt hashed
    role VARCHAR(20) NOT NULL,       -- ADMIN, AGENT, CUSTOMER
    created_at TIMESTAMP NOT NULL
);

-- Indexes for fast lookup
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_role ON users(role);

-- =====================================================
-- TABLE: flights
-- Purpose: Store flight inventory
-- =====================================================
CREATE TABLE flights (
    id UUID PRIMARY KEY,
    flight_number VARCHAR(20) NOT NULL UNIQUE,
    source VARCHAR(100) NOT NULL,
    destination VARCHAR(100) NOT NULL,
    departure_time TIMESTAMP NOT NULL,
    arrival_time TIMESTAMP NOT NULL,
    available_seats INTEGER NOT NULL CHECK (available_seats >= 0),
    price DECIMAL(10, 2) NOT NULL CHECK (price > 0),
    version BIGINT NOT NULL DEFAULT 0  -- For optimistic locking
);

-- Indexes for search performance
CREATE INDEX idx_flight_source ON flights(source);
CREATE INDEX idx_flight_destination ON flights(destination);
CREATE INDEX idx_flight_departure ON flights(departure_time);
CREATE INDEX idx_flight_number ON flights(flight_number);

-- =====================================================
-- TABLE: hotels
-- Purpose: Store hotel inventory
-- =====================================================
CREATE TABLE hotels (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    location VARCHAR(200) NOT NULL,
    available_rooms INTEGER NOT NULL CHECK (available_rooms >= 0),
    price_per_night DECIMAL(10, 2) NOT NULL CHECK (price_per_night > 0),
    version BIGINT NOT NULL DEFAULT 0  -- For optimistic locking
);

-- Indexes for search performance
CREATE INDEX idx_hotel_location ON hotels(location);
CREATE INDEX idx_hotel_name ON hotels(name);

-- =====================================================
-- TABLE: bookings
-- Purpose: Store booking records for flights/hotels
-- =====================================================
CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    inventory_type VARCHAR(20) NOT NULL,  -- FLIGHT or HOTEL
    inventory_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL,          -- PENDING, CONFIRMED, CANCELLED
    total_amount DECIMAL(10, 2) NOT NULL,
    booking_date TIMESTAMP NOT NULL,
    confirmed_at TIMESTAMP,
    cancelled_at TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Indexes for query performance
CREATE INDEX idx_booking_user ON bookings(user_id);
CREATE INDEX idx_booking_status ON bookings(status);
CREATE INDEX idx_booking_date ON bookings(booking_date);

-- =====================================================
-- TABLE: payments
-- Purpose: Store payment transaction records
-- =====================================================
CREATE TABLE payments (
    id UUID PRIMARY KEY,
    booking_id UUID NOT NULL UNIQUE,
    amount DECIMAL(10, 2) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,  -- SUCCESS, FAILED
    payment_date TIMESTAMP NOT NULL,
    transaction_details VARCHAR(500),
    FOREIGN KEY (booking_id) REFERENCES bookings(id)
);

-- Indexes for query performance
CREATE INDEX idx_payment_booking ON payments(booking_id);
CREATE INDEX idx_payment_status ON payments(payment_status);

-- =====================================================
-- SAMPLE QUERIES
-- =====================================================

-- Find all confirmed bookings for a user
SELECT b.id, b.inventory_type, b.total_amount, b.booking_date
FROM bookings b
WHERE b.user_id = 'user-uuid-here' AND b.status = 'CONFIRMED'
ORDER BY b.booking_date DESC;

-- Find available flights from source to destination
SELECT f.flight_number, f.source, f.destination, 
       f.departure_time, f.available_seats, f.price
FROM flights f
WHERE f.source ILIKE '%New York%' 
  AND f.destination ILIKE '%London%'
  AND f.available_seats > 0
  AND f.departure_time > NOW()
ORDER BY f.departure_time;

-- Find available hotels in a location
SELECT h.name, h.location, h.available_rooms, h.price_per_night
FROM hotels h
WHERE h.location ILIKE '%Paris%'
  AND h.available_rooms > 0
ORDER BY h.price_per_night;

-- Get booking details with user and payment info
SELECT b.id AS booking_id,
       u.name AS customer_name,
       u.email AS customer_email,
       b.inventory_type,
       b.status AS booking_status,
       b.total_amount,
       p.payment_status,
       b.booking_date
FROM bookings b
JOIN users u ON b.user_id = u.id
LEFT JOIN payments p ON p.booking_id = b.id
WHERE b.status = 'CONFIRMED'
ORDER BY b.booking_date DESC;

-- Count bookings by status
SELECT status, COUNT(*) as count
FROM bookings
GROUP BY status;

-- Revenue by inventory type
SELECT inventory_type, 
       SUM(total_amount) as total_revenue,
       COUNT(*) as booking_count
FROM bookings
WHERE status = 'CONFIRMED'
GROUP BY inventory_type;

-- Most booked flights
SELECT f.flight_number, f.source, f.destination,
       COUNT(b.id) as booking_count
FROM flights f
JOIN bookings b ON b.inventory_id = f.id AND b.inventory_type = 'FLIGHT'
WHERE b.status = 'CONFIRMED'
GROUP BY f.id, f.flight_number, f.source, f.destination
ORDER BY booking_count DESC
LIMIT 10;

-- Payment success rate
SELECT 
    COUNT(*) as total_payments,
    SUM(CASE WHEN payment_status = 'SUCCESS' THEN 1 ELSE 0 END) as successful,
    SUM(CASE WHEN payment_status = 'FAILED' THEN 1 ELSE 0 END) as failed,
    ROUND(100.0 * SUM(CASE WHEN payment_status = 'SUCCESS' THEN 1 ELSE 0 END) / COUNT(*), 2) as success_rate
FROM payments;
