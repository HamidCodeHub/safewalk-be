package com.safewalk.backend.repository;
import com.safewalk.backend.model.Trip;
import com.safewalk.backend.model.enums.TripStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

    /**
     * Find active trip for a user
     */
    Optional<Trip> findByUserIdAndStatus(Long userId, TripStatus status);

    /**
     * Find all trips for a user
     */
    List<Trip> findByUserIdOrderByStartTimeDesc(Long userId);

    /**
     * Find trips by user and status
     */
    List<Trip> findByUserIdAndStatusOrderByStartTimeDesc(Long userId, TripStatus status);

    /**
     * Find trip with location updates eagerly loaded
     */
    @Query("SELECT t FROM Trip t LEFT JOIN FETCH t.locationUpdates WHERE t.id = :tripId")
    Optional<Trip> findByIdWithLocationUpdates(@Param("tripId") Long tripId);

    /**
     * Find trip with alerts eagerly loaded
     */
    @Query("SELECT t FROM Trip t LEFT JOIN FETCH t.alerts WHERE t.id = :tripId")
    Optional<Trip> findByIdWithAlerts(@Param("tripId") Long tripId);

    /**
     * Find trip with all relationships eagerly loaded
     */
    @Query("SELECT DISTINCT t FROM Trip t " +
            "LEFT JOIN FETCH t.locationUpdates " +
            "LEFT JOIN FETCH t.alerts " +
            "LEFT JOIN FETCH t.destination " +
            "WHERE t.id = :tripId")
    Optional<Trip> findByIdWithAllRelations(@Param("tripId") Long tripId);

    /**
     * Check if user has an active trip
     */
    boolean existsByUserIdAndStatus(Long userId, TripStatus status);

    /**
     * Find all active trips (for monitoring service)
     */
    List<Trip> findByStatus(TripStatus status);

    /**
     * Find active trips that haven't received location updates in a while
     */
    @Query("SELECT t FROM Trip t WHERE t.status = 'ACTIVE' " +
            "AND t.lastLocationUpdateTime < :thresholdTime")
    List<Trip> findActiveTripsWithNoRecentUpdates(@Param("thresholdTime") LocalDateTime thresholdTime);

    /**
     * Find trips that have been active for longer than expected
     */
    @Query("SELECT t FROM Trip t WHERE t.status = 'ACTIVE' " +
            "AND FUNCTION('TIMESTAMPDIFF', MINUTE, t.startTime, CURRENT_TIMESTAMP) > (t.estimatedTimeMinutes * 1.5)")
    List<Trip> findOverdueTrips();

    /**
     * Count trips by user
     */
    long countByUserId(Long userId);

    /**
     * Count trips by user and status
     */
    long countByUserIdAndStatus(Long userId, TripStatus status);

    /**
     * Find trips within a date range
     */
    List<Trip> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Delete all trips for a user
     */
    void deleteByUserId(Long userId);

    /**
     * Find trip by ID and user ID (for authorization)
     */
    Optional<Trip> findByIdAndUserId(Long tripId, Long userId);
}
