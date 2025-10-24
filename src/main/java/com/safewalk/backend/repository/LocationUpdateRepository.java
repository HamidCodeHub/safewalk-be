package com.safewalk.backend.repository;
import com.safewalk.backend.model.LocationUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LocationUpdateRepository extends JpaRepository<LocationUpdate, Long> {

    /**
     * Find all location updates for a trip, ordered by timestamp
     */
    List<LocationUpdate> findByTripIdOrderByTimestampDesc(Long tripId);

    /**
     * Find location updates within a time range
     */
    List<LocationUpdate> findByTripIdAndTimestampBetween(
            Long tripId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * Get the latest location update for a trip
     */
    Optional<LocationUpdate> findFirstByTripIdOrderByTimestampDesc(Long tripId);

    /**
     * Get the first location update for a trip
     */
    Optional<LocationUpdate> findFirstByTripIdOrderByTimestampAsc(Long tripId);

    /**
     * Count location updates for a trip
     */
    long countByTripId(Long tripId);

    /**
     * Find recent location updates (last N updates)
     */
    @Query("SELECT lu FROM LocationUpdate lu WHERE lu.trip.id = :tripId " +
            "ORDER BY lu.timestamp DESC")
    List<LocationUpdate> findRecentLocationUpdates(
            @Param("tripId") Long tripId,
            org.springframework.data.domain.Pageable pageable
    );

    /**
     * Calculate average speed for a trip
     */
    @Query("SELECT AVG(lu.speed) FROM LocationUpdate lu " +
            "WHERE lu.trip.id = :tripId AND lu.speed IS NOT NULL")
    Optional<Double> calculateAverageSpeed(@Param("tripId") Long tripId);

    /**
     * Find location updates where user was stopped (speed < threshold)
     */
    @Query("SELECT lu FROM LocationUpdate lu WHERE lu.trip.id = :tripId " +
            "AND (lu.speed IS NULL OR lu.speed < :speedThreshold) " +
            "ORDER BY lu.timestamp DESC")
    List<LocationUpdate> findStoppedLocations(
            @Param("tripId") Long tripId,
            @Param("speedThreshold") Double speedThreshold
    );

    /**
     * Delete all location updates for a trip
     */
    void deleteByTripId(Long tripId);

    /**
     * Find location updates older than a certain date (for cleanup)
     */
    List<LocationUpdate> findByTimestampBefore(LocalDateTime date);

    /**
     * Get distance traveled (sum of distances between consecutive points)
     */
    @Query("SELECT SUM(lu.distanceFromDestination) FROM LocationUpdate lu WHERE lu.trip.id = :tripId")
    Optional<Double> calculateTotalDistance(@Param("tripId") Long tripId);
}
