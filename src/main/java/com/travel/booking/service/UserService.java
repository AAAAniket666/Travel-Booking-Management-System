package com.travel.booking.service;

import com.travel.booking.dto.AuthResponse;
import com.travel.booking.dto.LoginRequest;
import com.travel.booking.dto.RegisterRequest;
import com.travel.booking.dto.UserResponse;
import com.travel.booking.entity.User;
import com.travel.booking.exception.AuthenticationException;
import com.travel.booking.exception.DuplicateResourceException;
import com.travel.booking.exception.ResourceNotFoundException;
import com.travel.booking.mapper.EntityMapper;
import com.travel.booking.repository.UserRepository;
import com.travel.booking.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service layer for User and Authentication operations
 * Handles user registration, login, and profile management
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final EntityMapper mapper;

    /**
     * Register a new user
     * @Transactional ensures atomicity
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        logger.info("Attempting to register user with email: {}", request.email());

        // Check if user already exists
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User already exists with email: " + request.email());
        }

        // Create new user with hashed password
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .build();

        User savedUser = userRepository.save(user);
        logger.info("User registered successfully with ID: {}", savedUser.getId());

        // Generate JWT token
        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return mapper.toAuthResponse(savedUser, token);
    }

    /**
     * Authenticate user and generate JWT token
     */
    public AuthResponse login(LoginRequest request) {
        logger.info("Attempting login for user: {}", request.email());

        try {
            // Authenticate using Spring Security
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (Exception e) {
            logger.warn("Login failed for user: {}", request.email());
            throw new AuthenticationException("Invalid email or password");
        }

        // Load user and generate token
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.email()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        logger.info("User logged in successfully: {}", user.getId());
        return mapper.toAuthResponse(user, token);
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapper.toUserResponse(user);
    }

    /**
     * Get user by email
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return mapper.toUserResponse(user);
    }
}
