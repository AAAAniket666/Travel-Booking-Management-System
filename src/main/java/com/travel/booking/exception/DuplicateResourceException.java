package com.travel.booking.exception;

/**
 * Custom exception for duplicate resource scenarios
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
