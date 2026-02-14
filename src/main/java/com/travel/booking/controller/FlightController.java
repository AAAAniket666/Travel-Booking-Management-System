package com.travel.booking.controller;

import com.travel.booking.dto.ApiResponse;
import com.travel.booking.dto.FlightRequest;
import com.travel.booking.dto.FlightResponse;
import com.travel.booking.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * REST Controller for flight inventory management
 * Admin: Create, Update, Delete
 * All authenticated users: Search and View
 */
@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Tag(name = "Flights", description = "Flight inventory management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create flight", description = "Create a new flight (Admin only)")
    public ResponseEntity<ApiResponse<FlightResponse>> createFlight(@Valid @RequestBody FlightRequest request) {
        FlightResponse response = flightService.createFlight(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Flight created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update flight", description = "Update existing flight (Admin only)")
    public ResponseEntity<ApiResponse<FlightResponse>> updateFlight(
            @PathVariable UUID id,
            @Valid @RequestBody FlightRequest request) {
        FlightResponse response = flightService.updateFlight(id, request);
        return ResponseEntity.ok(ApiResponse.success("Flight updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete flight", description = "Delete a flight (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteFlight(@PathVariable UUID id) {
        flightService.deleteFlight(id);
        return ResponseEntity.ok(ApiResponse.success("Flight deleted successfully", null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get flight by ID", description = "Retrieve flight details by ID")
    public ResponseEntity<ApiResponse<FlightResponse>> getFlightById(@PathVariable UUID id) {
        FlightResponse response = flightService.getFlightById(id);
        return ResponseEntity.ok(ApiResponse.success("Flight retrieved successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search flights", description = "Search flights with filters and pagination")
    public ResponseEntity<ApiResponse<Page<FlightResponse>>> searchFlights(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String destination,
            @RequestParam(required = false) Integer minSeats,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime departureDate,
            @PageableDefault(size = 10, sort = "departureTime", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<FlightResponse> response = flightService.searchFlights(source, destination, minSeats, departureDate, pageable);
        return ResponseEntity.ok(ApiResponse.success("Flights retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all flights", description = "Retrieve all flights with pagination")
    public ResponseEntity<ApiResponse<Page<FlightResponse>>> getAllFlights(
            @PageableDefault(size = 10, sort = "departureTime", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<FlightResponse> response = flightService.getAllFlights(pageable);
        return ResponseEntity.ok(ApiResponse.success("Flights retrieved successfully", response));
    }
}
