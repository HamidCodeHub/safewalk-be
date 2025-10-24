package com.safewalk.backend.service;

import com.safewalk.backend.dto.LocationUpdateRequest;
import com.safewalk.backend.dto.LocationUpdateResponse;
import com.safewalk.backend.exception.BusinessException;
import com.safewalk.backend.exception.ResourceNotFoundException;
import com.safewalk.backend.model.LocationUpdate;
import com.safewalk.backend.model.Trip;
import com.safewalk.backend.model.enums.TripStatus;
import com.safewalk.backend.repository.LocationUpdateRepository;
import com.safewalk.backend.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocationUpdateService {

    private final LocationUpdateRepository locationUpdateRepository;
    private final TripRepository tripRepository;
    private final MonitoringService monitoringService;

    @Transactional
    public LocationUpdateResponse addLocationUpdate(Long userId, Long tripId, LocationUpdateRequest request) {
        log.debug("Adding location update for trip ID: {}", tripId);

        Trip trip = tripRepository.findByIdAndUserId(tripId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        if (trip.getStatus() != TripStatus.ACTIVE) {
            throw new BusinessException("Cannot update location for inactive trip");
        }

        // Calculate distance to destination
        double distanceToDestination = calculateDistance(
                request.getLatitude(), request.getLongitude(),
                trip.getDestination().getLatitude(), trip.getDestination().getLongitude()
        );

        LocationUpdate locationUpdate = LocationUpdate.builder()
                .trip(trip)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .accuracy(request.getAccuracy())
                .timestamp(request.getTimestamp() != null ? request.getTimestamp() : LocalDateTime.now())
                .distanceFromDestination(distanceToDestination)
                .speed(request.getSpeed())
                .build();

        LocationUpdate savedUpdate = locationUpdateRepository.save(locationUpdate);

        // Update trip's last location update time
        trip.setLastLocationUpdateTime(LocalDateTime.now());
        tripRepository.save(trip);

        log.debug("Location update added successfully for trip: {}", tripId);

        // Trigger monitoring checks
        monitoringService.checkTripStatus(trip, savedUpdate);

        // Check if destination reached
        if (distanceToDestination <= (trip.getDestination().getRadiusMeters() / 1000.0)) {
            log.info("Destination reached for trip: {}", tripId);
            trip.setStatus(TripStatus.COMPLETED);
            trip.setEndTime(LocalDateTime.now());
            tripRepository.save(trip);
        }

        return LocationUpdateResponse.builder()
                .id(savedUpdate.getId())
                .distanceRemainingKm(distanceToDestination)
                .estimatedTimeRemainingMinutes(calculateRemainingTime(distanceToDestination, request.getSpeed()))
                .onTrack(monitoringService.isOnTrack(trip, savedUpdate))
                .timestamp(savedUpdate.getTimestamp())
                .build();
    }

    private double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int EARTH_RADIUS_KM = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    private Integer calculateRemainingTime(double distanceKm, Double currentSpeed) {
        if (currentSpeed == null || currentSpeed <= 0) {
            // Default assumption: 40 km/h
            return (int) Math.ceil((distanceKm / 40.0) * 60);
        }
        return (int) Math.ceil((distanceKm / currentSpeed) * 60);
    }
}
