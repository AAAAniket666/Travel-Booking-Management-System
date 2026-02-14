package com.travel.booking.service;

import com.travel.booking.dto.HotelRequest;
import com.travel.booking.dto.HotelResponse;
import com.travel.booking.entity.Hotel;
import com.travel.booking.exception.ResourceNotFoundException;
import com.travel.booking.mapper.EntityMapper;
import com.travel.booking.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service layer for Hotel operations
 * Handles CRUD operations for hotel inventory
 */
@Service
@RequiredArgsConstructor
public class HotelService {

    private static final Logger logger = LoggerFactory.getLogger(HotelService.class);

    private final HotelRepository hotelRepository;
    private final EntityMapper mapper;

    /**
     * Create a new hotel (Admin only)
     * @Transactional ensures data consistency
     */
    @Transactional
    public HotelResponse createHotel(HotelRequest request) {
        logger.info("Creating new hotel: {}", request.name());

        Hotel hotel = mapper.toHotelEntity(request);
        Hotel savedHotel = hotelRepository.save(hotel);

        logger.info("Hotel created successfully with ID: {}", savedHotel.getId());
        return mapper.toHotelResponse(savedHotel);
    }

    /**
     * Update existing hotel (Admin only)
     */
    @Transactional
    public HotelResponse updateHotel(UUID id, HotelRequest request) {
        logger.info("Updating hotel: {}", id);

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));

        mapper.updateHotelEntity(hotel, request);
        Hotel updatedHotel = hotelRepository.save(hotel);

        logger.info("Hotel updated successfully: {}", id);
        return mapper.toHotelResponse(updatedHotel);
    }

    /**
     * Delete hotel (Admin only)
     */
    @Transactional
    public void deleteHotel(UUID id) {
        logger.info("Deleting hotel: {}", id);

        if (!hotelRepository.existsById(id)) {
            throw new ResourceNotFoundException("Hotel", "id", id);
        }

        hotelRepository.deleteById(id);
        logger.info("Hotel deleted successfully: {}", id);
    }

    /**
     * Get hotel by ID
     */
    @Transactional(readOnly = true)
    public HotelResponse getHotelById(UUID id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        return mapper.toHotelResponse(hotel);
    }

    /**
     * Search hotels with filters (paginated)
     * Used by customers/agents to find available hotels
     */
    @Transactional(readOnly = true)
    public Page<HotelResponse> searchHotels(String location, Integer minRooms, Pageable pageable) {
        logger.info("Searching hotels - location: {}, minRooms: {}", location, minRooms);

        Page<Hotel> hotels = hotelRepository.searchHotels(location, minRooms, pageable);
        return hotels.map(mapper::toHotelResponse);
    }

    /**
     * Get all hotels (paginated)
     */
    @Transactional(readOnly = true)
    public Page<HotelResponse> getAllHotels(Pageable pageable) {
        Page<Hotel> hotels = hotelRepository.findAll(pageable);
        return hotels.map(mapper::toHotelResponse);
    }
}
