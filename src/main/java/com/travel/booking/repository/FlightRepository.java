package com.travel.booking.repository;

import com.travel.booking.entity.Flight;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Flight entity
 * Provides CRUD operations and custom search/filter methods
 * Uses pessimistic locking for booking operations to prevent race conditions
 */
@Repository
public interface FlightRepository extends JpaRepository<Flight, UUID> {

    /**
     * Find flight by flight number
     */
    Optional<Flight> findByFlightNumber(String flightNumber);

    /**
     * Search flights with filters (paginated)
     * Used by customers/agents to search available flights
     */
    @Query("SELECT f FROM Flight f WHERE " +
           "(:source IS NULL OR LOWER(f.source) LIKE LOWER(CONCAT('%', :source, '%'))) AND " +
           "(:destination IS NULL OR LOWER(f.destination) LIKE LOWER(CONCAT('%', :destination, '%'))) AND " +
           "(:minSeats IS NULL OR f.availableSeats >= :minSeats) AND " +
           "(:departureDate IS NULL OR DATE(f.departureTime) = DATE(:departureDate))")
    Page<Flight> searchFlights(
            @Param("source") String source,
            @Param("destination") String destination,
            @Param("minSeats") Integer minSeats,
            @Param("departureDate") LocalDateTime departureDate,
            Pageable pageable
    );

    /**
     * Find flight by ID with pessimistic write lock
     * This prevents concurrent modifications during booking
     * CRITICAL: This lock ensures no two transactions can book the same seat simultaneously
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Flight f WHERE f.id = :id")
    Optional<Flight> findByIdWithLock(@Param("id") UUID id);

    /**
     * Find all flights with available seats (paginated)
     */
    Page<Flight> findByAvailableSeatsGreaterThan(Integer seats, Pageable pageable);
}
