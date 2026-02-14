package com.travel.booking.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for hotel response
 */
public record HotelResponse(
        UUID id,
        String name,
        String location,
        Integer availableRooms,
        BigDecimal pricePerNight
) {}
