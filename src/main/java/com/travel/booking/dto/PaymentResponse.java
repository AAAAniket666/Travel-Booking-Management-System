package com.travel.booking.dto;

import com.travel.booking.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for payment response
 */
public record PaymentResponse(
        UUID id,
        UUID bookingId,
        BigDecimal amount,
        PaymentStatus paymentStatus,
        LocalDateTime paymentDate,
        String transactionDetails
) {}
