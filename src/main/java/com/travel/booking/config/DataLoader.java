package com.travel.booking.config;

import com.travel.booking.entity.*;
import com.travel.booking.repository.FlightRepository;
import com.travel.booking.repository.HotelRepository;
import com.travel.booking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data loader to populate the database with sample data
 * Runs automatically on application startup
 * Creates sample users, flights, and hotels for testing
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    private final UserRepository userRepository;
    private final FlightRepository flightRepository;
    private final HotelRepository hotelRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        logger.info("Starting data initialization...");

        // Load sample users if database is empty
        if (userRepository.count() == 0) {
            loadSampleUsers();
        }

        // Load sample flights if database is empty
        if (flightRepository.count() == 0) {
            loadSampleFlights();
        }

        // Load sample hotels if database is empty
        if (hotelRepository.count() == 0) {
            loadSampleHotels();
        }

        logger.info("Data initialization completed!");
    }

    private void loadSampleUsers() {
        logger.info("Loading sample users...");

        // Admin user
        User admin = User.builder()
                .name("Admin User")
                .email("admin@travel.com")
                .password(passwordEncoder.encode("admin123"))
                .role(UserRole.ADMIN)
                .build();
        userRepository.save(admin);
        logger.info("Created admin user: {}", admin.getEmail());

        // Agent user
        User agent = User.builder()
                .name("Travel Agent")
                .email("agent@travel.com")
                .password(passwordEncoder.encode("agent123"))
                .role(UserRole.AGENT)
                .build();
        userRepository.save(agent);
        logger.info("Created agent user: {}", agent.getEmail());

        // Customer user
        User customer = User.builder()
                .name("John Customer")
                .email("customer@travel.com")
                .password(passwordEncoder.encode("customer123"))
                .role(UserRole.CUSTOMER)
                .build();
        userRepository.save(customer);
        logger.info("Created customer user: {}", customer.getEmail());

        logger.info("Sample users loaded successfully");
    }

    private void loadSampleFlights() {
        logger.info("Loading sample flights...");

        // Flight 1: New York to London
        Flight flight1 = Flight.builder()
                .flightNumber("BA001")
                .source("New York")
                .destination("London")
                .departureTime(LocalDateTime.now().plusDays(5).withHour(10).withMinute(0))
                .arrivalTime(LocalDateTime.now().plusDays(5).withHour(22).withMinute(0))
                .availableSeats(150)
                .price(new BigDecimal("899.99"))
                .build();
        flightRepository.save(flight1);

        // Flight 2: London to Paris
        Flight flight2 = Flight.builder()
                .flightNumber("AF200")
                .source("London")
                .destination("Paris")
                .departureTime(LocalDateTime.now().plusDays(7).withHour(14).withMinute(30))
                .arrivalTime(LocalDateTime.now().plusDays(7).withHour(16).withMinute(45))
                .availableSeats(120)
                .price(new BigDecimal("249.99"))
                .build();
        flightRepository.save(flight2);

        // Flight 3: Paris to Rome
        Flight flight3 = Flight.builder()
                .flightNumber("IB305")
                .source("Paris")
                .destination("Rome")
                .departureTime(LocalDateTime.now().plusDays(10).withHour(9).withMinute(15))
                .arrivalTime(LocalDateTime.now().plusDays(10).withHour(11).withMinute(30))
                .availableSeats(100)
                .price(new BigDecimal("199.99"))
                .build();
        flightRepository.save(flight3);

        // Flight 4: Dubai to Mumbai
        Flight flight4 = Flight.builder()
                .flightNumber("EK401")
                .source("Dubai")
                .destination("Mumbai")
                .departureTime(LocalDateTime.now().plusDays(3).withHour(23).withMinute(45))
                .arrivalTime(LocalDateTime.now().plusDays(4).withHour(5).withMinute(0))
                .availableSeats(200)
                .price(new BigDecimal("599.99"))
                .build();
        flightRepository.save(flight4);

        // Flight 5: Tokyo to Singapore
        Flight flight5 = Flight.builder()
                .flightNumber("SQ500")
                .source("Tokyo")
                .destination("Singapore")
                .departureTime(LocalDateTime.now().plusDays(6).withHour(8).withMinute(0))
                .arrivalTime(LocalDateTime.now().plusDays(6).withHour(15).withMinute(30))
                .availableSeats(180)
                .price(new BigDecimal("749.99"))
                .build();
        flightRepository.save(flight5);

        logger.info("Sample flights loaded successfully");
    }

    private void loadSampleHotels() {
        logger.info("Loading sample hotels...");

        // Hotel 1: London
        Hotel hotel1 = Hotel.builder()
                .name("The Grand London Hotel")
                .location("London")
                .availableRooms(50)
                .pricePerNight(new BigDecimal("299.99"))
                .build();
        hotelRepository.save(hotel1);

        // Hotel 2: Paris
        Hotel hotel2 = Hotel.builder()
                .name("Paris Luxury Suites")
                .location("Paris")
                .availableRooms(40)
                .pricePerNight(new BigDecimal("349.99"))
                .build();
        hotelRepository.save(hotel2);

        // Hotel 3: Rome
        Hotel hotel3 = Hotel.builder()
                .name("Roman Empire Hotel")
                .location("Rome")
                .availableRooms(35)
                .pricePerNight(new BigDecimal("279.99"))
                .build();
        hotelRepository.save(hotel3);

        // Hotel 4: Dubai
        Hotel hotel4 = Hotel.builder()
                .name("Desert Oasis Resort")
                .location("Dubai")
                .availableRooms(100)
                .pricePerNight(new BigDecimal("499.99"))
                .build();
        hotelRepository.save(hotel4);

        // Hotel 5: Tokyo
        Hotel hotel5 = Hotel.builder()
                .name("Tokyo Imperial Hotel")
                .location("Tokyo")
                .availableRooms(60)
                .pricePerNight(new BigDecimal("399.99"))
                .build();
        hotelRepository.save(hotel5);

        // Hotel 6: Mumbai
        Hotel hotel6 = Hotel.builder()
                .name("Mumbai Grand Palace")
                .location("Mumbai")
                .availableRooms(80)
                .pricePerNight(new BigDecimal("199.99"))
                .build();
        hotelRepository.save(hotel6);

        logger.info("Sample hotels loaded successfully");
    }
}
