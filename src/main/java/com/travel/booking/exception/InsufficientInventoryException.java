package com.travel.booking.exception;

/**
 * Custom exception for insufficient inventory scenarios
 */
public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException(String message) {
        super(message);
    }
}
