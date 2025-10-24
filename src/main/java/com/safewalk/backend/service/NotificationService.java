package com.safewalk.backend.service;

import com.safewalk.backend.model.enums.AlertType;
import com.safewalk.backend.model.Trip;
import com.safewalk.backend.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    // TODO: Integrare Firebase Cloud Messaging quando necessario

    /**
     * Notify trusted contacts that a trip has started
     */
    public void notifyTripStarted(Trip trip) {
        log.info("Sending trip started notification for trip ID: {}", trip.getId());

        // For now, just log. Later integrate with Firebase/push notifications
        String message = String.format(
                "%s is on their way to %s. Expected arrival in %d minutes.",
                trip.getUser().getName(),
                trip.getDestination().getName(),
                trip.getEstimatedTimeMinutes()
        );

        log.info("Notification message: {}", message);

        // TODO: Send push notification or SMS to trusted contacts
        // firebaseMessagingService.sendToContacts(trip.getUser().getTrustedContacts(), message);
    }

    /**
     * Notify trusted contacts that trip completed successfully
     */
    public void notifyTripCompleted(Trip trip) {
        log.info("Sending trip completed notification for trip ID: {}", trip.getId());

        String message = String.format(
                "%s has safely arrived at %s.",
                trip.getUser().getName(),
                trip.getDestination().getName()
        );

        log.info("Notification message: {}", message);

        // TODO: Send notification to trusted contacts
    }

    /**
     * Send alert notification to user (push notification)
     */
    public void sendAlertNotification(User user, AlertType alertType, String notes) {
        log.info("Sending alert notification to user ID: {}", user.getId());

        String title = "SafeWalk Alert";
        String message = getAlertMessage(alertType, notes);

        log.info("Alert notification - Title: {}, Message: {}", title, message);

        // TODO: Send push notification to user's device
        // firebaseMessagingService.sendToUser(user, title, message);
    }

    /**
     * Send notification to trusted contacts about alert
     */
    public void notifyContactsAboutAlert(Trip trip, AlertType alertType) {
        log.info("Notifying contacts about alert for trip ID: {}", trip.getId());

        String message = String.format(
                "ALERT: %s may need assistance. Last known location: lat %.6f, lng %.6f. Reason: %s",
                trip.getUser().getName(),
                trip.getDestination().getLatitude(),
                trip.getDestination().getLongitude(),
                alertType.name()
        );

        log.info("Contact notification message: {}", message);

        // TODO: Send urgent notification to all trusted contacts
    }

    private String getAlertMessage(AlertType alertType, String notes) {
        return switch (alertType) {
            case DEVIATION -> "You seem to have deviated from your route. Are you okay?";
            case STOPPED -> "You've been stopped for a while. Is everything alright?";
            case TIMEOUT -> "Your trip is taking longer than expected. Are you safe?";
            case NO_UPDATES -> "We haven't received your location in a while. Please respond.";
            case MANUAL -> "Emergency alert triggered. Contacting your trusted contacts.";
        };
    }
}
