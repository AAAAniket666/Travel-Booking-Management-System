package com.travel.booking.mapper;

import com.travel.booking.dto.*;
import com.travel.booking.entity.*;
import org.springframework.stereotype.Component;

/**
 * Mapper class for converting between entities and DTOs
 * Uses manual mapping for better control and clarity
 */
@Component
public class EntityMapper {

    // User mappings
    public UserResponse toUserResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }

    public AuthResponse toAuthResponse(User user, String token) {
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                token,
                user.getCreatedAt()
        );
    }

    // Flight mappings
    public FlightResponse toFlightResponse(Flight flight) {
        return new FlightResponse(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getSource(),
                flight.getDestination(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getAvailableSeats(),
                flight.getPrice()
        );
    }

    public Flight toFlightEntity(FlightRequest request) {
        return Flight.builder()
                .flightNumber(request.flightNumber())
                .source(request.source())
                .destination(request.destination())
                .departureTime(request.departureTime())
                .arrivalTime(request.arrivalTime())
                .availableSeats(request.availableSeats())
                .price(request.price())
                .build();
    }

    public void updateFlightEntity(Flight flight, FlightRequest request) {
        flight.setFlightNumber(request.flightNumber());
        flight.setSource(request.source());
        flight.setDestination(request.destination());
        flight.setDepartureTime(request.departureTime());
        flight.setArrivalTime(request.arrivalTime());
        flight.setAvailableSeats(request.availableSeats());
        flight.setPrice(request.price());
    }

    // Hotel mappings
    public HotelResponse toHotelResponse(Hotel hotel) {
        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getLocation(),
                hotel.getAvailableRooms(),
                hotel.getPricePerNight()
        );
    }

    public Hotel toHotelEntity(HotelRequest request) {
        return Hotel.builder()
                .name(request.name())
                .location(request.location())
                .availableRooms(request.availableRooms())
                .pricePerNight(request.pricePerNight())
                .build();
    }

    public void updateHotelEntity(Hotel hotel, HotelRequest request) {
        hotel.setName(request.name());
        hotel.setLocation(request.location());
        hotel.setAvailableRooms(request.availableRooms());
        hotel.setPricePerNight(request.pricePerNight());
    }

    // Booking mappings
    public BookingResponse toBookingResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUser().getId(),
                booking.getUser().getName(),
                booking.getInventoryType(),
                booking.getInventoryId(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getBookingDate(),
                booking.getConfirmedAt(),
                booking.getCancelledAt()
        );
    }

    // Payment mappings
    public PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getAmount(),
                payment.getPaymentStatus(),
                payment.getPaymentDate(),
                payment.getTransactionDetails()
        );
    }
}
