package com.safewalk.backend.service;

import com.safewalk.backend.model.*;
import com.safewalk.backend.model.enums.*;
import com.safewalk.backend.repository.AlertRepository;
import com.safewalk.backend.repository.LocationUpdateRepository;
import com.safewalk.backend.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringService {

    private final TripRepository tripRepository;
    private final LocationUpdateRepository locationUpdateRepository;
    private final AlertRepository alertRepository;
    private final AlertService alertService;

    @Value("${app.trip.max-deviation-meters:500}")
    private int maxDeviationMeters;

    @Value("${app.trip.stopped-timeout-minutes:10}")
    private int stoppedTimeoutMinutes;

    @Value("${app.trip.location-update-interval-seconds:30}")
    private int locationUpdateIntervalSeconds;

    /**
     * Check trip status after each location update
     */
    @Transactional
    public void checkTripStatus(Trip trip, LocationUpdate latestUpdate) {
        log.debug("Checking status for trip ID: {}", trip.getId());

        // Check 1: Excessive deviation from route
        if (isDeviatedFromRoute(trip, latestUpdate)) {
            log.warn("Trip {} has deviated from route", trip.getId());
            alertService.createAlert(trip, AlertType.DEVIATION, "User has deviated from expected route");
        }

        // Check 2: User stopped for too long
        if (isStoppedTooLong(trip)) {
            log.warn("Trip {} user has stopped for too long", trip.getId());
            alertService.createAlert(trip, AlertType.STOPPED, "User has been stopped for an extended period");
        }

        // Check 3: Trip taking too long
        if (isTakingTooLong(trip)) {
            log.warn("Trip {} is taking longer than expected", trip.getId());
            alertService.createAlert(trip, AlertType.TIMEOUT, "Trip is taking longer than estimated time");
        }
    }

    /**
     * Scheduled check for trips without recent updates
     */
    @Scheduled(fixedRate = 60000) // Every minute
    @Transactional
    public void checkForMissingUpdates() {
        log.debug("Checking for trips without recent location updates");

        LocalDateTime threshold = LocalDateTime.now().minusSeconds(locationUpdateIntervalSeconds * 3);
        List<Trip> tripsWithoutUpdates = tripRepository.findActiveTripsWithNoRecentUpdates(threshold);

        for (Trip trip : tripsWithoutUpdates) {
            log.warn("Trip {} has not received location updates", trip.getId());

            // Check if alert already exists
            boolean alertExists = alertRepository.existsByTripIdAndUserRespondedOkFalse(trip.getId());
            if (!alertExists) {
                alertService.createAlert(trip, AlertType.NO_UPDATES, "No location updates received");
            }
        }
    }

    /**
     * Scheduled check for overdue trips
     */
    @Scheduled(fixedRate = 120000) // Every 2 minutes
    @Transactional
    public void checkForOverdueTrips() {
        log.debug("Checking for overdue trips");

        List<Trip> overdueTrips = tripRepository.findOverdueTrips();

        for (Trip trip : overdueTrips) {
            log.warn("Trip {} is overdue", trip.getId());

            // Check if timeout alert already exists
            long timeoutAlerts = alertRepository.countByTripIdAndType(trip.getId(), AlertType.TIMEOUT);
            if (timeoutAlerts == 0) {
                alertService.createAlert(trip, AlertType.TIMEOUT, "Trip duration exceeded estimated time significantly");
            }
        }
    }

    public boolean isOnTrack(Trip trip, LocationUpdate update) {
        // Simple check: is distance decreasing?
        Optional<LocationUpdate> previousUpdate = locationUpdateRepository
                .findRecentLocationUpdates(trip.getId(),
                        org.springframework.data.domain.PageRequest.of(1, 1))
                .stream()
                .findFirst();

        if (previousUpdate.isEmpty()) {
            return true; // First update, assume on track
        }

        return update.getDistanceFromDestination() <= previousUpdate.get().getDistanceFromDestination();
    }

    private boolean isDeviatedFromRoute(Trip trip, LocationUpdate update) {
        // Check if current location is too far from expected route
        // For simplicity, check if distance increased significantly
        Optional<LocationUpdate> previousUpdate = locationUpdateRepository
                .findRecentLocationUpdates(trip.getId(),
                        org.springframework.data.domain.PageRequest.of(1, 1))
                .stream()
                .findFirst();

        if (previousUpdate.isEmpty()) {
            return false;
        }

        // If distance to destination increased by more than maxDeviation
        double distanceIncrease = update.getDistanceFromDestination() - previousUpdate.get().getDistanceFromDestination();
        return distanceIncrease > (maxDeviationMeters / 1000.0); // Convert to km
    }

    private boolean isStoppedTooLong(Trip trip) {
        // Check if user has been stopped (very low speed) for extended period
        List<LocationUpdate> recentUpdates = locationUpdateRepository
                .findRecentLocationUpdates(trip.getId(),
                        org.springframework.data.domain.PageRequest.of(0, 5));

        if (recentUpdates.size() < 3) {
            return false;
        }

        // Check if all recent updates have low/no speed
        long stoppedCount = recentUpdates.stream()
                .filter(u -> u.getSpeed() == null || u.getSpeed() < 5.0)
                .count();

        if (stoppedCount < 3) {
            return false;
        }

        // Check time duration
        LocalDateTime oldestUpdate = recentUpdates.get(recentUpdates.size() - 1).getTimestamp();
        Duration stoppedDuration = Duration.between(oldestUpdate, LocalDateTime.now());

        return stoppedDuration.toMinutes() >= stoppedTimeoutMinutes;
    }

    private boolean isTakingTooLong(Trip trip) {
        Duration elapsed = Duration.between(trip.getStartTime(), LocalDateTime.now());
        long elapsedMinutes = elapsed.toMinutes();

        // Trip is taking too long if it exceeds estimated time by 50%
        return elapsedMinutes > (trip.getEstimatedTimeMinutes() * 1.5);
    }
}
