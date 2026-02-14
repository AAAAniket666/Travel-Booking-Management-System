package com.travel.booking.repository;

import com.travel.booking.entity.Booking;
import com.travel.booking.entity.BookingStatus;
import com.travel.booking.entity.InventoryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Booking entity
 * Provides CRUD operations and custom query methods for booking management
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    /**
     * Find all bookings for a specific user (paginated)
     */
    Page<Booking> findByUserId(UUID userId, Pageable pageable);

    /**
     * Find bookings by user and status
     */
    List<Booking> findByUserIdAndStatus(UUID userId, BookingStatus status);

    /**
     * Find bookings by status (for admin/agent)
     */
    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    /**
     * Find bookings by inventory type and ID
     * Useful for checking existing bookings for a specific flight/hotel
     */
    List<Booking> findByInventoryTypeAndInventoryId(InventoryType inventoryType, UUID inventoryId);

    /**
     * Count confirmed bookings for specific inventory
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.inventoryType = :inventoryType " +
           "AND b.inventoryId = :inventoryId AND b.status = 'CONFIRMED'")
    long countConfirmedBookingsByInventory(
            @Param("inventoryType") InventoryType inventoryType,
            @Param("inventoryId") UUID inventoryId
    );

    /**
     * Find all bookings for a user with specific inventory type
     */
    Page<Booking> findByUserIdAndInventoryType(UUID userId, InventoryType inventoryType, Pageable pageable);
}
