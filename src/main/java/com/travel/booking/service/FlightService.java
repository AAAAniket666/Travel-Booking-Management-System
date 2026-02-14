package com.travel.booking.service;

import com.travel.booking.dto.FlightRequest;
import com.travel.booking.dto.FlightResponse;
import com.travel.booking.entity.Flight;
import com.travel.booking.exception.DuplicateResourceException;
import com.travel.booking.exception.ResourceNotFoundException;
import com.travel.booking.mapper.EntityMapper;
import com.travel.booking.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service layer for Flight operations
 * Handles CRUD operations for flight inventory
 */
@Service
@RequiredArgsConstructor
public class FlightService {

    private static final Logger logger = LoggerFactory.getLogger(FlightService.class);

    private final FlightRepository flightRepository;
    private final EntityMapper mapper;

    /**
     * Create a new flight (Admin only)
     * @Transactional ensures data consistency
     */
    @Transactional
    public FlightResponse createFlight(FlightRequest request) {
        logger.info("Creating new flight: {}", request.flightNumber());

        // Check if flight number already exists
        if (flightRepository.findByFlightNumber(request.flightNumber()).isPresent()) {
            throw new DuplicateResourceException("Flight already exists with number: " + request.flightNumber());
        }

        Flight flight = mapper.toFlightEntity(request);
        Flight savedFlight = flightRepository.save(flight);

        logger.info("Flight created successfully with ID: {}", savedFlight.getId());
        return mapper.toFlightResponse(savedFlight);
    }

    /**
     * Update existing flight (Admin only)
     */
    @Transactional
    public FlightResponse updateFlight(UUID id, FlightRequest request) {
        logger.info("Updating flight: {}", id);

        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", id));

        // Check if new flight number conflicts with existing flight
        flightRepository.findByFlightNumber(request.flightNumber())
                .ifPresent(existingFlight -> {
                    if (!existingFlight.getId().equals(id)) {
                        throw new DuplicateResourceException("Flight already exists with number: " + request.flightNumber());
                    }
                });

        mapper.updateFlightEntity(flight, request);
        Flight updatedFlight = flightRepository.save(flight);

        logger.info("Flight updated successfully: {}", id);
        return mapper.toFlightResponse(updatedFlight);
    }

    /**
     * Delete flight (Admin only)
     */
    @Transactional
    public void deleteFlight(UUID id) {
        logger.info("Deleting flight: {}", id);

        if (!flightRepository.existsById(id)) {
            throw new ResourceNotFoundException("Flight", "id", id);
        }

        flightRepository.deleteById(id);
        logger.info("Flight deleted successfully: {}", id);
    }

    /**
     * Get flight by ID
     */
    @Transactional(readOnly = true)
    public FlightResponse getFlightById(UUID id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", id));
        return mapper.toFlightResponse(flight);
    }

    /**
     * Search flights with filters (paginated)
     * Used by customers/agents to find available flights
     */
    @Transactional(readOnly = true)
    public Page<FlightResponse> searchFlights(String source, String destination, 
                                              Integer minSeats, LocalDateTime departureDate, 
                                              Pageable pageable) {
        logger.info("Searching flights - source: {}, destination: {}, minSeats: {}", 
                    source, destination, minSeats);

        Page<Flight> flights = flightRepository.searchFlights(source, destination, minSeats, departureDate, pageable);
        return flights.map(mapper::toFlightResponse);
    }

    /**
     * Get all flights (paginated)
     */
    @Transactional(readOnly = true)
    public Page<FlightResponse> getAllFlights(Pageable pageable) {
        Page<Flight> flights = flightRepository.findAll(pageable);
        return flights.map(mapper::toFlightResponse);
    }
}
