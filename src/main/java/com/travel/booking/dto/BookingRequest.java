package com.travel.booking.dto;

import com.travel.booking.entity.InventoryType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * DTO for creating a booking
 */
public record BookingRequest(
        @NotNull(message = "Inventory type is required")
        InventoryType inventoryType,

        @NotNull(message = "Inventory ID is required")
        UUID inventoryId
) {}
