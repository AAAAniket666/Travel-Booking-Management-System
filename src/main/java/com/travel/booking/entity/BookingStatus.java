package com.travel.booking.entity;

/**
 * Booking status enumeration
 * Tracks the lifecycle of a booking
 */
public enum BookingStatus {
    PENDING,    // Booking created but not yet confirmed
    CONFIRMED,  // Booking confirmed and payment processed
    CANCELLED   // Booking cancelled by user or system
}
