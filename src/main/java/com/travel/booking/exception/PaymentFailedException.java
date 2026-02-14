package com.travel.booking.exception;

/**
 * Custom exception for payment failures
 */
public class PaymentFailedException extends RuntimeException {
    public PaymentFailedException(String message) {
        super(message);
    }
}
