package com.travel.booking.exception;

/**
 * Custom exception for invalid booking operations
 */
public class InvalidBookingException extends RuntimeException {
    public InvalidBookingException(String message) {
        super(message);
    }
}
