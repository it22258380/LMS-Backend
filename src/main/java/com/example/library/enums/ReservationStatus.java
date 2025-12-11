package com.example.library.enums;

public enum ReservationStatus {
    ACTIVE,
    RETURNED;
    
    public static ReservationStatus fromString(String statusStr) {
        if (statusStr == null) {
            return ACTIVE;
        }
        try {
            return ReservationStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + statusStr + ". Must be ACTIVE or RETURNED");
        }
    }
}