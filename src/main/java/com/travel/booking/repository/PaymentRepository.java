package com.travel.booking.repository;

import com.travel.booking.entity.Payment;
import com.travel.booking.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Payment entity
 * Provides CRUD operations and custom query methods for payment management
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    /**
     * Find payment by booking ID
     * One-to-one relationship, so at most one payment per booking
     */
    Optional<Payment> findByBookingId(UUID bookingId);

    /**
     * Find payments by status (paginated)
     * Useful for admin to track successful/failed payments
     */
    Page<Payment> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);

    /**
     * Check if payment exists for a booking
     */
    boolean existsByBookingId(UUID bookingId);
}
