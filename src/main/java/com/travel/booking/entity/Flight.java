package com.travel.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Flight entity representing flight inventory
 * Uses UUID as primary key
 * Indexed on source, destination, and departureTime for fast search queries
 * availableSeats must be >= 0 to prevent overbooking
 */
@Entity
@Table(name = "flights",
       indexes = {
           @Index(name = "idx_flight_source", columnList = "source"),
           @Index(name = "idx_flight_destination", columnList = "destination"),
           @Index(name = "idx_flight_departure", columnList = "departureTime"),
           @Index(name = "idx_flight_number", columnList = "flightNumber")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String flightNumber;

    @Column(nullable = false, length = 100)
    private String source;

    @Column(nullable = false, length = 100)
    private String destination;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    @Column(nullable = false)
    private Integer availableSeats;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Version field for optimistic locking to prevent race conditions during booking
    @Version
    private Long version;

    @PrePersist
    @PreUpdate
    private void validate() {
        if (availableSeats < 0) {
            throw new IllegalStateException("Available seats cannot be negative");
        }
        if (arrivalTime.isBefore(departureTime)) {
            throw new IllegalStateException("Arrival time must be after departure time");
        }
    }
}
