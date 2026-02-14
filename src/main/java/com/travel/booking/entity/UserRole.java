package com.travel.booking.entity;

/**
 * User role enumeration
 * Defines the three types of users in the system
 */
public enum UserRole {
    ADMIN,    // System administrator with full access
    AGENT,    // Travel agent who can manage bookings for customers
    CUSTOMER  // End customer who can search and book travel
}
