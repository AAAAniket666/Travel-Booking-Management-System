package com.travel.booking.dto;

import com.travel.booking.entity.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for authentication response (includes JWT token)
 */
public record AuthResponse(
        UUID userId,
        String name,
        String email,
        UserRole role,
        String token,
        LocalDateTime createdAt
) {}
