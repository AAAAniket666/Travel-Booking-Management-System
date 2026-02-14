package com.travel.booking.dto;

import com.travel.booking.entity.BookingStatus;
import com.travel.booking.entity.InventoryType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for booking response
 */
public record BookingResponse(
        UUID id,
        UUID userId,
        String userName,
        InventoryType inventoryType,
        UUID inventoryId,
        BookingStatus status,
        BigDecimal totalAmount,
        LocalDateTime bookingDate,
        LocalDateTime confirmedAt,
        LocalDateTime cancelledAt
) {}
