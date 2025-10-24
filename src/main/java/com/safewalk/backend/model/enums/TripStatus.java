package com.safewalk.backend.model.enums;

public enum TripStatus {
    ACTIVE,       // trip in progress
    COMPLETED,    // arrived safely
    ALERT,        // alert triggered
    CANCELLED     // manually cancelled by user
}
