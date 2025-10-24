package com.safewalk.backend.service;

import com.safewalk.backend.config.TwilioConfig;
import com.safewalk.backend.model.Trip;
import com.safewalk.backend.model.TrustedContact;
import com.twilio.rest.api.v2010.account.Call;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TwilioService {

    private final TwilioConfig twilioConfig;

    /**
     * Call trusted contacts in order of priority
     */
    public void callTrustedContacts(Trip trip) {
        log.warn("Calling trusted contacts for trip ID: {}", trip.getId());

        List<TrustedContact> contacts = trip.getUser().getTrustedContacts()
                .stream()
                .sorted((a, b) -> Integer.compare(a.getPriority(), b.getPriority()))
                .toList();

        if (contacts.isEmpty()) {
            log.error("No trusted contacts found for user ID: {}", trip.getUser().getId());
            return;
        }

        // Call the first contact (highest priority)
        TrustedContact primaryContact = contacts.get(0);
        makeCall(primaryContact, trip);

        // Send SMS to all contacts
        for (TrustedContact contact : contacts) {
            sendSMS(contact, trip);
        }
    }

    /**
     * Make a phone call to a trusted contact
     */
    private void makeCall(TrustedContact contact, Trip trip) {
        try {
            log.info("Calling contact: {} at {}", contact.getName(), contact.getPhoneNumber());

            String message = String.format(
                    "This is an emergency alert from SafeWalk. %s may need assistance during their trip to %s. " +
                            "Please check on them immediately. Last known location will be sent via SMS.",
                    trip.getUser().getName(),
                    trip.getDestination().getName()
            );

            // Create TwiML for the call
            String twiml = String.format(
                    "<Response><Say voice='alice'>%s</Say></Response>",
                    message
            );

            Call call = Call.creator(
                    new PhoneNumber(contact.getPhoneNumber()),
                    new PhoneNumber(twilioConfig.getPhoneNumber()),
                    URI.create("http://twimlets.com/echo?Twiml=" + java.net.URLEncoder.encode(twiml, "UTF-8"))
            ).create();

            log.info("Call initiated successfully. Call SID: {}", call.getSid());

        } catch (Exception e) {
            log.error("Failed to make call to contact: {}", contact.getPhoneNumber(), e);
        }
    }

    /**
     * Send SMS to a trusted contact
     */
    private void sendSMS(TrustedContact contact, Trip trip) {
        try {
            log.info("Sending SMS to contact: {} at {}", contact.getName(), contact.getPhoneNumber());

            String googleMapsLink = String.format(
                    "https://www.google.com/maps?q=%.6f,%.6f",
                    trip.getDestination().getLatitude(),
                    trip.getDestination().getLongitude()
            );

            String messageBody = String.format(
                    "🚨 SAFEWALK EMERGENCY ALERT\n\n" +
                            "%s needs assistance!\n" +
                            "Trip to: %s\n" +
                            "Last known location: %s\n\n" +
                            "Please contact them immediately!",
                    trip.getUser().getName(),
                    trip.getDestination().getName(),
                    googleMapsLink
            );

            Message message = Message.creator(
                    new PhoneNumber(contact.getPhoneNumber()),
                    new PhoneNumber(twilioConfig.getPhoneNumber()),
                    messageBody
            ).create();

            log.info("SMS sent successfully. Message SID: {}", message.getSid());

        } catch (Exception e) {
            log.error("Failed to send SMS to contact: {}", contact.getPhoneNumber(), e);
        }
    }

    /**
     * Send SMS notification (generic)
     */
    public void sendSMS(String toPhoneNumber, String message) {
        try {
            log.info("Sending SMS to: {}", toPhoneNumber);

            Message sms = Message.creator(
                    new PhoneNumber(toPhoneNumber),
                    new PhoneNumber(twilioConfig.getPhoneNumber()),
                    message
            ).create();

            log.info("SMS sent successfully. Message SID: {}", sms.getSid());

        } catch (Exception e) {
            log.error("Failed to send SMS to: {}", toPhoneNumber, e);
        }
    }

    /**
     * Send SMS to user directly
     */
    public void sendAlertSMSToUser(Trip trip, String alertMessage) {
        try {
            String phoneNumber = trip.getUser().getPhoneNumber();
            String message = String.format(
                    "SafeWalk Alert: %s\n\nPlease respond if you're okay or we'll contact your trusted contacts.",
                    alertMessage
            );

            sendSMS(phoneNumber, message);

        } catch (Exception e) {
            log.error("Failed to send alert SMS to user", e);
        }
    }
}
