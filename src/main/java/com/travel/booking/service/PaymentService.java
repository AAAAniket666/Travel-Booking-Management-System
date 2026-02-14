package com.travel.booking.service;

import com.travel.booking.dto.PaymentResponse;
import com.travel.booking.entity.Booking;
import com.travel.booking.entity.Payment;
import com.travel.booking.entity.PaymentStatus;
import com.travel.booking.exception.ResourceNotFoundException;
import com.travel.booking.mapper.EntityMapper;
import com.travel.booking.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;
import java.util.UUID;

/**
 * Service layer for Payment operations
 * Simulates payment processing with random success/failure
 * CRITICAL: Runs within the same transaction as booking
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final EntityMapper mapper;
    private final Random random = new Random();

    /**
     * Process payment for a booking
     * CRITICAL TRANSACTION BEHAVIOR:
     * - Uses REQUIRED propagation (default) to run in same transaction as booking
     * - If payment fails, the entire booking transaction is rolled back
     * - Simulates payment gateway with 80% success rate
     * 
     * @param booking The booking to process payment for
     * @return Payment entity with status
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public Payment processPayment(Booking booking) {
        logger.info("Processing payment for booking: {}", booking.getId());

        // Simulate payment processing delay
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simulate payment gateway response (80% success rate)
        boolean paymentSuccessful = random.nextDouble() < 0.8;
        PaymentStatus status = paymentSuccessful ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

        String transactionDetails = paymentSuccessful 
                ? "Payment processed successfully via gateway" 
                : "Payment declined by gateway";

        Payment payment = Payment.builder()
                .booking(booking)
                .amount(booking.getTotalAmount())
                .paymentStatus(status)
                .transactionDetails(transactionDetails)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        logger.info("Payment {} for booking: {}", status, booking.getId());

        return savedPayment;
    }

    /**
     * Get payment by booking ID
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByBookingId(UUID bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "bookingId", bookingId));
        return mapper.toPaymentResponse(payment);
    }

    /**
     * Get payment by payment ID
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        return mapper.toPaymentResponse(payment);
    }
}
