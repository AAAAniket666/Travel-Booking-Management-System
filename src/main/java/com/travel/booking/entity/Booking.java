package com.travel.booking.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Booking entity representing a travel booking (Flight or Hotel)
 * Uses UUID as primary key
 * Indexed on userId and status for fast queries
 * Foreign key constraints ensure referential integrity
 * @Transactional operations will handle concurrent booking attempts
 */
@Entity
@Table(name = "bookings",
       indexes = {
           @Index(name = "idx_booking_user", columnList = "user_id"),
           @Index(name = "idx_booking_status", columnList = "status"),
           @Index(name = "idx_booking_date", columnList = "bookingDate")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Foreign key to User entity
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InventoryType inventoryType;

    // This can reference either Flight or Hotel based on inventoryType
    @Column(nullable = false)
    private UUID inventoryId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime bookingDate;

    @Column
    private LocalDateTime confirmedAt;

    @Column
    private LocalDateTime cancelledAt;
}
