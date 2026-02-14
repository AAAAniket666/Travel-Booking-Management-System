package com.travel.booking.dto;

import com.travel.booking.entity.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for user response (without sensitive data)
 */
public record UserResponse(
        UUID id,
        String name,
        String email,
        UserRole role,
        LocalDateTime createdAt
) {}
