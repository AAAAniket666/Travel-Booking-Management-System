package com.travel.booking.repository;

import com.travel.booking.entity.Hotel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Hotel entity
 * Provides CRUD operations and custom search/filter methods
 * Uses pessimistic locking for booking operations to prevent race conditions
 */
@Repository
public interface HotelRepository extends JpaRepository<Hotel, UUID> {

    /**
     * Search hotels by location (paginated)
     * Used by customers/agents to find hotels in specific locations
     */
    Page<Hotel> findByLocationContainingIgnoreCase(String location, Pageable pageable);

    /**
     * Search hotels with filters (paginated)
     */
    @Query("SELECT h FROM Hotel h WHERE " +
           "(:location IS NULL OR LOWER(h.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:minRooms IS NULL OR h.availableRooms >= :minRooms)")
    Page<Hotel> searchHotels(
            @Param("location") String location,
            @Param("minRooms") Integer minRooms,
            Pageable pageable
    );

    /**
     * Find hotel by ID with pessimistic write lock
     * This prevents concurrent modifications during booking
     * CRITICAL: This lock ensures no two transactions can book the same room simultaneously
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM Hotel h WHERE h.id = :id")
    Optional<Hotel> findByIdWithLock(@Param("id") UUID id);

    /**
     * Find all hotels with available rooms (paginated)
     */
    Page<Hotel> findByAvailableRoomsGreaterThan(Integer rooms, Pageable pageable);
}
