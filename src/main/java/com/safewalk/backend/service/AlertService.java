package com.safewalk.backend.service;

import com.safewalk.backend.dto.AlertResponse;
import com.safewalk.backend.dto.AlertResponseRequest;
import com.safewalk.backend.exception.ResourceNotFoundException;
import com.safewalk.backend.model.Alert;
import com.safewalk.backend.model.enums.AlertType;
import com.safewalk.backend.model.Trip;
import com.safewalk.backend.repository.AlertRepository;
import com.safewalk.backend.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final TripRepository tripRepository;
    private final NotificationService notificationService;
    private final TwilioService twilioService;

    @Value("${app.trip.alert-response-timeout-seconds:60}")
    private int alertResponseTimeoutSeconds;

    @Transactional
    public Alert createAlert(Trip trip, AlertType type, String notes) {
        log.info("Creating alert of type {} for trip ID: {}", type, trip.getId());

        Alert alert = Alert.builder()
                .trip(trip)
                .type(type)
                .timestamp(LocalDateTime.now())
                .userRespondedOk(false)
                .contactCalled(false)
                .notes(notes)
                .build();

        Alert savedAlert = alertRepository.save(alert);

        // Send push notification to user
        notificationService.sendAlertNotification(trip.getUser(), type, notes);

        log.info("Alert created with ID: {}", savedAlert.getId());
        return savedAlert;
    }

    @Transactional
    public void respondToAlert(Long userId, Long alertId, AlertResponseRequest request) {
        log.info("User {} responding to alert ID: {}", userId, alertId);

        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found with ID: " + alertId));

        // Verify alert belongs to user's trip
        if (!alert.getTrip().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Alert not found with ID: " + alertId);
        }

        alert.setUserRespondedOk(request.getIsOk());
        alert.setUserResponseTime(LocalDateTime.now());

        if (request.getMessage() != null) {
            alert.setNotes(alert.getNotes() + " | User message: " + request.getMessage());
        }

        alertRepository.save(alert);

        if (!request.getIsOk()) {
            // User indicated they're NOT okay - call contact immediately
            log.warn("User indicated NOT OK for alert {}. Calling trusted contact immediately.", alertId);
            twilioService.callTrustedContacts(alert.getTrip());
            alert.setContactCalled(true);
            alert.setContactCalledTime(LocalDateTime.now());
            alertRepository.save(alert);
        }

        log.info("Alert response recorded for alert: {}", alertId);
    }

    /**
     * Scheduled check for alerts that need contact calling
     */
    @Scheduled(fixedRate = 30000) // Every 30 seconds
    @Transactional
    public void checkAlertsNeedingAction() {
        log.debug("Checking for alerts requiring contact calls");

        LocalDateTime threshold = LocalDateTime.now().minusSeconds(alertResponseTimeoutSeconds);

        // Find all active trips
        List<Trip> activeTrips = tripRepository.findByStatus(com.safewalk.backend.model.enums.TripStatus.ACTIVE);

        for (Trip trip : activeTrips) {
            List<Alert> alertsNeedingCall = alertRepository.findAlertsNeedingContactCall(trip.getId(), threshold);

            if (!alertsNeedingCall.isEmpty()) {
                log.warn("Trip {} has {} unanswered alerts. Calling trusted contacts.",
                        trip.getId(), alertsNeedingCall.size());

                // Call trusted contacts
                twilioService.callTrustedContacts(trip);

                // Mark alerts as contact called
                for (Alert alert : alertsNeedingCall) {
                    alert.setContactCalled(true);
                    alert.setContactCalledTime(LocalDateTime.now());
                    alertRepository.save(alert);
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getTripAlerts(Long userId, Long tripId) {
        log.debug("Fetching alerts for trip ID: {}", tripId);

        Trip trip = tripRepository.findByIdAndUserId(tripId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip not found with ID: " + tripId));

        List<Alert> alerts = alertRepository.findByTripIdOrderByTimestampDesc(tripId);
        return alerts.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private AlertResponse mapToResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .tripId(alert.getTrip().getId())
                .type(alert.getType().name())
                .timestamp(alert.getTimestamp())
                .userRespondedOk(alert.getUserRespondedOk())
                .userResponseTime(alert.getUserResponseTime())
                .contactCalled(alert.getContactCalled())
                .contactCalledTime(alert.getContactCalledTime())
                .notes(alert.getNotes())
                .build();
    }
}
