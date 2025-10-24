package com.safewalk.backend.repository;

import com.safewalk.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email (used for authentication)
     */
    Optional<User> findByEmail(String email);

    /**
     * Find user by phone number
     */
    Optional<User> findByPhoneNumber(String phoneNumber);

    /**
     * Check if email already exists
     */
    boolean existsByEmail(String email);

    /**
     * Check if phone number already exists
     */
    boolean existsByPhoneNumber(String phoneNumber);

    /**
     * Find user with their trusted contacts eagerly loaded
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.trustedContacts WHERE u.id = :userId")
    Optional<User> findByIdWithTrustedContacts(@Param("userId") Long userId);

    /**
     * Find user with their saved locations eagerly loaded
     */
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.savedLocations WHERE u.id = :userId")
    Optional<User> findByIdWithSavedLocations(@Param("userId") Long userId);

    /**
     * Find user with all relationships eagerly loaded
     */
    @Query("SELECT DISTINCT u FROM User u " +
            "LEFT JOIN FETCH u.trustedContacts " +
            "LEFT JOIN FETCH u.savedLocations " +
            "WHERE u.id = :userId")
    Optional<User> findByIdWithAllRelations(@Param("userId") Long userId);

}
