package com.travel.booking.repository;

import com.travel.booking.entity.User;
import com.travel.booking.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User entity
 * Provides CRUD operations and custom query methods
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by email (used for authentication)
     * Email is indexed for fast lookup
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if user exists by email (used for registration validation)
     */
    boolean existsByEmail(String email);

    /**
     * Find all users by role (useful for admin operations)
     */
    List<User> findByRole(UserRole role);
}
