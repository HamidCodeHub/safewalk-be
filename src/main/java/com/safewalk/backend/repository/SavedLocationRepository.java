package com.safewalk.backend.repository;
import com.safewalk.backend.model.SavedLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavedLocationRepository extends JpaRepository<SavedLocation, Long> {

    /**
     * Find all saved locations for a specific user
     */
    List<SavedLocation> findByUserId(Long userId);

    /**
     * Find all saved locations for a user, ordered by name
     */
    List<SavedLocation> findByUserIdOrderByNameAsc(Long userId);

    /**
     * Find a specific location for a user
     */
    Optional<SavedLocation> findByIdAndUserId(Long locationId, Long userId);

    /**
     * Find a location by name for a specific user
     */
    Optional<SavedLocation> findByUserIdAndName(Long userId, String name);

    /**
     * Check if a location name already exists for a user
     */
    boolean existsByUserIdAndName(Long userId, String name);

    /**
     * Count saved locations for a user
     */
    long countByUserId(Long userId);

    /**
     * Delete all locations for a user
     */
    void deleteByUserId(Long userId);

    /**
     * Find locations within a certain distance from given coordinates
     * (Using Haversine formula approximation)
     */
    @Query("SELECT sl FROM SavedLocation sl WHERE sl.user.id = :userId " +
            "AND (6371 * acos(cos(radians(:latitude)) * cos(radians(sl.latitude)) * " +
            "cos(radians(sl.longitude) - radians(:longitude)) + " +
            "sin(radians(:latitude)) * sin(radians(sl.latitude)))) <= :radiusKm")
    List<SavedLocation> findLocationsNearby(
            @Param("userId") Long userId,
            @Param("latitude") Double latitude,
            @Param("longitude") Double longitude,
            @Param("radiusKm") Double radiusKm
    );
}
