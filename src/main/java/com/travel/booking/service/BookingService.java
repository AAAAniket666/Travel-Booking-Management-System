package com.travel.booking.service;

import com.travel.booking.dto.BookingRequest;
import com.travel.booking.dto.BookingResponse;
import com.travel.booking.entity.*;
import com.travel.booking.exception.InsufficientInventoryException;
import com.travel.booking.exception.InvalidBookingException;
import com.travel.booking.exception.PaymentFailedException;
import com.travel.booking.exception.ResourceNotFoundException;
import com.travel.booking.mapper.EntityMapper;
import com.travel.booking.repository.BookingRepository;
import com.travel.booking.repository.FlightRepository;
import com.travel.booking.repository.HotelRepository;
import com.travel.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service layer for Booking operations
 * CRITICAL: This service demonstrates ACID transaction handling
 * Uses @Transactional with proper isolation levels to prevent race conditions
 * Implements pessimistic locking to prevent overbooking
 */
@Service
@RequiredArgsConstructor
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final PaymentService paymentService;
    private final EntityMapper mapper;

    /**
     * Create a new booking
     * CRITICAL TRANSACTION HANDLING:
     * - Uses REPEATABLE_READ isolation to prevent phantom reads
     * - Acquires pessimistic write lock on inventory to prevent concurrent modifications
     * - If payment fails, entire transaction is rolled back (ACID compliance)
     * - Inventory is decremented only after successful payment
     */
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public BookingResponse createBooking(UUID userId, BookingRequest request) {
        logger.info("Creating booking for user: {}, inventory type: {}, inventory ID: {}", 
                    userId, request.inventoryType(), request.inventoryId());

        // 1. Validate user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // 2. Get inventory with pessimistic lock to prevent concurrent booking
        BigDecimal price;
        if (request.inventoryType() == InventoryType.FLIGHT) {
            // CRITICAL: Pessimistic write lock prevents two transactions from booking the same seat
            Flight flight = flightRepository.findByIdWithLock(request.inventoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", request.inventoryId()));

            // Check availability
            if (flight.getAvailableSeats() <= 0) {
                throw new InsufficientInventoryException("No seats available for flight: " + flight.getFlightNumber());
            }

            price = flight.getPrice();
        } else {
            // CRITICAL: Pessimistic write lock prevents two transactions from booking the same room
            Hotel hotel = hotelRepository.findByIdWithLock(request.inventoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", request.inventoryId()));

            // Check availability
            if (hotel.getAvailableRooms() <= 0) {
                throw new InsufficientInventoryException("No rooms available for hotel: " + hotel.getName());
            }

            price = hotel.getPricePerNight();
        }

        // 3. Create booking with PENDING status
        Booking booking = Booking.builder()
                .user(user)
                .inventoryType(request.inventoryType())
                .inventoryId(request.inventoryId())
                .status(BookingStatus.PENDING)
                .totalAmount(price)
                .build();

        Booking savedBooking = bookingRepository.save(booking);
        logger.info("Booking created with PENDING status: {}", savedBooking.getId());

        // 4. Process payment (this can fail)
        try {
            Payment payment = paymentService.processPayment(savedBooking);
            
            if (payment.getPaymentStatus() == PaymentStatus.FAILED) {
                // CRITICAL: If payment fails, throw exception to rollback entire transaction
                logger.error("Payment failed for booking: {}", savedBooking.getId());
                throw new PaymentFailedException("Payment processing failed. Booking has been cancelled.");
            }

            // 5. Payment successful - confirm booking and reduce inventory
            savedBooking.setStatus(BookingStatus.CONFIRMED);
            savedBooking.setConfirmedAt(LocalDateTime.now());
            bookingRepository.save(savedBooking);

            // 6. Reduce inventory count
            if (request.inventoryType() == InventoryType.FLIGHT) {
                Flight flight = flightRepository.findByIdWithLock(request.inventoryId()).get();
                flight.setAvailableSeats(flight.getAvailableSeats() - 1);
                flightRepository.save(flight);
                logger.info("Flight {} seats reduced to: {}", flight.getFlightNumber(), flight.getAvailableSeats());
            } else {
                Hotel hotel = hotelRepository.findByIdWithLock(request.inventoryId()).get();
                hotel.setAvailableRooms(hotel.getAvailableRooms() - 1);
                hotelRepository.save(hotel);
                logger.info("Hotel {} rooms reduced to: {}", hotel.getName(), hotel.getAvailableRooms());
            }

            logger.info("Booking confirmed successfully: {}", savedBooking.getId());
            return mapper.toBookingResponse(savedBooking);

        } catch (Exception e) {
            // CRITICAL: Any exception triggers transaction rollback
            // Booking will not be saved, inventory count remains unchanged
            logger.error("Booking failed, transaction will be rolled back: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Cancel a booking
     * @Transactional ensures inventory is restored atomically
     */
    @Transactional
    public BookingResponse cancelBooking(UUID bookingId, UUID userId) {
        logger.info("Cancelling booking: {} for user: {}", bookingId, userId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        // Verify user owns this booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new InvalidBookingException("You don't have permission to cancel this booking");
        }

        // Can only cancel confirmed bookings
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new InvalidBookingException("Only confirmed bookings can be cancelled");
        }

        // Restore inventory
        if (booking.getInventoryType() == InventoryType.FLIGHT) {
            Flight flight = flightRepository.findByIdWithLock(booking.getInventoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Flight", "id", booking.getInventoryId()));
            flight.setAvailableSeats(flight.getAvailableSeats() + 1);
            flightRepository.save(flight);
            logger.info("Flight {} seats restored to: {}", flight.getFlightNumber(), flight.getAvailableSeats());
        } else {
            Hotel hotel = hotelRepository.findByIdWithLock(booking.getInventoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", booking.getInventoryId()));
            hotel.setAvailableRooms(hotel.getAvailableRooms() + 1);
            hotelRepository.save(hotel);
            logger.info("Hotel {} rooms restored to: {}", hotel.getName(), hotel.getAvailableRooms());
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        Booking cancelledBooking = bookingRepository.save(booking);

        logger.info("Booking cancelled successfully: {}", bookingId);
        return mapper.toBookingResponse(cancelledBooking);
    }

    /**
     * Get booking by ID
     */
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(UUID bookingId, UUID userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        // Verify user owns this booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new InvalidBookingException("You don't have permission to view this booking");
        }

        return mapper.toBookingResponse(booking);
    }

    /**
     * Get all bookings for a user (paginated)
     */
    @Transactional(readOnly = true)
    public Page<BookingResponse> getUserBookings(UUID userId, Pageable pageable) {
        logger.info("Fetching bookings for user: {}", userId);
        Page<Booking> bookings = bookingRepository.findByUserId(userId, pageable);
        return bookings.map(mapper::toBookingResponse);
    }

    /**
     * Get all bookings (Admin only - paginated)
     */
    @Transactional(readOnly = true)
    public Page<BookingResponse> getAllBookings(Pageable pageable) {
        logger.info("Fetching all bookings");
        Page<Booking> bookings = bookingRepository.findAll(pageable);
        return bookings.map(mapper::toBookingResponse);
    }
}
