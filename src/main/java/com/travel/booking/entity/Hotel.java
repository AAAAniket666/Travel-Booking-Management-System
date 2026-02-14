package com.travel.booking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Hotel entity representing hotel inventory
 * Uses UUID as primary key
 * Indexed on location for fast search queries
 * availableRooms must be >= 0 to prevent overbooking
 */
@Entity
@Table(name = "hotels",
       indexes = {
           @Index(name = "idx_hotel_location", columnList = "location"),
           @Index(name = "idx_hotel_name", columnList = "name")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 200)
    private String location;

    @Column(nullable = false)
    private Integer availableRooms;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    // Version field for optimistic locking to prevent race conditions during booking
    @Version
    private Long version;

    @PrePersist
    @PreUpdate
    private void validate() {
        if (availableRooms < 0) {
            throw new IllegalStateException("Available rooms cannot be negative");
        }
    }
}
