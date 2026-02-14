package com.travel.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main application class for Travel Booking Management System
 * 
 * Key Features:
 * - Spring Boot 3.x with Java 17
 * - PostgreSQL database with Spring Data JPA
 * - JWT-based authentication and authorization
 * - Role-based access control (ADMIN, AGENT, CUSTOMER)
 * - Transaction management with ACID compliance
 * - Pessimistic locking to prevent race conditions
 * - Global exception handling
 * - RESTful API design
 * - Swagger/OpenAPI documentation
 * 
 * @author Travel Booking System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
public class TravelBookingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelBookingSystemApplication.class, args);
    }
}
