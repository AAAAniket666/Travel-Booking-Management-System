package com.travel.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for flight response
 */
public record FlightResponse(
        UUID id,
        String flightNumber,
        String source,
        String destination,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        Integer availableSeats,
        BigDecimal price
) {}
