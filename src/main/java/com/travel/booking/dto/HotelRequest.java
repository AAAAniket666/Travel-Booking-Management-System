package com.travel.booking.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO for creating/updating hotel
 */
public record HotelRequest(
        @NotBlank(message = "Hotel name is required")
        String name,

        @NotBlank(message = "Location is required")
        String location,

        @NotNull(message = "Available rooms is required")
        @Min(value = 0, message = "Available rooms must be non-negative")
        Integer availableRooms,

        @NotNull(message = "Price per night is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
        BigDecimal pricePerNight
) {}
