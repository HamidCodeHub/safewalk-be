package com.safewalk.backend.repository;
import com.safewalk.backend.model.Alert;
import com.safewalk.backend.model.enums.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository  extends JpaRepository<Alert, Long> {

    /**
     * Find all alerts for a trip, ordered by timestamp
     */
    List<Alert> findByTripIdOrderByTimestampDesc(Long tripId);

    /**
     * Find alerts by type for a trip
     */
    List<Alert> findByTripIdAndType(Long tripId, AlertType type);

    /**
     * Find unanswered alerts for a trip
     */
    List<Alert> findByTripIdAndUserRespondedOkFalse(Long tripId);

    /**
     * Find the latest alert for a trip
     */
    Optional<Alert> findFirstByTripIdOrderByTimestampDesc(Long tripId);

    /**
     * Find alerts that need contact calling (user didn't respond OK and contact not yet called)
     */
    @Query("SELECT a FROM Alert a WHERE a.trip.id = :tripId " +
            "AND a.userRespondedOk = false " +
            "AND a.contactCalled = false " +
            "AND a.timestamp < :thresholdTime")
    List<Alert> findAlertsNeedingContactCall(
            @Param("tripId") Long tripId,
            @Param("thresholdTime") LocalDateTime thresholdTime
    );

    /**
     * Count alerts for a trip
     */
    long countByTripId(Long tripId);

    /**
     * Count alerts by type for a trip
     */
    long countByTripIdAndType(Long tripId, AlertType type);

    /**
     * Count unresolved alerts for a trip
     */
    long countByTripIdAndUserRespondedOkFalse(Long tripId);

    /**
     * Find all alerts for a user (across all trips)
     */
    @Query("SELECT a FROM Alert a WHERE a.trip.user.id = :userId " +
            "ORDER BY a.timestamp DESC")
    List<Alert> findByUserId(@Param("userId") Long userId);

    /**
     * Find alerts within a time range
     */
    List<Alert> findByTripIdAndTimestampBetween(
            Long tripId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    /**
     * Find alerts that resulted in contact being called
     */
    List<Alert> findByTripIdAndContactCalledTrue(Long tripId);

    /**
     * Check if trip has any unresolved alerts
     */
    boolean existsByTripIdAndUserRespondedOkFalse(Long tripId);

    /**
     * Delete all alerts for a trip
     */
    void deleteByTripId(Long tripId);

    /**
     * Find recent alerts across all active trips (for monitoring dashboard)
     */
    @Query("SELECT a FROM Alert a WHERE a.trip.status = 'ACTIVE' " +
            "AND a.timestamp >= :since " +
            "ORDER BY a.timestamp DESC")
    List<Alert> findRecentAlertsForActiveTrips(@Param("since") LocalDateTime since);

    /**
     * Get alert statistics for a user
     */
    @Query("SELECT a.type, COUNT(a) FROM Alert a " +
            "WHERE a.trip.user.id = :userId " +
            "GROUP BY a.type")
    List<Object[]> getAlertStatisticsByUser(@Param("userId") Long userId);
}
