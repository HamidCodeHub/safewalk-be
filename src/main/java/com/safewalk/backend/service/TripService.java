package com.safewalk.backend.service;

import com.safewalk.backend.dto.StartTripRequest;
import com.safewalk.backend.dto.TripResponse;
import com.safewalk.backend.exception.BusinessException;
import com.safewalk.backend.exception.ResourceNotFoundException;
import com.safewalk.backend.model.*;
import com.safewalk.backend.model.enums.*;
import com.safewalk.backend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final SavedLocationRepository savedLocationRepository;
    private final TrustedContactRepository trustedContactRepository;
    private final NotificationService notificationService;

    @Transactional
    public TripResponse startTrip(Long userId, StartTripRequest request) {
        log.info("Starting trip for user ID: {} to destination ID: {}", userId, request.getDestinationId());

        // Check if user has active trip
        if (tripRepository.existsByUserIdAndStatus(userId, TripStatus.ACTIVE)) {
            throw new BusinessException("You already have an active trip. Complete it before starting a new one.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        SavedLocation destination = savedLocationRepository.findByIdAndUserId(request.getDestinationId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with ID: " + request.getDestinationId()));

        // Check if user has at least one trusted contact
        long contactCount = trustedContactRepository.countByUserId(userId);
        if (contactCount == 0) {
            throw new BusinessException("You must add at least one trusted contact before starting a trip");
        }

        // Calculate distance and estimated time
        double distance = calculateDistance(
                request.getCurrentLatitude(), request.getCurrentLongitude(),
                destination.getLatitude(), destination.getLongitude()
        );
        int estimatedTime = calculateEstimatedTime(distance);

        Trip trip = Trip.builder()
                .user(user)
                .destination(destination)
                .startLatitude(request.getCurrentLatitude())
                .startLongitude(request.getCurrentLongitude())
                .estimatedDistanceKm(distance)
                .estimatedTimeMinutes(estimatedTime)
                .startTime(LocalDateTime.now())
                .status(TripStatus.ACTIVE)
                .lastLocationUpdateTime(LocalDateTime.now())
                .build();

        Trip savedTrip = tripRepository.save(trip);
        log.info("Trip started successfully with ID: {}", savedTrip.getId());

        // Notify trusted contacts
        notificationService.notifyTripStarted(savedTrip);

        return mapToResponse(savedTrip);
    }

    @Transactional(readOnly = true)
    public TripResponse getActiveTrip(Long userId) {
        log.debug("Fetching active trip for user ID: {}", userId);

        Trip trip = tripRepository.findByUserIdAndStatus(userId, TripStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active trip found"));

        return mapToResponse(trip);
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long userId, Long tripId) {
        log.debug("Fetching trip ID: {} for user ID: {}", tripId, userId);

        Trip trip = tripRepository.findByIdAndUserId(tripId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        return mapToResponse(trip);
    }

    @Transactional(readOnly = true)
    public List<TripResponse> getTripHistory(Long userId) {
        log.debug("Fetching trip history for user ID: {}", userId);

        List<Trip> trips = tripRepository.findByUserIdOrderByStartTimeDesc(userId);
        return trips.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void completeTrip(Long userId, Long tripId) {
        log.info("Completing trip ID: {} for user ID: {}", tripId, userId);

        Trip trip = tripRepository.findByIdAndUserId(tripId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        if (trip.getStatus() != TripStatus.ACTIVE) {
            throw new BusinessException("Only active trips can be completed");
        }

        trip.setStatus(TripStatus.COMPLETED);
        trip.setEndTime(LocalDateTime.now());

        tripRepository.save(trip);
        log.info("Trip completed successfully: {}", tripId);

        // Notify trusted contacts
        notificationService.notifyTripCompleted(trip);
    }

    @Transactional
    public void cancelTrip(Long userId, Long tripId) {
        log.info("Cancelling trip ID: {} for user ID: {}", tripId, userId);

        Trip trip = tripRepository.findByIdAndUserId(tripId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        if (trip.getStatus() != TripStatus.ACTIVE) {
            throw new BusinessException("Only active trips can be cancelled");
        }

        trip.setStatus(TripStatus.CANCELLED);
        trip.setEndTime(LocalDateTime.now());

        tripRepository.save(trip);
        log.info("Trip cancelled successfully: {}", tripId);
    }

    // Haversine formula for distance calculation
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

    private int calculateEstimatedTime(double distanceKm) {
        // Assume average speed of 40 km/h (city driving)
        double hours = distanceKm / 40.0;
        int minutes = (int) Math.ceil(hours * 60);

        // Add 30% buffer
        return (int) (minutes * 1.3);
    }

    private TripResponse mapToResponse(Trip trip) {
        return TripResponse.builder()
                .id(trip.getId())
                .userId(trip.getUser().getId())
                .destinationName(trip.getDestination().getName())
                .startLatitude(trip.getStartLatitude())
                .startLongitude(trip.getStartLongitude())
                .destinationLatitude(trip.getDestination().getLatitude())
                .destinationLongitude(trip.getDestination().getLongitude())
                .estimatedDistanceKm(trip.getEstimatedDistanceKm())
                .estimatedTimeMinutes(trip.getEstimatedTimeMinutes())
                .status(trip.getStatus().name())
                .startTime(trip.getStartTime())
                .endTime(trip.getEndTime())
                .lastLocationUpdateTime(trip.getLastLocationUpdateTime())
                .alertCount(trip.getAlerts() != null ? trip.getAlerts().size() : 0)
                .build();
    }
}
