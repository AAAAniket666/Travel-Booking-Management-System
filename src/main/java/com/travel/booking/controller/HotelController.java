package com.travel.booking.controller;

import com.travel.booking.dto.ApiResponse;
import com.travel.booking.dto.HotelRequest;
import com.travel.booking.dto.HotelResponse;
import com.travel.booking.service.HotelService;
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
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for hotel inventory management
 * Admin: Create, Update, Delete
 * All authenticated users: Search and View
 */
@RestController
@RequestMapping("/api/hotels")
@RequiredArgsConstructor
@Tag(name = "Hotels", description = "Hotel inventory management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create hotel", description = "Create a new hotel (Admin only)")
    public ResponseEntity<ApiResponse<HotelResponse>> createHotel(@Valid @RequestBody HotelRequest request) {
        HotelResponse response = hotelService.createHotel(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Hotel created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update hotel", description = "Update existing hotel (Admin only)")
    public ResponseEntity<ApiResponse<HotelResponse>> updateHotel(
            @PathVariable UUID id,
            @Valid @RequestBody HotelRequest request) {
        HotelResponse response = hotelService.updateHotel(id, request);
        return ResponseEntity.ok(ApiResponse.success("Hotel updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete hotel", description = "Delete a hotel (Admin only)")
    public ResponseEntity<ApiResponse<Void>> deleteHotel(@PathVariable UUID id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.ok(ApiResponse.success("Hotel deleted successfully", null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Retrieve hotel details by ID")
    public ResponseEntity<ApiResponse<HotelResponse>> getHotelById(@PathVariable UUID id) {
        HotelResponse response = hotelService.getHotelById(id);
        return ResponseEntity.ok(ApiResponse.success("Hotel retrieved successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search hotels", description = "Search hotels with filters and pagination")
    public ResponseEntity<ApiResponse<Page<HotelResponse>>> searchHotels(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer minRooms,
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<HotelResponse> response = hotelService.searchHotels(location, minRooms, pageable);
        return ResponseEntity.ok(ApiResponse.success("Hotels retrieved successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all hotels", description = "Retrieve all hotels with pagination")
    public ResponseEntity<ApiResponse<Page<HotelResponse>>> getAllHotels(
            @PageableDefault(size = 10, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<HotelResponse> response = hotelService.getAllHotels(pageable);
        return ResponseEntity.ok(ApiResponse.success("Hotels retrieved successfully", response));
    }
}
