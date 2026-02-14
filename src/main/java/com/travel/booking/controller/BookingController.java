package com.travel.booking.controller;

import com.travel.booking.dto.ApiResponse;
import com.travel.booking.dto.BookingRequest;
import com.travel.booking.dto.BookingResponse;
import com.travel.booking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for booking management
 * Handles booking creation, cancellation, and retrieval
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class BookingController {

    private final BookingService bookingService;
    private final com.travel.booking.repository.UserRepository userRepository;

    /**
     * Helper method to get current user ID from authentication
     */
    private UUID getCurrentUserId(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    @PostMapping
    @Operation(summary = "Create booking", description = "Create a new booking for flight or hotel")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            @Valid @RequestBody BookingRequest request,
            Authentication authentication) {
        UUID userId = getCurrentUserId(authentication);
        BookingResponse response = bookingService.createBooking(userId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Booking created successfully", response));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel booking", description = "Cancel an existing confirmed booking")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable UUID id,
            Authentication authentication) {
        UUID userId = getCurrentUserId(authentication);
        BookingResponse response = bookingService.cancelBooking(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Booking cancelled successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID", description = "Retrieve booking details by ID")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(
            @PathVariable UUID id,
            Authentication authentication) {
        UUID userId = getCurrentUserId(authentication);
        BookingResponse response = bookingService.getBookingById(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Booking retrieved successfully", response));
    }

    @GetMapping("/my-bookings")
    @Operation(summary = "Get my bookings", description = "Retrieve all bookings for the authenticated user")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getMyBookings(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "bookingDate", direction = Sort.Direction.DESC) Pageable pageable) {
        UUID userId = getCurrentUserId(authentication);
        Page<BookingResponse> response = bookingService.getUserBookings(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Bookings retrieved successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all bookings", description = "Retrieve all bookings (Admin only)")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getAllBookings(
            @PageableDefault(size = 10, sort = "bookingDate", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<BookingResponse> response = bookingService.getAllBookings(pageable);
        return ResponseEntity.ok(ApiResponse.success("All bookings retrieved successfully", response));
    }
}
