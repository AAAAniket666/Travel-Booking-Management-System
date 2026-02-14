package com.travel.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payment entity representing payment transactions
 * Uses UUID as primary key
 * One-to-one relationship with Booking
 * Indexed on bookingId for fast lookups
 * Payment status determines if booking should be confirmed or rolled back
 */
@Entity
@Table(name = "payments",
       indexes = {
           @Index(name = "idx_payment_booking", columnList = "booking_id"),
           @Index(name = "idx_payment_status", columnList = "paymentStatus")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // One-to-one relationship with Booking
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus paymentStatus;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime paymentDate;

    @Column(length = 500)
    private String transactionDetails; // Optional field for storing payment gateway response
}
