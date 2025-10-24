package com.safewalk.backend.model.enums;

public enum AlertType {
    DEVIATION,        // deviated too far from route
    STOPPED,          // stopped for too long
    TIMEOUT,          // taking too long to reach destination
    NO_UPDATES,       // no location updates received
    MANUAL            // user triggered panic button
}
